package net.xmcstudio.robanavidad.story;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.xmcstudio.robanavidad.RobanavidadMod;
import net.xmcstudio.robanavidad.entity.RobanavidadEntity;

@Mod.EventBusSubscriber(modid = RobanavidadMod.MODID)
public final class StoryEvents {
    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel sl && sl.dimension() == Level.OVERWORLD) StoryManager.tick(sl);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) StoryManager.onLogin(sp);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel sl)) return;
        if (e.getEntity() instanceof RobanavidadEntity) StoryManager.onGrinchDeath(sl);
        else if (e.getEntity() instanceof ServerPlayer) StoryManager.onPlayerDeath(sl);
    }

    // el estado de la historia es estático: se limpia al entrar/salir de cada mundo
    @SubscribeEvent public static void starting(ServerStartingEvent e) { StoryManager.reset(); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { StoryManager.reset(); }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("saltar").executes(ctx -> {
            String msg = StoryManager.skip(ctx.getSource().getServer());
            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
            return Command.SINGLE_SUCCESS;
        }));
    }

    private StoryEvents() {}
}
