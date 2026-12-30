package org.thecelestialworkshop.celestisynth.common.capabilities;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class CSEntityCapabilityProvider {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "celestisynth");
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<CSEntityCapability>> CAPABILITY = ATTACHMENTS.register(
      "celestisynthEntityCapabilities".toLowerCase(Locale.ROOT), () -> AttachmentType.serializable(CSEntityCapability::new).copyOnDeath().build()
   );

   @Nullable
   public static CSEntityCapability unwrap(LivingEntity entity) {
      return (CSEntityCapability)entity.getData(CAPABILITY);
   }

   public static Optional<CSEntityCapability> get(LivingEntity entity) {
      return Optional.of((CSEntityCapability)entity.getData(CAPABILITY));
   }
}
