package com.example.examplemod;

import java.util.function.IntSupplier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Hides disabled pages without deleting their saved contents. */
final class PageLimitedHandler implements IItemHandler {
 private final IItemHandler delegate;
 private final IntSupplier pages;
 PageLimitedHandler(IItemHandler delegate,IntSupplier pages){this.delegate=delegate;this.pages=pages;}
 public int getSlots(){return Math.min(delegate.getSlots(),pages.getAsInt()*InventoryOps.PAGE_SIZE);}
 private void check(int slot){if(slot<0||slot>=getSlots())throw new IndexOutOfBoundsException("Slot: "+slot);}
 public ItemStack getStackInSlot(int slot){check(slot);return delegate.getStackInSlot(slot);}
 public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){check(slot);return delegate.insertItem(slot,stack,simulate);}
 public ItemStack extractItem(int slot,int amount,boolean simulate){check(slot);return delegate.extractItem(slot,amount,simulate);}
 public int getSlotLimit(int slot){check(slot);return delegate.getSlotLimit(slot);}
 public boolean isItemValid(int slot,ItemStack stack){check(slot);return delegate.isItemValid(slot,stack);}
}
