package org.thecelestialworkshop.celestisynth.common.compat.jei;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryMenu;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryScreen;
import org.thecelestialworkshop.celestisynth.common.compat.jei.guihandler.StarlitFactoryGuiHandler;
import org.thecelestialworkshop.celestisynth.common.compat.jei.recipecategory.StarlitFactoryRecipeCategory;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryRecipe;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlocks;
import org.thecelestialworkshop.celestisynth.common.registry.CSMenuTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSRecipeTypes;

@JeiPlugin
public class CSCompatJEI implements IModPlugin {
   public static final RecipeType<StarlitFactoryRecipe> STARLIT_FACTORY = RecipeType.create("celestisynth", "starlit_factory", StarlitFactoryRecipe.class);
   private static final ResourceLocation ID = Celestisynth.prefix("plugin");

   @NotNull
   public ResourceLocation getPluginUid() {
      return ID;
   }

   public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
      IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
      registration.addRecipeCategories(new IRecipeCategory[]{new StarlitFactoryRecipeCategory(helper)});
   }

   public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
      registration.addGuiContainerHandler(StarlitFactoryScreen.class, new StarlitFactoryGuiHandler());
   }

   public void registerRecipeTransferHandlers(@NotNull IRecipeTransferRegistration registration) {
      registration.addRecipeTransferHandler(StarlitFactoryMenu.class, (MenuType)CSMenuTypes.STARLIT_FACTORY.get(), STARLIT_FACTORY, 0, 7, 8, 36);
   }

   public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
      registration.addRecipeCatalyst(new ItemStack((ItemLike)CSBlocks.STARLIT_FACTORY.get()), new RecipeType[]{STARLIT_FACTORY});
   }

   public void registerRecipes(@NotNull IRecipeRegistration registration) {
      List<StarlitFactoryRecipe> starlitFactoryRecipes = Minecraft.getInstance()
         .level
         .getRecipeManager()
         .getAllRecipesFor((net.minecraft.world.item.crafting.RecipeType)CSRecipeTypes.STARLIT_FACTORY_TYPE.get())
         .stream()
         .map(RecipeHolder::value)
         .toList();
      registration.addRecipes(STARLIT_FACTORY, starlitFactoryRecipes);
   }
}
