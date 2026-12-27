package client.gui.altmanager;

import client.util.ColorUtil;
import client.util.FontManager;
import client.util.RenderUtil;
import client.util.SmoothTransition;
import exhibition.Client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

public class AccountButton extends GuiButton {
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public static final String ACCOUNTS = "Accounts";

   public AccountButton(int var1, int var2, int var3, int var4, int var5, String var6) {
      super(var1, var2, var3, var4, var5, var6);
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         this.hovered = var2 >= this.xPosition && var3 >= this.yPosition - 2 && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         GlStateManager.pushMatrix();
         this.mouseDragged(var1, var2, var3);
         int var5 = this.enabled ? -1 : ColorUtil.grayscale(100);
         GlStateManager.pushMatrix();
         float var6 = (float)(this.xPosition + this.width / 2);
         GlStateManager.translate(var6, (float)this.yPosition, 1.0F);
         RenderUtil.drawRectImmediate(-0.3 - (double)(this.width / 2), -1.3, (double)(this.width / 2) + 0.3, (double)this.height + 1.3, ColorUtil.grayscale(0));
         RenderUtil.drawVerticalGradient((double)(-this.width / 2), (double)-1.0F, (double)(this.width / 2), (double)this.height + 0.8, ColorUtil.grayscale(35), ColorUtil.grayscale(26));
         RenderUtil.drawBorderedRect((double)(-this.width / 2), (double)-1.0F, (double)(this.width / 2), (double)this.height + 0.8, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(this.hovered ? (this.enabled ? 80 : 30) : 50));
         Client.ensureFontsInitialized();
         FontManager var7 = Client.fontManager;
         String var8 = this.displayString;
         if (var7 != null) {
            if (var8.equals("Accounts") && var7.getTTFFontRenderer_2() == var7.getTTFFontRenderer()) {
               var7.drawStringWithShadow("A", (double)(-(var7.getStringWidth(this.displayString) / 2.0F) + 0.5F), (double)((float)(this.height / 2) - var7.getStringHeight(this.displayString) / 2.0F), var5);
               var8 = var8.substring(1, var8.length());
               var7.drawStringWithShadow(var8, (double)(-(var7.getStringWidth(this.displayString) / 2.0F) + 3.5F), (double)((float)(this.height / 2) - var7.getStringHeight(this.displayString) / 2.0F), var5);
            }

            var7.drawStringWithShadow(var8, (double)(-(var7.getStringWidth(this.displayString) / 2.0F)), (double)((float)(this.height / 2) - var7.getStringHeight(this.displayString) / 2.0F), var5);
         }

         float var9 = (float)var1.fontRendererObj.getStringWidthCached(var8);
         float var10 = -(var9 / 2.0F);
         float var11 = (float)this.height / 2.0F - (float)var1.fontRendererObj.FONT_HEIGHT / 2.0F;
         var1.fontRendererObj.drawStringWithShadow(var8, (double)var10, (double)var11, var5);
         GlStateManager.popMatrix();
         GlStateManager.popMatrix();
      }

   }
}
