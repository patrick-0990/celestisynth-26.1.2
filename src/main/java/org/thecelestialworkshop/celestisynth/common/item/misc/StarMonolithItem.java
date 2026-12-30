package org.thecelestialworkshop.celestisynth.common.item.misc;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import org.thecelestialworkshop.celestisynth.common.entity.helper.MonolithRunes;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import org.thecelestialworkshop.celestisynth.common.registry.CSEntityTypes;

public class StarMonolithItem extends Item {
   public final MonolithRunes rune;

   public StarMonolithItem(Properties pProperties, MonolithRunes rune) {
      super(pProperties);
      this.rune = rune;
   }

   public InteractionResult useOn(UseOnContext pContext) {
      if (!pContext.getLevel().isClientSide()) {
         StarMonolith monolith = CSEntityTypes.STAR_MONOLITH.get().create(pContext.getLevel(), EntitySpawnReason.SPAWN_ITEM_USE);
         monolith.setRune(this.rune);
         monolith.snapTo(pContext.getClickedPos().above(), 0.0F, 0.0F);
         pContext.getLevel().addFreshEntity(monolith);
      }

      if (!pContext.getPlayer().isCreative()) {
         pContext.getItemInHand().shrink(1);
      }

      return InteractionResult.SUCCESS;
   }
}
