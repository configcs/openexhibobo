package net.minecraft.client.renderer.culling;

import java.nio.FloatBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;

public class ClippingHelperImpl extends ClippingHelper {
   public static ClippingHelperImpl instance = new ClippingHelperImpl();
   public FloatBuffer L = GLAllocation.createDirectFloatBuffer(16);
   public FloatBuffer M = GLAllocation.createDirectFloatBuffer(16);
   public FloatBuffer R = GLAllocation.createDirectFloatBuffer(16);

   public static ClippingHelper getInstance() {
      instance.init();
      return instance;
   }

   public void normalize(float[] var1) {
      float var2 = MathHelper.sqrt_float(var1[0] * var1[0] + var1[1] * var1[1] + var1[2] * var1[2]);
      var1[0] /= var2;
      var1[1] /= var2;
      var1[2] /= var2;
      var1[3] /= var2;
   }

   public void init() {
      this.L.clear();
      this.M.clear();
      this.R.clear();
      GlStateManager.getFloat(2983, this.L);
      GlStateManager.getFloat(2982, this.M);
      float[] var2 = this.projectionMatrix;
      float[] var3 = this.modelviewMatrix;
      this.L.flip().limit(16);
      this.L.get(var2);
      this.M.flip().limit(16);
      this.M.get(var3);
      this.c[0] = var3[0] * var2[0] + var3[1] * var2[4] + var3[2] * var2[8] + var3[3] * var2[12];
      this.c[1] = var3[0] * var2[1] + var3[1] * var2[5] + var3[2] * var2[9] + var3[3] * var2[13];
      this.c[2] = var3[0] * var2[2] + var3[1] * var2[6] + var3[2] * var2[10] + var3[3] * var2[14];
      this.c[3] = var3[0] * var2[3] + var3[1] * var2[7] + var3[2] * var2[11] + var3[3] * var2[15];
      this.c[4] = var3[4] * var2[0] + var3[5] * var2[4] + var3[6] * var2[8] + var3[7] * var2[12];
      this.c[5] = var3[4] * var2[1] + var3[5] * var2[5] + var3[6] * var2[9] + var3[7] * var2[13];
      this.c[6] = var3[4] * var2[2] + var3[5] * var2[6] + var3[6] * var2[10] + var3[7] * var2[14];
      this.c[7] = var3[4] * var2[3] + var3[5] * var2[7] + var3[6] * var2[11] + var3[7] * var2[15];
      this.c[8] = var3[8] * var2[0] + var3[9] * var2[4] + var3[10] * var2[8] + var3[11] * var2[12];
      this.c[9] = var3[8] * var2[1] + var3[9] * var2[5] + var3[10] * var2[9] + var3[11] * var2[13];
      this.c[10] = var3[8] * var2[2] + var3[9] * var2[6] + var3[10] * var2[10] + var3[11] * var2[14];
      this.c[11] = var3[8] * var2[3] + var3[9] * var2[7] + var3[10] * var2[11] + var3[11] * var2[15];
      this.c[12] = var3[12] * var2[0] + var3[13] * var2[4] + var3[14] * var2[8] + var3[15] * var2[12];
      this.c[13] = var3[12] * var2[1] + var3[13] * var2[5] + var3[14] * var2[9] + var3[15] * var2[13];
      this.c[14] = var3[12] * var2[2] + var3[13] * var2[6] + var3[14] * var2[10] + var3[15] * var2[14];
      this.c[15] = var3[12] * var2[3] + var3[13] * var2[7] + var3[14] * var2[11] + var3[15] * var2[15];
      float[] var4 = this.frustum[0];
      var4[0] = this.c[3] - this.c[0];
      var4[1] = this.c[7] - this.c[4];
      var4[2] = this.c[11] - this.c[8];
      var4[3] = this.c[15] - this.c[12];
      this.normalize(var4);
      float[] var5 = this.frustum[1];
      var5[0] = this.c[3] + this.c[0];
      var5[1] = this.c[7] + this.c[4];
      var5[2] = this.c[11] + this.c[8];
      var5[3] = this.c[15] + this.c[12];
      this.normalize(var5);
      float[] var6 = this.frustum[2];
      var6[0] = this.c[3] + this.c[1];
      var6[1] = this.c[7] + this.c[5];
      var6[2] = this.c[11] + this.c[9];
      var6[3] = this.c[15] + this.c[13];
      this.normalize(var6);
      float[] var7 = this.frustum[3];
      var7[0] = this.c[3] - this.c[1];
      var7[1] = this.c[7] - this.c[5];
      var7[2] = this.c[11] - this.c[9];
      var7[3] = this.c[15] - this.c[13];
      this.normalize(var7);
      float[] var8 = this.frustum[4];
      var8[0] = this.c[3] - this.c[2];
      var8[1] = this.c[7] - this.c[6];
      var8[2] = this.c[11] - this.c[10];
      var8[3] = this.c[15] - this.c[14];
      this.normalize(var8);
      float[] var9 = this.frustum[5];
      var9[0] = this.c[3] + this.c[2];
      var9[1] = this.c[7] + this.c[6];
      var9[2] = this.c[11] + this.c[10];
      var9[3] = this.c[15] + this.c[14];
      this.normalize(var9);
   }
}
