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
 static class LazyTestContainer extends SimpleContainer {
  final LazyStacks stacks=new LazyStacks(1170);
  LazyTestContainer(){super(0);}
  @Override public int getContainerSize(){return stacks.size();}
  @Override public boolean isEmpty(){return stacks.isEmpty();}
  @Override public ItemStack getItem(int slot){return stacks.get(slot);}
  @Override public ItemStack removeItem(int slot,int amount){return stacks.remove(slot,amount);}
  @Override public ItemStack removeItemNoUpdate(int slot){return stacks.take(slot);}
  @Override public void setItem(int slot,ItemStack stack){stacks.set(slot,stack);}
  @Override public void clearContent(){stacks.clear();}
 }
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
  var lazy=new LazyStacks(1170);
  check(lazy.isEmpty()&&lazy.get(1169).isEmpty(),"empty lazy storage");
  lazy.set(1169,new ItemStack(Items.DIAMOND,8));
  check(!lazy.isEmpty()&&lazy.get(1169).getCount()==8,"lazy last slot");
  check(lazy.remove(1169,3).getCount()==3&&lazy.take(1169).getCount()==5&&lazy.isEmpty(),"lazy remove and take");
  lazy.set(0,new ItemStack(Items.STONE,1));lazy.clear();
  check(lazy.isEmpty()&&lazy.get(0).isEmpty()&&lazy.size()==1170,"lazy clear retains size");
  var hidden=new SimpleContainer(1170);hidden.setItem(0,new ItemStack(Items.DIAMOND,1));hidden.setItem(1169,named.copy());
  InventoryOps.sort(hidden,117);
  check(ItemStack.matches(named,hidden.getItem(1169)),"sort preserves hidden page");
  for(int i=0;i<117;i++)hidden.setItem(i,new ItemStack(Items.DIRT,64));
  var onePage=new ItemStack(Items.STONE,2);
  check(!InventoryOps.moveToOtherPages(hidden,onePage,0,1)&&onePage.getCount()==2,"one page transfer never enters hidden pages");
  var limited=new PageLimitedHandler(new InvWrapper(hidden),()->1);
  check(limited.getSlots()==117,"page-limited pipe size");
  boolean rejected=false;try{limited.extractItem(1169,1,false);}catch(IndexOutOfBoundsException expected){rejected=true;}
  check(rejected&&ItemStack.matches(named,hidden.getItem(1169)),"page-limited pipe protects hidden slots");
  var twoPages=new SimpleContainer(1170);var twoPageItem=new ItemStack(Items.STONE,3);
  check(InventoryOps.moveToOtherPages(twoPages,twoPageItem,1,2)&&twoPages.getItem(0).getCount()==3,"two-page wraparound");
  int[] activePages={1};var dynamicHandler=new PageLimitedHandler(new InvWrapper(hidden),()->activePages[0]);
  activePages[0]=10;
  check(dynamicHandler.getSlots()==1170&&ItemStack.matches(named,dynamicHandler.getStackInSlot(1169)),"restoring page count reveals items to pipes");
  var hiddenSaved=InventoryOps.save(hidden,provider);var restored=new SimpleContainer(1170);InventoryOps.load(restored,hiddenSaved,provider);
  check(ItemStack.matches(named,restored.getItem(1169)),"hidden page survives save and restore");
  var lazyContainer=new LazyTestContainer();InventoryOps.load(lazyContainer,hiddenSaved,provider);
  check(ItemStack.matches(named,lazyContainer.getItem(1169)),"lazy storage loads hidden page");
  var lazyHandler=new PageLimitedHandler(new InvWrapper(lazyContainer),()->10);
  check(lazyHandler.extractItem(1169,1,false).getCount()==1&&lazyContainer.getItem(1169).getCount()==2,"lazy storage pipe extracts preserved data");
  var lazySaved=InventoryOps.save(lazyContainer,provider);var lazyReload=new LazyTestContainer();InventoryOps.load(lazyReload,lazySaved,provider);
  check(lazyReload.getItem(1169).getCount()==2&&lazyReload.getItem(1169).has(DataComponents.CUSTOM_NAME),"lazy storage data survives another save");
  var purgeTest=new LazyTestContainer();purgeTest.setItem(116,new ItemStack(Items.STONE,4));purgeTest.setItem(117,new ItemStack(Items.DIAMOND,5));purgeTest.setItem(1169,named.copy());
  check(purgeTest.stacks.discardFrom(117),"deleting removed pages reports change");
  check(purgeTest.getItem(116).getCount()==4&&purgeTest.getItem(117).isEmpty()&&purgeTest.getItem(1169).isEmpty(),"only removed pages are deleted");
  check(!purgeTest.stacks.discardFrom(117),"deleting already empty pages reports no change");
  var purgedData=InventoryOps.save(purgeTest,provider);var purgeReload=new LazyTestContainer();InventoryOps.load(purgeReload,purgedData,provider);
  check(purgeReload.getItem(116).getCount()==4&&purgeReload.getItem(117).isEmpty()&&purgeReload.getItem(1169).isEmpty(),"deleted pages remain empty after save and reload");
  check(!new LazyStacks(1170).discardFrom(117),"deleting from empty barrel");
  var compact=new SimpleContainer(1170);
  compact.setItem(0,new ItemStack(Items.STONE,40));compact.setItem(117,new ItemStack(Items.STONE,40));compact.setItem(1169,new ItemStack(Items.STONE,5));
  compact.setItem(119,new ItemStack(Items.ENDER_PEARL,12));compact.setItem(120,new ItemStack(Items.ENDER_PEARL,8));
  var customOne=new ItemStack(Items.STONE,7);customOne.set(DataComponents.CUSTOM_NAME,Component.literal("special"));
  var customTwo=customOne.copyWithCount(9);var otherName=new ItemStack(Items.STONE,3);otherName.set(DataComponents.CUSTOM_NAME,Component.literal("other"));
  compact.setItem(200,customOne);compact.setItem(201,customTwo);compact.setItem(202,otherName);
  InventoryOps.sort(compact);
  int normalStone=0,normalStacks=0,namedCount=0,otherCount=0,pearlCount=0,pearlStacks=0;
  for(int i=0;i<compact.getContainerSize();i++){var item=compact.getItem(i);if(item.is(Items.STONE)){if(!item.has(DataComponents.CUSTOM_NAME)){normalStone+=item.getCount();normalStacks++;check(item.getCount()==64||item.getCount()==21,"stone stack sizes");}else if(item.get(DataComponents.CUSTOM_NAME).getString().equals("special"))namedCount+=item.getCount();else otherCount+=item.getCount();}if(item.is(Items.ENDER_PEARL)){pearlCount+=item.getCount();pearlStacks++;check(item.getCount()==16||item.getCount()==4,"16-item stack sizes");}}
  check(normalStone==85&&normalStacks==2,"combine stacks across pages");
  check(namedCount==16&&otherCount==3,"only matching item components are merged");
  check(pearlCount==20&&pearlStacks==2,"respect 16-item stack limit");
  var partialLimit=new SimpleContainer(1170);partialLimit.setItem(0,new ItemStack(Items.DIRT,12));partialLimit.setItem(116,new ItemStack(Items.DIRT,18));partialLimit.setItem(117,new ItemStack(Items.DIRT,25));InventoryOps.sort(partialLimit,117);
  check(partialLimit.getItem(0).getCount()==30&&partialLimit.getItem(117).getCount()==25,"merge limited to active pages");
  var distinctTools=new SimpleContainer(1170);distinctTools.setItem(0,new ItemStack(Items.DIAMOND_PICKAXE));distinctTools.setItem(117,new ItemStack(Items.DIAMOND_PICKAXE));InventoryOps.sort(distinctTools);
  check(distinctTools.getItem(0).getCount()==1&&distinctTools.getItem(1).getCount()==1,"unstackable items stay separate");
  var customLimit=new SimpleContainer(1170);var limitA=new ItemStack(Items.STONE,20);limitA.set(DataComponents.MAX_STACK_SIZE,32);var limitB=limitA.copyWithCount(20);customLimit.setItem(0,limitA);customLimit.setItem(117,limitB);InventoryOps.sort(customLimit);
  check(customLimit.getItem(0).getCount()==32&&customLimit.getItem(1).getCount()==8&&customLimit.getItem(0).getMaxStackSize()==32,"component-defined maximum stack size");
  var mergeRandom=new java.util.Random(219);
  for(int run=0;run<100;run++){
   var sample=new SimpleContainer(1170);int[] before=new int[3];
   for(int i=0;i<1170;i++)if(mergeRandom.nextInt(6)==0){int kind=mergeRandom.nextInt(3);int count=1+mergeRandom.nextInt(kind==2?16:64);var stack=new ItemStack(kind==2?Items.ENDER_PEARL:Items.STONE,count);if(kind==1)stack.set(DataComponents.CUSTOM_NAME,Component.literal("special"));sample.setItem(i,stack);before[kind]+=count;}
   InventoryOps.sort(sample);int[] after=new int[3];
   for(int i=0;i<1170;i++){var stack=sample.getItem(i);if(stack.isEmpty())continue;int kind=stack.is(Items.ENDER_PEARL)?2:stack.has(DataComponents.CUSTOM_NAME)?1:0;after[kind]+=stack.getCount();check(stack.getCount()<=stack.getMaxStackSize(),"random merge stack limit");}
   check(java.util.Arrays.equals(before,after),"random merge preserves each item and component");
  }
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
