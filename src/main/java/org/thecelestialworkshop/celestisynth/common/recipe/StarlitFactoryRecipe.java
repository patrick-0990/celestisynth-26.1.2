package org.thecelestialworkshop.celestisynth.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.thecelestialworkshop.celestisynth.common.registry.CSRecipeTypes;

public class StarlitFactoryRecipe implements Recipe<StarlitFactoryInput> {
   protected final Ingredient baseMaterial;
   protected final Ingredient baseMaterial1;
   protected final Ingredient baseMaterial2;
   protected final Ingredient supportingMaterial;
   protected final Ingredient supportingMaterial1;
   protected final Ingredient supportingMaterial2;
   // Recipes hold an ItemStackTemplate since 26.1; its codec reads the same JSON as the old result codec
   // (a full stack object or a bare item id).
   protected final ItemStackTemplate result;
   protected final int forgeTime;

   public StarlitFactoryRecipe(
      Ingredient baseMaterial,
      Ingredient baseMaterial1,
      Ingredient baseMaterial2,
      Ingredient supportingMaterial,
      Ingredient supportingMaterial1,
      Ingredient supportingMaterial2,
      ItemStackTemplate result,
      int forgeTime
   ) {
      this.baseMaterial = baseMaterial;
      this.baseMaterial1 = baseMaterial1;
      this.baseMaterial2 = baseMaterial2;
      this.supportingMaterial = supportingMaterial;
      this.supportingMaterial1 = supportingMaterial1;
      this.supportingMaterial2 = supportingMaterial2;
      this.result = result;
      this.forgeTime = forgeTime;
   }

   @Override
   public RecipeSerializer<StarlitFactoryRecipe> getSerializer() {
      return CSRecipeTypes.STARLIT_FACTORY.get();
   }

   @Override
   public boolean matches(StarlitFactoryInput pInv, Level pLevel) {
      return this.baseMaterial.test(pInv.getItem(0))
         && this.baseMaterial1.test(pInv.getItem(1))
         && this.baseMaterial2.test(pInv.getItem(2))
         && this.supportingMaterial.test(pInv.getItem(3))
         && this.supportingMaterial1.test(pInv.getItem(4))
         && this.supportingMaterial2.test(pInv.getItem(5));
   }

   @Override
   public ItemStack assemble(StarlitFactoryInput pInput) {
      return this.result.create();
   }

   @Override
   public boolean showNotification() {
      return true;
   }

   @Override
   public String group() {
      return "";
   }

   // The factory has no recipe book, so nothing can be auto-placed.
   @Override
   public PlacementInfo placementInfo() {
      return PlacementInfo.NOT_PLACEABLE;
   }

   @Override
   public RecipeBookCategory recipeBookCategory() {
      return CSRecipeTypes.STARLIT_FACTORY_CATEGORY.get();
   }

   public boolean canCraftInDimensions(int pWidth, int pHeight) {
      return true;
   }

   public NonNullList<Ingredient> getIngredients() {
      NonNullList<Ingredient> nonnulllist = NonNullList.create();
      nonnulllist.add(this.baseMaterial);
      nonnulllist.add(this.baseMaterial1);
      nonnulllist.add(this.baseMaterial2);
      nonnulllist.add(this.supportingMaterial);
      nonnulllist.add(this.supportingMaterial1);
      nonnulllist.add(this.supportingMaterial2);
      return nonnulllist;
   }

   public ItemStack getResult() {
      return this.result.create();
   }

   public ItemStack getResultItem(Provider pRegistries) {
      return this.result.create();
   }

   public int getForgeTime() {
      return this.forgeTime;
   }

   @Override
   public RecipeType<StarlitFactoryRecipe> getType() {
      return CSRecipeTypes.STARLIT_FACTORY_TYPE.get();
   }

   /**
    * RecipeSerializer became a record of (codec, streamCodec) in 26.1, so the serializer is a value built from
    * these codecs instead of a subclass.
    */
   public static final class Serializer {
      private static final MapCodec<StarlitFactoryRecipe> CODEC = RecordCodecBuilder.mapCodec(
         inst -> inst.group(
               Ingredient.CODEC.fieldOf("core_material").forGetter(r -> r.baseMaterial),
               Ingredient.CODEC.fieldOf("supporting_core_material").forGetter(r -> r.baseMaterial1),
               Ingredient.CODEC.fieldOf("extra_core_material").forGetter(r -> r.baseMaterial2),
               Ingredient.CODEC.fieldOf("supporting_material_top").forGetter(r -> r.supportingMaterial),
               Ingredient.CODEC.fieldOf("supporting_material_middle").forGetter(r -> r.supportingMaterial1),
               Ingredient.CODEC.fieldOf("supporting_material_bottom").forGetter(r -> r.supportingMaterial2),
               ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
               Codec.INT.optionalFieldOf("forging_time", 200).forGetter(r -> r.forgeTime)
            )
            .apply(inst, StarlitFactoryRecipe::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, StarlitFactoryRecipe> STREAM_CODEC = StreamCodec.of(
         (buf, recipe) -> {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.baseMaterial);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.baseMaterial1);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.baseMaterial2);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.supportingMaterial);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.supportingMaterial1);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.supportingMaterial2);
            ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
            ByteBufCodecs.VAR_INT.encode(buf, recipe.forgeTime);
         },
         buf -> new StarlitFactoryRecipe(
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
            ItemStackTemplate.STREAM_CODEC.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf)
         )
      );

      private Serializer() {
      }

      public static RecipeSerializer<StarlitFactoryRecipe> create() {
         return new RecipeSerializer<>(CODEC, STREAM_CODEC);
      }
   }
}
