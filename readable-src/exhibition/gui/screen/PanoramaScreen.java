package exhibition.gui.screen;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

public class PanoramaScreen extends GuiScreen {
   public static final ResourceLocation[] resourceArray = new ResourceLocation[]{new ResourceLocation("textures/gui/title/background/panorama_0.png"), new ResourceLocation("textures/gui/title/background/panorama_1.png"), new ResourceLocation("textures/gui/title/background/panorama_2.png"), new ResourceLocation("textures/gui/title/background/panorama_3.png"), new ResourceLocation("textures/gui/title/background/panorama_4.png"), new ResourceLocation("textures/gui/title/background/panorama_5.png")};
   public static final ResourceLocation resource = new ResourceLocation("textures/gui/title/minecraft.png");
   public DynamicTexture dynamicTexture;
   public ResourceLocation resource_2;
   public static int panoramaTimer = 0;

   public void updateScreen() {
   }

   public void initGui() {
      this.dynamicTexture = new DynamicTexture(256, 256);
      this.resource_2 = this.mc.getTextureManager().getDynamicTextureLocation("background", this.dynamicTexture);
      super.initGui();
   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      ++panoramaTimer;
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      this.drawOverlay(var1, var2);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      this.onFrameUpdate();
   }

   public void onFrameUpdate() {
   }

   public void drawOverlay(int var1, int var2) {
   }

   public void drawPanoramaCube(int var1, int var2, float var3) {
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      GlStateManager.matrixMode(5889);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
      GlStateManager.matrixMode(5888);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.disableCull();
      GlStateManager.depthMask(false);
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      byte var7 = 8;
      int var8 = 0;
      if (var8 < var7 * var7) {
         GlStateManager.pushMatrix();
         float var9 = ((float)(var8 % var7) / (float)var7 - 0.5F) / 64.0F;
         float var10 = ((float)(var8 / var7) / (float)var7 - 0.5F) / 64.0F;
         float var11 = 0.0F;
         GlStateManager.translate(var9, var10, var11);
         GlStateManager.rotate(MathHelper.sin(((float)panoramaTimer + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-((float)panoramaTimer + var3) * 0.1F, 0.0F, 1.0F, 0.0F);
         int var12 = 0;
         if (var12 < 6) {
            GlStateManager.pushMatrix();
            if (var12 == 1) {
               GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var12 == 2) {
               GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var12 == 3) {
               GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var12 == 4) {
               GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var12 == 5) {
               GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            this.mc.getTextureManager().bindTexture(resourceArray[var12]);
            var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            int var13 = 255 / (var8 + 1);
            float var14 = 0.0F;
            var6.pos((double)-1.0F, (double)-1.0F, (double)1.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, var13).w();
            var6.pos((double)1.0F, (double)-1.0F, (double)1.0F).tex((double)1.0F, (double)0.0F).color(255, 255, 255, var13).w();
            var6.pos((double)1.0F, (double)1.0F, (double)1.0F).tex((double)1.0F, (double)1.0F).color(255, 255, 255, var13).w();
            var6.pos((double)-1.0F, (double)1.0F, (double)1.0F).tex((double)0.0F, (double)1.0F).color(255, 255, 255, var13).w();
            var5.draw();
            GlStateManager.popMatrix();
            ++var12;
         }

         GlStateManager.popMatrix();
         GlStateManager.colorMask(true, true, true, false);
         ++var8;
      }

      var6.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
      GlStateManager.colorMask(true, true, true, true);
      GlStateManager.matrixMode(5889);
      GlStateManager.popMatrix();
      GlStateManager.matrixMode(5888);
      GlStateManager.popMatrix();
      GlStateManager.depthMask(true);
      GlStateManager.enableCull();
      GlStateManager.enableDepth();
   }

   public void renderFramebufferBlur(float var1) {
      this.mc.getTextureManager().bindTexture(this.resource_2);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.colorMask(true, true, true, false);
      Tessellator var3 = Tessellator.getInstance();
      WorldRenderer var4 = var3.getWorldRenderer();
      var4.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      GlStateManager.disableAlpha();
      byte var5 = 3;
      int var6 = 0;
      if (var6 < var5) {
         float var7 = 1.0F / (float)(var6 + 1);
         int var8 = this.width;
         int var9 = this.height;
         float var10 = (float)(var6 - var5 / 2) / 256.0F;
         var4.pos((double)var8, (double)var9, (double)this.zLevel).tex((double)(0.0F + var10), (double)1.0F).color(1.0F, 1.0F, 1.0F, var7).w();
         var4.pos((double)var8, (double)0.0F, (double)this.zLevel).tex((double)(1.0F + var10), (double)1.0F).color(1.0F, 1.0F, 1.0F, var7).w();
         var4.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)(1.0F + var10), (double)0.0F).color(1.0F, 1.0F, 1.0F, var7).w();
         var4.pos((double)0.0F, (double)var9, (double)this.zLevel).tex((double)(0.0F + var10), (double)0.0F).color(1.0F, 1.0F, 1.0F, var7).w();
         ++var6;
      }

      var3.draw();
      GlStateManager.enableAlpha();
      GlStateManager.colorMask(true, true, true, true);
   }

   public void renderPanorama(int var1, int var2, float var3) {
      this.mc.getFramebuffer().unbindFramebuffer();
      GlStateManager.viewport(0, 0, 256, 256);
      this.drawPanoramaCube(var1, var2, var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.renderFramebufferBlur(var3);
      this.mc.getFramebuffer().bindFramebuffer(true);
      GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      float var5 = this.width > this.height ? 120.0F / (float)this.width : 120.0F / (float)this.height;
      float var6 = (float)this.height * var5 / 256.0F;
      float var7 = (float)this.width * var5 / 256.0F;
      int var8 = this.width;
      int var9 = this.height;
      Tessellator var10 = Tessellator.getInstance();
      WorldRenderer var11 = var10.getWorldRenderer();
      var11.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var11.pos((double)0.0F, (double)var9, (double)this.zLevel).tex((double)(0.5F - var6), (double)(0.5F + var7)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var11.pos((double)var8, (double)var9, (double)this.zLevel).tex((double)(0.5F - var6), (double)(0.5F - var7)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var11.pos((double)var8, (double)0.0F, (double)this.zLevel).tex((double)(0.5F + var6), (double)(0.5F - var7)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var11.pos((double)0.0F, (double)0.0F, (double)this.zLevel).tex((double)(0.5F + var6), (double)(0.5F + var7)).color(1.0F, 1.0F, 1.0F, 1.0F).w();
      var10.draw();
   }
}
