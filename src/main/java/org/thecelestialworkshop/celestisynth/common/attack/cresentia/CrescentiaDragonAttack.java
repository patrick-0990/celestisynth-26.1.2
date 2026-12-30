package org.thecelestialworkshop.celestisynth.common.attack.cresentia;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatListIterator;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.attack.base.WeaponAttackInstance;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.CrescentiaDragon;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.util.EnchantmentUtil;
import org.thecelestialworkshop.celestisynth.util.Color;

public class CrescentiaDragonAttack extends WeaponAttackInstance {
   public CrescentiaDragonAttack(Player player, ItemStack stack) {
      super(player, stack);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_CRESCENTIA_THROW.get();
   }

   @Override
   public int getCooldown() {
      return 60;
   }

   @Override
   public int getAttackStopTime() {
      return 30;
   }

   @Override
   public boolean getCondition() {
      return this.player.isShiftKeyDown();
   }

   @Override
   public void startUsing() {
      this.useAndDamageItem(this.getStack(), this.level, this.player, 5);
      this.chantMessage(this.player, "crescentia2", 30, Color.WHITE.argbInt());
   }

   @Override
   public void tickAttack() {
      if (this.getTimerProgress() <= 20) {
         this.setDeltaPlayer(this.player, 0.0, 0.0, 0.0);
      }

      if (this.getTimerProgress() == 20) {
         this.chantMessage(this.player, "crescentia3", 20, Color.PINK.argbInt());
         FloatArrayList angles = new FloatArrayList();
         angles.add(0.0F);
         angles.add(-30.0F);
         angles.add(30.0F);
         if (EnchantmentUtil.level(this.stack, Enchantments.MULTISHOT) > 0) {
            angles.add(-15.0F);
            angles.add(15.0F);
         }

         FloatListIterator var2 = angles.iterator();

         while (var2.hasNext()) {
            float i = (Float)var2.next();
            CrescentiaDragon dragon = new CrescentiaDragon(
               (EntityType<? extends ThrowableProjectile>)CSEntityTypes.CRESCENTIA_DRAGON.get(), this.player, this.level
            );
            dragon.snapTo(this.player.getX(), dragon.getY(), this.player.getZ());
            Vec3 vec31 = this.player.getUpVector(1.0F);
            Quaternionf quaternionf = new Quaternionf().setAngleAxis(i * (float) (Math.PI / 180.0), vec31.x, vec31.y, vec31.z);
            Vec3 vec3 = this.player.getViewVector(1.0F);
            Vector3f shootAngle = vec3.toVector3f().rotate(quaternionf);
            dragon.shoot(shootAngle.x, shootAngle.y, shootAngle.z, 1.5F, 0.0F);
            dragon.damage = this.calculateAttributeDependentDamage(this.player, this.stack, 0.08F);
            this.level.addFreshEntity(dragon);
         }

         this.player.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.0F, 2.0F + (float)(this.level.getRandom().nextGaussian() * 0.25));
         this.player.playSound(SoundEvents.ENDER_DRAGON_HURT, 1.0F, 0.5F + (float)(this.level.getRandom().nextGaussian() * 0.25));
         this.player.playSound((SoundEvent)CSSoundEvents.WHIRLWIND.get(), 0.2F, 0.5F + (float)(this.level.getRandom().nextGaussian() * 0.25));
      }
   }

   @Override
   public void stopUsing() {
   }
}
