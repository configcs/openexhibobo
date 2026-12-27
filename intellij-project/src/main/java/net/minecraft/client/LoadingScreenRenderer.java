package net.minecraft.client;

import client.minecraft.LoadingScreenBackground;
import client.minecraft.Reflector;
import client.minecraft.optifine.CustomLoadingScreenManager;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MinecraftError;

public class LoadingScreenRenderer implements IProgressUpdate {
   public String message = "";
   public Minecraft mc;
   public String currentlyDisplayedText = "";
   public long systemTime = Minecraft.getSystemTime();
   public boolean loadingSuccess;
   public ScaledResolution scaledResolution;
   public Framebuffer framebuffer;
   public static final long d = 100L;

   public LoadingScreenRenderer(Minecraft var1) {
      this.mc = var1;
      this.scaledResolution = new ScaledResolution(var1);
      this.framebuffer = new Framebuffer(var1.displayWidth, var1.displayHeight, false);
      this.framebuffer.setFramebufferFilter(9728);
   }

   public void resetProgressAndMessage(String var1) {
      this.loadingSuccess = false;
      this.displayString(var1);
   }

   public void displaySavingString(String var1) {
      this.loadingSuccess = true;
      this.displayString(var1);
   }

   public void displayString(String var1) {
      this.currentlyDisplayedText = var1;
      if (!this.mc.running) {
         if (!this.loadingSuccess) {
            throw new MinecraftError();
         }
      } else {
         GlStateManager.clear(256);
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         if (OpenGlHelper.isFramebufferEnabled()) {
            int var3 = this.scaledResolution.getScaleFactor();
            GlStateManager.ortho((double)0.0F, (double)(this.scaledResolution.getScaledWidth() * var3), (double)(this.scaledResolution.getScaledHeight() * var3), (double)0.0F, (double)100.0F, (double)300.0F);
         } else {
            ScaledResolution var4 = new ScaledResolution(this.mc);
            GlStateManager.ortho((double)0.0F, var4.getScaledWidth_double(), var4.getScaledHeight_double(), (double)0.0F, (double)100.0F, (double)300.0F);
         }

         GlStateManager.matrixMode(5888);
         GlStateManager.loadIdentity();
         GlStateManager.translate(0.0F, 0.0F, -200.0F);
      }

   }

   public void displayLoadingString(String var1) {
      if (!this.mc.running) {
         if (!this.loadingSuccess) {
            throw new MinecraftError();
         }
      } else {
         this.systemTime = 0L;
         this.message = var1;
         this.setLoadingProgress(-1);
         this.systemTime = 0L;
      }

   }

   public void setLoadingProgress(int var1) {
      if (!this.mc.running) {
         if (!this.loadingSuccess) {
            throw new MinecraftError();
         }
      } else {
         long var3 = Minecraft.getSystemTime();
         if (var3 - this.systemTime >= d) {
            this.systemTime = var3;
            ScaledResolution var5 = new ScaledResolution(this.mc);
            int var6 = var5.getScaleFactor();
            int var7 = var5.getScaledWidth();
            int var8 = var5.getScaledHeight();
            if (OpenGlHelper.isFramebufferEnabled()) {
               this.framebuffer.framebufferClear();
            } else {
               GlStateManager.clear(256);
            }

            this.framebuffer.bindFramebuffer(false);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.ortho((double)0.0F, var5.getScaledWidth_double(), var5.getScaledHeight_double(), (double)0.0F, (double)100.0F, (double)300.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -200.0F);
            if (!OpenGlHelper.isFramebufferEnabled()) {
               GlStateManager.clear(16640);
            }

            boolean var9 = true;
            if (Reflector.reflectorMethod_8.exists()) {
               Object var10 = Reflector.invokeStaticObject(Reflector.reflectorMethod_7, new Object[0]);
               if (var10 != null) {
                  var9 = !Reflector.invokeBoolean(var10, Reflector.reflectorMethod_8, new Object[]{var5});
               }
            }

            if (var9) {
               Tessellator var18 = Tessellator.getInstance();
               WorldRenderer var11 = var18.getWorldRenderer();
               LoadingScreenBackground var12 = CustomLoadingScreenManager.getLoadingScreenBackground();
               if (var12 != null) {
                  var12.renderBackground(var5.getScaledWidth(), var5.getScaledHeight());
               } else {
                  this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
                  float var13 = 32.0F;
                  var11.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                  var11.pos((double)0.0F, (double)var8, (double)0.0F).tex((double)0.0F, (double)((float)var8 / var13)).color(64, 64, 64, 255).w();
                  var11.pos((double)var7, (double)var8, (double)0.0F).tex((double)((float)var7 / var13), (double)((float)var8 / var13)).color(64, 64, 64, 255).w();
                  var11.pos((double)var7, (double)0.0F, (double)0.0F).tex((double)((float)var7 / var13), (double)0.0F).color(64, 64, 64, 255).w();
                  var11.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(64, 64, 64, 255).w();
                  var18.draw();
               }

               if (var1 >= 0) {
                  byte var19 = 100;
                  byte var14 = 2;
                  int var15 = var7 / 2 - var19 / 2;
                  int var16 = var8 / 2 + 16;
                  GlStateManager.disableTexture2D();
                  var11.begin(7, DefaultVertexFormats.POSITION_COLOR);
                  var11.pos((double)var15, (double)var16, (double)0.0F).color(128, 128, 128, 255).w();
                  var11.pos((double)var15, (double)(var16 + var14), (double)0.0F).color(128, 128, 128, 255).w();
                  var11.pos((double)(var15 + var19), (double)(var16 + var14), (double)0.0F).color(128, 128, 128, 255).w();
                  var11.pos((double)(var15 + var19), (double)var16, (double)0.0F).color(128, 128, 128, 255).w();
                  var11.pos((double)var15, (double)var16, (double)0.0F).color(128, 255, 128, 255).w();
                  var11.pos((double)var15, (double)(var16 + var14), (double)0.0F).color(128, 255, 128, 255).w();
                  var11.pos((double)(var15 + var1), (double)(var16 + var14), (double)0.0F).color(128, 255, 128, 255).w();
                  var11.pos((double)(var15 + var1), (double)var16, (double)0.0F).color(128, 255, 128, 255).w();
                  var18.draw();
                  GlStateManager.enableTexture2D();
               }

               GlStateManager.enableBlend();
               GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
               this.mc.fontRendererObj.drawStringWithShadow(this.currentlyDisplayedText, (double)((float)((var7 - this.mc.fontRendererObj.getStringWidthCached(this.currentlyDisplayedText)) / 2)), (double)((float)(var8 / 2 - 4 - 16)), 16777215);
               this.mc.fontRendererObj.drawStringWithShadow(this.message, (double)((float)((var7 - this.mc.fontRendererObj.getStringWidthCached(this.message)) / 2)), (double)((float)(var8 / 2 - 4 + 8)), 16777215);
            }

            this.framebuffer.unbindFramebuffer();
            if (OpenGlHelper.isFramebufferEnabled()) {
               this.framebuffer.framebufferRender(var7 * var6, var8 * var6);
            }

            this.mc.updateDisplay();

            try {
               Thread.yield();
            } catch (Exception var17) {
            }
         }
      }

   }

   public void setDoneWorking() {
   }
}
