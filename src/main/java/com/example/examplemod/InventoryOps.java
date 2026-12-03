package com.example.examplemod;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

final class InventoryOps {
 static final int PAGE_SIZE=117, PAGES=10;
 static net.minecraft.nbt.ListTag save(Container storage,net.minecraft.core.HolderLookup.Provider provider){
  var list=new net.minecraft.nbt.ListTag();for(int i=0;i<storage.getContainerSize();i++){var stack=storage.getItem(i);if(!stack.isEmpty()){var entry=new net.minecraft.nbt.CompoundTag();entry.putInt("Index",i);entry.put("Stack",stack.save(provider));list.add(entry);}}return list;
 }
 static void load(Container storage,net.minecraft.nbt.ListTag list,net.minecraft.core.HolderLookup.Provider provider){
  storage.clearContent();for(int i=0;i<list.size();i++){var entry=list.getCompound(i);int index=entry.getInt("Index");if(index>=0&&index<storage.getContainerSize())storage.setItem(index,ItemStack.parseOptional(provider,entry.getCompound("Stack")));}
 }
 static boolean moveToOtherPages(Container storage,ItemStack stack,int currentPage){return moveToOtherPages(storage,stack,currentPage,PAGES);}
 static boolean moveToOtherPages(Container storage,ItemStack stack,int currentPage,int pages){
  int initial=stack.getCount();
  for(int offset=1;offset<pages&&!stack.isEmpty();offset++){
   int page=(currentPage+offset)%pages;
   for(int i=page*PAGE_SIZE;i<(page+1)*PAGE_SIZE&&!stack.isEmpty();i++){
    ItemStack existing=storage.getItem(i);
    if(!existing.isEmpty()&&ItemStack.isSameItemSameComponents(existing,stack)){
     int n=Math.min(stack.getCount(),Math.min(existing.getMaxStackSize(),storage.getMaxStackSize(existing))-existing.getCount());
     if(n>0){existing.grow(n);stack.shrink(n);storage.setChanged();}
    }
   }
   for(int i=page*PAGE_SIZE;i<(page+1)*PAGE_SIZE&&!stack.isEmpty();i++)if(storage.getItem(i).isEmpty()){
    int n=Math.min(stack.getCount(),Math.min(stack.getMaxStackSize(),storage.getMaxStackSize(stack)));
    if(n>0)storage.setItem(i,stack.split(n));
   }
  }
  return stack.getCount()!=initial;
 }
 static void sort(Container storage){sort(storage,storage.getContainerSize());}
 static void sort(Container storage,int limit){
  var sorted=new ArrayList<ItemStack>();
  for(int i=0;i<limit;i++){ItemStack stack=storage.getItem(i);if(!stack.isEmpty())sorted.add(stack);}
  sorted.sort(Comparator.comparingInt(stack->BuiltInRegistries.ITEM.getId(stack.getItem())));
  var compacted=new ArrayList<ItemStack>(sorted.size());
  var writable=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<ItemStack,Boolean>());
  var partials=new ArrayList<Integer>();
  int lastId=-1;
  for(ItemStack stack:sorted){
   int id=BuiltInRegistries.ITEM.getId(stack.getItem());
   if(id!=lastId){partials.clear();lastId=id;}
   int remaining=stack.getCount();
   for(int i=0;i<partials.size()&&remaining>0;){
    int targetIndex=partials.get(i);ItemStack target=compacted.get(targetIndex);
    if(!ItemStack.isSameItemSameComponents(target,stack)){i++;continue;}
    int capacity=Math.min(target.getMaxStackSize(),storage.getMaxStackSize(target))-target.getCount();
    int moved=Math.min(remaining,capacity);
    if(moved>0){
     if(!writable.contains(target)){target=target.copy();compacted.set(targetIndex,target);writable.add(target);}
     target.grow(moved);remaining-=moved;
    }
    if(moved>=capacity)partials.remove(i);else i++;
   }
   if(remaining>0){ItemStack next=remaining==stack.getCount()?stack:stack.copyWithCount(remaining);if(next.getCount()<Math.min(next.getMaxStackSize(),storage.getMaxStackSize(next)))partials.add(compacted.size());compacted.add(next);if(next!=stack)writable.add(next);}
  }
  for(int i=0;i<limit;i++){ItemStack next=i<compacted.size()?compacted.get(i):ItemStack.EMPTY;if(storage.getItem(i)!=next)storage.setItem(i,next);}
 }
}
