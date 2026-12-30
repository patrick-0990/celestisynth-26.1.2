package org.thecelestialworkshop.celestisynth.common.compat.bettercombat;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.bettercombat.api.WeaponAttributes.Condition;
import net.bettercombat.api.WeaponAttributes.HitBoxShape;
import net.bettercombat.api.WeaponAttributes.Sound;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;

public class CSCompatBC {
   public static List<Pair<Item, WeaponAttributes>> specialProperties() {
      List<Pair<Item, WeaponAttributes>> specialPropertyList = new ArrayList();
      specialPropertyList.add(
         Pair.of(
            (Item)CSItems.FROSTBOUND.get(),
            new WeaponAttributes(
               5.0,
               0.0,
               betterCombatID("pose_two_handed_scythe"),
               null,
               true,
               "scythe",
               new Attack[]{
                  new Attack(
                     new Condition[0],
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     150.0,
                     0.7,
                     betterCombatID("two_handed_slash_horizontal_right"),
                     sound(betterCombatID("scythe_slash")),
                     sound(SoundEvents.GLASS_BREAK),
                     List.of()
                  ),
                  new Attack(
                     new Condition[0],
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     150.0,
                     0.7,
                     betterCombatID("two_handed_slash_horizontal_left"),
                     sound(betterCombatID("scythe_slash")),
                     sound(SoundEvents.GLASS_BREAK),
                     List.of()
                  )
               },
               null
            )
         )
      );
      return specialPropertyList;
   }

   private static Sound sound(String id) {
      return new Sound(id);
   }

   private static Sound sound(SoundEvent soundEvent) {
      return sound(soundEvent.getLocation().toString());
   }

   private static String betterCombatID(String id) {
      return "bettercombat:" + id;
   }
}
