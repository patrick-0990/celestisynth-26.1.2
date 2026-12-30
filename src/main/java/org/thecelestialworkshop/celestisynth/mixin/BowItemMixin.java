package org.thecelestialworkshop.celestisynth.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.thecelestialworkshop.celestisynth.common.item.weapons.RainfallSerenityItem;

@Mixin(ProjectileWeaponItem.class)
public class BowItemMixin {
   @Inject(
      method = "shoot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", shift = Shift.AFTER)
   )
   public void celestisynth$shootExtraRainfallArrows(
      ServerLevel level,
      LivingEntity shooter,
      InteractionHand hand,
      ItemStack weapon,
      List<ItemStack> projectileItems,
      float velocity,
      float inaccuracy,
      boolean isCrit,
      LivingEntity target,
      CallbackInfo ci,
      @Local(ordinal = 1) ItemStack ammo,
      @Local Projectile projectile
   ) {
      if (weapon.getItem() instanceof RainfallSerenityItem rs) {
         if (shooter instanceof Player player) {
            if (projectile instanceof AbstractArrow arrow) {
               ArrowItem arrowitem = ammo.getItem() instanceof ArrowItem item ? item : (ArrowItem)Items.ARROW;
               rs.release(weapon, level, shooter, 0, player, velocity / 3.0F, arrowitem, ammo, arrow);
            }
         }
      }
   }
}
