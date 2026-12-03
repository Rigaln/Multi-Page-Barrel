package com.example.examplemod;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/** Allocates slot references only when a barrel first receives an item. */
final class LazyStacks {
 private final int size;
 private NonNullList<ItemStack> items;

 LazyStacks(int size){this.size=size;}
 int size(){return size;}
 private void checkIndex(int index){if(index<0||index>=size)throw new IndexOutOfBoundsException("Slot: "+index);}
 boolean isEmpty(){if(items==null)return true;for(ItemStack item:items)if(!item.isEmpty())return false;return true;}
 ItemStack get(int index){checkIndex(index);return items==null?ItemStack.EMPTY:items.get(index);}
 ItemStack remove(int index,int count){checkIndex(index);return items==null?ItemStack.EMPTY:ContainerHelper.removeItem(items,index,count);}
 ItemStack take(int index){checkIndex(index);return items==null?ItemStack.EMPTY:ContainerHelper.takeItem(items,index);}
 void set(int index,ItemStack stack){checkIndex(index);if(items==null){if(stack.isEmpty())return;items=NonNullList.withSize(size,ItemStack.EMPTY);}items.set(index,stack);}
 boolean discardFrom(int first){if(first<0||first>size)throw new IndexOutOfBoundsException("Slot: "+first);if(items==null)return false;boolean changed=false;for(int i=first;i<size;i++)if(!items.get(i).isEmpty()){items.set(i,ItemStack.EMPTY);changed=true;}return changed;}
 void clear(){items=null;}
}
