package org.thecelestialworkshop.celestisynth.common.attack.keres;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresRend;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.Color;

public class KeresRendAttack extends WeaponAttackInstance {
   public KeresRendAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_KERES_REND.get();
   }

   @Override
   public int getCooldown() {
      return 100;
   }

   @Override
   public int getAttackStopTime() {
      return 40;
   }

   @Override
   public boolean getCondition() {
      return this.heldDuration >= 200;
   }

   @Override
   public void startUsing() {
      this.player.playSound((SoundEvent)CSSoundEvents.BASS_DROP.get(), 0.3F, 1.0F);
      this.chantMessage(this.player, "keres", 20, Color.WHITE.argbInt());
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() == 13) {
         this.player.playSound((SoundEvent)CSSoundEvents.STEP.get(), 0.3F, 0.5F);
         this.chantMessage(this.player, "keres1", 20, Color.ofRGB(233, 116, 81).argbInt());
      }

      if (this.getTimerProgress() == 22) {
         this.player.playSound((SoundEvent)CSSoundEvents.BASS_PULSE.get(), 0.75F, 1.0F);
      }

      if (this.getTimerProgress() == 25) {
         this.chantMessage(this.player, "keres2", 40, Color.RED.argbInt());
         if (!this.level.isClientSide()) {
            Vec3 lookAngleNormalized = this.player.getLookAngle().normalize();
            KeresRend rend = new KeresRend((EntityType<? extends ThrowableProjectile>)CSEntityTypes.KERES_REND.get(), this.player, this.level);
            rend.snapTo(this.player.position().add(-lookAngleNormalized.x() * 9.0, -3.0, -lookAngleNormalized.z() * 9.0));
            Vec3 vec31 = this.player.getUpVector(1.0F);
            Quaternionf quaternionf = new Quaternionf().setAngleAxis(0.0, vec31.x, vec31.y, vec31.z);
            Vec3 vec3 = this.player.getViewVector(1.0F);
            Vector3f shootAngle = vec3.toVector3f().rotate(quaternionf);
            rend.baseDamage = this.calculateAttributeDependentDamage(this.player, this.stack, 1.5F);
            rend.shoot(shootAngle.x, 0.0, shootAngle.z, 1.0F, 0.0F);
            this.level.addFreshEntity(rend);
         }

         this.flashScreen(this.player, 255, 15);
      }
   }

   @Override
   public void stopUsing() {
   }
}
