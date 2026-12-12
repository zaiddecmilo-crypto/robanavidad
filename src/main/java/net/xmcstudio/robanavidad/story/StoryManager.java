package net.xmcstudio.robanavidad.story;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;
import net.xmcstudio.robanavidad.network.CreditsPacket;
import net.xmcstudio.robanavidad.network.MissionPacket;
import net.xmcstudio.robanavidad.network.ModNetwork;
import net.xmcstudio.robanavidad.network.SubtitlePacket;
import net.xmcstudio.robanavidad.registry.ModBlocks;
import net.xmcstudio.robanavidad.registry.ModEntities;

/**
 * Cerebro de la historia. Todo en el servidor (overworld).
 * Reglas del skill XMC Studio aplicadas aquí:
 *  - cola de diálogos (nunca se pisan) + pausa de 2–4 s para rolear
 *  - hablar solo de cerca (~5 bloques): el personaje se acerca/espera; solo grita de lejos si la línea es "shout"
 *  - personaje con búsqueda de rutas (navegación de Minecraft), nunca en línea recta fija
 *  - créditos una sola vez, guardados en el mundo
 *  - /saltar deja el mundo como si la misión estuviera completada
 */
public final class StoryManager {
    public record Line(String speaker, int color, String text, boolean shout) {}

    public static final String NAME = "Robanavidad";
    public static final int COLOR = 0x8FD16A;
    private static final String SYSTEM = "Sistema";
    private static final int SYSTEM_COLOR = 0xE0C050;
    private static final double TALK_DISTANCE = 5.5;
    private static final int CHASE_SECONDS = 45;

    private static final Deque<Line> QUEUE = new ArrayDeque<>();
    private static Line current;
    private static int showTicks, pauseTicks, waitApproach;
    private static Runnable onDone;
    private static UUID grinchId;
    private static int introTimer, tickCounter, chaseTimer, doneTimer;
    private static boolean introRunning, chaseFinished;

    // ====================================================================== ciclo de vida
    public static void reset() {
        QUEUE.clear(); current = null; showTicks = pauseTicks = waitApproach = 0; onDone = null; grinchId = null;
        introTimer = tickCounter = chaseTimer = doneTimer = 0; introRunning = chaseFinished = false;
    }

    public static void onLogin(ServerPlayer p) { introTimer = 0; }

    public static void tick(ServerLevel level) {
        ServerPlayer leader = leader(level.getServer());
        if (leader == null) return;
        StoryData data = StoryData.get(level);
        tickCounter++;
        tickDialogue(level, leader);
        switch (data.stage) {
            case Stage.INTRO -> { if (!introRunning && ++introTimer >= 200) startIntro(level, data, leader); }
            case Stage.CHASE -> tickChase(level, data, leader);
            case Stage.TRAVEL -> tickTravel(level, data, leader);
            case Stage.FIGHT -> tickFight(level, data, leader);
            case Stage.DONE -> doneTimer++;
            default -> {}
        }
        if (tickCounter % 10 == 0) sync(level, data, leader);
    }

    private static ServerPlayer leader(MinecraftServer s) {
        for (ServerPlayer p : s.getPlayerList().getPlayers())
            if (p.isAlive() && !p.isSpectator() && p.level().dimension() == Level.OVERWORLD) return p;
        return null;
    }

    // ====================================================================== diálogos
    private static void say(String text, boolean shout) { QUEUE.add(new Line(NAME, COLOR, text, shout)); }
    private static void system(String text) { QUEUE.add(new Line(SYSTEM, SYSTEM_COLOR, text, true)); }

    private static void tickDialogue(ServerLevel level, ServerPlayer leader) {
        if (current != null) {
            if (--showTicks <= 0) {
                current = null;
                pauseTicks = 40 + level.random.nextInt(41);   // 2–4 s para que el jugador "responda"
                setTalking(level, false);
            }
            return;
        }
        if (pauseTicks > 0) { pauseTicks--; return; }
        if (!QUEUE.isEmpty()) {
            Line next = QUEUE.peek();
            RobanavidadEntity g = getGrinch(level);
            if (!next.shout() && g != null) {                // bug 5: no hablar de lejos
                if (g.distanceTo(leader) > TALK_DISTANCE) {
                    waitApproach++;
                    if (waitApproach % 20 == 1) g.getNavigation().moveTo(leader, 1.0);   // bug 4: usa pathfinding
                    if (waitApproach > 300) teleportNear(g, leader);
                    return;
                }
                g.getNavigation().stop();
                g.getLookControl().setLookAt(leader, 30, 30);
            }
            waitApproach = 0;
            current = QUEUE.poll();
            showTicks = Math.max(50, 30 + (int) (current.text().length() * 2.2));   // mínimo ~2 s, según longitud
            ModNetwork.sendToAll(new SubtitlePacket(current.speaker(), current.color(), current.text(), showTicks, NAME.equals(current.speaker())));
            if (NAME.equals(current.speaker())) {
                leader.playNotifySound(SoundEvents.ENDERMAN_AMBIENT, SoundSource.HOSTILE, 0.7F, 0.5F);
                setTalking(level, true);
            }
        } else if (onDone != null) {
            Runnable r = onDone; onDone = null; r.run();
        }
    }

