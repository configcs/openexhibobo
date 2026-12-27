package exhibition.gui.console.components;

import client.gui.GuiComponent;
import client.util.ColorUtil;
import client.util.RenderUtil;
import exhibition.Client;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class SourceConsolePanel extends GuiComponent {
   public float defaultX = 100.0F;
   public float defaultY = 100.0F;
   public float offsetX;
   public float offsetY;
   public float dragAnchorX;
   public float dragAnchorY;
   public float panelWidth = 267.0F;
   public float panelHeight = 198.0F;
   public float resizeAnchorX;
   public float resizeAnchorY;
   public boolean dragging;
   public boolean resizing;
   public static final long CLOSE_COOLDOWN_MS = 100L;

   public void applyScissor(float var1, float var2, float var3, float var4) {
      Minecraft var5 = Minecraft.getMinecraft();
      ScaledResolution var6 = new ScaledResolution(var5);
      int var7 = var6.getScaleFactor();
      GL11.glScissor((int)(var1 * (float)var7), (int)(((float)var6.getScaledHeight() - var4) * (float)var7), (int)((var3 - var1) * (float)var7), (int)((var4 - var2) * (float)var7));
   }

   public void mouseClicked(float var1, float var2, int var3) {
      float var5 = this.defaultX + this.offsetX;
      float var6 = this.defaultY + this.offsetY;
      if (var1 >= var5 && var2 >= var6 && var1 <= var5 + this.panelWidth && var2 <= var6 + 12.0F && var3 == 0) {
         this.dragging = true;
         this.dragAnchorX = var1 - this.offsetX;
         this.dragAnchorY = var2 - this.offsetY;
      }

      if (var1 >= var5 + this.panelWidth - 4.0F - 5.0F && var2 >= var6 + 5.0F && var1 <= var5 + this.panelWidth - 4.0F && var2 <= var6 + 10.0F && var3 == 0) {
         this.dragging = false;
         Minecraft.getMinecraft().displayGuiScreen((GuiScreen)null);
      }

      if (var1 >= var5 + this.panelWidth - 5.0F && var2 >= var6 + this.panelHeight - 5.0F && var1 <= var5 + this.panelWidth && var2 <= var6 + this.panelHeight && var3 == 0) {
         this.resizing = true;
         this.resizeAnchorX = var1 - this.panelWidth;
         this.resizeAnchorY = var2 - this.panelHeight;
      }

      Iterator var7 = this.getChildren().iterator();
      if (var7.hasNext()) {
         GuiComponent var8 = (GuiComponent)var7.next();
         var8.mouseClicked(var1, var2, var3);
      }

   }

   public void mouseReleased(float var1, float var2, int var3) {
      if (var3 == 0 && this.dragging || this.resizing) {
         this.dragging = false;
         this.resizing = false;
      }

      Iterator var5 = this.getChildren().iterator();
      if (var5.hasNext()) {
         GuiComponent var6 = (GuiComponent)var5.next();
         var6.mouseReleased(var1, var2, var3);
      }

   }

   public void render(float var1, float var2) {
      float var4 = this.defaultX + this.offsetX;
      float var5 = this.defaultY + this.offsetY;
      RenderUtil.drawRoundedOutlineUniform((double)var4, (double)var5, (double)(var4 + this.panelWidth), (double)(var5 + this.panelHeight), (double)3.0F, ColorUtil.grayscale(162));
      RenderUtil.drawRectImmediate((double)(var4 + 4.0F), (double)(var5 + 13.0F), (double)(var4 + this.panelWidth - 4.0F), (double)(var5 + this.panelHeight - 3.0F), ColorUtil.grayscale(62));
      if (!Client.getSourceConsoleGUI().consoleLog.getLogs().isEmpty()) {
         GlStateManager.pushMatrix();
         this.applyScissor(var4 + 8.0F, var5 + 20.0F, var4 + this.panelWidth - 4.0F - 11.5F, var5 + this.panelHeight - 19.5F);
         GL11.glEnable(3089);
         float var6 = 0.0F;
         float var7 = (this.panelHeight - 20.0F) / 6.0F - 3.5F;
         if (Client.getSourceConsoleGUI().consoleLog.getLogs().size() > (int)var7) {
            var6 = ((float)Client.getSourceConsoleGUI().consoleLog.getLogs().size() - var7) * -6.0F;
         }

         Iterator var8 = Client.getSourceConsoleGUI().consoleLog.getLogs().iterator();
         if (var8.hasNext()) {
            String var9 = (String)var8.next();
            Client.tTFFontRenderer_8.drawString(var9, (double)(var4 + 9.0F), (double)(var5 + 23.0F + var6), -1);
            var6 += 6.0F;
         }

         GL11.glDisable(3089);
         GlStateManager.popMatrix();
      }

      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 8.0F), (double)(var5 + 19.0F), (double)(var4 + this.panelWidth - 8.0F) - (double)7.5F, (double)(var5 + this.panelHeight - 20.0F) + (double)0.5F, ColorUtil.grayscale(33));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 9.0F), (double)(var5 + 23.0F), (double)(var4 + this.panelWidth - 8.0F - 7.0F), (double)(var5 + this.panelHeight - 24.0F), ColorUtil.grayscale(60));
      RenderUtil.drawBorderedRect((double)(var4 + this.panelWidth) - (double)8.5F, (double)(var5 + 19.0F), (double)(var4 + this.panelWidth - 8.0F - 7.0F), (double)var5 + (double)26.5F, (double)0.5F, ColorUtil.grayscale(47), ColorUtil.grayscale(38));
      RenderUtil.drawBorderedRect((double)(var4 + this.panelWidth) - (double)8.5F, (double)(var5 + this.panelHeight - 20.0F - 7.0F), (double)(var4 + this.panelWidth - 8.0F - 7.0F), (double)(var5 + this.panelHeight - 20.0F), (double)0.5F, ColorUtil.grayscale(47), ColorUtil.grayscale(38));
      GlStateManager.pushMatrix();
      GlStateManager.translate((double)(var4 + this.panelWidth - 8.0F - 5.0F), (double)var5 + (double)22.5F, (double)0.0F);
      GlStateManager.rotate(270.0F, 0.0F, 0.0F, 90.0F);
      RenderUtil.drawRectImmediate((double)-1.0F, (double)-0.5F, (double)-0.5F, (double)3.0F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)-0.5F, (double)0.0F, (double)0.0F, (double)2.5F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.5F, (double)0.5F, (double)2.0F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)0.5F, (double)1.0F, (double)1.0F, (double)1.5F, ColorUtil.grayscale(111));
      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      GlStateManager.translate((double)(var4 + this.panelWidth - 8.0F) - (double)2.5F, (double)(var5 + this.panelHeight) - (double)23.5F, (double)0.0F);
      GlStateManager.rotate(90.0F, 0.0F, 0.0F, 90.0F);
      RenderUtil.drawRectImmediate((double)-1.0F, (double)-0.5F, (double)-0.5F, (double)3.0F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)-0.5F, (double)0.0F, (double)0.0F, (double)2.5F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.5F, (double)0.5F, (double)2.0F, ColorUtil.grayscale(111));
      RenderUtil.drawRectImmediate((double)0.5F, (double)1.0F, (double)1.0F, (double)1.5F, ColorUtil.grayscale(111));
      GlStateManager.popMatrix();
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + 19.0F), (double)(var4 + this.panelWidth - 8.0F), (double)var5 + (double)19.5F, ColorUtil.grayscale(0, 65));
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + 19.0F), (double)var4 + (double)8.5F, (double)(var5 + this.panelHeight - 20.0F), ColorUtil.grayscale(0, 65));
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + this.panelHeight - 20.0F), (double)(var4 + this.panelWidth - 8.0F), (double)(var5 + this.panelHeight - 20.0F) + (double)0.5F, ColorUtil.grayscale(255, 140));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth) - (double)8.5F, (double)(var5 + 19.0F), (double)(var4 + this.panelWidth - 8.0F), (double)(var5 + this.panelHeight - 20.0F) + (double)0.5F, ColorUtil.grayscale(255, 140));
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + this.panelHeight) - (double)15.5F, (double)(var4 + this.panelWidth - 8.0F) - (double)40.5F, (double)(var5 + this.panelHeight - 15.0F), ColorUtil.grayscale(0, 65));
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + this.panelHeight) - (double)15.5F, (double)var4 + (double)8.5F, (double)(var5 + this.panelHeight - 7.0F), ColorUtil.grayscale(0, 65));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 8.0F - 41.0F), (double)(var5 + this.panelHeight) - (double)15.5F, (double)(var4 + this.panelWidth - 8.0F) - (double)40.5F, (double)(var5 + this.panelHeight - 7.0F), ColorUtil.grayscale(255, 140));
      RenderUtil.drawRectImmediate((double)(var4 + 8.0F), (double)(var5 + this.panelHeight) - (double)7.5F, (double)(var4 + this.panelWidth - 8.0F) - (double)40.5F, (double)(var5 + this.panelHeight - 7.0F), ColorUtil.grayscale(255, 140));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 8.0F - 40.5F + 3.0F), (double)(var5 + this.panelHeight) - (double)15.5F, (double)(var4 + this.panelWidth - 8.0F - 40.5F + 3.0F + 32.0F), (double)(var5 + this.panelHeight - 16.0F + 9.0F), ColorUtil.grayscale(8));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 8.0F - 40.5F) + (double)3.5F, (double)(var5 + this.panelHeight - 15.0F), (double)(var4 + this.panelWidth - 8.0F - 40.5F + 3.0F + 32.0F) - (double)0.5F, (double)(var5 + this.panelHeight - 16.0F + 9.0F) - (double)0.5F, ColorUtil.grayscale(181));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 8.0F - 40.5F + 4.0F), (double)(var5 + this.panelHeight) - (double)14.5F, (double)(var4 + this.panelWidth - 8.0F - 40.5F + 3.0F) + (double)31.5F, (double)(var5 + this.panelHeight - 16.0F) + (double)8.5F, ColorUtil.grayscale(62));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F - 1.0F), (double)var5 + (double)8.5F, (double)(var4 + this.panelWidth - 4.0F), (double)var5 + (double)9.5F, ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F) - (double)1.5F, (double)(var5 + 8.0F), (double)(var4 + this.panelWidth - 4.0F) - (double)0.5F, (double)(var5 + 9.0F), ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F) - (double)1.5F, (double)(var5 + 7.0F), (double)(var4 + this.panelWidth - 4.0F) - (double)0.5F, (double)(var5 + 6.0F), ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F - 1.0F), (double)var5 + (double)5.5F, (double)(var4 + this.panelWidth - 4.0F), (double)var5 + (double)6.5F, ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F - 4.0F), (double)var5 + (double)8.5F, (double)(var4 + this.panelWidth - 4.0F - 3.0F), (double)var5 + (double)9.5F, ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F) - (double)3.5F, (double)(var5 + 8.0F), (double)(var4 + this.panelWidth - 4.0F) - (double)2.5F, (double)(var5 + 9.0F), ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F) - (double)3.5F, (double)(var5 + 7.0F), (double)(var4 + this.panelWidth - 4.0F) - (double)2.5F, (double)(var5 + 6.0F), ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F - 4.0F), (double)var5 + (double)5.5F, (double)(var4 + this.panelWidth - 4.0F - 3.0F), (double)var5 + (double)6.5F, ColorUtil.grayscale(201));
      RenderUtil.drawRectImmediate((double)(var4 + this.panelWidth - 4.0F - 3.0F), (double)var5 + (double)6.5F, (double)(var4 + this.panelWidth - 4.0F - 1.0F), (double)var5 + (double)8.5F, ColorUtil.grayscale(201));
      Client.tTFFontRenderer_8.drawString("Submit", (double)(var4 + this.panelWidth - 8.0F - 40.5F + 6.0F), (double)(var5 + this.panelHeight - 12.0F), -1);
      Client.tTFFontRenderer_8.drawString("§lConsole", (double)(var4 + 8.0F), (double)(var5 + 7.0F), -1);
      if (this.dragging) {
         this.offsetX = var1 - this.dragAnchorX;
         this.offsetY = var2 - this.dragAnchorY;
      }

      if (this.resizing) {
         this.panelWidth = var1 - this.resizeAnchorX;
         this.panelHeight = var2 - this.resizeAnchorY;
         if (this.panelWidth < 70.0F) {
            this.panelWidth = 70.0F;
         }

         if (this.panelHeight < 55.0F) {
            this.panelHeight = 55.0F;
         }
      }

      Iterator var11 = this.getChildren().iterator();
      if (var11.hasNext()) {
         GuiComponent var12 = (GuiComponent)var11.next();
         var12.render(var1, var2);
      }

   }

   public void keyTyped(int var1) {
      if (Client.getSourceConsoleGUI().timer.matches(CLOSE_COOLDOWN_MS) && var1 == 41) {
         this.dragging = false;
         Minecraft.getMinecraft().displayGuiScreen((GuiScreen)null);
      } else {
         Iterator var3 = this.getChildren().iterator();
         if (var3.hasNext()) {
            GuiComponent var4 = (GuiComponent)var3.next();
            var4.keyTyped(var1);
         }

      }
   }
}
