package client.minecraft;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL20;

public class SVertexBuilder {
   int vertexSize;
   int offsetNormal;
   int offsetUV;
   int offsetUVCenter;
   boolean hasNormal;
   boolean hasTangent;
   boolean hasUV;
   boolean hasMidUV;
   long[] timeArray = new long[10];
   int entityDataIndex = 0;

   public SVertexBuilder() {
      this.timeArray[this.entityDataIndex] = 0L;
   }

   public static void processWorldRenderer(WorldRenderer var0) {
      var0.o = new SVertexBuilder();
   }

   public void pushEntity(long var1) {
      ++this.entityDataIndex;
      this.timeArray[this.entityDataIndex] = var1;
   }

   public void popEntity() {
      this.timeArray[this.entityDataIndex] = 0L;
      --this.entityDataIndex;
   }

   public static void pushEntity(IBlockState var0, BlockPos var1, IBlockAccess var2, WorldRenderer var3) {
      Block var5 = var0.getBlock();
      int var6;
      int var7;
      if (var0 instanceof BlockStateBase var8) {
         var6 = var8.k();
         var7 = var8.e();
      } else {
         var6 = Block.getIdFromBlock(var5);
         var7 = var5.getMetaFromState(var0);
      }

      int var12 = BlockAliases.getAliasedBlockId(var6, var7);
      if (var12 >= 0) {
         var6 = var12;
      }

      int var9 = var5.getRenderType();
      int var10 = ((var9 & '\uffff') << 16) + (var6 & '\uffff');
      int var11 = var7 & '\uffff';
      var3.o.pushEntity(((long)var11 << 32) + (long)var10);
   }

   public static void processWorldRenderer_2(WorldRenderer var0) {
      var0.o.popEntity();
   }

   public static boolean matches(boolean var0, WorldRenderer var1) {
      var1.o.popEntity();
      return var0;
   }

   public static void processWorldRenderer_3(WorldRenderer var0) {
      SVertexBuilder var1 = var0.o;
      VertexFormat var2 = var0.getVertexFormat();
      var1.vertexSize = var2.getNextOffset() / 4;
      var1.hasNormal = var2.hasNormal();
      var1.hasTangent = var1.hasNormal;
      var1.hasUV = var2.hasUvOffset(0);
      var1.offsetNormal = var1.hasNormal ? var2.getNormalOffset() / 4 : 0;
      var1.offsetUV = var1.hasUV ? var2.getUvOffsetById(0) / 4 : 0;
      var1.offsetUVCenter = 8;
   }

   public static void processWorldRenderer_4(WorldRenderer var0) {
      if (var0.vertexCount == 0) {
         processWorldRenderer_3(var0);
      }

   }

   public static void processWorldRenderer_5(WorldRenderer var0) {
      SVertexBuilder var1 = var0.o;
      if (var1.vertexSize == 14) {
         if (var0.drawMode == 7 && var0.vertexCount % 4 == 0) {
            var1.calcQuadNormalTangent(var0, var0.getBufferSize() - 4 * var1.vertexSize);
         }

         long var2 = var1.timeArray[var1.entityDataIndex];
         int var4 = var0.getBufferSize() - 14 + 12;
         var0.rawIntBuffer.put(var4, (int)var2);
         var0.rawIntBuffer.put(var4 + 1, (int)(var2 >> 32));
      }

   }

   public static void fillEntityDataArray(WorldRenderer var0, int[] var1) {
      if (var0.vertexCount == 0) {
         processWorldRenderer_3(var0);
      }

      SVertexBuilder var3 = var0.o;
      if (var3.vertexSize == 14) {
         long var4 = var3.timeArray[var3.entityDataIndex];

         for(int var6 = 12; var6 + 1 < var1.length; var6 += 14) {
            var1[var6] = (int)var4;
            var1[var6 + 1] = (int)(var4 >> 32);
         }
      }

   }

   public static void fillEntityDataBuffer(WorldRenderer var0, ByteBuffer var1) {
      if (var0.vertexCount == 0) {
         processWorldRenderer_3(var0);
      }

      SVertexBuilder var3 = var0.o;
      if (var3.vertexSize == 14) {
         long var4 = var3.timeArray[var3.entityDataIndex];
         int var6 = var1.limit() / 4;

         for(int var7 = 12; var7 + 1 < var6; var7 += 14) {
            int var8 = (int)var4;
            int var9 = (int)(var4 >> 32);
            var1.putInt(var7 * 4, var8);
            var1.putInt((var7 + 1) * 4, var9);
         }
      }

   }

