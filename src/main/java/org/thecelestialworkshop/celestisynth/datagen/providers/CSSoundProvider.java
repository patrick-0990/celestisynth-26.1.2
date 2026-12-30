package org.thecelestialworkshop.celestisynth.datagen.providers;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import net.neoforged.neoforge.common.data.SoundDefinition.Sound;
import net.neoforged.neoforge.common.data.SoundDefinition.SoundType;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;

public class CSSoundProvider extends SoundDefinitionsProvider {
   public CSSoundProvider(PackOutput output, ExistingFileHelper helper) {
      super(output, "celestisynth", helper);
   }

   public void registerSounds() {
      this.add(CSSoundEvents.STEP, definition().with(this.simpleSound("step")));
   }

   private Sound simpleSound(String name) {
      return sound(Identifier.fromNamespaceAndPath("celestisynth", name), SoundType.SOUND);
   }
}
