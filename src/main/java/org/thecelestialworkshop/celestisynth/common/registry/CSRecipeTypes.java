package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryRecipe;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryRecipe.Serializer;

public class CSRecipeTypes {
   public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, "celestisynth");
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "celestisynth");
   public static final DeferredHolder<RecipeType<?>, RecipeType<StarlitFactoryRecipe>> STARLIT_FACTORY_TYPE = RECIPE_TYPES.register(
      "starlit_factory_type", () -> new CSRecipeTypes.SimpleNamedRecipeType<>("starlit_factory")
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StarlitFactoryRecipe>> STARLIT_FACTORY = RECIPE_SERIALIZERS.register(
      "starlit_factory", Serializer::create
   );
   public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES = DeferredRegister.create(
      Registries.RECIPE_BOOK_CATEGORY, "celestisynth"
   );
   // Every recipe names a recipe book category since 1.21.2; the factory has no book, so this one is never shown.
   public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> STARLIT_FACTORY_CATEGORY = RECIPE_BOOK_CATEGORIES.register(
      "starlit_factory", RecipeBookCategory::new
   );

   public record SimpleNamedRecipeType<T extends Recipe<?>>(String name) implements RecipeType<T> {
      public String toString() {
         return this.name;
      }
   }
}