   public static void processWorldRenderer_6(WorldRenderer var0) {
      SVertexBuilder var1 = var0.o;
      if (var1.vertexSize == 14 && var0.drawMode == 7 && var0.vertexCount % 4 == 0) {
         var1.calcQuadNormalTangent(var0, var0.getBufferSize() - 4 * var1.vertexSize);
      }

   }

   public void calcQuadNormalTangent(WorldRenderer var1, int var2) {
      FloatBuffer var4 = var1.rawFloatBuffer;
      IntBuffer var5 = var1.rawIntBuffer;
      int var6 = var1.getBufferSize();
      float var7 = var4.get(var2 + 0 * this.vertexSize);
      float var8 = var4.get(var2 + 0 * this.vertexSize + 1);
      float var9 = var4.get(var2 + 0 * this.vertexSize + 2);
      float var10 = var4.get(var2 + 0 * this.vertexSize + this.offsetUV);
      float var11 = var4.get(var2 + 0 * this.vertexSize + this.offsetUV + 1);
      float var12 = var4.get(var2 + 1 * this.vertexSize);
      float var13 = var4.get(var2 + 1 * this.vertexSize + 1);
      float var14 = var4.get(var2 + 1 * this.vertexSize + 2);
      float var15 = var4.get(var2 + 1 * this.vertexSize + this.offsetUV);
      float var16 = var4.get(var2 + 1 * this.vertexSize + this.offsetUV + 1);
      float var17 = var4.get(var2 + 2 * this.vertexSize);
      float var18 = var4.get(var2 + 2 * this.vertexSize + 1);
      float var19 = var4.get(var2 + 2 * this.vertexSize + 2);
      float var20 = var4.get(var2 + 2 * this.vertexSize + this.offsetUV);
      float var21 = var4.get(var2 + 2 * this.vertexSize + this.offsetUV + 1);
      float var22 = var4.get(var2 + 3 * this.vertexSize);
      float var23 = var4.get(var2 + 3 * this.vertexSize + 1);
      float var24 = var4.get(var2 + 3 * this.vertexSize + 2);
      float var25 = var4.get(var2 + 3 * this.vertexSize + this.offsetUV);
      float var26 = var4.get(var2 + 3 * this.vertexSize + this.offsetUV + 1);
      float var27 = var17 - var7;
      float var28 = var18 - var8;
      float var29 = var19 - var9;
      float var30 = var22 - var12;
      float var31 = var23 - var13;
      float var32 = var24 - var14;
      float var33 = var28 * var32 - var31 * var29;
      float var34 = var29 * var30 - var32 * var27;
      float var35 = var27 * var31 - var30 * var28;
      float var36 = var33 * var33 + var34 * var34 + var35 * var35;
      float var37 = (double)var36 != (double)0.0F ? (float)((double)1.0F / Math.sqrt((double)var36)) : 1.0F;
      var33 *= var37;
      var34 *= var37;
      var35 *= var37;
      var27 = var12 - var7;
      var28 = var13 - var8;
      var29 = var14 - var9;
      float var38 = var15 - var10;
      float var39 = var16 - var11;
      var30 = var17 - var7;
      var31 = var18 - var8;
      var32 = var19 - var9;
      float var40 = var20 - var10;
      float var41 = var21 - var11;
      float var42 = var38 * var41 - var40 * var39;
      float var43 = var42 != 0.0F ? 1.0F / var42 : 1.0F;
      float var44 = (var41 * var27 - var39 * var30) * var43;
      float var45 = (var41 * var28 - var39 * var31) * var43;
      float var46 = (var41 * var29 - var39 * var32) * var43;
      float var47 = (var38 * var30 - var40 * var27) * var43;
      float var48 = (var38 * var31 - var40 * var28) * var43;
      float var49 = (var38 * var32 - var40 * var29) * var43;
      var36 = var44 * var44 + var45 * var45 + var46 * var46;
      var37 = (double)var36 != (double)0.0F ? (float)((double)1.0F / Math.sqrt((double)var36)) : 1.0F;
      var44 *= var37;
      var45 *= var37;
      var46 *= var37;
      var36 = var47 * var47 + var48 * var48 + var49 * var49;
      var37 = (double)var36 != (double)0.0F ? (float)((double)1.0F / Math.sqrt((double)var36)) : 1.0F;
      var47 *= var37;
      var48 *= var37;
      var49 *= var37;
      float var50 = var35 * var45 - var34 * var46;
      float var51 = var33 * var46 - var35 * var44;
      float var52 = var34 * var44 - var33 * var45;
      float var53 = var47 * var50 + var48 * var51 + var49 * var52 < 0.0F ? -1.0F : 1.0F;
      int var54 = (int)(var33 * 127.0F) & 255;
      int var55 = (int)(var34 * 127.0F) & 255;
      int var56 = (int)(var35 * 127.0F) & 255;
      int var57 = (var56 << 16) + (var55 << 8) + var54;
      var5.put(var2 + 0 * this.vertexSize + this.offsetNormal, var57);
      var5.put(var2 + 1 * this.vertexSize + this.offsetNormal, var57);
      var5.put(var2 + 2 * this.vertexSize + this.offsetNormal, var57);
      var5.put(var2 + 3 * this.vertexSize + this.offsetNormal, var57);
      int var58 = ((int)(var44 * 32767.0F) & '\uffff') + (((int)(var45 * 32767.0F) & '\uffff') << 16);
      int var59 = ((int)(var46 * 32767.0F) & '\uffff') + (((int)(var53 * 32767.0F) & '\uffff') << 16);
      var5.put(var2 + 0 * this.vertexSize + 10, var58);
      var5.put(var2 + 0 * this.vertexSize + 10 + 1, var59);
      var5.put(var2 + 1 * this.vertexSize + 10, var58);
      var5.put(var2 + 1 * this.vertexSize + 10 + 1, var59);
      var5.put(var2 + 2 * this.vertexSize + 10, var58);
      var5.put(var2 + 2 * this.vertexSize + 10 + 1, var59);
      var5.put(var2 + 3 * this.vertexSize + 10, var58);
      var5.put(var2 + 3 * this.vertexSize + 10 + 1, var59);
      float var60 = (var10 + var15 + var20 + var25) / 4.0F;
      float var61 = (var11 + var16 + var21 + var26) / 4.0F;
      var4.put(var2 + 0 * this.vertexSize + 8, var60);
      var4.put(var2 + 0 * this.vertexSize + 8 + 1, var61);
      var4.put(var2 + 1 * this.vertexSize + 8, var60);
      var4.put(var2 + 1 * this.vertexSize + 8 + 1, var61);
      var4.put(var2 + 2 * this.vertexSize + 8, var60);
      var4.put(var2 + 2 * this.vertexSize + 8 + 1, var61);
      var4.put(var2 + 3 * this.vertexSize + 8, var60);
      var4.put(var2 + 3 * this.vertexSize + 8 + 1, var61);
   }

