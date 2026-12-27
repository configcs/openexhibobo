package client.gui.screen;

import client.gui.component.Particle;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;

public class ParticleBackground {
   public double x;
   public double y;
   public double width;
   public double height;
   public List particles = new ArrayList();
   public double lastMouseX = (double)-1337.0F;
   public double lastMouseY = (double)-1337.0F;

   public ParticleBackground(double var1, double var3, double var5, double var7, int var9, double var10, int var12) {
      this.x = var1;
      this.y = var3;
      this.width = var5;
      this.height = var7;
      int var14 = 0;
      if (var14 < var9) {
         this.particles.add(new Particle(this, (double)2.0F + Math.random() * (var5 - (double)2.0F), Math.random() * var7, var10, var12));
         ++var14;
      }

   }

   public void render(double var1, double var3, double var5, double var7) {
      if (this.lastMouseX == (double)-1337.0F) {
         this.lastMouseX = var5;
         this.lastMouseY = var7;
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(this.x, this.y, (double)0.0F);
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, this.width, this.height, -1);
      ScissorUtil.applyEqualDepth();
      double var10 = var5 - this.lastMouseX;
      double var12 = var7 - this.lastMouseY;
      double var14 = (var5 - var1) / (double)20.0F;
      double var16 = (var7 - var3) / (double)20.0F;
      Iterator var18 = this.particles.iterator();
      if (var18.hasNext()) {
         Particle var19 = (Particle)var18.next();
         var19.update(var10, var12, var14, var16);
         if (var19.getSmoothTransition().getIntValue() <= 0.0F) {
            var19.reset();
         }
      }

      this.lastMouseX = var5;
      this.lastMouseY = var7;
      ScissorUtil.endScissor();
      GlStateManager.popMatrix();
   }
}
