package com.nightmaremod.entity;

import com.nightmaremod.block.ModBlocks;
import com.nightmaremod.sound.ModSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;


public class TheManEntity extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> ACTIVATED =
            SynchedEntityData.defineId(
                    TheManEntity.class,
                    EntityDataSerializers.BOOLEAN
            );

    private static final double LOOK_RANGE = 32.0D;
    private static final double CHASE_SPEED = 1.6D;
    private static final double ATTACK_RANGE = 1.5D;

    private transient com.nightmaremod.client.TheManMusicSound musicSound;

    private int activeTicks = 0;

    private static final int MAX_ACTIVE_TICKS = 20 * 30;

    private Player targetPlayer;

    /*
     * Footstep timer.
     *
     * The Man is huge, so his footsteps are deliberately spaced out.
     * This is roughly one stomp every 0.8 - 1.3 seconds while walking.
     */
    

    private boolean doorwayBehavior = false;


    public TheManEntity(
            EntityType<? extends PathfinderMob> entityType,
            Level level) {

        super(entityType, level);
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }


    public void setDoorwayBehavior(boolean doorwayBehavior) {
        this.doorwayBehavior = doorwayBehavior;
    }


    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        entityData.define(ACTIVATED, false);
    }


    @Override
    protected void registerGoals() {

        goalSelector.addGoal(
                5,
                new RandomStrollGoal(this, 0.35D)
        );

        goalSelector.addGoal(
                6,
                new RandomLookAroundGoal(this)
        );

        targetSelector.addGoal(
                1,
                new HurtByTargetGoal(this)
        );
    }


    @Override
    public void tick() {

        super.tick();

        /*
         * The Man should never remain in the world after sunrise.
         *
         * This also protects against a spawn happening right before
         * dawn and the entity surviving into daytime.
         */
        if (!level().isClientSide() && !isNighttime()) {
            discard();
            return;
        }

        /*
         * Footsteps are handled on the server so every nearby player
         * can hear the same stomp.
         */
        if (!level().isClientSide()) {
            handleStomping();
        }

        if (level().isClientSide()) {
            return;
        }

        if (!isActivated()) {
            checkForPlayerLooking();
        } else {
            chasePlayer();
        }
    }


    /**
     * Checks whether it is actually nighttime.
     */
    private boolean isNighttime() {

        long time = level().getDayTime() % 24000L;

        /*
         * Minecraft night begins around 13000 ticks
         * and ends around 23000 ticks.
         */
        return time >= 13000L && time < 23000L;
    }


    /**
     * Makes The Man stomp while walking.
     */
    private int stompCooldown = 0;
private int stepsRemaining = 0;
private int stepDelay = 0;

