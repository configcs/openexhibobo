package exhibition.gui.screen;

import client.gui.altmanager.AccountButton;
import client.network.ForumContentFetcher;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiChangelog extends PanoramaScreen {
   public int scrollOffset;
   public boolean draggingScrollbar;
   public String[] textArray = new String[]{"Loading Changelog"};
   public boolean transitionInitialized;
   public static final ResourceLocation resource = new ResourceLocation("textures/logo.png");
   public boolean reachedBottom = false;
   public SmoothTransition smoothTransition;
   public boolean firstDraw = true;

   public void initGui() {
      super.initGui();

      try {
         this.textArray = ForumContentFetcher.getTextArray();
      } catch (Exception var2) {
         var2.printStackTrace();
         this.textArray = new String[]{"Failed to load changelog"};
      }

      this.buttonList.add(new AccountButton(0, this.width / 2 - 100, this.height - 20, 200, 12, "Okay"));
      if (!this.transitionInitialized) {
         this.smoothTransition = new SmoothTransition(300.0F);
         this.transitionInitialized = true;
         ((GuiButton)this.buttonList.get(0)).enabled = this.reachedBottom;
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      if (this.firstDraw) {
         this.smoothTransition.setAmount(300.0F);
         this.smoothTransition.update(300.0F, 0);
         this.firstDraw = false;
      }

      this.renderPanorama(var1, var2, var3);
      GlStateManager.pushMatrix();
      String var10000 = Client.latestVersion.substring(0, 2);
      String var10001 = Client.latestVersion.substring(2, 4);
      String var19 = Client.latestVersion.substring(4, 6);
      String var20 = var10001;
      String var21 = var10000;
      String var5 = "Changelog §a" + var21 + "/" + var20 + "/20" + var19;
      GlStateManager.translate((float)this.width / 2.0F - (float)this.mc.fontRendererObj.getStringWidthCached(var5), 10.0F, 0.0F);
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      this.mc.fontRendererObj.drawStringWithShadow(var5, (double)0.0F, (double)0.0F, -1);
      GlStateManager.popMatrix();
      RenderUtil.drawBorderedRect((double)50.0F, (double)33.0F, (double)(this.width - 50), (double)(this.height - 51), (double)1.0F, ColorUtil.grayscale(60, 100), ColorUtil.grayscale(0, 100));
      GL11.glPushMatrix();
      this.applyScissor(0.0F, 33.0F, (float)this.width, (float)(this.height - 50));
      GL11.glEnable(3089);
      int var6 = (34 + this.height - 51) / 12 - 7;
      float var7 = (float)this.textArray.length * 12.0F;
      int var8 = var7 > (float)(var6 * 12) ? this.textArray.length * 12 - var6 * 12 : 0;
      if (Mouse.hasWheel()) {
         label118: {
            int var9 = Mouse.getDWheel();
            if (var9 < 0 && this.scrollOffset < var8) {
               this.scrollOffset += 12;
               if (this.scrollOffset >= 0) {
                  break label118;
               }

               this.scrollOffset = 0;
            }

            if (var9 > 0) {
               this.scrollOffset -= 12;
               if (this.scrollOffset < 0) {
                  this.scrollOffset = 0;
               }
            }
         }
      }

      float var22 = (float)(this.height - 51 - 34);
      if (var7 > (float)(var6 * 12)) {
         float var10 = (float)this.scrollOffset / 12.0F;
         boolean var11 = (double)var1 >= (double)this.width - (double)50.5F && (double)var1 <= (double)this.width - (double)45.5F && var2 >= 34 && var2 <= this.height - 51;
         RenderUtil.drawBorderedRect((double)(this.width - 50), (double)33.0F, (double)(this.width - 46), (double)(this.height - 51), (double)0.5F, ColorUtil.grayscale(60, 100), ColorUtil.grayscale(0, 100));
         float var12 = var22 * ((float)(var6 * 12) / var7);
         float var13 = var22 * (var10 / (float)this.textArray.length);
         float var14 = 34.0F + var13;
         if (this.draggingScrollbar && !Mouse.isButtonDown(0)) {
            this.draggingScrollbar = false;
         }

         if (var11 && Mouse.isButtonDown(0)) {
            this.draggingScrollbar = true;
         }

         if (this.draggingScrollbar) {
            float var15 = ((float)(var2 - 34) - var12 / 2.0F) / var22;
            this.scrollOffset = (int)(var7 * var15) / 12 * 12;
         }

         boolean var34 = var1 >= this.width - 49 && var1 <= this.width - 47 && (float)var2 >= var14 && (float)var2 <= var14 + var12;
         RenderUtil.drawRectImmediate((double)(this.width - 49), (double)var14, (double)(this.width - 47), (double)(var14 + var12 - 1.0F), this.draggingScrollbar ? -1 : (var34 ? ColorUtil.grayscale(255, 175) : ColorUtil.grayscale(255, 125)));
      }

      if (Keyboard.isKeyDown(200)) {
         this.scrollOffset -= 12;
      }

      if (Keyboard.isKeyDown(208) && this.scrollOffset < var8) {
         this.scrollOffset += 12;
      }

      if (this.scrollOffset <= 0) {
         this.scrollOffset = 0;
      }

      if (this.scrollOffset >= var8) {
         this.scrollOffset = var8;
         this.reachedBottom = true;
         ((GuiButton)this.buttonList.get(0)).enabled = true;
      }

      int var23 = 35 - this.scrollOffset;
      String[] var25 = this.textArray;
      int var27 = var25.length;
      int var29 = 0;
      if (var29 < var27) {
         String var32 = var25[var29];
         String var35 = var32.trim();
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         this.mc.fontRendererObj.drawStringWithShadow(var35, 53.0F, (float)var23, ColorUtil.grayscale(255));
         ScissorUtil.applyDepthFunc(513);
         this.mc.fontRendererObj.drawStringWithShadow(var35, 52.0F, (float)var23, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 54.0F, (float)var23, ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 53.0F, (float)(var23 + 1), ColorUtil.grayscale(5, 175));
         this.mc.fontRendererObj.drawStringWithShadow(var35, 53.0F, (float)(var23 - 1), ColorUtil.grayscale(5, 175));
         ScissorUtil.endScissor();
         if (var35.startsWith(">")) {
            var35 = "§6" + var35;
         }

         if (var35.startsWith("?")) {
            var35 = "§9" + var35;
         }

         if (var35.startsWith("+")) {
            var35 = "§a" + var35;
         }

         if (var35.startsWith("-")) {
            var35 = "§c" + var35;
         }

         this.mc.fontRendererObj.drawStringWithShadow(var35, 53.0F, (float)var23, ColorUtil.grayscale(255, 175));
         var23 += 12;
         ++var29;
      }

      GL11.glDisable(3089);
      GL11.glPopMatrix();
      super.drawScreen(var1, var2, var3);
      ScaledResolution var26 = new ScaledResolution(this.mc);
      var27 = 256;
      var29 = 256;
      float var33 = (255.0F - MathHelper.clamp_float(this.smoothTransition.getIntValue(), 0.0F, 255.0F)) / 255.0F;
      float var36 = 1.0F - var33 * var33;
      int var16 = (int)(255.0F * var36);
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(((float)var26.getScaledWidth() - (float)var27 * var36) / 2.0F), (double)(((float)var26.getScaledHeight() - (float)var29 * var36) / 2.0F), (double)(((float)var26.getScaledWidth() + (float)var27 * var36) / 2.0F), (double)(((float)var26.getScaledHeight() + (float)var29 * var36) / 2.0F), -1);
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      ScissorUtil.applyDepthFunc(513);
      GlStateManager.color(2.0F, 2.0F, 1.0F, (float)var16 / 255.0F);
      this.mc.getTextureManager().bindTexture(resource);
      Tessellator var17 = Tessellator.getInstance();
      WorldRenderer var18 = var17.getWorldRenderer();
      var18.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var18.pos((double)0.0F, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var16).w();
      var18.pos((double)this.mc.displayWidth, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var16).w();
      var18.pos((double)this.mc.displayWidth, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var16).w();
      var18.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var16).w();
      var17.draw();
      ScissorUtil.endScissor();
      GlStateManager.color(1.0F, 1.0F, 1.0F, (float)var16 / 255.0F);
      GlStateManager.translate((float)(-var27) / 2.0F * var36, (float)(-var29) / 2.0F * var36, 0.0F);
      GlStateManager.translate((float)var26.getScaledWidth() / 2.0F, (float)var26.getScaledHeight() / 2.0F, 0.0F);
      GlStateManager.scale(var36, var36, 0.0F);
      this.mc.b(0.0F, 0.0F, 0, 0, var27, var29, 255, 255, 255, var16);
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.0F);
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
      this.smoothTransition.update(0.0F, 5);
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.id == 0 && var1.enabled) {
         this.mc.displayGuiScreen(new GuiLoginMenu(false));
      }

   }

   public void applyScissor(float var1, float var2, float var3, float var4) {
      ScaledResolution var5 = new ScaledResolution(this.mc);
      int var6 = var5.getScaleFactor();
      GL11.glScissor((int)(var1 * (float)var6), (int)(((float)var5.getScaledHeight() - var4) * (float)var6), (int)((var3 - var1) * (float)var6), (int)((var4 - var2) * (float)var6));
   }

   public void keyTyped(char var1, int var2) {
   }
}
