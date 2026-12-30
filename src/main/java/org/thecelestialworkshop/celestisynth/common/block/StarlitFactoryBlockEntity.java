package org.thecelestialworkshop.celestisynth.common.block;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.Codec;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.client.gui.starlitfactory.StarlitFactoryMenu;
import org.thecelestialworkshop.celestisynth.common.network.s2c.BlockEntitySetSlotPacket;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryInput;
import org.thecelestialworkshop.celestisynth.common.recipe.StarlitFactoryRecipe;
import org.thecelestialworkshop.celestisynth.common.registry.CSBlockEntityTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSItems;
import org.thecelestialworkshop.celestisynth.common.registry.CSParticleTypes;
import org.thecelestialworkshop.celestisynth.common.registry.CSRecipeTypes;
import org.thecelestialworkshop.celestisynth.manager.CSNetworkManager;
import org.thecelestialworkshop.celestisynth.util.ParticleUtil;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.util.GeckoLibUtil;

public class StarlitFactoryBlockEntity
   extends BaseContainerBlockEntity
   implements WorldlyContainer,
   RecipeCraftingHolder,
   StackedContentsCompatible,
   GeoBlockEntity {
   private final RecipeType<StarlitFactoryRecipe> recipeType;
   protected NonNullList<ItemStack> containedItems = NonNullList.withSize(8, ItemStack.EMPTY);
   int energyBurnTime;
   int energyAmount;
   int factoryForgeTime;
   int maxFactoryForgeTime;
   int isHoldingValidRecipe;
   int isResultSlotFilled;
   public final ContainerData dataAccess = new ContainerData() {
      public int get(int pIndex) {
         return switch (pIndex) {
            case 0 -> StarlitFactoryBlockEntity.this.energyBurnTime;
            case 1 -> StarlitFactoryBlockEntity.this.energyAmount;
            case 2 -> StarlitFactoryBlockEntity.this.factoryForgeTime;
            case 3 -> StarlitFactoryBlockEntity.this.maxFactoryForgeTime;
            case 4 -> StarlitFactoryBlockEntity.this.isHoldingValidRecipe;
            case 5 -> StarlitFactoryBlockEntity.this.isResultSlotFilled;
            default -> 0;
         };
      }

      public void set(int pIndex, int pValue) {
         switch (pIndex) {
            case 0:
               StarlitFactoryBlockEntity.this.energyBurnTime = pValue;
               break;
            case 1:
               StarlitFactoryBlockEntity.this.energyAmount = pValue;
               break;
            case 2:
               StarlitFactoryBlockEntity.this.factoryForgeTime = pValue;
               break;
            case 3:
               StarlitFactoryBlockEntity.this.maxFactoryForgeTime = pValue;
               break;
            case 4:
               StarlitFactoryBlockEntity.this.isHoldingValidRecipe = pValue;
               break;
            case 5:
               StarlitFactoryBlockEntity.this.isResultSlotFilled = pValue;
         }
      }

      public int getCount() {
         return 6;
      }
   };
   // Same {recipe id: count} compound as before; recipe ids are ResourceKeys since 1.21.2.
   private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);
   private final Object2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Object2IntOpenHashMap<>();
   private final CachedCheck<StarlitFactoryInput, StarlitFactoryRecipe> quickCheck;
   int tickCount;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public StarlitFactoryBlockEntity(BlockPos pPos, BlockState pBlockState) {
      super(CSBlockEntityTypes.STARLIT_FACTORY_TILE.get(), pPos, pBlockState);
      this.recipeType = CSRecipeTypes.STARLIT_FACTORY_TYPE.get();
      this.quickCheck = RecipeManager.createCheck(this.recipeType);
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(
         new AnimationController<>("starlit_controller", 5, state -> PlayState.STOP)
            .triggerableAnim("forging", RawAnimation.begin().thenPlay("animation.starlit_factory.forging"))
      );
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.celestisynth.starlit_factory");
   }

   @NotNull
   protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
      return new StarlitFactoryMenu(pContainerId, pInventory, this, this.dataAccess);
   }

   public static Map<Item, Integer> getFuelMap() {
      Map<Item, Integer> map = Maps.newLinkedHashMap();
      map.put(Items.AMETHYST_SHARD, 5);
      map.put((Item)CSItems.CELESTIAL_CORE.get(), 105);
      map.put((Item)CSItems.CELESTIAL_CORE_HEATED.get(), 120);
      map.put((Item)CSItems.CELESTIAL_DEBUGGER.get(), 1000);
      return map;
   }

   public void playSound(Level pLevel, BlockPos pPos, SoundEvent sound, float volume, float pitch) {
      pLevel.playSound(null, pPos, sound, SoundSource.BLOCKS, volume, pitch);
   }

   public void serverTick(Level pLevel, BlockPos pPos, BlockState pState) {
      this.tickCount++;
      if (((ItemStack)this.containedItems.get(7)).isEmpty()) {
         CSNetworkManager.sendToAll(new BlockEntitySetSlotPacket(this.getBlockPos(), 7, ItemStack.EMPTY));
      } else {
         CSNetworkManager.sendToAll(new BlockEntitySetSlotPacket(this.getBlockPos(), 7, (ItemStack)this.containedItems.get(7)));
      }

      ItemStack fuel = (ItemStack)this.containedItems.get(6);
      if (this.energyAmount < 1000) {
         if (getFuelMap().containsKey(fuel.getItem())) {
            int value = (Integer)getFuelMap().get(fuel.getItem());
            if (this.energyBurnTime < 100) {
               this.energyBurnTime++;
            } else if (this.energyBurnTime == 100) {
               this.addEnergy(value);
               fuel.shrink(1);
               this.playSound(pLevel, pPos, SoundEvents.BEACON_ACTIVATE, 1.0F, 1.2F);
               this.energyBurnTime = 0;
            }
         } else {
            this.energyBurnTime = 0;
         }
      }

      // Only ticked on the server (see StarlitFactoryBlock#getTicker); recipe lookups need the ServerLevel since 1.21.2.
      StarlitFactoryRecipe recipe = this.quickCheck
         .getRecipeFor(new StarlitFactoryInput(this), (ServerLevel)pLevel)
         .map(RecipeHolder::value)
         .orElse(null);
      if (recipe == null) {
         this.isHoldingValidRecipe = 0;
         this.factoryForgeTime = 0;
      } else {
         if (this.isRecipeAvailableToForge(pLevel.registryAccess(), recipe)) {
            this.isHoldingValidRecipe = 1;
            if (this.isEnergyAvailable()) {
               if (this.factoryForgeTime < recipe.getForgeTime()) {
                  if (this.factoryForgeTime % 2 == 0) {
                     this.playSound(pLevel, pPos, SoundEvents.GILDED_BLACKSTONE_PLACE, 1.0F, 0.5F);
                  }

                  if (this.factoryForgeTime % 20 == 0) {
                     this.playSound(pLevel, pPos, SoundEvents.LAVA_POP, 1.0F, (float)(0.8 + pLevel.getRandom().nextGaussian()));
                  }

                  ParticleUtil.sendParticle(
                     pLevel, (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(), Vec3.atCenterOf(pPos), Vec3.ZERO.add(0.0, 1.0, 0.0)
                  );
                  this.factoryForgeTime++;
                  this.addEnergy(-1);
                  this.triggerAnim("starlit_controller", "forging");
               } else if (this.factoryForgeTime == recipe.getForgeTime()) {
                  this.factoryForgeTime = 0;
                  this.playSound(pLevel, pPos, SoundEvents.ENCHANTMENT_TABLE_USE, 1.2F, 0.85F);
                  if (this.finishForging(pLevel.registryAccess(), recipe)) {
                     for (int i = 0; i < 45; i++) {
                        ParticleUtil.sendParticle(
                           pLevel,
                           (SimpleParticleType)CSParticleTypes.RAINFALL_ENERGY_SMALL.get(),
                           Vec3.atCenterOf(pPos).add(0.0, 0.5, 0.0),
                           Vec3.ZERO.add(Mth.sin(i) * 0.4, 0.0, Mth.cos(i) * 0.4)
                        );
                     }

                     this.setRecipeUsed(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, Celestisynth.prefix("starlit_factory")), recipe));
                  }
               }
            } else {
               this.factoryForgeTime = 0;
            }
         } else {
            this.isHoldingValidRecipe = 0;
            this.factoryForgeTime = 0;
         }
      }
   }

   public boolean isRecipeAvailableToForge(Provider access, StarlitFactoryRecipe recipe) {
      if (recipe != null) {
         ItemStack recipeStack = recipe.assemble(new StarlitFactoryInput(this));
         if (recipeStack.isEmpty()) {
            return false;
         } else {
            ItemStack result = (ItemStack)this.containedItems.get(7);
            this.maxFactoryForgeTime = recipe.getForgeTime();
            if (result.isEmpty()) {
               return true;
            } else if (!ItemStack.isSameItem(result, recipeStack)) {
               return false;
            } else {
               return result.getCount() + recipeStack.getCount() <= this.getMaxStackSize()
                     && result.getCount() + recipeStack.getCount() <= result.getMaxStackSize()
                  ? true
                  : result.getCount() + recipeStack.getCount() <= recipeStack.getMaxStackSize();
            }
         }
      } else {
         return false;
      }
   }

   public boolean finishForging(Provider access, StarlitFactoryRecipe recipe) {
      if (recipe != null && this.isRecipeAvailableToForge(access, recipe)) {
         ItemStack resultStack = (ItemStack)this.containedItems.get(7);
         ItemStack formedResultItem = recipe.assemble(new StarlitFactoryInput(this));
         if (resultStack.isEmpty()) {
            this.setItem(7, formedResultItem.copy());
         } else if (resultStack.is(formedResultItem.getItem())) {
            resultStack.grow(formedResultItem.getCount());
         }

         for (ItemStack ingredientStack : this.containedItems) {
            if (ingredientStack != this.containedItems.get(7) && ingredientStack != this.containedItems.get(6)) {
               ingredientStack.shrink(1);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void addEnergy(int value) {
      this.energyAmount = Mth.clamp(this.energyAmount + value, 0, 1000);
   }

   private boolean isEnergyAvailable() {
      return this.energyAmount > 0;
   }

   protected void loadAdditional(ValueInput pTag) {
      super.loadAdditional(pTag);
      this.containedItems = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(pTag, this.containedItems);
      this.factoryForgeTime = pTag.getIntOr("factoryForgeTime", 0);
      this.energyAmount = pTag.getIntOr("energyAmount", 0);
      this.energyBurnTime = pTag.getIntOr("energyBurnTime", 0);
      this.maxFactoryForgeTime = pTag.getIntOr("maxFactoryForgeTime", 0);
      this.recipesUsed.putAll(pTag.read("RecipesUsed", RECIPES_USED_CODEC).orElse(Map.of()));
   }

   protected void saveAdditional(ValueOutput pTag) {
      super.saveAdditional(pTag);
      ContainerHelper.saveAllItems(pTag, this.containedItems);
      pTag.putInt("factoryForgeTime", this.energyBurnTime);
      pTag.putInt("energyAmount", this.energyAmount);
      pTag.putInt("energyBurnTime", this.energyBurnTime);
      pTag.putInt("maxFactoryForgeTime", this.maxFactoryForgeTime);
      pTag.store("RecipesUsed", RECIPES_USED_CODEC, this.recipesUsed);
   }

   public int getContainerSize() {
      return this.containedItems.size();
   }

   public boolean isEmpty() {
      for (ItemStack itemstack : this.containedItems) {
         if (!itemstack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int pSlot) {
      return (ItemStack)this.containedItems.get(pSlot);
   }

   public ItemStack removeItem(int pSlot, int pAmount) {
      ItemStack flag = ContainerHelper.removeItem(this.containedItems, pSlot, pAmount);
      this.update(pAmount);
      return flag;
   }

   public void update(int pAmount) {
      this.setChanged();
      if (this.getLevel() != null) {
         this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), pAmount);
      }
   }

   public ItemStack removeItemNoUpdate(int pSlot) {
      return ContainerHelper.takeItem(this.containedItems, pSlot);
   }

   public void setItem(int pSlot, ItemStack pStack) {
      ItemStack itemstack = (ItemStack)this.containedItems.get(pSlot);
      boolean flag = !pStack.isEmpty() && ItemStack.isSameItemSameComponents(itemstack, pStack);
      this.containedItems.set(pSlot, pStack);
      if (pStack.getCount() > this.getMaxStackSize()) {
         pStack.setCount(this.getMaxStackSize());
      }

      if (!flag) {
         this.setChanged();
      }
   }

   public boolean stillValid(Player pPlayer) {
      return Container.stillValidBlockEntity(this, pPlayer);
   }

   public void clearContent() {
      this.containedItems.clear();
   }

   public void setRecipeUsed(@Nullable RecipeHolder<?> pRecipe) {
      if (pRecipe != null) {
         this.recipesUsed.addTo(pRecipe.id(), 1);
      }
   }

   @Nullable
   public RecipeHolder<?> getRecipeUsed() {
      return null;
   }

   public void fillStackedContents(StackedItemContents pContents) {
      for (ItemStack itemstack : this.containedItems) {
         pContents.accountStack(itemstack);
      }
   }

   public int[] getSlotsForFace(Direction pSide) {
      if (pSide == Direction.DOWN) {
         return new int[]{6};
      } else {
         return pSide == Direction.UP ? new int[]{7} : IntStream.range(0, 5).toArray();
      }
   }

   public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
      return pIndex != 7;
   }

   public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
      return true;
   }

   public CompoundTag getUpdateTag(Provider pRegistries) {
      return this.saveCustomOnly(pRegistries);
   }

   protected NonNullList<ItemStack> getItems() {
      return this.containedItems;
   }

   protected void setItems(NonNullList<ItemStack> pItems) {
      this.containedItems = pItems;
   }
}