private void handleStomping() {

    double horizontalMovement =
            getDeltaMovement().x * getDeltaMovement().x
                    + getDeltaMovement().z * getDeltaMovement().z;

    boolean moving = horizontalMovement > 0.0025D;

    if (!moving) {
        return;
    }

    // Start a new sequence of 10 steps.
    if (stepsRemaining <= 0) {

        if (stompCooldown > 0) {
            stompCooldown--;
            return;
        }

        stepsRemaining = 10;
        stepDelay = 0;

        // Quiet gap before the next group of footsteps.
        stompCooldown = 100 + level().random.nextInt(81);
        return;
    }

    if (stepDelay > 0) {
        stepDelay--;
        return;
    }

    BlockPos groundPos = blockPosition().below();

    net.minecraft.sounds.SoundEvent stepSound;

    if (level().getBlockState(groundPos).is(Blocks.DIRT)
            || level().getBlockState(groundPos).is(Blocks.GRASS_BLOCK)
            || level().getBlockState(groundPos).is(Blocks.GRASS)) {

        stepSound = net.minecraft.sounds.SoundEvents.GRASS_STEP;

    } else {
        stepSound = net.minecraft.sounds.SoundEvents.STONE_STEP;
    }

    level().playSound(
            null,
            blockPosition(),
            stepSound,
            SoundSource.HOSTILE,

            // Slightly louder than a normal Minecraft footstep.
            1.7F,

            // Lower pitch makes it feel heavier.
            0.55F + level().random.nextFloat() * 0.08F
    );

    stepsRemaining--;

    // Roughly one step every 0.5 seconds.
    stepDelay = 9 + level().random.nextInt(4);
}


    /**
     * Checks whether a player's ACTUAL CROSSHAIR
     * is directly hitting The Man.
     */
    private void checkForPlayerLooking() {

        Player player = level().getNearestPlayer(
                this,
                LOOK_RANGE
        );

        if (player == null || !player.isAlive()) {
            return;
        }

        EntityHitResult hit = getCrosshairHit(player);

        if (hit != null && hit.getEntity() == this) {
            activate(player);
        }
    }


    /**
     * Performs an entity raycast from the player's camera.
     */
    private EntityHitResult getCrosshairHit(Player player) {

        Vec3 start = player.getEyePosition();

        Vec3 direction =
                player.getViewVector(1.0F).normalize();

        Vec3 end =
                start.add(direction.scale(LOOK_RANGE));

        AABB searchBox =
                player.getBoundingBox()
                        .expandTowards(
                                direction.scale(LOOK_RANGE)
                        )
                        .inflate(1.0D);

        return ProjectileUtil.getEntityHitResult(
                player,
                start,
                end,
                searchBox,
                entity -> entity == this && entity.isPickable(),
                LOOK_RANGE * LOOK_RANGE
        );
    }


    /**
     * The Man has been looked at directly.
     */
    private void activate(Player player) {

        if (isActivated()) {
            return;
        }

        targetPlayer = player;

        entityData.set(ACTIVATED, true);

        level().playSound(
                null,
                blockPosition(),
                ModSounds.CORRUPTED_AUDIO.get(),
                SoundSource.HOSTILE,
                2.0F,
                0.7F
        );

        System.out.println(
                "[NightmareMod] THE MAN HAS BEEN SEEN"
        );
    }


    /**
     * Once activated, The Man chases the player.
     */
    private void chasePlayer() {

        activeTicks++;

        if (activeTicks >= MAX_ACTIVE_TICKS) {
            disappear();
            return;
        }

        if (targetPlayer == null || !targetPlayer.isAlive()) {

            targetPlayer = level().getNearestPlayer(
                    this,
                    LOOK_RANGE
            );

            if (targetPlayer == null) {
                return;
            }
        }

        targetPlayer.addEffect(
                new MobEffectInstance(
                        MobEffects.DARKNESS,
                        40,
                        0,
                        false,
                        false,
                        false
                )
        );

        buildOverWater();

        getNavigation().moveTo(
                targetPlayer,
                CHASE_SPEED
        );

        getLookControl().setLookAt(
                targetPlayer,
                30.0F,
                30.0F
        );

        if (distanceTo(targetPlayer) <= ATTACK_RANGE) {
            attackPlayer();
        }
    }


    private void attackPlayer() {

        if (targetPlayer == null) {
            return;
        }

        targetPlayer.hurt(
                damageSources().mobAttack(this),
                Float.MAX_VALUE
        );

        disappear();
    }


    public boolean isActivated() {
        return entityData.get(ACTIVATED);
    }


    private void buildOverWater() {

        if (targetPlayer == null) {
            return;
        }

        Vec3 direction =
                targetPlayer.position()
                        .subtract(position())
                        .normalize();

        for (int i = 1; i <= 3; i++) {

            int x = Mth.floor(
                    getX() + direction.x * i
            );

            int z = Mth.floor(
                    getZ() + direction.z * i
            );

            int y = Mth.floor(getY());

            BlockPos feetPos =
                    new BlockPos(x, y, z);

            BlockPos belowPos =
                    feetPos.below();

            if (level().getBlockState(belowPos)
                    .is(Blocks.WATER)) {

                level().setBlock(
                        belowPos,
                        ModBlocks.CORRUPTED_BLOCK
                                .get()
                                .defaultBlockState(),
                        3
                );
            }

            if (level().getFluidState(feetPos)
                    .is(net.minecraft.tags.FluidTags.WATER)) {

                level().setBlock(
                        belowPos,
                        ModBlocks.CORRUPTED_BLOCK
                                .get()
                                .defaultBlockState(),
                        3
                );
            }
        }
    }


    private void disappear() {

        if (!isRemoved()) {

            entityData.set(ACTIVATED, false);

            discard();
        }
    }
}
