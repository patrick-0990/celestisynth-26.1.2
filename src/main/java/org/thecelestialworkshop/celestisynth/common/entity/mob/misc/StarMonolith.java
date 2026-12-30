package org.thecelestialworkshop.celestisynth.common.entity.mob.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.StreamSupport;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.api.item.CSWeaponUtil;
import org.thecelestialworkshop.celestisynth.common.entity.base.FixedMovesetEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.MonolithSummonedEntity;
import org.thecelestialworkshop.celestisynth.common.entity.goals.star_monolith.StarMonolithSpikeGoal;
import org.thecelestialworkshop.celestisynth.common.entity.helper.MonolithRunes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags.Structures;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class StarMonolith extends Mob implements GeoEntity, FixedMovesetEntity, CSWeaponUtil {
   private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(StarMonolith.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(StarMonolith.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(StarMonolith.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> RUNE = SynchedEntityData.defineId(StarMonolith.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static final int ACTION_SPIKE = 1;
   public static final int VARIANT_OVERWORLD = 0;
   public static final int VARIANT_NETHER = 1;
   public static final int VARIANT_END = 2;

   public StarMonolith(EntityType<? extends Mob> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      // Frustum culling is disabled in the renderer (affectedByCulling), see 1.21.2 changes.
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.FOLLOW_RANGE, 16.0)
         .add(Attributes.MOVEMENT_SPEED, 0.0)
         .add(Attributes.ARMOR, 0.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.FLYING_SPEED, 0.0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new StarMonolithSpikeGoal(this));
   }

   public void tick() {
      super.tick();
      this.getRune().ambientTick.accept(this, this.level());
      if (!this.level().isClientSide()
         && this.level().getDifficulty() != Difficulty.PEACEFUL
         && this.hasNearbyAlivePlayerWithFilter(this.getX(), this.getY(), this.getZ(), 128.0)
         && this.getRune().summonInterval > 0
         && this.tickCount % this.getRune().summonInterval == 0) {
         int summoned = StreamSupport.stream(((ServerLevel)this.level()).getAllEntities().spliterator(), false)
            .filter(e -> e instanceof MonolithSummonedEntity summonedEntity && summonedEntity.getMonolith() == this)
            .toList()
            .size();
         if (summoned < this.getRune().summonLimit) {
            List<BlockPos> validSpawns = this.getValidSpawnPoints(this.getRune().summonRange);
            if (!validSpawns.isEmpty()) {
               for (BlockPos targetPos : this.getRandomBlockPositionsWithinList(validSpawns, this.getRune().summonClusterSize)) {
                  this.getRune().summonAction.accept(this, targetPos, (ServerLevel)this.level());
               }
            }
         }
      }
   }

   public List<BlockPos> getRandomBlockPositionsWithinList(List<BlockPos> posList, int listSize) {
      ArrayList<BlockPos> poses = new ArrayList();

      for (int i = 0; i < listSize; i++) {
         poses.add((BlockPos)posList.get(this.random.nextInt(posList.size())));
      }

      return poses.stream().toList();
   }

   public boolean hasNearbyAlivePlayerWithFilter(double pX, double pY, double pZ, double pDistance) {
      for (Player player : this.level().players()) {
         if (EntitySelector.NO_SPECTATORS.test(player) && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player) && this.hasLineOfSight(player)) {
            double distanceOfPlayer = player.distanceToSqr(pX, pY, pZ);
            if (pDistance < 0.0 || distanceOfPlayer < pDistance * pDistance) {
               return true;
            }
         }
      }

      return false;
   }

   public List<BlockPos> getValidSpawnPoints(int range) {
      ArrayList<BlockPos> blockPositions = new ArrayList();

      for (int xx = -range; xx <= range; xx++) {
         for (int yy = -range; yy <= range; yy++) {
            for (int zz = -range; zz <= range; zz++) {
               BlockPos toAddPos = this.blockPosition().offset(xx, yy, zz);
               if (this.level().getBlockState(toAddPos.below()).isFaceSturdy(this.level(), toAddPos.below(), Direction.UP)
                  && this.level().getBlockState(toAddPos).isAir()
                  && this.hasLineOfSight(toAddPos)) {
                  blockPositions.add(toAddPos);
               }
            }
         }
      }

      return blockPositions;
   }

   public boolean hasLineOfSight(BlockPos pos) {
      Vec3 vec3 = this.position();
      Vec3 vec31 = new Vec3(pos.getX(), pos.getY(), pos.getZ());
      return this.level().clip(new ClipContext(vec3, vec31, Block.COLLIDER, Fluid.NONE, this)).getType() == Type.MISS;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(
         new AnimationController<>(state -> {
               if (this.getAction() == 1) {
                  return state.setAndContinue(RawAnimation.begin().thenLoop("animation.star_monolith.spike"));
               } else if (this.isDeadOrDying()) {
                  return state.setAndContinue(RawAnimation.begin().thenLoop("animation.star_monolith.death"));
               } else {
                  return this.getRune() != MonolithRunes.NO_RUNE
                     ? state.setAndContinue(RawAnimation.begin().thenLoop("animation.star_monolith.idle"))
                     : state.setAndContinue(RawAnimation.begin().thenLoop("animation.star_monolith.off"));
               }
            }
         )
      );
   }

   public static boolean canSpawn(
      EntityType<StarMonolith> pEntityType, ServerLevelAccessor pServerLevel, EntitySpawnReason pSpawnType, BlockPos pPos, RandomSource pRandom
   ) {
      return checkMobSpawnRules(pEntityType, pServerLevel, pSpawnType, pPos, pRandom);
   }

   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   public void onAddedToLevel() {
      super.onAddedToLevel();
      this.snapTo(this.getFloorPositionUnderPlayer(this.level(), this.blockPosition()).above(), 0.0F, 0.0F);
   }

   protected InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
      ItemStack stack = pPlayer.getItemInHand(pHand);

      for (Entry<TagKey<Item>, MonolithRunes> activatorEntry : MonolithRunes.ACTIVATORS_LIST.entrySet()) {
         if (stack.is((TagKey)activatorEntry.getKey())) {
            this.setRune((MonolithRunes)activatorEntry.getValue());
            if (!pPlayer.isCreative()) {
               stack.shrink(1);
            }

            this.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
            this.playSound(SoundEvents.BEACON_ACTIVATE, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
         }
      }

      if (stack.is((Item)CSItems.CELESTIAL_DEBUGGER.get())) {
         this.setRune(MonolithRunes.APOCALYPTIC_RUNE);
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024.0);
         this.setHealth(this.getMaxHealth());
         this.getAttribute(Attributes.ARMOR).setBaseValue(1024.0);
         this.playSound(SoundEvents.WITHER_BREAK_BLOCK, 1.0F, 1.0F);
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(pPlayer, pHand);
      }
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, EntitySpawnReason pReason, @Nullable SpawnGroupData pSpawnData) {
      if (pReason == EntitySpawnReason.NATURAL || pReason == EntitySpawnReason.STRUCTURE || pReason == EntitySpawnReason.CHUNK_GENERATION) {
         if (this.level().dimension().equals(Level.OVERWORLD)) {
            this.setVariant(0);
            if (pLevel.getBiome(this.blockPosition()).is(BiomeTags.IS_OCEAN) || pLevel.getBiome(this.blockPosition()).is(BiomeTags.IS_DEEP_OCEAN)) {
               this.setRune(MonolithRunes.AQUA_RUNE);
            }
         }

         if (this.level().dimension().equals(Level.NETHER)) {
            this.setVariant(1);
            if (this.isInCurrentStructure(Structures.NETHER_MONOLITH_SPAWN)) {
               this.setRune(MonolithRunes.BLOOD_RUNE);
            }
         }
      }

      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   public boolean isInCurrentStructure(ResourceKey<Structure> structure) {
      return this.level() instanceof ServerLevel server
         && server.structureManager().getStructureWithPieceAt(this.blockPosition(), holder -> holder.is(structure)).isValid();
   }

   public boolean isInCurrentStructure(TagKey<Structure> structureTag) {
      return this.level() instanceof ServerLevel server && server.structureManager().getStructureWithPieceAt(this.blockPosition(), structureTag).isValid();
   }

   public boolean isPersistenceRequired() {
      return false;
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource pDamageSource) {
      return SoundEvents.BLAZE_HURT;
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return SoundEvents.BEACON_DEACTIVATE;
   }

   protected void tickDeath() {
      this.deathTime++;
      this.resetAction();
      if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
         this.remove(RemovalReason.KILLED);
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void readAdditionalSaveData(ValueInput pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.setVariant(pCompound.getIntOr("variant", 0));
      this.setRune(MonolithRunes.values()[pCompound.getIntOr("rune", 0)]);
   }

   public void addAdditionalSaveData(ValueOutput pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("variant", this.getVariant());
      pCompound.putInt("rune", this.getRune().ordinal());
   }

   public void setVariant(int variant) {
      this.entityData.set(VARIANT, variant);
   }

   public int getVariant() {
      return (Integer)this.entityData.get(VARIANT);
   }

   public void setRune(MonolithRunes rune) {
      this.entityData.set(RUNE, rune.ordinal());
   }

   public MonolithRunes getRune() {
      return MonolithRunes.values()[this.entityData.get(RUNE)];
   }

   @Override
   public void setAction(int action) {
      this.entityData.set(ACTION, action);
   }

   @Override
   public int getAction() {
      return (Integer)this.entityData.get(ACTION);
   }

   @Override
   public int getAnimationTick() {
      return (Integer)this.entityData.get(ANIMATION_TICK);
   }

   @Override
   public void setAnimationTick(int tick) {
      this.entityData.set(ANIMATION_TICK, tick);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACTION, 0);
      builder.define(ANIMATION_TICK, 0);
      builder.define(RUNE, 0);
      builder.define(VARIANT, 0);
   }

   public int getMaxAirSupply() {
      return Integer.MAX_VALUE;
   }

   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   public void setDeltaMovement(Vec3 motionIn) {
      super.setDeltaMovement(Vec3.ZERO.add(0.0, -0.3, 0.0));
   }

   public void knockback(double strength, double x, double z) {
   }

   public boolean isPushedByFluid() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   protected void markHurt() {
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean isOnFire() {
      return false;
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource damageSource) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
   }
}
