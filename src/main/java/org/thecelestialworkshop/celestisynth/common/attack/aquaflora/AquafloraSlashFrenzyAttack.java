package org.thecelestialworkshop.celestisynth.common.attack.aquaflora;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.FireworkExplosion.Shape;
import net.minecraft.world.level.Level;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.api.item.AttackHurtTypes;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.helper.CSVisualType;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastAquafloraCamera;
import org.thecelestialworkshop.celestisynth.common.item.weapons.AquafloraItem;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;
import org.thecelestialworkshop.celestisynth.common.registry.CSVisualTypes;

public class AquafloraSlashFrenzyAttack extends AquafloraAttack {
   public static final String ATTACK_ONGOING = "cs.atkOngoing";
   public static final String INITIAL_PERSPECTIVE = "cs.initPerspective";
   public static final String INITIAL_VIEW_ANGLE = "cs.initViewAngle";

   public AquafloraSlashFrenzyAttack(Player player, ItemStack stack, int heldDuration) {
      super(player, stack, heldDuration);
   }

   @Override
   public PlayerAnimationContainer getAnimation() {
      return (PlayerAnimationContainer)CSPlayerAnimations.ANIM_AQUAFLORA_ASSASSINATE.get();
   }

   @Override
   public int getCooldown() {
      return 200;
   }

   @Override
   public int getAttackStopTime() {
      return 120;
   }

   @Override
   public boolean getCondition() {
      return this.getTagController().getBooleanOr("cs.checkPassiveIfBlooming", false) && !this.player.isCrouching();
   }

   @Override
   public void startUsing() {
      this.getTagController().putBoolean("cs.atkOngoing", true);
      this.getTagController().putFloat("cs.initViewAngle", this.player.getXRot());
      if (!this.level.isClientSide()) {
         SkillCastAquafloraCamera camera = (SkillCastAquafloraCamera)((EntityType)CSEntityTypes.AQUAFLORA_CAMERA.get()).create(this.level, EntitySpawnReason.TRIGGERED);
         camera.setOwner(this.player);
         camera.setXRot(-180.0F);
         camera.snapTo(this.player.getEyePosition().add(0.0, 15.0, 0.0));
         this.level.addFreshEntity(camera);
         ((ServerPlayer)this.player).connection.send(new ClientboundSetCameraPacket(camera));
      }
   }

   @Override
   public void tickAttack() {
      this.setCameraAngle(this.player, 1);
      if (this.getTimerProgress() >= 15 && this.getTimerProgress() % (this.checkDualWield(this.player, AquafloraItem.class) ? 4 : 7) == 0) {
         Predicate<Entity> filter = e -> e != this.player
            && e instanceof LivingEntity le
            && (this.player.hasLineOfSight(le) || le.hasLineOfSight(this.player))
            && le.isAlive()
            && !this.player.isAlliedTo(le);
         List<LivingEntity> entities = this.iterateEntities(this.level, this.createAABB(this.player.blockPosition(), 12.0))
            .stream()
            .filter(filter)
            .map(LivingEntity.class::cast)
            .toList();
         LivingEntity target = !entities.isEmpty() ? (LivingEntity)entities.get(this.level.getRandom().nextInt(entities.size())) : null;
         if (target == this.player || target == null) {
            this.player.sendOverlayMessage(Component.translatable("item.celestisynth.aquaflora.skill_3.notice"));
            this.player.playSound((SoundEvent)CSSoundEvents.BLING.get(), 0.25F, 1.5F);
            CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.AQUAFLORA_DASH.get(), 0.0, 0.55, 0.0);
            this.baseStop();
            return;
         }

         double offsetX = -4 + this.level.getRandom().nextInt(8);
         double offsetZ = -4 + this.level.getRandom().nextInt(8);
         if (this.level.isClientSide()) {
            double dx = target.getX() - (this.player.getX() + offsetX);
            double dz = target.getZ() - (this.player.getZ() + offsetZ);
            double yaw = -Math.atan2(dx, dz);
            yaw *= 180.0 / Math.PI;
            yaw += yaw < 0.0 ? 360 : 0;
            this.player.setYRot((float)yaw);
         }

         CSEffectEntity.createInstance(this.player, null, (CSVisualType)CSVisualTypes.AQUAFLORA_DASH.get(), 0.0, 0.55, 0.0);
         BlockPos toPos = target.blockPosition().offset((int)offsetX, 1, (int)offsetZ);
         this.player
            .setDeltaMovement(
               (toPos.getX() - this.player.getX()) * 0.25, (toPos.getY() - this.player.getY()) * 0.25, (toPos.getZ() - this.player.getZ()) * 0.25
            );
         CSEffectEntity.createInstance(this.player, target, (CSVisualType)CSVisualTypes.AQUAFLORA_ASSASSINATE.get(), 0.0, -0.2, 0.0);
         this.player.playSound((SoundEvent)CSSoundEvents.WIND_STRIKE.get(), 0.15F, 0.5F);
         float dualWieldMultiplier = this.checkDualWield(this.player, AquafloraItem.class) ? 0.8F : 1.0F;
         this.attributeDependentAttack(this.player, target, this.stack, dualWieldMultiplier, AttackHurtTypes.RAPID_NO_KB);
         createAquafloraFirework(this.getStack(), this.level, this.player, target.getX(), target.getY() + 1.0, target.getZ());
      }
   }

   @Override
   public void stopUsing() {
      this.getTagController().putBoolean("cs.atkOngoing", false);
      this.player.setXRot(this.getTagController().getFloatOr("cs.initViewAngle", 0.0F));
      this.setCameraAngle(this.player, this.getTagController().getIntOr("cs.initPerspective", 0));
      if (!this.level.isClientSide()) {
         ((ServerPlayer)this.player).connection.send(new ClientboundSetCameraPacket(this.player));
      } else {
         Minecraft.getInstance().setCameraEntity(this.player);
      }
   }

   public static void createAquafloraFirework(ItemStack itemStack, Level level, Player player, double x, double y, double z) {
      DyeColor[] allowedColors = new DyeColor[]{DyeColor.PINK, DyeColor.MAGENTA, DyeColor.WHITE};
      IntList colors = new IntArrayList();
      colors.add(allowedColors[level.getRandom().nextInt(allowedColors.length)].getFireworkColor());
      FireworkExplosion explosion = new FireworkExplosion(Shape.SMALL_BALL, colors, IntList.of(), false, false);
      level.createFireworks(x, y, z, 0.01, 0.01, 0.01, List.of(explosion));
   }
}
