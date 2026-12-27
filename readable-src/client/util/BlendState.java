package client.util;

public class BlendState {
   public boolean enabled;
   public int srcFactor;
   public int dstFactor;
   public int srcFactorAlpha;
   public int dstFactorAlpha;

   public BlendState() {
      this(false, 1, 0);
   }

   public BlendState(boolean var1) {
      this(var1, 1, 0);
   }

   public BlendState(boolean var1, int var2, int var3, int var4, int var5) {
      this.enabled = var1;
      this.srcFactor = var2;
      this.dstFactor = var3;
      this.srcFactorAlpha = var4;
      this.dstFactorAlpha = var5;
   }

   public BlendState(boolean var1, int var2, int var3) {
      this(var1, var2, var3, var2, var3);
   }

   public void setState(boolean var1, int var2, int var3, int var4, int var5) {
      this.enabled = var1;
      this.srcFactor = var2;
      this.dstFactor = var3;
      this.srcFactorAlpha = var4;
      this.dstFactorAlpha = var5;
   }

   public void processBlendState(BlendState var1) {
      this.enabled = var1.enabled;
      this.srcFactor = var1.srcFactor;
      this.dstFactor = var1.dstFactor;
      this.srcFactorAlpha = var1.srcFactorAlpha;
      this.dstFactorAlpha = var1.dstFactorAlpha;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public void enable() {
      this.enabled = true;
   }

   public void disable() {
      this.enabled = false;
   }

   public void setFactors(int var1, int var2) {
      this.srcFactor = var1;
      this.dstFactor = var2;
      this.srcFactorAlpha = var1;
      this.dstFactorAlpha = var2;
   }

   public void setFactors(int var1, int var2, int var3, int var4) {
      this.srcFactor = var1;
      this.dstFactor = var2;
      this.srcFactorAlpha = var3;
      this.dstFactorAlpha = var4;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getSrcFactor() {
      return this.srcFactor;
   }

   public int getDstFactor() {
      return this.dstFactor;
   }

   public int getSrcFactorAlpha() {
      return this.srcFactorAlpha;
   }

   public int getDstFactorAlpha() {
      return this.dstFactorAlpha;
   }

   public boolean hasSeparateAlpha() {
      return this.srcFactor != this.srcFactorAlpha || this.dstFactor != this.dstFactorAlpha;
   }

   public String toString() {
      int var1 = this.dstFactorAlpha;
      int var2 = this.srcFactorAlpha;
      int var3 = this.dstFactor;
      int var4 = this.srcFactor;
      boolean var5 = this.enabled;
      return "enabled: " + var5 + ", src: " + var4 + ", dst: " + var3 + ", srcAlpha: " + var2 + ", dstAlpha: " + var1;
   }
}
