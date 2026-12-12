package net.xmcstudio.robanavidad.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * El Robanavidad. Personaje principal del mod.
 * - hostil=false: solo se mueve cuando la historia lo manda (diálogos, acercarse al jugador).
 * - hostil=true: persigue y ataca. fightable=false lo hace invulnerable (fase de persecución).
 */
public class RobanavidadEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DATA_TALKING = SynchedEntityData.defineId(RobanavidadEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HOSTILE = SynchedEntityData.defineId(RobanavidadEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.robanavidad.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.robanavidad.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.robanavidad.run");
    private static final RawAnimation TALK = RawAnimation.begin().thenLoop("animation.robanavidad.talk");
    private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("animation.robanavidad.death");
    private static final RawAnimation ATTACK = RawAnimation.begin().then("animation.robanavidad.attack", Animation.LoopType.PLAY_ONCE);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.robanavidad_exe.robanavidad"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    /** Solo servidor: si es false, ningún daño normal le afecta. */
    public boolean fightable = false;

    public RobanavidadEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setPersistenceRequired();
        this.setMaxUpStep(1.0F);
        this.bossEvent.setDarkenScreen(false);
        if (this.getNavigation() instanceof GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);
            nav.setCanPassDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.6D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        // Búsqueda de rutas del navegador de Minecraft: esquiva obstáculos y abre puertas.
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true) {
            @Override public boolean canUse() { return isHostileMode() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isHostileMode() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, e -> isHostileMode()));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_TALKING, false);
        this.entityData.define(DATA_HOSTILE, false);
    }

    public boolean isTalking() { return this.entityData.get(DATA_TALKING); }
    public void setTalking(boolean v) { this.entityData.set(DATA_TALKING, v); }
    public boolean isHostileMode() { return this.entityData.get(DATA_HOSTILE); }
    public void setHostileMode(boolean v) {
        this.entityData.set(DATA_HOSTILE, v);
        if (!v) this.setTarget(null);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Hostile", isHostileMode());
        tag.putBoolean("Fightable", fightable);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setHostileMode(tag.getBoolean("Hostile"));
        fightable = tag.getBoolean("Fightable");
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!fightable && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(src, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.triggerAnim("attack_ctrl", "attack");
        return super.doHurtTarget(target);
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }

    // ---- barra de jefe
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossEvent.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossEvent.removePlayer(p); }
    @Override public void remove(Entity.RemovalReason r) { super.remove(r); bossEvent.removeAllPlayers(); }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        bossEvent.setVisible(isHostileMode() && fightable);
    }

    // ---- animaciones GeckoLib
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
        controllers.add(new AnimationController<>(this, "attack_ctrl", 2, s -> PlayState.STOP).triggerableAnim("attack", ATTACK));
    }

    private PlayState mainPredicate(AnimationState<RobanavidadEntity> state) {
        if (this.isDeadOrDying()) return state.setAndContinue(DEATH);
        if (state.isMoving()) return state.setAndContinue(isHostileMode() ? RUN : WALK);
        if (isTalking()) return state.setAndContinue(TALK);
        return state.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