   public static void processWorldRenderer_7(WorldRenderer var0) {
      if (var0.getVertexFormat().hasNormal() && var0.drawMode == 7 && var0.vertexCount % 4 == 0) {
         SVertexBuilder var2 = var0.o;
         processWorldRenderer_3(var0);
         int var3 = var0.vertexCount * var2.vertexSize;

         for(int var4 = 0; var4 < var3; var4 += var2.vertexSize * 4) {
            var2.calcQuadNormalTangent(var0, var4);
         }
      }

   }

   public static void drawArrays(int var0, int var1, int var2, WorldRenderer var3) {
      if (var2 != 0) {
         VertexFormat var5 = var3.getVertexFormat();
         int var6 = var5.getNextOffset();
         if (var6 == 56) {
            ByteBuffer var7 = var3.h();
            var7.position(32);
            GL20.glVertexAttribPointer(Shaders.midTexCoordAttrib, 2, 5126, false, var6, var7);
            var7.position(40);
            GL20.glVertexAttribPointer(Shaders.tangentAttrib, 4, 5122, false, var6, var7);
            var7.position(48);
            GL20.glVertexAttribPointer(Shaders.entityAttrib, 3, 5122, false, var6, var7);
            var7.position(0);
            GL20.glEnableVertexAttribArray(Shaders.midTexCoordAttrib);
            GL20.glEnableVertexAttribArray(Shaders.tangentAttrib);
            GL20.glEnableVertexAttribArray(Shaders.entityAttrib);
            GlStateManager.drawArrays(var0, var1, var2);
            GL20.glDisableVertexAttribArray(Shaders.midTexCoordAttrib);
            GL20.glDisableVertexAttribArray(Shaders.tangentAttrib);
            GL20.glDisableVertexAttribArray(Shaders.entityAttrib);
         } else {
            GlStateManager.drawArrays(var0, var1, var2);
         }
      }

   }
}
