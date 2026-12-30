package org.thecelestialworkshop.celestisynth.common.registry;

import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

public class CSRarityTypes {
   public static final EnumProxy<Rarity> CELESTIAL_PROXY = new EnumProxy(
      Rarity.class, new Object[]{0, "celestisynth:celestial", (UnaryOperator<Style>)style -> style.withColor(ChatFormatting.GOLD)}
   );
   public static final EnumProxy<Rarity> ETHEREAL_PROXY = new EnumProxy(
      Rarity.class, new Object[]{0, "celestisynth:ethereal", (UnaryOperator<Style>)style -> style.withColor(11794431).withBold(true).withUnderlined(true)}
   );

   public static Rarity celestial() {
      return (Rarity)CELESTIAL_PROXY.getValue();
   }

   public static Rarity ethereal() {
      return (Rarity)ETHEREAL_PROXY.getValue();
   }
}
