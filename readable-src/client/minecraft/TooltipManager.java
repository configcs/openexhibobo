package client.minecraft;

import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class TooltipManager {
   public final GuiScreen screen;
   public final TooltipProvider tooltipProvider;
   public int lastMouseX = 0;
   public int lastMouseY = 0;
   public long lastMoveTime = 0L;
   public static final String ELLIPSIS = " ...";

   public TooltipManager(GuiScreen var1, TooltipProvider var2) {
      this.screen = var1;
      this.tooltipProvider = var2;
   }

   public void drawTooltip(int var1, int var2, List var3) {
      if (Math.abs(var1 - this.lastMouseX) <= 5 && Math.abs(var2 - this.lastMouseY) <= 5) {
         short var5 = 700;
         if (System.currentTimeMillis() >= this.lastMoveTime + (long)var5) {
            GuiButton var6 = TooltipGuiScreen.computeGuiButton(var1, var2, var3);
            if (var6 != null) {
               Rectangle var7 = this.tooltipProvider.computeRectangle(this.screen, var1, var2);
               String[] var8 = this.tooltipProvider.computeTextArray(var6, var7.width);
               if (var8 != null) {
                  if (var8.length > 8) {
                     var8 = (String[])Arrays.copyOf(var8, 8);
                     var8[var8.length - 1] = var8[var8.length - 1] + " ...";
                  }

                  if (this.tooltipProvider.isBorderEnabled()) {
                     int var9 = -528449408;
                     this.drawBorder(var7.x, var7.y, var7.x + var7.width, var7.y + var7.height, var9);
                  }

                  Gui.H((float)var7.x, (float)var7.y, (float)(var7.x + var7.width), (float)(var7.y + var7.height), -536870912);

                  for(int var13 = 0; var13 < var8.length; ++var13) {
                     String var10 = var8[var13];
                     int var11 = 14540253;
                     if (var10.endsWith("!")) {
                        var11 = 16719904;
                     }

                     FontRenderer var12 = Minecraft.getMinecraft().fontRendererObj;
                     var12.drawStringWithShadow(var10, (double)((float)(var7.x + 5)), (double)((float)(var7.y + 5 + var13 * 11)), var11);
                  }
               }
            }
         }
      } else {
         this.lastMouseX = var1;
         this.lastMouseY = var2;
         this.lastMoveTime = System.currentTimeMillis();
      }

   }

   public void drawBorder(int var1, int var2, int var3, int var4, int var5) {
      Gui.H((float)var1, (float)(var2 - 1), (float)var3, (float)var2, var5);
      Gui.H((float)var1, (float)var4, (float)var3, (float)(var4 + 1), var5);
      Gui.H((float)(var1 - 1), (float)var2, (float)var1, (float)var4, var5);
      Gui.H((float)var3, (float)var2, (float)(var3 + 1), (float)var4, var5);
   }
}
