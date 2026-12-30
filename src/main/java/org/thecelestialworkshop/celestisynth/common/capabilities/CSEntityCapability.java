package org.thecelestialworkshop.celestisynth.common.capabilities;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import java.util.List;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.thecelestialworkshop.celestisynth.common.network.s2c.SyncEntityCapabilityPacket;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;

public class CSEntityCapability implements ValueIOSerializable, CSCapabilityHelper {
   public static final String ID = "celestisynthEntityCapabilities";
   public static final String FROSTBOUND_ID = "cs.frostBound";
   public static final String TRUE_INVISIBILITY_ID = "cs.trueInvisibility";
   public static final String PHANTOM_TAG_SOURCE_ID = "cs.phantomTagSource";
   public static final String PHANTOM_TAG_TIME_ID = "cs.phantomTagTime";
   public static final String QUASAR_IMBUE_SOURCE_ID = "cs.quasarImbueSource";
   public static final String QUASAR_IMBUE_TIME_ID = "cs.quasarImbueTime";
   private int frostBound;
   private int trueInvisibility;
   private int bloodthirst;
   @Nullable
   private LivingEntity phantomTagSource;
   private int phantomTagTime;
   @Nullable
   private LivingEntity quasarImbueSource;
   private int quasarImbueTime;
   protected final LivingEntity livingEntity;

   public CSEntityCapability(IAttachmentHolder holder) {
      if (holder instanceof LivingEntity living) {
         this.livingEntity = living;
      } else {
         throw new IllegalArgumentException("cs entity capability attached to " + holder);
      }
   }

   public void updateTracking() {
      if (!this.livingEntity.level().isClientSide()) {
         if (this.livingEntity instanceof ServerPlayer player) {
            CSNetworkManager.sendToPlayersNearbyAndSelf(
               new SyncEntityCapabilityPacket(this.livingEntity.getId(), this.serializeNBT(this.livingEntity.registryAccess())), player
            );
         } else {
            CSNetworkManager.sendToPlayersNearby(
               new SyncEntityCapabilityPacket(this.livingEntity.getId(), this.serializeNBT(this.livingEntity.registryAccess())), this.livingEntity
            );
         }
      }
   }

   public int getFrostbound() {
      return this.frostBound;
   }

   public void setFrostbound(int value) {
      if (this.frostBound < value) {
         this.frostBound = value;
         this.updateTracking();
      }
   }

   public void decreaseFrostbound(int value) {
      this.frostBound = Math.max(this.frostBound - value, 0);
      this.updateTracking();
   }

   public void decreaseFrostbound() {
      this.decreaseFrostbound(1);
   }

   public int getTrueInvisibility() {
      return this.trueInvisibility;
   }

   public void setTrueInvisibility(int value) {
      if (this.trueInvisibility < value) {
         this.trueInvisibility = value;
         this.updateTracking();
      }
   }

   public void decreaseTrueInvisibility(int value) {
      this.trueInvisibility = Math.max(this.trueInvisibility - value, 0);
      this.updateTracking();
   }

   public void decreaseTrueInvisibility() {
      this.decreaseTrueInvisibility(1);
   }

   public void setPhantomTag(@Nonnull LivingEntity source, int time) {
      this.phantomTagSource = source;
      this.updateTracking();
      this.phantomTagTime = time;
   }

   @Nullable
   public LivingEntity getPhantomTagSource() {
      return this.phantomTagSource;
   }

   public int getPhantomTagTime() {
      return this.phantomTagTime;
   }

   public void clearPhantomTag() {
      if (this.phantomTagSource != null) {
         this.phantomTagSource = null;
         this.updateTracking();
      }
   }

   public void decreasePhantomTagTime() {
      this.phantomTagTime = Math.max(this.phantomTagTime - 1, 0);
   }

   public void setQuasarImbue(@Nonnull LivingEntity source, int time) {
      this.quasarImbueSource = source;
      this.updateTracking();
      this.quasarImbueTime = time;
   }

   @Nullable
   public LivingEntity getQuasarImbueSource() {
      return this.quasarImbueSource;
   }

   public int getQuasarImbueTime() {
      return this.quasarImbueTime;
   }

   public void clearQuasarImbue() {
      if (this.quasarImbueSource != null) {
         this.quasarImbueSource = null;
         this.updateTracking();
      }
   }

   public void decreaseQuasarImbueTime() {
      if (this.quasarImbueTime > 0) {
         this.quasarImbueTime--;
      }
   }

   private static final List<String> KEYS = List.of(
      "cs.frostBound", "cs.trueInvisibility", "cs.phantomTagSource", "cs.phantomTagTime", "cs.quasarImbueSource", "cs.quasarImbueTime"
   );

   /**
    * Attachments save through ValueOutput since 1.21.5. The values are the same ints as the CompoundTag used by
    * {@link SyncEntityCapabilityPacket}, so both paths share {@link #serializeNBT} and {@link #deserializeNBT}.
    */
   @Override
   public void serialize(ValueOutput output) {
      CompoundTag nbt = this.serializeNBT(null);
      for (String key : KEYS) {
         output.putInt(key, nbt.getIntOr(key, 0));
      }
   }

   @Override
   public void deserialize(ValueInput input) {
      CompoundTag nbt = new CompoundTag();
      for (String key : KEYS) {
         input.getInt(key).ifPresent(value -> nbt.putInt(key, value));
      }

      this.deserializeNBT(input.lookup(), nbt);
   }

   public CompoundTag serializeNBT(Provider registries) {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("cs.frostBound", this.frostBound);
      nbt.putInt("cs.trueInvisibility", this.trueInvisibility);
      nbt.putInt("cs.phantomTagSource", this.phantomTagSource != null ? this.phantomTagSource.getId() : 0);
      nbt.putInt("cs.phantomTagTime", this.phantomTagTime);
      nbt.putInt("cs.quasarImbueSource", this.quasarImbueSource != null ? this.quasarImbueSource.getId() : 0);
      nbt.putInt("cs.quasarImbueTime", this.quasarImbueTime);
      return nbt;
   }

   public void deserializeNBT(Provider registries, CompoundTag nbt) {
      if (CSCapabilityHelper.hasTagOfType(nbt, "cs.frostBound", (byte)3)) {
         this.frostBound = nbt.getIntOr("cs.frostBound", 0);
      }

      if (CSCapabilityHelper.hasTagOfType(nbt, "cs.trueInvisibility", (byte)3)) {
         this.trueInvisibility = nbt.getIntOr("cs.trueInvisibility", 0);
      }

      if (this.checkBoth(nbt, (byte)3, "cs.phantomTagSource", "cs.phantomTagTime")) {
         this.phantomTagSource = this.getLivingFromWorld(this.livingEntity.level(), nbt.getIntOr("cs.phantomTagSource", 0));
         this.phantomTagTime = nbt.getIntOr("cs.phantomTagTime", 0);
      }

      if (this.checkBoth(nbt, (byte)3, "cs.quasarImbueSource", "cs.quasarImbueTime")) {
         this.quasarImbueSource = this.getLivingFromWorld(this.livingEntity.level(), nbt.getIntOr("cs.quasarImbueSource", 0));
         this.quasarImbueTime = nbt.getIntOr("cs.quasarImbueTime", 0);
      }
   }
}
