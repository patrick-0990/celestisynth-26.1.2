package org.thecelestialworkshop.celestisynth.client.gui.starlitfactory;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.thecelestialworkshop.celestisynth.common.block.StarlitFactoryBlockEntity;
import org.thecelestialworkshop.celestisynth.common.registry.CSMenuTypes;

public class StarlitFactoryMenu extends AbstractContainerMenu {
   public static final int BASE_MATERIAL_SLOT = 0;
   public static final int BASE_MATERIAL_SLOT_1 = 1;
   public static final int BASE_MATERIAL_SLOT_2 = 2;
   public static final int SUPPORTING_MATERIAL_SLOT = 3;
   public static final int SUPPORTING_MATERIAL_SLOT_1 = 4;
   public static final int SUPPORTING_MATERIAL_SLOT_2 = 5;
   public static final int FUEL_SLOT = 6;
   public static final int RESULT_SLOT = 7;
   private static final int INV_SLOT_START = 8;
   private static final int INV_SLOT_END = 35;
   public final Container container;
   public final ContainerData data;
   public final Level level;

   public StarlitFactoryMenu(int pContainerId, Inventory pPlayerInventory) {
      this(pContainerId, pPlayerInventory, new SimpleContainer(8), new SimpleContainerData(6));
   }

   public StarlitFactoryMenu(int pContainerId, Inventory pPlayerInventory, Container pContainer, ContainerData pData) {
      super((MenuType)CSMenuTypes.STARLIT_FACTORY.get(), pContainerId);
      checkContainerSize(pContainer, 8);
      checkContainerDataCount(pData, 6);
      this.container = pContainer;
      this.data = pData;
      this.level = pPlayerInventory.player.level();
      this.addSlot(new Slot(this.container, 0, 8, 17));
      this.addSlot(new Slot(this.container, 1, 44, 17));
      this.addSlot(new Slot(this.container, 2, 26, 53));
      this.addSlot(new Slot(this.container, 3, 108, 17));
      this.addSlot(new Slot(this.container, 4, 108, 35));
      this.addSlot(new Slot(this.container, 5, 108, 53));
      this.addSlot(new Slot(this.container, 6, 134, 35) {
         public boolean mayPlace(ItemStack pStack) {
            return StarlitFactoryBlockEntity.getFuelMap().containsKey(pStack.getItem());
         }
      });
      this.addSlot(new Slot(this.container, 7, 76, 34) {
         public boolean mayPlace(ItemStack pStack) {
            return false;
         }
      });

      for (int k = 0; k < 3; k++) {
         for (int i1 = 0; i1 < 9; i1++) {
            this.addSlot(new Slot(pPlayerInventory, i1 + k * 9 + 9, 8 + i1 * 18, 84 + k * 18));
         }
      }

      for (int l = 0; l < 9; l++) {
         this.addSlot(new Slot(pPlayerInventory, l, 8 + l * 18, 142));
      }

      this.addDataSlots(pData);
   }

   public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
      Slot slot = (Slot)this.slots.get(pIndex);
      IntList modifiableContainerSlots = IntList.of(new int[]{0, 1, 2, 3, 4, 5, 6});
      if (slot.hasItem()) {
         ItemStack highlightedItemStack = slot.getItem();
         ItemStack clonedStack = highlightedItemStack.copy();
         if (pIndex == 7) {
            if (!this.moveItemStackTo(highlightedItemStack, 8, 35, true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(highlightedItemStack, clonedStack);
         } else if (!modifiableContainerSlots.contains(pIndex)) {
            if (this.isFuel(highlightedItemStack)) {
               if (!this.moveItemStackTo(highlightedItemStack, 6, 7, false)) {
                  return ItemStack.EMPTY;
               }
            } else {
               if (!this.moveItemStackTo(highlightedItemStack, 0, 6, false)) {
                  return ItemStack.EMPTY;
               }

               if (pIndex >= 8 && pIndex < 26) {
                  if (!this.moveItemStackTo(highlightedItemStack, 30, 39, false)) {
                     return ItemStack.EMPTY;
                  }
               } else if (pIndex >= 26 && pIndex < 35 && !this.moveItemStackTo(highlightedItemStack, 8, 26, false)) {
                  return ItemStack.EMPTY;
               }
            }
         } else if (!this.moveItemStackTo(highlightedItemStack, 8, 35, false)) {
            return ItemStack.EMPTY;
         }

         if (highlightedItemStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (highlightedItemStack.getCount() == clonedStack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(pPlayer, highlightedItemStack);
      }

      return ItemStack.EMPTY;
   }

   protected boolean isFuel(ItemStack pStack) {
      return StarlitFactoryBlockEntity.getFuelMap().containsKey(pStack.getItem());
   }

   public boolean stillValid(Player pPlayer) {
      return this.container.stillValid(pPlayer);
   }
}
