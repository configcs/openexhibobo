package net.minecraft.client.renderer.block.model;

import client.minecraft.Reflector;
import client.minecraft.VertexBounds;
import client.minecraft.VertexBuilder;
import client.minecraft.VertexCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;

public class BakedQuad implements VertexCallback {
   public int[] vertexData;
   public final int tintIndex;
   public EnumFacing face;
   public TextureAtlasSprite P;
   public int[] J = null;
   public VertexBounds L;
   public boolean S;
   public BakedQuad c;
   public static String[] y = new String[]{null};

   public BakedQuad(int[] var1, int var2, EnumFacing var3, TextureAtlasSprite var4) {
      this.vertexData = var1;
      this.tintIndex = var2;
      this.face = var3;
      this.P = var4;
      this.E();
   }

   public BakedQuad(int[] var1, int var2, EnumFacing var3) {
      this.vertexData = var1;
      this.tintIndex = var2;
      this.face = var3;
      this.E();
   }

   public TextureAtlasSprite e() {
      if (this.P == null) {
         this.P = H(this.getVertexData());
      }

      return this.P;
   }

   public int[] getVertexData() {
      this.E();
      return this.vertexData;
   }

   public boolean hasTintIndex() {
      return this.tintIndex != -1;
   }

   public int getTintIndex() {
      return this.tintIndex;
   }

   public EnumFacing v() {
      if (this.face == null) {
         this.face = FaceBakery.getFacingFromVertexData(this.getVertexData());
      }

      return this.face;
   }

   public int[] y() {
      if (this.J == null) {
         this.J = W(this.getVertexData(), this.e());
      }

      return this.J;
   }

   public static int[] W(int[] var0, TextureAtlasSprite var1) {
      int[] var3 = (int[])var0.clone();
      int var4 = var3.length / 4;

      for(int var5 = 0; var5 < 4; ++var5) {
         int var6 = var5 * var4;
         float var7 = Float.intBitsToFloat(var3[var6 + 4]);
         float var8 = Float.intBitsToFloat(var3[var6 + 4 + 1]);
         float var9 = var1.toLocalU(var7);
         float var10 = var1.toLocalV(var8);
         var3[var6 + 4] = Float.floatToRawIntBits(var9);
         var3[var6 + 4 + 1] = Float.floatToRawIntBits(var10);
      }

      return var3;
   }

   public void putBakedQuad(VertexBuilder var1) {
      Reflector.invokeStatic(Reflector.reflectorMethod_96, new Object[]{var1, this});
   }

   public static TextureAtlasSprite H(int[] var0) {
      float var2 = 1.0F;
      float var3 = 1.0F;
      float var4 = 0.0F;
      float var5 = 0.0F;
      int var6 = var0.length / 4;

      for(int var7 = 0; var7 < 4; ++var7) {
         int var8 = var7 * var6;
         float var9 = Float.intBitsToFloat(var0[var8 + 4]);
         float var10 = Float.intBitsToFloat(var0[var8 + 4 + 1]);
         var2 = Math.min(var2, var9);
         var3 = Math.min(var3, var10);
         var4 = Math.max(var4, var9);
         var5 = Math.max(var5, var10);
      }

      float var11 = (var2 + var4) / 2.0F;
      float var12 = (var3 + var5) / 2.0F;
      TextureAtlasSprite var13 = Minecraft.getMinecraft().getTextureMapBlocks().getSpriteAt((double)var11, (double)var12);
      return var13;
   }

   public void E() {
      if (Config.isShaders()) {
         if (this.vertexData.length == 28) {
            this.vertexData = M(this.vertexData);
         }
      } else if (this.vertexData.length == 56) {
         this.vertexData = k(this.vertexData);
      }

   }

   public static int[] M(int[] var0) {
      int var2 = var0.length / 4;
      int var3 = var2 * 2;
      int[] var4 = new int[var3 * 4];

      for(int var5 = 0; var5 < 4; ++var5) {
         System.arraycopy(var0, var5 * var2, var4, var5 * var3, var2);
      }

      return var4;
   }

   public static int[] k(int[] var0) {
      int var2 = var0.length / 4;
      int var3 = var2 / 2;
      int[] var4 = new int[var3 * 4];

      for(int var5 = 0; var5 < 4; ++var5) {
         System.arraycopy(var0, var5 * var2, var4, var5 * var3, var3);
      }

      return var4;
   }

   public VertexBounds W() {
      if (this.L == null) {
         this.L = new VertexBounds(this.getVertexData());
      }

      return this.L;
   }

   public float I() {
      VertexBounds var1 = this.W();
      return (var1.getAmount_4() + var1.getAmount()) / 2.0F;
   }

   public double J() {
      VertexBounds var1 = this.W();
      return (double)((var1.getAmount_5() + var1.getAmount_2()) / 2.0F);
   }

   public double L() {
      VertexBounds var1 = this.W();
      return (double)((var1.getAmount_6() + var1.getAmount_3()) / 2.0F);
   }

   public boolean e2() {
      VertexBounds var1 = this.W();
      return var1.isEnumFacing(this.face);
   }

   public boolean U() {
      VertexBounds var1 = this.W();
      return var1.isEnumFacing_2(this.face);
   }

   public boolean j() {
      return this.U() && this.e2();
   }

   public BakedQuad p() {
      if (this.S) {
         return this.c;
      } else {
         if (this.c == null && this.P != null && this.P.spriteEmissive != null) {
            this.c = new BreakingFour(this, this.P.spriteEmissive);
         }

         this.S = true;
         return this.c;
      }
   }

   public String toString() {
      int var10000 = this.vertexData.length / 7;
      int var10001 = this.tintIndex;
      String var10002 = String.valueOf(this.face);
      String var1 = String.valueOf(this.P);
      String var2 = var10002;
      int var3 = var10001;
      int var4 = var10000;
      return "vertex: " + var4 + ", tint: " + var3 + ", facing: " + var2 + ", sprite: " + var1;
   }
}
