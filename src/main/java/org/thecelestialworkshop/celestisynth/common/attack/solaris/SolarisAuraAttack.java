package org.thecelestialworkshop.celestisynth.common.attack.solaris;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.SolarisBomb;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;

public class SolarisAuraAttack extends WeaponAttackInstance {
   public SolarisAuraAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.CLEAR.get();
   }

   @Override
   public int getCooldown() {
      return 0;
   }

   @Override
   public int getAttackStopTime() {
      return 0;
   }

   @Override
   public boolean getCondition() {
      return !this.player.onGround() && !this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
   }

   @Override
   public void tickAttack() {
   }

   @Override
   public void stopUsing() {
      SolarisBomb bomb = new SolarisBomb((EntityType<? extends ThrowableProjectile>)CSEntityTypes.SOLARIS_BOMB.get(), this.player, this.level);
      bomb.setOwner(this.player);
      this.level.addFreshEntity(bomb);

      for (int i = 0; i < 180; i++) {
         double xI = Mth.sin(i * 2) * 3.0F;
         double zI = Mth.cos(i * 2) * 3.0F;
         ParticleUtil.sendParticles(
            this.level, ParticleTypes.FLAME, this.player.getX(), this.player.getY() + 0.2, this.player.getZ(), 1, xI / 8.0, 0.0, zI / 8.0
         );
      }
   }
}
