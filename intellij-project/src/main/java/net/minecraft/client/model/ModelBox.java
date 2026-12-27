package net.minecraft.client.model;

import net.minecraft.client.renderer.WorldRenderer;

public class ModelBox {
   public PositionTextureVertex[] vertexPositions;
   public TexturedQuad[] quadList;
   public final float o;
   public final float x;
   public final float S;
   public final float D;
   public final float I;
   public final float l;
   public String boxName;

   public ModelBox(ModelRenderer var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10) {
      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var1.mirror);
   }

   public ModelBox(ModelRenderer var1, int[][] var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, boolean var10) {
      this.o = var3;
      this.x = var4;
      this.S = var5;
      this.D = var3 + var6;
      this.I = var4 + var7;
      this.l = var5 + var8;
      this.vertexPositions = new PositionTextureVertex[8];
      this.quadList = new TexturedQuad[6];
      float var12 = var3 + var6;
      float var13 = var4 + var7;
      float var14 = var5 + var8;
      var3 -= var9;
      var4 -= var9;
      var5 -= var9;
      var12 += var9;
      var13 += var9;
      var14 += var9;
      if (var10) {
         float var15 = var12;
         var12 = var3;
         var3 = var15;
      }

      PositionTextureVertex var33 = new PositionTextureVertex(var3, var4, var5, 0.0F, 0.0F);
      PositionTextureVertex var16 = new PositionTextureVertex(var12, var4, var5, 0.0F, 8.0F);
      PositionTextureVertex var17 = new PositionTextureVertex(var12, var13, var5, 8.0F, 8.0F);
      PositionTextureVertex var18 = new PositionTextureVertex(var3, var13, var5, 8.0F, 0.0F);
      PositionTextureVertex var19 = new PositionTextureVertex(var3, var4, var14, 0.0F, 0.0F);
      PositionTextureVertex var20 = new PositionTextureVertex(var12, var4, var14, 0.0F, 8.0F);
      PositionTextureVertex var21 = new PositionTextureVertex(var12, var13, var14, 8.0F, 8.0F);
      PositionTextureVertex var22 = new PositionTextureVertex(var3, var13, var14, 8.0F, 0.0F);
      this.vertexPositions[0] = var33;
      this.vertexPositions[1] = var16;
      this.vertexPositions[2] = var17;
      this.vertexPositions[3] = var18;
      this.vertexPositions[4] = var19;
      this.vertexPositions[5] = var20;
      this.vertexPositions[6] = var21;
      this.vertexPositions[7] = var22;
      this.quadList[0] = this.J(new PositionTextureVertex[]{var20, var16, var17, var21}, var2[4], false, var1.e, var1.F);
      this.quadList[1] = this.J(new PositionTextureVertex[]{var33, var19, var22, var18}, var2[5], false, var1.e, var1.F);
      this.quadList[2] = this.J(new PositionTextureVertex[]{var20, var19, var33, var16}, var2[1], true, var1.e, var1.F);
      this.quadList[3] = this.J(new PositionTextureVertex[]{var17, var18, var22, var21}, var2[0], true, var1.e, var1.F);
      this.quadList[4] = this.J(new PositionTextureVertex[]{var16, var33, var18, var17}, var2[2], false, var1.e, var1.F);
      this.quadList[5] = this.J(new PositionTextureVertex[]{var19, var20, var21, var22}, var2[3], false, var1.e, var1.F);
      if (var10) {
         for(TexturedQuad var26 : this.quadList) {
            var26.flipFace();
         }
      }

   }

   public TexturedQuad J(PositionTextureVertex[] var1, int[] var2, boolean var3, float var4, float var5) {
      return var2 == null ? null : (var3 ? new TexturedQuad(var1, var2[2], var2[3], var2[0], var2[1], var4, var5) : new TexturedQuad(var1, var2[0], var2[1], var2[2], var2[3], var4, var5));
   }

   public ModelBox(ModelRenderer var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10, boolean var11) {
      this.o = var4;
      this.x = var5;
      this.S = var6;
      this.D = var4 + (float)var7;
      this.I = var5 + (float)var8;
      this.l = var6 + (float)var9;
      this.vertexPositions = new PositionTextureVertex[8];
      this.quadList = new TexturedQuad[6];
      float var12 = var4 + (float)var7;
      float var13 = var5 + (float)var8;
      float var14 = var6 + (float)var9;
      var4 -= var10;
      var5 -= var10;
      var6 -= var10;
      var12 += var10;
      var13 += var10;
      var14 += var10;
      if (var11) {
         float var15 = var12;
         var12 = var4;
         var4 = var15;
      }

      PositionTextureVertex var30 = new PositionTextureVertex(var4, var5, var6, 0.0F, 0.0F);
      PositionTextureVertex var16 = new PositionTextureVertex(var12, var5, var6, 0.0F, 8.0F);
      PositionTextureVertex var17 = new PositionTextureVertex(var12, var13, var6, 8.0F, 8.0F);
      PositionTextureVertex var18 = new PositionTextureVertex(var4, var13, var6, 8.0F, 0.0F);
      PositionTextureVertex var19 = new PositionTextureVertex(var4, var5, var14, 0.0F, 0.0F);
      PositionTextureVertex var20 = new PositionTextureVertex(var12, var5, var14, 0.0F, 8.0F);
      PositionTextureVertex var21 = new PositionTextureVertex(var12, var13, var14, 8.0F, 8.0F);
      PositionTextureVertex var22 = new PositionTextureVertex(var4, var13, var14, 8.0F, 0.0F);
      this.vertexPositions[0] = var30;
      this.vertexPositions[1] = var16;
      this.vertexPositions[2] = var17;
      this.vertexPositions[3] = var18;
      this.vertexPositions[4] = var19;
      this.vertexPositions[5] = var20;
      this.vertexPositions[6] = var21;
      this.vertexPositions[7] = var22;
      this.quadList[0] = new TexturedQuad(new PositionTextureVertex[]{var20, var16, var17, var21}, var2 + var9 + var7, var3 + var9, var2 + var9 + var7 + var9, var3 + var9 + var8, var1.e, var1.F);
      this.quadList[1] = new TexturedQuad(new PositionTextureVertex[]{var30, var19, var22, var18}, var2, var3 + var9, var2 + var9, var3 + var9 + var8, var1.e, var1.F);
      this.quadList[2] = new TexturedQuad(new PositionTextureVertex[]{var20, var19, var30, var16}, var2 + var9, var3, var2 + var9 + var7, var3 + var9, var1.e, var1.F);
      this.quadList[3] = new TexturedQuad(new PositionTextureVertex[]{var17, var18, var22, var21}, var2 + var9 + var7, var3 + var9, var2 + var9 + var7 + var7, var3, var1.e, var1.F);
      this.quadList[4] = new TexturedQuad(new PositionTextureVertex[]{var16, var30, var18, var17}, var2 + var9, var3 + var9, var2 + var9 + var7, var3 + var9 + var8, var1.e, var1.F);
      this.quadList[5] = new TexturedQuad(new PositionTextureVertex[]{var19, var20, var21, var22}, var2 + var9 + var7 + var9, var3 + var9, var2 + var9 + var7 + var9 + var7, var3 + var9 + var8, var1.e, var1.F);
      if (var11) {
         for(int var23 = 0; var23 < this.quadList.length; ++var23) {
            this.quadList[var23].flipFace();
         }
      }

   }

   public void render(WorldRenderer var1, float var2) {
      for(int var4 = 0; var4 < this.quadList.length; ++var4) {
         TexturedQuad var5 = this.quadList[var4];
         if (var5 != null) {
            var5.draw(var1, var2);
         }
      }

   }

   public ModelBox setBoxName(String var1) {
      this.boxName = var1;
      return this;
   }
}
