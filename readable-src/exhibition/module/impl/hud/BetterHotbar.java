package exhibition.module.impl.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render2DLastEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

public class BetterHotbar extends Module {
   public BetterHotbar(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render2DLastEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render2DLastEvent) {
         Render2DLastEvent var3 = (Render2DLastEvent)var1.getEvent();
         GlStateManager.pushMatrix();
         ScaledResolution var4 = var3.getScaledResolution();
         double var5 = var4.getScaledWidth_double() / (double)2.0F;
         double var7 = var4.getScaledHeight_double();
         GlStateManager.translate((double)0.0F, (double)-5.0F, (double)0.0F);
         RenderUtil.drawBorderedRect(var5 - (double)90.5F, var7 - (double)80.0F, var5 + (double)90.5F, var7 - (double)20.0F, (double)0.5F, ColorUtil.grayscale(0, 50), ColorUtil.grayscale(0));
         RenderUtil.drawRectImmediate(var5 - (double)90.5F, var7 - (double)60.0F, var5 + (double)90.5F, var7 - (double)60.5F, ColorUtil.grayscale(0));
         RenderUtil.drawRectImmediate(var5 - (double)90.5F, var7 - (double)40.0F, var5 + (double)90.5F, var7 - (double)40.5F, ColorUtil.grayscale(0));

         for(int var9 = 0; var9 < 8; ++var9) {
            int var10 = 20 + var9 * 20;
            RenderUtil.drawRectImmediate(var5 - (double)90.5F + (double)var10, var7 - (double)80.0F, var5 - (double)90.5F + (double)var10 + (double)0.5F, var7 - (double)20.0F, ColorUtil.grayscale(0));
         }

         GlStateManager.translate(0.0F, 20.0F, 0.0F);
         RenderUtil.drawBorderedRect(var5 - (double)90.5F - (double)40.0F, var7 - (double)100.0F, var5 - (double)90.5F - (double)19.5F, var7 - (double)60.0F, (double)0.5F, ColorUtil.grayscale(0, 50), ColorUtil.grayscale(0));
         RenderUtil.drawRectImmediate(var5 - (double)90.5F - (double)40.0F, var7 - (double)100.0F + (double)20.0F, var5 - (double)90.5F - (double)20.0F, var7 - (double)100.0F + (double)20.0F - (double)0.5F, ColorUtil.grayscale(0));
         RenderUtil.drawBorderedRect(var5 + (double)90.5F + (double)19.5F, var7 - (double)100.0F, var5 + (double)90.5F + (double)40.0F, var7 - (double)60.0F, (double)0.5F, ColorUtil.grayscale(0, 50), ColorUtil.grayscale(0));
         RenderUtil.drawRectImmediate(var5 + (double)90.5F + (double)20.0F, var7 - (double)100.0F + (double)20.0F, var5 + (double)90.5F + (double)40.0F, var7 - (double)100.0F + (double)20.0F - (double)0.5F, ColorUtil.grayscale(0));
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         RenderHelper.enableGUIStandardItemLighting();

         for(int var17 = 5; var17 < 9; ++var17) {
            if (mc.thePlayer.inventoryContainer.getSlot(var17).getHasStack()) {
               int var19 = var17 - 5;
               ItemStack var11 = mc.thePlayer.inventoryContainer.getSlot(var17).getStack();
               if (var11 != null) {
                  float var12 = (float)var11.animationsToGo - mc.timer.renderPartialTicks;
                  int var13 = (int)(var5 + (var17 >= 7 ? (double)110.0F : (double)-130.5F) + (double)2.5F);
                  int var14 = (int)(var7 - (double)100.0F + (double)2.0F + (double)(var19 % 2 * 20));
                  if (var12 > 0.0F) {
                     GlStateManager.pushMatrix();
                     float var15 = 1.0F + var12 / 5.0F;
                     GlStateManager.translate((float)(var13 + 8), (float)(var14 + 12), 0.0F);
                     GlStateManager.scale(1.0F / var15, (var15 + 1.0F) / 2.0F, 1.0F);
                     GlStateManager.translate((float)(-(var13 + 8)), (float)(-(var14 + 12)), 0.0F);
                  }

                  mc.getRenderItem().renderItemAndEffectIntoGUI(var11, var13, var14);
                  if (var12 > 0.0F) {
                     GlStateManager.popMatrix();
                  }

                  mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var11, var13, var14);
               }
            }
         }

         GlStateManager.translate(0.0F, -20.0F, 0.0F);

         for(int var18 = 9; var18 < 36; ++var18) {
            if (mc.thePlayer.inventoryContainer.getSlot(var18).getHasStack()) {
               int var20 = var18 - 9;
               ItemStack var21 = mc.thePlayer.inventoryContainer.getSlot(var18).getStack();
               if (var21 != null) {
                  int var22 = var20 / 9;
                  float var23 = (float)var21.animationsToGo - mc.timer.renderPartialTicks;
                  int var24 = (int)(var5 - (double)88.0F + (double)(var20 % 9 * 20));
                  int var25 = (int)(var7 - (double)78.0F + (double)(var22 % 9 * 20));
                  if (var23 > 0.0F) {
                     GlStateManager.pushMatrix();
                     float var16 = 1.0F + var23 / 5.0F;
                     GlStateManager.translate((float)(var24 + 8), (float)(var25 + 12), 0.0F);
                     GlStateManager.scale(1.0F / var16, (var16 + 1.0F) / 2.0F, 1.0F);
                     GlStateManager.translate((float)(-(var24 + 8)), (float)(-(var25 + 12)), 0.0F);
                  }

                  mc.getRenderItem().renderItemAndEffectIntoGUI(var21, var24, var25);
                  if (var23 > 0.0F) {
                     GlStateManager.popMatrix();
                  }

                  mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var21, var24, var25);
               }
            }
         }

         GlStateManager.translate((double)0.0F, (double)5.0F, (double)0.0F);
         RenderHelper.disableStandardItemLighting();
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
      }

   }
}