    private static void setTalking(ServerLevel level, boolean v) {
        RobanavidadEntity g = getGrinch(level);
        if (g != null) g.setTalking(v);
    }

    private static void clearDialogue(ServerLevel level) {
        QUEUE.clear(); current = null; showTicks = pauseTicks = waitApproach = 0; onDone = null;
        setTalking(level, false);
        ModNetwork.sendToAll(new SubtitlePacket("", 0, "", 0, false));
    }

    // ====================================================================== INTRO
    private static void startIntro(ServerLevel level, StoryData data, ServerPlayer leader) {
        introRunning = true;
        RobanavidadEntity g = spawnGrinch(level, awayFrom(level, leader, 26), false);
        g.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, leader.getEyePosition());
        showCreditsOnce(data);                                // primera aparición del personaje principal
        pauseTicks = 240;                                      // deja respirar al cartel de créditos (~11 s)
        say("Qué silencio hay aquí… ¿lo oyes? Es el sonido de una *NAVIDAD* que no va a llegar.", true);
        say("Escondí tus regalos por todo el mundo. Pequeños, rojos, con lazo… *MALDITOS*.", true);
        say("Encuéntralos. Ábrelos. Y reza para que no me guste lo que hay dentro.", true);
        onDone = () -> { removeGrinch(level); enterGifts(level, data, leader); };
        sync(level, data, leader);
    }

    private static void showCreditsOnce(StoryData data) {
        if (data.creditsShown) return;
        data.creditsShown = true;
        data.setDirty();
        ModNetwork.sendToAll(new CreditsPacket());
    }

    // ====================================================================== GIFTS
    private static void enterGifts(ServerLevel level, StoryData data, ServerPlayer leader) {
        data.stage = Stage.GIFTS; data.progress = 0; data.gifts.clear();
        RandomSource r = level.random;
        double base = r.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double a = base + i * (2 * Math.PI / 3) + (r.nextDouble() - 0.5) * 0.6;
            int dist = 28 + r.nextInt(22);
            int x = (int) Math.floor(leader.getX() + Math.cos(a) * dist);
            int z = (int) Math.floor(leader.getZ() + Math.sin(a) * dist);
            BlockPos p = surface(level, x, z);
            BlockPos below = p.below();
            if (!level.getBlockState(below).isSolidRender(level, below)) level.setBlock(below, Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
            level.setBlock(p, ModBlocks.GIFT.get().defaultBlockState(), 3);
            data.gifts.add(p);
        }
        data.setDirty();
        sync(level, data, leader);
    }

    public static void onGiftOpened(ServerLevel level, ServerPlayer player, BlockPos pos) {
        StoryData data = StoryData.get(level);
        boolean tracked = data.gifts.remove(pos);
        level.removeBlock(pos, false);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 25, 0.3, 0.3, 0.3, 0.03);
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 0.6F);
        if (!tracked || data.stage != Stage.GIFTS) {
            player.displayClientMessage(Component.literal("El regalo está vacío… por ahora."), true);
            return;
        }
        data.progress++;
        giveGiftLoot(player, data.progress);
        data.setDirty();
        switch (data.progress) {
            case 1 -> say("Uno. ¿Sentiste cómo se te helaban los dedos? Quedan *DOS*.", true);
            case 2 -> say("Dos. Cada regalo que abres… me deja más cerca de ti.", true);
            default -> {
                say("Tres. Ya no tengo que esconderme. *CORRE*.", true);
                onDone = () -> enterChase(level, data, leader(level.getServer()) != null ? leader(level.getServer()) : player);
            }
        }
        sync(level, data, player);
    }

    private static void giveGiftLoot(ServerPlayer p, int n) {
        switch (n) {
            case 1 -> give(p, new ItemStack(Items.COOKED_BEEF, 12));
            case 2 -> { give(p, new ItemStack(Items.IRON_SWORD)); give(p, new ItemStack(Items.SHIELD)); }
            default -> { give(p, new ItemStack(Items.IRON_CHESTPLATE)); give(p, new ItemStack(Items.IRON_HELMET)); }
        }
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    // ====================================================================== CHASE
    private static void enterChase(ServerLevel level, StoryData data, ServerPlayer leader) {
        data.stage = Stage.CHASE; data.progress = 0; data.setDirty();
        chaseTimer = 0; chaseFinished = false;
        RobanavidadEntity g = spawnGrinch(level, awayFrom(level, leader, 26), true);
        g.fightable = false;                                   // invulnerable: solo hay que sobrevivir
        sync(level, data, leader);
    }

    private static void tickChase(ServerLevel level, StoryData data, ServerPlayer leader) {
        if (chaseFinished) return;
        RobanavidadEntity g = getGrinch(level);
        if (g == null) {
            if (tickCounter % 40 == 0) { g = spawnGrinch(level, awayFrom(level, leader, 24), true); g.fightable = false; }
            return;
        }
        if (g.distanceTo(leader) > 70) teleportNear(g, leader, 30);
        if (!QUEUE.isEmpty() || current != null || onDone != null) return;
        if (++chaseTimer % 20 == 0) {
            data.progress++;
            data.setDirty();
            if (data.progress >= CHASE_SECONDS) {
                chaseFinished = true;
                removeGrinch(level);
                say("Eres rápido… pero no eres eterno.", true);
                say("Te espero en el *MONTE ESCARCHA*. Allí terminaré lo que empecé.", true);
                onDone = () -> enterTravel(level, data, leader);
            }
        }
    }

    public static void onPlayerDeath(ServerLevel level) {
        StoryData data = StoryData.get(level);
        if (data.stage == Stage.CHASE && !chaseFinished) { data.progress = 0; chaseTimer = 0; data.setDirty(); }
    }

    // ====================================================================== TRAVEL
    private static void enterTravel(ServerLevel level, StoryData data, ServerPlayer leader) {
        BlockPos c = null;
        RandomSource r = level.random;
        for (int attempt = 0; attempt < 8; attempt++) {         // evita mar y ríos
            double a = r.nextDouble() * Math.PI * 2;
            c = surface(level, (int) (leader.getX() + Math.cos(a) * 90), (int) (leader.getZ() + Math.sin(a) * 90));
            if (level.getFluidState(c.below()).isEmpty()) break;
        }
        buildCabin(level, c);
        data.cabin = c; data.stage = Stage.TRAVEL; data.setDirty();
        sync(level, data, leader);
    }

    private static void tickTravel(ServerLevel level, StoryData data, ServerPlayer leader) {
        if (data.cabin == null) { enterTravel(level, data, leader); return; }
        double dx = leader.getX() - (data.cabin.getX() + 0.5), dz = leader.getZ() - (data.cabin.getZ() + 0.5);
        if (dx * dx + dz * dz <= 25 && Math.abs(leader.getY() - data.cabin.getY()) < 8) startFight(level, data, leader);
    }

    private static void startFight(ServerLevel level, StoryData data, ServerPlayer leader) {
        data.stage = Stage.FIGHT; data.midFight = false; data.setDirty();
        RobanavidadEntity g = spawnGrinch(level, altarSpot(data.cabin), false);
        g.setYRot(0); g.yBodyRot = 0; g.yHeadRot = 0;           // mira hacia la puerta
        // no son "shout": el personaje se acerca al jugador antes de hablar
        say("Llegaste. Qué valiente… o qué tonto.", false);
        say("Esta cabaña es lo último que queda de mi *NAVIDAD*.", false);
        say("Y tú no vas a salir de aquí.", false);
        onDone = () -> {
            RobanavidadEntity t = getGrinch(level);
            if (t != null) { t.setHostileMode(true); t.fightable = true; }
        };
        sync(level, data, leader);
    }

    // ====================================================================== FIGHT
    private static void tickFight(ServerLevel level, StoryData data, ServerPlayer leader) {
        RobanavidadEntity g = getGrinch(level);
        if (g == null) {
            if (tickCounter % 40 == 0) {                        // se recarga el mundo / bug: reaparece en el altar
                RobanavidadEntity n = spawnGrinch(level, altarSpot(data.cabin), true);
                n.fightable = true;
            }
            return;
        }
        if (g.distanceTo(leader) > 90) teleportNear(g, leader, 8);
        boolean idleDialogue = QUEUE.isEmpty() && current == null && onDone == null;
        if (idleDialogue && !g.isHostileMode()) { g.setHostileMode(true); g.fightable = true; }
        if (!data.midFight && g.isHostileMode() && g.getHealth() < g.getMaxHealth() * 0.5F) {
            data.midFight = true; data.setDirty();
            g.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.31D);
            say("¡Basta! ¡Esto no estaba en el *PLAN*!", true);
            say("Si no puedo robarte la *NAVIDAD*, te robaré el *SUEÑO*.", true);
        }
    }

    public static void onGrinchDeath(ServerLevel level) {
        StoryData data = StoryData.get(level);
        if (data.stage != Stage.FIGHT) return;
        ServerPlayer leader = leader(level.getServer());
        data.stage = Stage.DONE; data.setDirty(); doneTimer = 0;
        if (leader != null) giveRewards(leader);
        say("No… esto no… puede… cerrarse…", true);
        say("Quizá… la *NAVIDAD*… nunca fue mía.", true);
        system("Robanavidad.exe ha dejado de funcionar.");
        if (leader != null) sync(level, data, leader);
    }

    private static void giveRewards(ServerPlayer p) {
        give(p, new ItemStack(Items.GOLDEN_APPLE, 5));
        give(p, new ItemStack(Items.EMERALD, 12));
        give(p, new ItemStack(Items.COOKIE, 16));
    }

    // ====================================================================== /saltar
    /** Completa la misión actual y deja el mundo listo para la siguiente. */
    public static String skip(MinecraftServer server) {
        ServerLevel level = server.overworld();
        ServerPlayer leader = leader(server);
        if (leader == null) return "No hay jugador en el Overworld.";
        StoryData data = StoryData.get(level);
        clearDialogue(level);
        switch (data.stage) {
            case Stage.INTRO -> {
                removeGrinch(level);
                introRunning = true;
                showCreditsOnce(data);                         // si nunca salió, sale ahora; si ya salió, no vuelve
                enterGifts(level, data, leader);
                return "Misión saltada: Escucha al Robanavidad.";
            }
            case Stage.GIFTS -> {
                for (BlockPos p : List.copyOf(data.gifts)) level.removeBlock(p, false);
                for (int n = data.progress + 1; n <= 3; n++) giveGiftLoot(leader, n);
                data.gifts.clear(); data.progress = 3;
                enterChase(level, data, leader);
                return "Misión saltada: Encuentra los regalos.";
            }
            case Stage.CHASE -> {
                chaseFinished = true; removeGrinch(level);
                enterTravel(level, data, leader);
                return "Misión saltada: Sobrevive al Robanavidad.";
            }
            case Stage.TRAVEL -> {
                if (data.cabin == null) enterTravel(level, data, leader);
                BlockPos c = data.cabin;
                leader.teleportTo(level, c.getX() + 0.5, c.getY(), c.getZ() + 5.5, 180F, 0F);   // te lleva a la puerta
                data.stage = Stage.FIGHT; data.midFight = false; data.setDirty();
                RobanavidadEntity g = spawnGrinch(level, altarSpot(c), true);
                g.fightable = true;
                sync(level, data, leader);
                return "Misión saltada: Llega al Monte Escarcha.";
            }
            case Stage.FIGHT -> {
                removeGrinch(level);
                data.stage = Stage.DONE; data.setDirty(); doneTimer = 0;
                giveRewards(leader);
                sync(level, data, leader);
                return "Misión saltada: Derrota al Robanavidad.";
            }
            default -> { return "No queda ninguna misión que saltar."; }
        }
    }

    // ====================================================================== sincronización de la tarjeta de misión
    public static void sync(ServerLevel level, StoryData data, ServerPlayer leader) {
        boolean visible = true;
        String obj = "";
        int cur = 0, max = 0;
        Vec3 target = null;
        RobanavidadEntity g = getGrinch(level);
        switch (data.stage) {
            case Stage.INTRO -> { visible = introRunning; obj = "Escucha al Robanavidad"; if (g != null) target = g.position(); }
            case Stage.GIFTS -> {
                obj = "Encuentra los regalos malditos"; cur = data.progress; max = 3;
                double best = Double.MAX_VALUE;
                for (BlockPos p : data.gifts) {
                    double d = leader.distanceToSqr(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                    if (d < best) { best = d; target = Vec3.atCenterOf(p); }
                }
            }
            case Stage.CHASE -> { obj = "Sobrevive al Robanavidad"; cur = data.progress; max = CHASE_SECONDS; } // sin flecha: huir
            case Stage.TRAVEL -> { obj = "Llega al Monte Escarcha"; if (data.cabin != null) target = Vec3.atCenterOf(data.cabin); }
            case Stage.FIGHT -> { obj = "Derrota al Robanavidad"; if (g != null) target = g.position(); }
            default -> { obj = "¡Navidad salvada!"; visible = doneTimer < 400; }
        }
        ModNetwork.sendToAll(new MissionPacket(visible, obj, cur, max, target != null,
                target == null ? 0 : target.x, target == null ? 0 : target.y, target == null ? 0 : target.z));
    }

    // ====================================================================== utilidades del mundo / entidad
    private static RobanavidadEntity getGrinch(ServerLevel level) {
        if (grinchId != null && level.getEntity(grinchId) instanceof RobanavidadEntity r && r.isAlive()) return r;
        List<? extends RobanavidadEntity> list = level.getEntities(ModEntities.ROBANAVIDAD.get(), Entity::isAlive);
        if (list.isEmpty()) { grinchId = null; return null; }
        for (int i = 1; i < list.size(); i++) list.get(i).discard();   // nunca más de uno
        grinchId = list.get(0).getUUID();
        return list.get(0);
    }

    private static RobanavidadEntity spawnGrinch(ServerLevel level, Vec3 pos, boolean hostile) {
        RobanavidadEntity g = ModEntities.ROBANAVIDAD.get().create(level);
        g.moveTo(pos.x, pos.y, pos.z, level.random.nextFloat() * 360F, 0F);
        g.setPersistenceRequired();
        g.setHostileMode(hostile);
        g.fightable = false;
        level.addFreshEntity(g);
        grinchId = g.getUUID();
        return g;
    }

    private static void removeGrinch(ServerLevel level) {
        RobanavidadEntity g = getGrinch(level);
        if (g != null) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, g.getX(), g.getY() + 1, g.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
            g.discard();
        }
        grinchId = null;
    }

    private static void teleportNear(RobanavidadEntity g, ServerPlayer p) { teleportNear(g, p, 3); }

    private static void teleportNear(RobanavidadEntity g, ServerPlayer p, double dist) {
        double a = p.getYRot() * Math.PI / 180.0;     // delante del jugador
        double x = p.getX() - Math.sin(a) * dist, z = p.getZ() + Math.cos(a) * dist;
        g.teleportTo(x, p.getY(), z);
        g.getNavigation().stop();
    }

    private static Vec3 awayFrom(ServerLevel level, ServerPlayer p, int dist) {
        double a = level.random.nextDouble() * Math.PI * 2;
        BlockPos s = surface(level, (int) (p.getX() + Math.cos(a) * dist), (int) (p.getZ() + Math.sin(a) * dist));
        return new Vec3(s.getX() + 0.5, s.getY(), s.getZ() + 0.5);
    }

    private static Vec3 altarSpot(BlockPos c) { return new Vec3(c.getX() + 0.5, c.getY(), c.getZ() - 2.5); }

    private static BlockPos surface(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);   // fuerza la generación del chunk
        return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    /** Cabaña del Monte Escarcha: 9x9, suelo de abeto, entrada al sur, altar con linterna de almas. */
    private static void buildCabin(ServerLevel l, BlockPos c) {
        final int r = 4;
        BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState(), log = Blocks.SPRUCE_LOG.defaultBlockState(),
                air = Blocks.AIR.defaultBlockState(), cobble = Blocks.COBBLESTONE.defaultBlockState();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -4; dy <= -2; dy++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    if (!l.getBlockState(p).isSolidRender(l, p)) l.setBlock(p, cobble, 3);
                }
                l.setBlock(c.offset(dx, -1, dz), planks, 3);
                for (int dy = 0; dy <= 5; dy++) l.setBlock(c.offset(dx, dy, dz), air, 3);
                boolean edge = Math.abs(dx) == r || Math.abs(dz) == r;
                boolean corner = Math.abs(dx) == r && Math.abs(dz) == r;
                if (edge) for (int dy = 0; dy <= 3; dy++) l.setBlock(c.offset(dx, dy, dz), corner ? log : planks, 3);
                l.setBlock(c.offset(dx, 4, dz), planks, 3);
            }
        }
        for (int dx = -1; dx <= 1; dx++) for (int dy = 0; dy <= 2; dy++) l.setBlock(c.offset(dx, dy, r), air, 3);   // entrada
        for (int dz = -1; dz <= r; dz++) l.setBlock(c.offset(0, 0, dz), Blocks.RED_CARPET.defaultBlockState(), 3);   // alfombra
        l.setBlock(c.offset(0, 0, -2), Blocks.RED_NETHER_BRICKS.defaultBlockState(), 3);                            // altar
        l.setBlock(c.offset(0, 1, -2), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) l.setBlock(c.offset(sx, 0, sz), Blocks.LANTERN.defaultBlockState(), 3);
    }

    private StoryManager() {}
}
