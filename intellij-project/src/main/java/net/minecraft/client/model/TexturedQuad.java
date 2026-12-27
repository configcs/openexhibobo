package net.minecraft.client.model;

import client.util.VertexFormatFactory;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.util.Vec3;

public class TexturedQuad {
   public PositionTextureVertex[] vertexPositions;
   public int nVertices;
   public boolean invertNormal;

   public TexturedQuad(PositionTextureVertex[] var1) {
      this.vertexPositions = var1;
      this.nVertices = var1.length;
   }

   public TexturedQuad(PositionTextureVertex[] var1, int var2, int var3, int var4, int var5, float var6, float var7) {
      this(var1);
      float var8 = 0.0F / var6;
      float var9 = 0.0F / var7;
      var1[0] = var1[0].setTexturePosition((float)var4 / var6 - var8, (float)var3 / var7 + var9);
      var1[1] = var1[1].setTexturePosition((float)var2 / var6 + var8, (float)var3 / var7 + var9);
      var1[2] = var1[2].setTexturePosition((float)var2 / var6 + var8, (float)var5 / var7 - var9);
      var1[3] = var1[3].setTexturePosition((float)var4 / var6 - var8, (float)var5 / var7 - var9);
   }

   public void flipFace() {
      PositionTextureVertex[] var1 = new PositionTextureVertex[this.vertexPositions.length];

      for(int var2 = 0; var2 < this.vertexPositions.length; ++var2) {
         var1[var2] = this.vertexPositions[this.vertexPositions.length - var2 - 1];
      }

      this.vertexPositions = var1;
   }

   public void draw(WorldRenderer var1, float var2) {
      Vec3 var4 = this.vertexPositions[1].vector3D.subtractReverse(this.vertexPositions[0].vector3D);
      Vec3 var5 = this.vertexPositions[1].vector3D.subtractReverse(this.vertexPositions[2].vector3D);
      Vec3 var6 = var5.crossProduct(var4).normalize();
      float var7 = (float)var6.xCoord;
      float var8 = (float)var6.yCoord;
      float var9 = (float)var6.zCoord;
      if (this.invertNormal) {
         var7 = -var7;
         var8 = -var8;
         var9 = -var9;
      }

      if (Config.isShaders()) {
         var1.begin(7, VertexFormatFactory.vertexFormat);
      } else {
         var1.begin(7, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);
      }

      for(int var10 = 0; var10 < 4; ++var10) {
         PositionTextureVertex var11 = this.vertexPositions[var10];
         var1.pos(var11.vector3D.xCoord * (double)var2, var11.vector3D.yCoord * (double)var2, var11.vector3D.zCoord * (double)var2).tex((double)var11.texturePositionX, (double)var11.texturePositionY).normal(var7, var8, var9).w();
      }

      Tessellator.getInstance().draw();
   }
}
