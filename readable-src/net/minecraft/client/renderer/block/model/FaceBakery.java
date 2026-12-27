package net.minecraft.client.renderer.block.model;

import client.minecraft.Reflector;
import client.minecraft.Shaders;
import client.minecraft.VertexBuilderCallback;
import client.util.ModelLoader;
import net.minecraft.client.renderer.EnumFaceDirection;
import net.minecraft.client.renderer.EnumFaceDirection$Constants;
import net.minecraft.client.renderer.EnumFaceDirection$VertexInformation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class FaceBakery {
   public static final float SCALE_ROTATION_22_5 = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
   public static final float SCALE_ROTATION_GENERAL = 1.0F / (float)Math.cos(Math.PI / 4) - 1.0F;
   public static final long a = -5502347671676911616L;

   public BakedQuad makeBakedQuad(
      Vector3f var1,
      Vector3f var2,
      BlockPartFace var3,
      TextureAtlasSprite var4,
      EnumFacing var5,
      ModelRotation var6,
      BlockPartRotation var7,
      boolean var8,
      boolean var9
   ) {
      return this.R(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public BakedQuad R(
      Vector3f var1,
      Vector3f var2,
      BlockPartFace var3,
      TextureAtlasSprite var4,
      EnumFacing var5,
      VertexBuilderCallback var6,
      BlockPartRotation var7,
      boolean var8,
      boolean var9
   ) {
      int[] var10 = this.I(var3, var4, var5, this.getPositionsDiv16(var1, var2), var6, var7, var8, var9);
      EnumFacing var11 = getFacingFromVertexData(var10);
      if (var8) {
         this.lockUv(var10, var11, var3.blockFaceUV, var4);
      }

      if (var7 == null) {
         this.applyFacing(var10, var11);
      }

      if (Reflector.reflectorMethod_55.exists()) {
         Reflector.invokeStaticObject(Reflector.reflectorMethod_55, new Object[]{var10, var11});
      }

      return new BakedQuad(var10, var3.tintIndex, var11);
   }

   public int[] I(
      BlockPartFace var1,
      TextureAtlasSprite var2,
      EnumFacing var3,
      float[] var4,
      VertexBuilderCallback var5,
      BlockPartRotation var6,
      boolean var7,
      boolean var8
   ) {
      byte var10 = 28;
      if (Config.isShaders()) {
         var10 = 56;
      }

      int[] var11 = new int[var10];

      for (int var12 = 0; var12 < 4; var12++) {
         this.b(var11, var12, var3, var1, var4, var2, var5, var6, var7, var8);
      }

      return var11;
   }

   public int getFaceShadeColor(EnumFacing var1) {
      float var2 = P(var1);
      int var3 = MathHelper.clamp_int((int)(var2 * 255.0F), 0, 255);
      return (int)a | var3 << 16 | var3 << 8 | var3;
   }

   public static float P(EnumFacing var0) {
      switch (FaceBakery$1.$SwitchMap$net$minecraft$util$EnumFacing[var0.ordinal()]) {
         case 1:
            if (Config.isShaders()) {
               return Shaders.blockLightLevel05;
            }

            return 0.5F;
         case 2:
            return 1.0F;
         case 3:
         case 4:
            if (Config.isShaders()) {
               return Shaders.blockLightLevel08;
            }

            return 0.8F;
         case 5:
         case 6:
            if (Config.isShaders()) {
               return Shaders.blockLightLevel06;
            }

            return 0.6F;
         default:
            return 1.0F;
      }
   }

   public float[] getPositionsDiv16(Vector3f var1, Vector3f var2) {
      float[] var3 = new float[EnumFacing.values().length];
      var3[EnumFaceDirection$Constants.WEST_INDEX] = var1.x / 16.0F;
      var3[EnumFaceDirection$Constants.DOWN_INDEX] = var1.y / 16.0F;
      var3[EnumFaceDirection$Constants.NORTH_INDEX] = var1.z / 16.0F;
      var3[EnumFaceDirection$Constants.EAST_INDEX] = var2.x / 16.0F;
      var3[EnumFaceDirection$Constants.UP_INDEX] = var2.y / 16.0F;
      var3[EnumFaceDirection$Constants.SOUTH_INDEX] = var2.z / 16.0F;
      return var3;
   }

   public void b(
      int[] var1,
      int var2,
      EnumFacing var3,
      BlockPartFace var4,
      float[] var5,
      TextureAtlasSprite var6,
      VertexBuilderCallback var7,
      BlockPartRotation var8,
      boolean var9,
      boolean var10
   ) {
      EnumFacing var11 = var7.rotate(var3);
      int var12 = var10 ? this.getFaceShadeColor(var11) : -1;
      EnumFaceDirection$VertexInformation var13 = EnumFaceDirection.getFacing(var3).getVertexInformation(var2);
      Vector3f var14 = new Vector3f(var5[var13.xIndex], var5[var13.yIndex], var5[var13.zIndex]);
      this.rotatePart(var14, var8);
      int var15 = this.Y(var14, var3, var2, var7, var9);
      ModelLoader.processVector3f(var14);
      this.storeVertexData(var1, var15, var2, var14, var12, var6, var4.blockFaceUV);
   }

   public void storeVertexData(int[] var1, int var2, int var3, Vector3f var4, int var5, TextureAtlasSprite var6, BlockFaceUV var7) {
      int var8 = var1.length / 4;
      int var9 = var2 * var8;
      var1[var9] = Float.floatToRawIntBits(var4.x);
      var1[var9 + 1] = Float.floatToRawIntBits(var4.y);
      var1[var9 + 2] = Float.floatToRawIntBits(var4.z);
      var1[var9 + 3] = var5;
      var1[var9 + 4] = Float.floatToRawIntBits(var6.getInterpolatedU(var7.w(var3) * 0.999 + var7.w((var3 + 2) % 4) * 0.001));
      var1[var9 + 4 + 1] = Float.floatToRawIntBits(var6.getInterpolatedV(var7.r(var3) * 0.999 + var7.r((var3 + 2) % 4) * 0.001));
   }

   public void rotatePart(Vector3f var1, BlockPartRotation var2) {
      if (var2 != null) {
         Matrix4f var4 = this.getMatrixIdentity();
         Vector3f var5 = new Vector3f(0.0F, 0.0F, 0.0F);
         switch (FaceBakery$1.$SwitchMap$net$minecraft$util$EnumFacing$Axis[var2.axis.ordinal()]) {
            case 1:
               Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), var4, var4);
               var5.set(0.0F, 1.0F, 1.0F);
               break;
            case 2:
               Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), var4, var4);
               var5.set(1.0F, 0.0F, 1.0F);
               break;
            case 3:
               Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 0.0F, 1.0F), var4, var4);
               var5.set(1.0F, 1.0F, 0.0F);
         }

         if (var2.rescale) {
            if (Math.abs(var2.angle) == 22.5F) {
               var5.scale(SCALE_ROTATION_22_5);
            } else {
               var5.scale(SCALE_ROTATION_GENERAL);
            }

            Vector3f.add(var5, new Vector3f(1.0F, 1.0F, 1.0F), var5);
         } else {
            var5.set(1.0F, 1.0F, 1.0F);
         }

         this.rotateScale(var1, new Vector3f(var2.origin), var4, var5);
      }
   }

   public int rotateVertex(Vector3f var1, EnumFacing var2, int var3, ModelRotation var4, boolean var5) {
      return this.rotateVertex(var1, var2, var3, var4, var5);
   }

   public int Y(Vector3f var1, EnumFacing var2, int var3, VertexBuilderCallback var4, boolean var5) {
      if (var4 == ModelRotation.X0_Y0) {
         return var3;
      }

      if (Reflector.reflectorMethod_74.exists()) {
         Reflector.invokeStaticObject(Reflector.reflectorMethod_74, new Object[]{var1, var4.getMatrixState()});
      } else {
         this.rotateScale(var1, new Vector3f(0.5F, 0.5F, 0.5F), ((ModelRotation)var4).getMatrix4d(), new Vector3f(1.0F, 1.0F, 1.0F));
      }

      return var4.rotate(var2, var3);
   }

   public void rotateScale(Vector3f var1, Vector3f var2, Matrix4f var3, Vector3f var4) {
      Vector4f var5 = new Vector4f(var1.x - var2.x, var1.y - var2.y, var1.z - var2.z, 1.0F);
      Matrix4f.transform(var3, var5, var5);
      var5.x = var5.x * var4.x;
      var5.y = var5.y * var4.y;
      var5.z = var5.z * var4.z;
      var1.set(var5.x + var2.x, var5.y + var2.y, var5.z + var2.z);
   }

   public Matrix4f getMatrixIdentity() {
      Matrix4f var1 = new Matrix4f();
      var1.setIdentity();
      return var1;
   }

   public static EnumFacing getFacingFromVertexData(int[] var0) {
      int var2 = var0.length / 4;
      int var3 = var2 * 2;
      int var4 = var2 * 3;
      Vector3f var5 = new Vector3f(Float.intBitsToFloat(var0[0]), Float.intBitsToFloat(var0[1]), Float.intBitsToFloat(var0[2]));
      Vector3f var6 = new Vector3f(Float.intBitsToFloat(var0[var2]), Float.intBitsToFloat(var0[var2 + 1]), Float.intBitsToFloat(var0[var2 + 2]));
      Vector3f var7 = new Vector3f(Float.intBitsToFloat(var0[var3]), Float.intBitsToFloat(var0[var3 + 1]), Float.intBitsToFloat(var0[var3 + 2]));
      Vector3f var8 = new Vector3f();
      Vector3f var9 = new Vector3f();
      Vector3f var10 = new Vector3f();
      Vector3f.sub(var5, var6, var8);
      Vector3f.sub(var7, var6, var9);
      Vector3f.cross(var9, var8, var10);
      float var11 = (float)Math.sqrt(var10.x * var10.x + var10.y * var10.y + var10.z * var10.z);
      var10.x /= var11;
      var10.y /= var11;
      var10.z /= var11;
      EnumFacing var12 = null;
      float var13 = 0.0F;

      for (EnumFacing var17 : EnumFacing.values()) {
         Vec3i var18 = var17.getDirectionVec();
         Vector3f var19 = new Vector3f(var18.getX(), var18.getY(), var18.getZ());
         float var20 = Vector3f.dot(var10, var19);
         if (var20 >= 0.0F && var20 > var13) {
            var13 = var20;
            var12 = var17;
         }
      }

      return var12 == null ? EnumFacing.UP : var12;
   }

   public void lockUv(int[] var1, EnumFacing var2, BlockFaceUV var3, TextureAtlasSprite var4) {
      for (int var6 = 0; var6 < 4; var6++) {
         this.lockVertexUv(var6, var1, var2, var3, var4);
      }
   }

   public void applyFacing(int[] var1, EnumFacing var2) {
      int[] var4 = new int[var1.length];
      System.arraycopy(var1, 0, var4, 0, var1.length);
      float[] var5 = new float[EnumFacing.values().length];
      var5[EnumFaceDirection$Constants.WEST_INDEX] = 999.0F;
      var5[EnumFaceDirection$Constants.DOWN_INDEX] = 999.0F;
      var5[EnumFaceDirection$Constants.NORTH_INDEX] = 999.0F;
      var5[EnumFaceDirection$Constants.EAST_INDEX] = -999.0F;
      var5[EnumFaceDirection$Constants.UP_INDEX] = -999.0F;
      var5[EnumFaceDirection$Constants.SOUTH_INDEX] = -999.0F;
      int var6 = var1.length / 4;

      for (int var7 = 0; var7 < 4; var7++) {
         int var8 = var6 * var7;
         float var9 = Float.intBitsToFloat(var4[var8]);
         float var10 = Float.intBitsToFloat(var4[var8 + 1]);
         float var11 = Float.intBitsToFloat(var4[var8 + 2]);
         if (var9 < var5[EnumFaceDirection$Constants.WEST_INDEX]) {
            var5[EnumFaceDirection$Constants.WEST_INDEX] = var9;
         }

         if (var10 < var5[EnumFaceDirection$Constants.DOWN_INDEX]) {
            var5[EnumFaceDirection$Constants.DOWN_INDEX] = var10;
         }

         if (var11 < var5[EnumFaceDirection$Constants.NORTH_INDEX]) {
            var5[EnumFaceDirection$Constants.NORTH_INDEX] = var11;
         }

         if (var9 > var5[EnumFaceDirection$Constants.EAST_INDEX]) {
            var5[EnumFaceDirection$Constants.EAST_INDEX] = var9;
         }

         if (var10 > var5[EnumFaceDirection$Constants.UP_INDEX]) {
            var5[EnumFaceDirection$Constants.UP_INDEX] = var10;
         }

         if (var11 > var5[EnumFaceDirection$Constants.SOUTH_INDEX]) {
            var5[EnumFaceDirection$Constants.SOUTH_INDEX] = var11;
         }
      }

      EnumFaceDirection var19 = EnumFaceDirection.getFacing(var2);

      for (int var20 = 0; var20 < 4; var20++) {
         int var21 = var6 * var20;
         EnumFaceDirection$VertexInformation var22 = var19.getVertexInformation(var20);
         float var23 = var5[var22.xIndex];
         float var12 = var5[var22.yIndex];
         float var13 = var5[var22.zIndex];
         var1[var21] = Float.floatToRawIntBits(var23);
         var1[var21 + 1] = Float.floatToRawIntBits(var12);
         var1[var21 + 2] = Float.floatToRawIntBits(var13);

         for (int var14 = 0; var14 < 4; var14++) {
            int var15 = var6 * var14;
            float var16 = Float.intBitsToFloat(var4[var15]);
            float var17 = Float.intBitsToFloat(var4[var15 + 1]);
            float var18 = Float.intBitsToFloat(var4[var15 + 2]);
            if (MathHelper.epsilonEquals(var23, var16) && MathHelper.epsilonEquals(var12, var17) && MathHelper.epsilonEquals(var13, var18)) {
               var1[var21 + 4] = var4[var15 + 4];
               var1[var21 + 4 + 1] = var4[var15 + 4 + 1];
            }
         }
      }
   }

   public void lockVertexUv(int var1, int[] var2, EnumFacing var3, BlockFaceUV var4, TextureAtlasSprite var5) {
      int var7 = var2.length / 4;
      int var8 = var7 * var1;
      float var9 = Float.intBitsToFloat(var2[var8]);
      float var10 = Float.intBitsToFloat(var2[var8 + 1]);
      float var11 = Float.intBitsToFloat(var2[var8 + 2]);
      if (var9 < -0.1F || var9 >= 1.1F) {
         var9 -= MathHelper.floorFloat(var9);
      }

      if (var10 < -0.1F || var10 >= 1.1F) {
         var10 -= MathHelper.floorFloat(var10);
      }

      if (var11 < -0.1F || var11 >= 1.1F) {
         var11 -= MathHelper.floorFloat(var11);
      }

      float var12 = 0.0F;
      float var13 = 0.0F;
      switch (FaceBakery$1.$SwitchMap$net$minecraft$util$EnumFacing[var3.ordinal()]) {
         case 1:
            var12 = var9 * 16.0F;
            var13 = (1.0F - var11) * 16.0F;
            break;
         case 2:
            var12 = var9 * 16.0F;
            var13 = var11 * 16.0F;
            break;
         case 3:
            var12 = (1.0F - var9) * 16.0F;
            var13 = (1.0F - var10) * 16.0F;
            break;
         case 4:
            var12 = var9 * 16.0F;
            var13 = (1.0F - var10) * 16.0F;
            break;
         case 5:
            var12 = var11 * 16.0F;
            var13 = (1.0F - var10) * 16.0F;
            break;
         case 6:
            var12 = (1.0F - var11) * 16.0F;
            var13 = (1.0F - var10) * 16.0F;
      }

      int var14 = var4.Q(var1) * var7;
      var2[var14 + 4] = Float.floatToRawIntBits(var5.getInterpolatedU(var12));
      var2[var14 + 4 + 1] = Float.floatToRawIntBits(var5.getInterpolatedV(var13));
   }
}
