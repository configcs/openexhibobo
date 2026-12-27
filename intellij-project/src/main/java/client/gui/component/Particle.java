package client.gui.component;

import client.gui.screen.ParticleBackground;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.SmoothTransition;
import client.util.SmoothValue;
import org.lwjgl.input.Mouse;

public class Particle {
   public double velocityX;
   public double velocityY;
   public SmoothValue smoothValue;
   public SmoothValue smoothValue_2;
   public double radius;
   public int baseColor;
   public int spawnState;
   public double scaleFactor;
   public SmoothTransition smoothTransition;
   public float lifetime;
   final ParticleBackground particleBackground;

   public Particle(final ParticleBackground var1, double var2, double var4, double var6, int var8) {
      this.particleBackground = var1;
      this.smoothValue = new SmoothValue(var2, var4);
      this.smoothValue_2 = new SmoothValue((double)0.0F, (double)0.0F);
      this.radius = var6;
      int var10 = var8 >> 16 & 255;
      int var11 = var8 >> 16 & 255;
      int var12 = var8 >> 8 & 255;
      int var13 = var8 & 255;
      this.scaleFactor = (double)2.0F * Math.random();
      this.smoothTransition = new SmoothTransition((float)((double)-2550.0F * Math.random()));
      this.lifetime = (float)((double)1050.0F + (double)1500.0F * this.scaleFactor);
      this.baseColor = ColorUtil.toArgb(var11, var12, var13, (int)((double)var10 * (this.scaleFactor - 0.35)));
      this.spawnState = 1;
   }

   public void update(double var1, double var3, double var5, double var7) {
      double var10 = var5 * this.scaleFactor;
      double var12 = var7 * this.scaleFactor;
      if (this.spawnState == 1) {
         this.smoothTransition.update(this.lifetime + 1.0F, 50);
      }

      this.smoothTransition.update(0.0F, 15);
      if (this.smoothTransition.getIntValue() >= this.lifetime && this.spawnState == 1) {
         this.spawnState = 0;
      }

      boolean var14 = Mouse.isButtonDown(0);
      if (var14) {
         this.setVal(this.getVal() + var1 / (double)55.0F * this.scaleFactor);
         this.setVal_2(this.getVal_2() + var3 / (double)55.0F * this.scaleFactor);
      }

      double var15 = this.velocityX *= var14 ? 0.98 : 0.96;
      double var17 = this.velocityY *= var14 ? 0.98 : 0.96;
      this.smoothValue_2.transitionTo(var10 * (double)1000.0F, var12 * (double)1000.0F, 0.1F);
      this.smoothValue.updateWithSpeed((double)this.smoothValue.getPrimaryValue() + var15, (double)this.smoothValue.getSecondaryValue() + var17, (double)100.0F);
      this.smoothValue_2.transitionTo((double)0.0F, (double)0.0F, 0.1F);
      float var19 = this.smoothTransition.getIntValue() / 2550.0F > 1.0F ? 1.0F : this.smoothTransition.getIntValue() / 2550.0F;
      int var20 = (int)((float)(this.baseColor >> 16 & 255) * var19);
      int var21 = this.baseColor >> 16 & 255;
      int var22 = this.baseColor >> 8 & 255;
      int var23 = this.baseColor & 255;
      double var24 = this.radius + (double)0.25F * this.scaleFactor;
      RenderUtil.drawRectImmediate((double)this.smoothValue.getPrimaryValue() - var24 + (double)(this.smoothValue_2.getPrimaryValue() / 1000.0F), (double)this.smoothValue.getSecondaryValue() - var24 + (double)(this.smoothValue_2.getSecondaryValue() / 1000.0F), (double)this.smoothValue.getPrimaryValue() + var24 + (double)(this.smoothValue_2.getPrimaryValue() / 1000.0F), (double)this.smoothValue.getSecondaryValue() + var24 + (double)(this.smoothValue_2.getSecondaryValue() / 1000.0F), ColorUtil.toArgb(var21, var22, var23, var20));
   }

   public double getVal() {
      return this.velocityX;
   }

   public void setVal(double var1) {
      this.velocityX = var1;
   }

   public double getVal_2() {
      return this.velocityY;
   }

   public void setVal_2(double var1) {
      this.velocityY = var1;
   }

   public SmoothTransition getSmoothTransition() {
      return this.smoothTransition;
   }

   public double getX() {
      return (double)this.smoothValue.getPrimaryValue();
   }

   public void setX(double var1) {
      this.smoothValue.setVal(var1);
   }

   public double getY() {
      return (double)this.smoothValue.getSecondaryValue();
   }

   public void setY(double var1) {
      this.smoothValue.setVal_2(var1);
   }

   public int getColor() {
      return this.baseColor;
   }

   public double getVal_3() {
      return this.radius;
   }

   public void reset() {
      this.setY(Math.random() * this.particleBackground.height);
      this.setX((double)2.0F + Math.random() * (this.particleBackground.width - (double)2.0F));
      this.lifetime = (float)((double)1050.0F + (double)1500.0F * this.scaleFactor);
      this.spawnState = 1;
   }
}
