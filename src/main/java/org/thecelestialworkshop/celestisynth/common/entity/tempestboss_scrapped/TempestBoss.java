package org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class TempestBoss extends Monster implements GeoEntity {
   private static final EntityDataAccessor<Integer> BATTLE_PHASE = SynchedEntityData.defineId(TempestBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(TempestBoss.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static int NONE = 0;
   public static int PHASE_TRANSITION_DASH_1 = 1;

   public TempestBoss(EntityType<? extends Monster> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 500.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2F)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.ARMOR, 15.0)
         .add(Attributes.FLYING_SPEED, 1.0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new AITempestPhaseChangeGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[]{TempestBoss.class}));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public void aiStep() {
      super.aiStep();
      if (this.tickCount == 1) {
         this.cyclePhase();
      }
   }

   public boolean hurtServer(ServerLevel hurtLevel, DamageSource pSource, float pAmount) {
      this.cyclePhase();
      if (pSource.getDirectEntity() instanceof Player player && this.level().isClientSide()) {
         player.sendSystemMessage(Component.literal("New Phase: " + this.getPhase().ordinal() + " - " + this.getPhase().name()));
      }

      return super.hurtServer(hurtLevel, pSource, pAmount);
   }

   public void cyclePhase() {
      int newPhase = this.getPhase().ordinal() + 1;
      if (newPhase < TempestPhases.values().length) {
         this.modifyPhaseOnCycle(newPhase);
         this.setPhase(TempestPhases.values()[newPhase]);
      } else {
         this.setPhase(TempestPhases.values()[TempestPhases.values().length - 1]);
      }
   }

   public void modifyPhaseOnCycle(int newPhase) {
      switch (TempestPhases.values()[newPhase]) {
         case PHASE_1:
            this.modifyAttribute(Attributes.MOVEMENT_SPEED, 0.45);
            break;
         case PHASE_2:
            this.modifyAttribute(Attributes.MOVEMENT_SPEED, 0.65);
      }
   }

   public void modifyAttribute(Holder<Attribute> attribute, double value) {
      AttributeInstance mod = this.getAttribute(attribute);
      assert mod != null;
      mod.setBaseValue(value);
   }

   public void setPhase(TempestPhases phase) {
      this.entityData.set(BATTLE_PHASE, phase.ordinal());
   }

   public TempestPhases getPhase() {
      return TempestPhases.values()[this.entityData.get(BATTLE_PHASE)];
   }

   public void setAttackState(int state) {
      this.entityData.set(ATTACK_STATE, state);
   }

   public int getAttackState() {
      return (Integer)this.entityData.get(ATTACK_STATE);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(BATTLE_PHASE, 1);
      builder.define(ATTACK_STATE, 0);
   }

   public boolean isControlledByLocalInstance() {
      return true;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(state -> {
         switch (this.getPhase()) {
            case PHASE_1:
               return state.setAndContinue(RawAnimation.begin().thenLoop("animation.tempest.run"));
            default:
               return state.setAndContinue(RawAnimation.begin().thenLoop("animation.tempest.walk_slow"));
         }
      }));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void readAdditionalSaveData(ValueInput compoundNBT) {
      this.setPhase(TempestPhases.values()[compoundNBT.getIntOr("battlePhase_tempest", 0)]);
   }

   public void addAdditionalSaveData(ValueOutput compoundNBT) {
      compoundNBT.putInt("battlePhase_tempest", this.getPhase().ordinal());
   }
}
