package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryMenu;

public class CSMenuTypes {
   public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, "celestisynth");
   public static final DeferredHolder<MenuType<?>, MenuType<StarlitFactoryMenu>> STARLIT_FACTORY = MENU_TYPES.register(
      "starlit_factory", () -> new MenuType(StarlitFactoryMenu::new, null)
   );
}
