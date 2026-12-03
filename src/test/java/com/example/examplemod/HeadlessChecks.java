package com.example.examplemod;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class HeadlessChecks {
 static int tests;
 static void check(boolean ok,String message){tests++;if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  net.neoforged.fml.loading.LoadingModList.of(java.util.List.of(),java.util.List.of(),java.util.List.of(),java.util.List.of(),java.util.Map.of());
  SharedConstants.tryDetectVersion();Bootstrap.bootStrap();
  var storage=new SimpleContainer(1170);
  var stone=new ItemStack(Items.STONE,32);
  check(InventoryOps.moveToOtherPages(storage,stone,0),"next page transfer");
  check(stone.isEmpty()&&storage.getItem(117).getCount()==32,"next page contents");
  var extra=new ItemStack(Items.STONE,40);
  check(InventoryOps.moveToOtherPages(storage,extra,0),"merge transfer");
  check(storage.getItem(117).getCount()==64&&storage.getItem(118).getCount()==8&&extra.isEmpty(),"merge and remainder");
  storage.clearContent();var wrap=new ItemStack(Items.DIRT,5);
  check(InventoryOps.moveToOtherPages(storage,wrap,9)&&storage.getItem(0).getCount()==5,"wrap from page 10");
  for(int i=0;i<1170;i++)storage.setItem(i,new ItemStack(Items.STONE,64));
  var full=new ItemStack(Items.STONE,7);
  check(!InventoryOps.moveToOtherPages(storage,full,0)&&full.getCount()==7,"full inventory");
  storage.clearContent();var named=new ItemStack(Items.STONE,3);named.set(DataComponents.CUSTOM_NAME,Component.literal("special"));storage.setItem(1169,named.copy());storage.setItem(117,new ItemStack(Items.DIAMOND,2));storage.setItem(0,new ItemStack(Items.STONE,7));
  var provider=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
  var saved=InventoryOps.save(storage,provider);var loaded=new SimpleContainer(1170);InventoryOps.load(loaded,saved,provider);
  check(ItemStack.matches(named,loaded.getItem(1169)),"last slot and component round trip");
  check(loaded.getItem(117).getCount()==2&&loaded.getItem(0).getCount()==7,"page boundaries round trip");
  InventoryOps.sort(loaded);
  check(BuiltInRegistries.ITEM.getId(loaded.getItem(0).getItem())<=BuiltInRegistries.ITEM.getId(loaded.getItem(1).getItem())&&BuiltInRegistries.ITEM.getId(loaded.getItem(1).getItem())<=BuiltInRegistries.ITEM.getId(loaded.getItem(2).getItem())&&java.util.stream.IntStream.range(0,3).anyMatch(i->ItemStack.matches(named,loaded.getItem(i))),"sort preserves item components and counts");
  var handler=new InvWrapper(loaded);check(handler.getSlots()==1170,"pipe slot count");
  var remainder=handler.insertItem(1169,new ItemStack(Items.DIRT,10),false);
  check(remainder.isEmpty()&&loaded.getItem(1169).getCount()==10,"pipe insert last slot");
  check(handler.extractItem(1169,4,false).getCount()==4&&loaded.getItem(1169).getCount()==6,"pipe extract last slot");
  var simulated=handler.insertItem(1168,new ItemStack(Items.DIRT,10),true);
  check(simulated.isEmpty()&&loaded.getItem(1168).isEmpty(),"pipe simulated insert does not change storage");
  var namedStone=new ItemStack(Items.STONE,10);namedStone.set(DataComponents.CUSTOM_NAME,Component.literal("named"));
  var different=new SimpleContainer(1170);different.setItem(117,new ItemStack(Items.STONE,20));
  InventoryOps.moveToOtherPages(different,namedStone,0);
  check(different.getItem(117).getCount()==20&&different.getItem(118).getCount()==10&&different.getItem(118).has(DataComponents.CUSTOM_NAME),"different components do not merge");
  var random=new java.util.Random(12345);
  for(int run=0;run<100;run++){
   var sample=new SimpleContainer(1170);int before=0;
   for(int i=0;i<1170;i++)if(random.nextInt(5)==0){int n=1+random.nextInt(64);sample.setItem(i,new ItemStack(random.nextBoolean()?Items.DIRT:Items.STONE,n));before+=n;}
   var incoming=new ItemStack(Items.STONE,1+random.nextInt(64));before+=incoming.getCount();InventoryOps.moveToOtherPages(sample,incoming,random.nextInt(10));InventoryOps.sort(sample);
   int after=incoming.getCount();int previous=-1;for(int i=0;i<1170;i++){var item=sample.getItem(i);if(!item.isEmpty()){after+=item.getCount();int key=BuiltInRegistries.ITEM.getId(item.getItem());check(previous<=key,"random sort order");previous=key;}}
   check(before==after,"random conservation "+run);
  }
  System.out.println("HEADLESS CHECKS PASSED: "+tests);
 }
}
