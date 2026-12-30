package org.thecelestialworkshop.celestisynth.common.attack.frostbound;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastFrostboundIceCast;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;

public class FrostboundCryogenesisAttack extends FrostboundAttack {
   public FrostboundCryogenesisAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_FROSTBOUND_CRYOGENESIS.get();
   }

   @Override
   public int getCooldown() {
      return 100;
   }

   @Override
   public int getAttackStopTime() {
      return 20;
   }

   @Override
   public boolean getCondition() {
      return this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      if (!this.level.isClientSide()) {
         SkillCastFrostboundIceCast frostboundIceCast = (SkillCastFrostboundIceCast)((EntityType)CSEntityTypes.FROSTBOUND_ICE_CAST.get()).create(this.level, EntitySpawnReason.TRIGGERED);
         double offX = this.calculateXLook(this.player) * 3.0;
         double offZ = this.calculateZLook(this.player) * 3.0;
         int floorPos = this.getFloorPositionUnderPlayerYLevel(this.level, this.player.blockPosition().offset((int)offX, 0, (int)offZ));
         frostboundIceCast.setOwnerUUID(this.player.getUUID());
         frostboundIceCast.setOriginItem(this.stack);
         frostboundIceCast.setCastLevel(5);
         frostboundIceCast.setAngleX((float)(this.calculateXLook(this.player) * 3.0));
         frostboundIceCast.setAngleZ((float)(this.calculateZLook(this.player) * 3.0));
         frostboundIceCast.snapTo(this.player.getX() + offX, floorPos + 2, this.player.getZ() + offZ);
         frostboundIceCast.damage = this.calculateAttributeDependentDamage(this.player, this.stack, 1.2F);
         this.level.addFreshEntity(frostboundIceCast);
      }
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
   }
}
