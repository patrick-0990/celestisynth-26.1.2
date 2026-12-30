package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.world.item.ToolMaterial;

/** Tool materials. {@code Tier} was replaced by the {@link ToolMaterial} record in 1.21.2. */
public class CSItemTiers {
   public static final ToolMaterial CELESTIAL = new ToolMaterial(
      CSTags.Blocks.INCORRECT_FOR_CELESTIAL_TOOL, 2550, 9.0F, 4.0F, 15, CSTags.Items.CELESTIAL_TOOL_MATERIALS
   );
}
