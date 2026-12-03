package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.core.registries.Registries;

@Mod(MultiPage.ID)
public class MultiPage {
 public static final String ID="multipage";
 static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(ID);
 static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(ID);
 static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
 static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU, ID);
 public static final DeferredHolder<Block, Chest> CHEST=BLOCKS.register("chest", ()->new Chest(BlockBehaviour.Properties.of().strength(2.5f)));
 public static final DeferredHolder<Item, BlockItem> CHEST_ITEM=ITEMS.register("chest", ()->new BlockItem(CHEST.get(),new Item.Properties()));
 public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<Storage>> STORAGE=ENTITIES.register("chest",()->BlockEntityType.Builder.of(Storage::new,CHEST.get()).build(null));
 public static final DeferredHolder<MenuType<?>, MenuType<Menu>> MENU=MENUS.register("chest",()->IMenuTypeExtension.create((id,inv,buf)->new Menu(id,inv,new SimpleContainer(InventoryOps.PAGE_SIZE),new SimpleContainerData(2))));
 public MultiPage(IEventBus bus,net.neoforged.fml.ModContainer mod){BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);bus.addListener(this::creative);bus.addListener(this::capabilities);mod.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER,BarrelConfig.SPEC);}
 private void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS)e.accept(CHEST_ITEM.get());}
 private void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e){e.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,STORAGE.get(),(entity,side)->entity.handler);}
 public static class Chest extends BaseEntityBlock {
  public Chest(Properties p){super(p);}
  @Override protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec(){return simpleCodec(Chest::new);}
  @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
  @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Storage(p,s);}
  @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player player, BlockHitResult hit){if(!l.isClientSide && l.getBlockEntity(p) instanceof Storage st) player.openMenu(st);return InteractionResult.sidedSuccess(l.isClientSide);}
  @Override protected void onRemove(BlockState old,Level l,BlockPos p,BlockState next,boolean moving){if(!old.is(next.getBlock()) && l.getBlockEntity(p) instanceof Storage st){Containers.dropContents(l,p,st);l.updateNeighbourForOutputSignal(p,this);}super.onRemove(old,l,p,next,moving);}
 }
 public static class Storage extends BlockEntity implements net.minecraft.world.WorldlyContainer,MenuProvider {
  private static final int[][] ACCESSIBLE_SLOTS=createAccessibleSlots();
  private static int[][] createAccessibleSlots(){int[][] slots=new int[InventoryOps.PAGES+1][];for(int page=1;page<=InventoryOps.PAGES;page++){int[] indexes=new int[page*InventoryOps.PAGE_SIZE];java.util.Arrays.setAll(indexes,i->i);slots[page]=indexes;}return slots;}
  private final LazyStacks items=new LazyStacks(InventoryOps.PAGE_SIZE*InventoryOps.PAGES);
  private final net.neoforged.neoforge.items.IItemHandler handler=new PageLimitedHandler(new net.neoforged.neoforge.items.wrapper.InvWrapper(this),BarrelConfig.PAGES::get);
  public Storage(BlockPos p,BlockState s){super(STORAGE.get(),p,s);}
  @Override public void onLoad(){super.onLoad();if(level!=null&&!level.isClientSide&&items.discardFrom(BarrelConfig.PAGES.get()*InventoryOps.PAGE_SIZE))setChanged();}
  @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider provider){super.saveAdditional(tag,provider);tag.put("Items",InventoryOps.save(this,provider));}
  @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider provider){super.loadAdditional(tag,provider);InventoryOps.load(this,tag.getList("Items",10),provider);}
  public int getContainerSize(){return items.size();} public boolean isEmpty(){return items.isEmpty();}
  public ItemStack getItem(int i){return items.get(i);} public ItemStack removeItem(int i,int count){ItemStack s=items.remove(i,count);if(!s.isEmpty())setChanged();return s;}
  public ItemStack removeItemNoUpdate(int i){return items.take(i);} public void setItem(int i,ItemStack s){items.set(i,s);setChanged();}
  public boolean stillValid(Player p){return Container.stillValidBlockEntity(this,p);} public void clearContent(){items.clear();setChanged();}
  public int[] getSlotsForFace(net.minecraft.core.Direction side){return ACCESSIBLE_SLOTS[BarrelConfig.PAGES.get()];}
  public boolean canPlaceItemThroughFace(int index,ItemStack stack,net.minecraft.core.Direction side){return index>=0&&index<BarrelConfig.PAGES.get()*InventoryOps.PAGE_SIZE;}
  public boolean canTakeItemThroughFace(int index,ItemStack stack,net.minecraft.core.Direction side){return index>=0&&index<BarrelConfig.PAGES.get()*InventoryOps.PAGE_SIZE;}
  public Component getDisplayName(){return Component.translatable("block.multipage.chest");}
  public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){var data=new SimpleContainerData(2);data.set(1,BarrelConfig.PAGES.get());return new Menu(id,inv,this,data);}
 }
 public static class Menu extends AbstractContainerMenu {
  public final Container storage; public final ContainerData data;
  public Menu(int id,Inventory inv,Container storage,ContainerData data){super(MENU.get(),id);this.storage=storage;this.data=data;addDataSlots(data);storage.startOpen(inv.player);
   for(int i=0;i<117;i++){final int index=i;addSlot(new Slot(storage,i,8+(i%13)*18,24+(i/13)*18){private int actual(){return storage instanceof SimpleContainer?index:data.get(0)*117+index;}@Override public ItemStack getItem(){return storage.getItem(actual());}@Override public void set(ItemStack s){storage.setItem(actual(),s);setChanged();}@Override public ItemStack remove(int count){return storage.removeItem(actual(),count);}@Override public boolean mayPickup(Player p){return true;}});}
   for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,col+row*9+9,44+col*18,202+row*18));
   for(int col=0;col<9;col++)addSlot(new Slot(inv,col,44+col*18,260));
  }
  @Override public boolean clickMenuButton(Player p,int id){if(id>=0&&id<data.get(1)){data.set(0,id);broadcastChanges();return true;}if(id==10 && storage instanceof Storage){InventoryOps.sort(storage,data.get(1)*InventoryOps.PAGE_SIZE);broadcastChanges();return true;}return false;}
  @Override public ItemStack quickMoveStack(Player p,int index){Slot s=slots.get(index);if(!s.hasItem())return ItemStack.EMPTY;ItemStack stack=s.getItem(),copy=stack.copy();boolean moved;if(index<117){moved=moveItemStackTo(stack,117,153,true);}else{moved=moveItemStackTo(stack,0,117,false);if(storage instanceof Storage && !stack.isEmpty())moved|=InventoryOps.moveToOtherPages(storage,stack,data.get(0),data.get(1));}if(!moved)return ItemStack.EMPTY;if(stack.isEmpty())s.set(ItemStack.EMPTY);else s.setChanged();return copy;}
  @Override public boolean stillValid(Player p){return storage.stillValid(p);}
  @Override public void removed(Player p){super.removed(p);storage.stopOpen(p);}
 }
}
