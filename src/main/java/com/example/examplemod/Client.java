package com.example.examplemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid=MultiPage.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public class Client {
 @SubscribeEvent public static void screens(RegisterMenuScreensEvent e){e.register(MultiPage.MENU.get(),Screen::new);}
 public static class Screen extends AbstractContainerScreen<MultiPage.Menu>{
  private int scroll;
  private final Button[] pageButtons=new Button[10];
  public Screen(MultiPage.Menu m,Inventory i,Component title){super(m,i,title);imageWidth=250;imageHeight=282;inventoryLabelY=190;inventoryLabelX=44;}
  @Override protected void init(){super.init();topPos=Math.max(0,topPos);scroll=Math.min(scroll,Math.max(0,imageHeight-height));for(int n=0;n<10;n++){final int page=n;pageButtons[n]=addRenderableWidget(Button.builder(Component.literal(Integer.toString(n+1)),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,page)).bounds(leftPos+7+n*24,topPos+2,23,20).build());}addRenderableWidget(Button.builder(Component.translatable("gui.multipage.sort"),b->minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10)).bounds(leftPos+172,topPos+188,70,14).build());}
  @Override protected void renderBg(GuiGraphics g,float f,int x,int y){g.fill(leftPos,topPos,leftPos+imageWidth,topPos+imageHeight,0xffc6c6c6);g.fill(leftPos+3,topPos+22,leftPos+247,topPos+188,0xff555555);for(int i=0;i<117;i++)slot(g,leftPos+8+(i%13)*18,topPos+24+(i/13)*18);for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,leftPos+44+c*18,topPos+202+r*18);for(int c=0;c<9;c++)slot(g,leftPos+44+c*18,topPos+260);}
  private void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff373737);g.fill(x,y,x+16,y+16,0xff8b8b8b);}
  @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,Component.translatable("container.inventory"),44,190,0x404040,false);}
  @Override public void render(GuiGraphics g,int x,int y,float f){for(int i=0;i<pageButtons.length;i++)pageButtons[i].visible=i<menu.data.get(1);g.pose().pushPose();g.pose().translate(0,-scroll,0);super.render(g,x,y+scroll,f);renderTooltip(g,x,y+scroll);g.pose().popPose();}
  @Override public boolean mouseClicked(double x,double y,int button){return super.mouseClicked(x,y+scroll,button);}
  @Override public boolean mouseReleased(double x,double y,int button){return super.mouseReleased(x,y+scroll,button);}
  @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){return super.mouseDragged(x,y+scroll,button,dx,dy);}
  @Override public boolean mouseScrolled(double x,double y,double dx,double dy){int max=Math.max(0,imageHeight-height);if(max>0&&dy!=0){scroll=Math.max(0,Math.min(max,scroll-(int)Math.signum(dy)*24));return true;}return super.mouseScrolled(x,y+scroll,dx,dy);}
 }
}
