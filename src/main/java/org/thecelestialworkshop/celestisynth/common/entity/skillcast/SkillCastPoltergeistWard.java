package org.thecelestialworkshop.celestisynth.common.entity.skillcast;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.base.EffectControllerEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SkillCastPoltergeistWard extends EffectControllerEntity {
   public SkillCastPoltergeistWard(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      UUID ownerUuid = this.getOwnerUUID();
      Player ownerPlayer = ownerUuid == null ? null : this.level().getPlayerByUUID(ownerUuid);
      double range = 8.5;
      List<Entity> surroundingEntities = this.level()
         .getEntitiesOfClass(
            Entity.class,
            new AABB(this.getX() + range, this.getY() + range / 2.0, this.getZ() + range, this.getX() - range, this.getY() - range / 2.0, this.getZ() - range)
         );
      if (this.tickCount == 1) {
         CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.POLTERGEIST_WARD_SUMMON.get(), 0.0, 0.25, 0.0);
         CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.POLTERGEIST_WARD.get(), 0.0, 2.0, 0.0);
         CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.POLTERGEIST_WARD_GROUND.get(), 0.0, 0.65, 0.0);
      }

      if (this.tickCount % 20 == 0) {
         CSEffectEntity.createInstance(ownerPlayer, this, (CSVisualType)CSVisualTypes.POLTERGEIST_WARD_ABSORB.get(), 0.0, -1.0, 0.0);
         this.level().playSound(ownerPlayer, ownerPlayer.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.BLOCKS, 0.5F, 0.5F);

         for (Entity entityBatch : surroundingEntities) {
            if (entityBatch instanceof LivingEntity target && entityBatch != ownerPlayer) {
               target.hurt(this.damageSources().indirectMagic(ownerPlayer, ownerPlayer), 1.5F);
               target.setDeltaMovement((this.getX() - target.getX()) / 4.0, (this.getY() - target.getY()) / 4.0, (this.getZ() - target.getZ()) / 4.0);
               target.hurtMarked = true;
            }
         }
      }

      if (this.tickCount >= 100) {
         int amount = 125;
         float expansionMultiplier = 1.0F;

         for (int i = 0; i < amount; i++) {
            float offX = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            float offY = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            float offZ = (-0.5F + this.random.nextFloat()) * expansionMultiplier;
            ParticleUtil.sendParticles(this.level(), ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0, offX, offY, offZ);
         }

         for (Entity entityBatch : surroundingEntities) {
            if (entityBatch instanceof CSEffectEntity effect && effect.getToFollow() == this) {
               effect.remove(RemovalReason.DISCARDED);
            }
         }

         this.remove(RemovalReason.DISCARDED);
      }
   }
}
