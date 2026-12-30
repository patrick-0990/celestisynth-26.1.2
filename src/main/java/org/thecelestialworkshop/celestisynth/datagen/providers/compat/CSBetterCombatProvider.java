package org.thecelestialworkshop.celestisynth.datagen.providers.compat;

import java.util.List;
import net.bettercombat.api.AttributesContainer;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.bettercombat.api.WeaponAttributes.HitBoxShape;
import net.bettercombat.api.WeaponAttributes.Sound;
import net.minecraft.data.PackOutput;
import org.thecelestialworkshop.celestisynth.common.compat.bettercombat.BCDatagenUtil;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSSoundEvents;

public class CSBetterCombatProvider extends BCDatagenUtil {
   public CSBetterCombatProvider(PackOutput output) {
      super(output, "celestisynth");
   }

   @Override
   protected void registerAttributes() {
      this.solarisInit();
      this.crescentiaInit();
      this.breezebreakerInit();
      this.poltergeistInit();
      this.aquafloraInit();
      this.frostboundInit();
      this.keresInit();
   }

   public void keresInit() {
      this.addAttribute(
         CSItems.KERES,
         new AttributesContainer(
            "bettercombat:claymore",
            new WeaponAttributes(
               7.0,
               0.0,
               "bettercombat:sword",
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     150.0,
                     0.25,
                     "bettercombat:one_handed_slash_horizontal_right",
                     new Sound("bettercombat:glaive_slash_quick"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     150.0,
                     0.25,
                     "bettercombat:one_handed_slash_horizontal_left",
                     new Sound("bettercombat:glaive_slash_quick"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.2,
                     1.0F,
                     1.0F,
                     360.0,
                     0.5,
                     "bettercombat:two_handed_spin",
                     new Sound("bettercombat:staff_spin"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.1,
                     1.0F,
                     1.0F,
                     0.0,
                     0.25,
                     "bettercombat:two_handed_stab_left",
                     new Sound("bettercombat:spear_stab"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.1,
                     1.0F,
                     1.0F,
                     0.0,
                     0.25,
                     "bettercombat:two_handed_stab_right",
                     new Sound("bettercombat:spear_stab"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.3,
                     1.0F,
                     1.0F,
                     360.0,
                     0.5,
                     "bettercombat:two_handed_spin",
                     new Sound("bettercombat:staff_spin"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void frostboundInit() {
      this.addAttribute(
         CSItems.FROSTBOUND,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               5.0,
               0.0,
               "bettercombat:pose_two_handed_heavy",
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.1,
                     1.0F,
                     1.0F,
                     150.0,
                     0.5,
                     "bettercombat:one_handed_slash_horizontal_right",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     150.0,
                     0.5,
                     "bettercombat:one_handed_slash_horizontal_left",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.2,
                     1.0F,
                     1.0F,
                     0.0,
                     0.5,
                     "bettercombat:one_handed_slam",
                     new Sound("bettercombat:claymore_slam"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void aquafloraInit() {
      this.addAttribute(
         CSItems.AQUAFLORA,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               4.0,
               0.0,
               null,
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.2,
                     1.0F,
                     1.0F,
                     80.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_left",
                     new Sound("bettercombat:katana_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.1,
                     1.0F,
                     1.0F,
                     80.0,
                     0.5,
                     "bettercombat:dual_handed_slash_cross",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.2,
                     1.0F,
                     1.0F,
                     0.0,
                     0.5,
                     "bettercombat:two_handed_stab_left",
                     new Sound("bettercombat:rapier_stab"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.1,
                     1.0F,
                     1.0F,
                     80.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_right",
                     new Sound("bettercombat:katana_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.2,
                     1.0F,
                     1.0F,
                     0.0,
                     0.5,
                     "bettercombat:two_handed_stab_right",
                     new Sound("bettercombat:rapier_stab"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     80.0,
                     0.5,
                     "bettercombat:dual_handed_slash_cross",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void poltergeistInit() {
      this.addAttribute(
         CSItems.POLTERGEIST,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               3.5,
               0.0,
               null,
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.2,
                     1.0F,
                     1.0F,
                     90.0,
                     0.75,
                     "bettercombat:two_handed_slam_heavy",
                     new Sound("bettercombat:mace_slam"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     90.0,
                     0.6,
                     "bettercombat:two_handed_slash_horizontal_right",
                     new Sound("bettercombat:mace_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     90.0,
                     0.6,
                     "bettercombat:two_handed_slash_horizontal_left",
                     new Sound("bettercombat:mace_slash"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void breezebreakerInit() {
      this.addAttribute(
         CSItems.BREEZEBREAKER,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               3.5,
               0.0,
               null,
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     80.0,
                     0.2,
                     "bettercombat:two_handed_slash_horizontal_left",
                     new Sound("bettercombat:katana_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.1,
                     1.0F,
                     1.0F,
                     80.0,
                     0.2,
                     "bettercombat:two_handed_slash_horizontal_right",
                     new Sound("bettercombat:katana_slash"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void crescentiaInit() {
      this.addAttribute(
         CSItems.CRESCENTIA,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               4.0,
               0.0,
               null,
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     90.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_left",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.1,
                     1.0F,
                     1.0F,
                     90.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_right",
                     new Sound("bettercombat:scythe_slash"),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }

   public void solarisInit() {
      this.addAttribute(
         CSItems.SOLARIS,
         new AttributesContainer(
            "bettercombat:sword",
            new WeaponAttributes(
               4.0,
               0.0,
               null,
               null,
               false,
               null,
               new Attack[]{
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     90.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_left",
                     new Sound(CSSoundEvents.SWORD_SWING_FIRE.getId().toString()),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.HORIZONTAL_PLANE,
                     1.0,
                     1.0F,
                     1.0F,
                     90.0,
                     0.5,
                     "bettercombat:two_handed_slash_horizontal_right",
                     new Sound(CSSoundEvents.SWORD_SWING_FIRE.getId().toString()),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.1,
                     1.0F,
                     1.0F,
                     0.0,
                     0.5,
                     "bettercombat:two_handed_stab_left",
                     new Sound(CSSoundEvents.FIRE_SHOOT.getId().toString()),
                     null,
                     List.of()
                  ),
                  new Attack(
                     null,
                     HitBoxShape.FORWARD_BOX,
                     1.1,
                     1.0F,
                     1.0F,
                     0.0,
                     0.5,
                     "bettercombat:two_handed_stab_right",
                     new Sound(CSSoundEvents.FIRE_SHOOT.getId().toString()),
                     null,
                     List.of()
                  )
               },
               null
            )
         )
      );
   }
}
