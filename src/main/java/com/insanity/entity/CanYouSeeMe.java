package com.insanity.entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth; 
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob; 
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal; 
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;
import com.insanity.Insanity;
import com.insanity.entity.ModBlocks;
import com.insanity.entity.ModSounds;

public class CanYouSeeMe extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> ACTIVATED = SynchedEntityData.defineId(CanYouSeeMe.class, EntityDataSerializers.BOOLEAN);
    private static final double LOOK_RANGE = 32.0D;
    private static final double CHASE_SPEED = 1.6D;
    private static final double ATTACK_RANGE = 1.5D;
   
    private int activeTicks = 0; 
    private static final int MAX_ACTIVE_TICKS = 20*30;
    private Player targetPlayer;
    

    // Active spawning and attention drawing
    private boolean doorwayBehavior = false;
    public CanYouSeeMe( EntityType<? extends CanYouSeeMe> entityType, Level level) {
        super(entityType, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes() .add(Attributes.MOVEMENT_SPEED, 0.3D) .add(Attributes.MAX_HEALTH, 20.0D) .add(Attributes.ATTACK_DAMAGE,2.0D) .add(Attributes.FOLLOW_RANGE, 32.0D);
    }
    public void setDoorwayBehavior(boolean doorwayBehavior) {
        this.doorwayBehavior = doorwayBehavior;
    }
    @Override 
    protected  void defineSynchedData() {
        super.defineSynchedData(); 
        entityData.define(ACTIVATED, false);
    }
    @Override
    protected void registerGoals() {
        goalSelector.addGoal( 5, new RandomStrollGoal(this, 0.3D));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }
    @Override
    public void tick() {
        super.tick();
        //stop it from daytime spawning.
        if (!level().isClientSide() && !isNighttime()){
            discard();
            return;
        }
        //Server-side sounds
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
    //Make sure that it is night
    private boolean isNighttime() {
        long time = level().getDayTime() % 24000L; //apparently the right time.
        return time >= 13000L && time < 23000L; //i can now say I know how long a cycle is in minecraft..
    }
    //stomps in passive spawns.
    private int stompCooldown = 0;
    private int stepsLeft = 0;
    private int stepDelay = 0;
    private void handleStomping() {
        double horizontalMovement = getDeltaMovement().x * getDeltaMovement().x + getDeltaMovement().z* getDeltaMovement().z;
        boolean moving = horizontalMovement > 0.0025D;
        if (!moving) {
            return;
        }
        //more steps specifically 10.
        if (stepsLeft <= 0) {
            if (stompCooldown > 0) {
                stompCooldown--;
                return;
            }
            stepsLeft =10;
            stepDelay = 0;
            //non constant stuff.
            stompCooldown = 100+ level().random.nextInt(81);
            return;
        }
        if (stepDelay > 0) {
            stepDelay--;
            return;
        }
        BlockPos groundPos = blockPosition().below();
        net.minecraft.sounds.SoundEvent stepSound;
        if (level().getBlockState(groundPos).is(Blocks.DIRT) || level().getBlockState(groundPos).is(Blocks.GRASS_BLOCK)|| level().getBlockState(groundPos).is(Blocks.GRASS)) {
            stepSound= net.minecraft.sounds.SoundEvents.GRASS_STEP;
 
        } else {      
            stepSound = net.minecraft.sounds.SoundEvents.STONE_STEP;
        }
        level().playSound(null, blockPosition(), stepSound, SoundSource.HOSTILE, 1.7f,(float)(0.55 + level().random.nextFloat() * 0.08f));
        stepsLeft--;
        stepDelay = 9+ level().random.nextInt(4);
    }
    //is the crosshair looking?
    private void checkForPlayerLooking() {
        Player player = level().getNearestPlayer(this, LOOK_RANGE);
        if (player == null || !player.isAlive()) {
            return;
        }
        EntityHitResult hit = getCrosshairHit(player);
        if (hit != null && hit.getEntity() == this) {
            activate(player);
        }

    }
    //raycasts.. WHIRRRR
    private EntityHitResult getCrosshairHit(Player player) {
        Vec3 start= player.getEyePosition();
        Vec3 direction = player.getViewVector(1.0F).normalize();
        Vec3 end= start.add(direction.scale(LOOK_RANGE));
        AABB searchBox = player.getBoundingBox().expandTowards(direction.scale(LOOK_RANGE)).inflate(1.0D);
        return ProjectileUtil.getEntityHitResult(player, start, end, searchBox, entity-> entity == this && entity.isPickable(), LOOK_RANGE*LOOK_RANGE);
    }
    //uh oh..
    private void activate(Player player) {
        if (isActivated()) {
            return;
        }
        targetPlayer = player; 
        entityData.set(ACTIVATED, true);
        //placeholder audio.
        // Will be added later.
        level().playSound(null, blockPosition(), ModSounds.CORRUPTED_AUDIO.get(), SoundSource.HOSTILE, 2.0F, 0.7F);
        System.out.println("[Debug] Yes, you can see it.");

    }
    //CHASE TIME

    private void chasePlayer() {
        activeTicks++;
        if (activeTicks >= MAX_ACTIVE_TICKS) {
            dissapear();
            return;
        }
        if (targetPlayer == null || !targetPlayer.isAlive()) {
            targetPlayer = level().getNearestPlayer(this, LOOK_RANGE);
            if (targetPlayer == null) {
                return;
            }

        }
        targetPlayer.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40,0, false, false, false));
        buildOverWater();
        //hehe
        
        getNavigation().moveTo(targetPlayer, CHASE_SPEED);
        getLookControl().setLookAt(targetPlayer,30.0F,30.0F);
        if (distanceTo(targetPlayer) <= ATTACK_RANGE) {
            attackPlayer(); 
        }

    }
    private void attackPlayer() {
        if (targetPlayer == null) {
            return;
        }
        targetPlayer.hurt(damageSources().mobAttack(this), Float.MAX_VALUE); //full power..
        dissapear();}
        public boolean isActivated() {
            return entityData.get(ACTIVATED);
        
        }
        private void buildOverWater(){
            if (targetPlayer == null) {
                return;

            }
            Vec3 direction = targetPlayer.position().subtract(position()).normalize();
            //maths time.
            for (int i = 1; i<=3; i++) {
                int x = Mth.floor(getX() + direction.x * i);
                int z = Mth.floor(getZ() + direction.z * i);
                int y = Mth.floor(getY());
                BlockPos feetPos = new BlockPos(x,y,z);
                BlockPos belowPos = feetPos.below();
                if(level().getBlockState(belowPos).is(Blocks.WATER)) {
                    level().setBlock(belowPos,ModBlocks.CORRUPTED_BLOCK.get().defaultBlockState(),3);
                } else if (level().getBlockState(belowPos).is(Blocks.LAVA)) {
                    level().setBlock(belowPos,ModBlocks.CORRUPTED_BLOCK.get().defaultBlockState(),3);
                }
                if (level().getFluidState(feetPos).is(net.minecraft.tags.FluidTags.WATER)) {
                    level().setBlock(belowPos, ModBlocks.CORRUPTED_BLOCK.get().defaultBlockState(),3);
                } else if (level().getFluidState(feetPos).is(net.minecraft.tags.FluidTags.LAVA)) {
                    level().setBlock(belowPos, ModBlocks.CORRUPTED_BLOCK.get().defaultBlockState(),3);
            }
        }
    }

public static boolean checkSpawnRules(
    EntityType<CanYouSeeMe> entityType,
    net.minecraft.world.level.ServerLevelAccessor level,
    net.minecraft.world.entity.MobSpawnType spawnType,
    BlockPos pos,
    net.minecraft.util.RandomSource random
) {
    long time = level.getLevel().getDayTime() % 24000L;

    return time >= 13000L
        && time < 23000L
        && Mob.checkMobSpawnRules(entityType, level, spawnType, pos, random);
}

    private void dissapear() {
        if(!isRemoved()) { 
            entityData.set(ACTIVATED, false); 
            discard();
        }
    }
}

//Thanks Nox