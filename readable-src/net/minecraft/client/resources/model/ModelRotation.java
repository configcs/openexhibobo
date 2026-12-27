package net.minecraft.client.resources.model;

import client.minecraft.Reflector;
import client.minecraft.VertexBuilderCallback;
import client.misc.MatrixState;
import client.util.OptionalFunction;
import com.google.common.base.Optional;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

public enum ModelRotation implements OptionalFunction, VertexBuilderCallback {
   X0_Y0(0, 0),
   X0_Y90(0, 90),
   X0_Y180(0, 180),
   X0_Y270(0, 270),
   X90_Y0(90, 0),
   X90_Y90(90, 90),
   X90_Y180(90, 180),
   X90_Y270(90, 270),
   X180_Y0(180, 0),
   X180_Y90(180, 90),
   X180_Y180(180, 180),
   X180_Y270(180, 270),
   X270_Y0(270, 0),
   X270_Y90(270, 90),
   X270_Y180(270, 180),
   X270_Y270(270, 270);

   public static final Map mapRotations = Maps.newHashMap();
   public final int combinedXY;
   public final Matrix4f matrix4d;
   public final int quartersX;
   public final int quartersY;
   public static final ModelRotation[] $VALUES = I();

   public static int combineXY(int var0, int var1) {
      return var0 * 360 + var1;
   }

   ModelRotation(int arg2, int arg3) {
      this.combinedXY = combineXY(arg2, arg3);
      this.matrix4d = new Matrix4f();
      Matrix4f var5 = new Matrix4f();
      var5.setIdentity();
      Matrix4f.rotate(-arg2 * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), var5, var5);
      this.quartersX = MathHelper.abs_int(arg2 / 90);
      Matrix4f var6 = new Matrix4f();
      var6.setIdentity();
      Matrix4f.rotate(-arg3 * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), var6, var6);
      this.quartersY = MathHelper.abs_int(arg3 / 90);
      Matrix4f.mul(var6, var5, this.matrix4d);
   }

   public Matrix4f getMatrix4d() {
      return this.matrix4d;
   }

   public EnumFacing rotateFace(EnumFacing var1) {
      EnumFacing var3 = var1;

      for (int var4 = 0; var4 < this.quartersX; var4++) {
         var3 = var3.rotateAround(EnumFacing$Axis.X);
      }

      if (var3.getAxis() != EnumFacing$Axis.Y) {
         for (int var5 = 0; var5 < this.quartersY; var5++) {
            var3 = var3.rotateAround(EnumFacing$Axis.Y);
         }
      }

      return var3;
   }

   public int rotateVertex(EnumFacing var1, int var2) {
      int var4 = var2;
      if (var1.getAxis() == EnumFacing$Axis.X) {
         var4 = (var2 + this.quartersX) % 4;
      }

      EnumFacing var5 = var1;

      for (int var6 = 0; var6 < this.quartersX; var6++) {
         var5 = var5.rotateAround(EnumFacing$Axis.X);
      }

      if (var5.getAxis() == EnumFacing$Axis.Y) {
         var4 = (var4 + this.quartersY) % 4;
      }

      return var4;
   }

   public static ModelRotation getModelRotation(int var0, int var1) {
      return (ModelRotation)mapRotations.get(combineXY(MathHelper.normalizeAngle(var0, 360), MathHelper.normalizeAngle(var1, 360)));
   }

   @Override
   public Optional apply(Optional var1) {
      return (Optional)Reflector.invokeStaticObject(Reflector.reflectorMethod_52, new Object[]{this.getMatrixState(), var1});
   }

   @Override
   public MatrixState getMatrixState() {
      return Reflector.reflectorMethod_61.exists()
         ? (MatrixState)Reflector.invokeStaticObject(Reflector.reflectorMethod_61, new Object[]{this})
         : new MatrixState(this.getMatrix4d());
   }

   @Override
   public EnumFacing rotate(EnumFacing var1) {
      return this.rotateFace(var1);
   }

   @Override
   public int rotate(EnumFacing var1, int var2) {
      return this.rotateVertex(var1, var2);
   }

   public static ModelRotation[] I() {
      return new ModelRotation[]{
         X0_Y0, X0_Y90, X0_Y180, X0_Y270, X90_Y0, X90_Y90, X90_Y180, X90_Y270, X180_Y0, X180_Y90, X180_Y180, X180_Y270, X270_Y0, X270_Y90, X270_Y180, X270_Y270
      };
   }

   static {
      for (ModelRotation var9 : values()) {
         mapRotations.put(var9.combinedXY, var9);
      }
   }
}
