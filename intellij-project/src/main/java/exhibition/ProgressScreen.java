package exhibition;

import client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;

public class ProgressScreen {
   public ResourceLocation resource = new ResourceLocation("textures/launching.png");
   public final int totalSteps;
   public int completedSteps;
   public Minecraft mc;
   public TextureManager textureManager;
   public static final String TEXTURE_PATH = "textures/launching.png";
   public static final long TOTAL_STEPS_CONSTANT = 3849814547317653512L;

   public ProgressScreen(TextureManager var1, Minecraft var2) {
      this.totalSteps = (int)TOTAL_STEPS_CONSTANT;
      this.mc = var2;
      this.textureManager = var1;
   }

   public void render() {
      ScaledResolution var2 = new ScaledResolution(this.mc);
      int var3 = var2.getScaleFactor();
      Framebuffer var4 = new Framebuffer(var2.getScaledWidth() * var3, var2.getScaledHeight() * var3, true);
      var4.bindFramebuffer(false);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.ortho((double)0.0F, (double)var2.getScaledWidth(), (double)var2.getScaledHeight(), (double)0.0F, (double)1000.0F, (double)3000.0F);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      GlStateManager.translate(0.0F, 0.0F, -2000.0F);
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      this.textureManager.bindTexture(this.resource);
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var6.pos((double)0.0F, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, 255).w();
      var6.pos((double)this.mc.displayWidth, (double)this.mc.displayHeight, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, 255).w();
      var6.pos((double)this.mc.displayWidth, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, 255).w();
      var6.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)0.0F, (double)0.0F).color(255, 255, 255, 255).w();
      var5.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      short var7 = 256;
      short var8 = 256;
      this.mc.b((float)(var2.getScaledWidth() - var7) / 2.0F, (float)(var2.getScaledHeight() - var8) / 2.0F, 0, 0, var7, var8, 255, 255, 255, 255);
      Gui.H((float)var2.getScaledWidth() / 2.0F - 129.0F, (float)var2.getScaledHeight() / 2.0F + 10.0F, (float)var2.getScaledWidth() / 2.0F + 129.0F, (float)var2.getScaledHeight() / 2.0F + 25.0F, ColorUtil.grayscale(0));
      byte var9 = 30;
      int var10 = var2.getScaledWidth() / 2 - 127;

      for(int var11 = 0; var11 < 8; ++var11) {
         Gui.H((float)var10, (float)var2.getScaledHeight() / 2.0F + 12.0F, (float)(var10 + var9), (float)var2.getScaledHeight() / 2.0F + 23.0F, var11 <= this.completedSteps - 1 ? ColorUtil.toArgb(60, 255, 60, 200) : ColorUtil.grayscale(50));
         var10 += var9 + 2;
      }

      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      var4.unbindFramebuffer();
      var4.framebufferRender(var2.getScaledWidth() * var3, var2.getScaledHeight() * var3);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      this.mc.updateDisplay();
   }

   public void advance() {
      ++this.completedSteps;
      this.render();
   }
}
