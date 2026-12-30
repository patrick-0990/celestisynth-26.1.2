package org.thecelestialworkshop.celestisynth.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;

@Mixin(ProjectileWeaponItem.class)
public class BowItemMixin {
   /**
    * Runs right after each arrow is spawned. Since 1.21.2 shoot spawns through Projectile#spawnProjectile instead of
    * keeping the projectile in a local, so the spawned arrow is taken from that call's return value.
    */
   @ModifyExpressionValue(
      method = "shoot",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectile(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)Lnet/minecraft/world/entity/projectile/Projectile;"
      )
   )
   private Projectile celestisynth$shootExtraRainfallArrows(
      Projectile projectile,
      @Local(argsOnly = true) ServerLevel level,
      @Local(argsOnly = true, ordinal = 0) LivingEntity shooter,
      @Local(argsOnly = true) ItemStack weapon,
      @Local(argsOnly = true, ordinal = 0) float velocity,
      @Local(ordinal = 1) ItemStack ammo
   ) {
      if (weapon.getItem() instanceof RainfallSerenityItem rs) {
         if (shooter instanceof Player player) {
            if (projectile instanceof AbstractArrow arrow) {
               ArrowItem arrowitem = ammo.getItem() instanceof ArrowItem item ? item : (ArrowItem)Items.ARROW;
               rs.release(weapon, level, shooter, 0, player, velocity / 3.0F, arrowitem, ammo, arrow);
            }
         }
      }

      return projectile;
   }
}
