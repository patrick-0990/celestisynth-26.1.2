package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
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
      "starlit_factory_type", () -> new CSRecipeTypes.SimpleNamedRecipeType("starlit_factory")
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StarlitFactoryRecipe>> STARLIT_FACTORY = RECIPE_SERIALIZERS.register(
      "starlit_factory", Serializer::new
   );

   public record SimpleNamedRecipeType<T extends Recipe<?>>(String name) implements RecipeType<T> {
      public String toString() {
         return this.name;
      }
   }
}
