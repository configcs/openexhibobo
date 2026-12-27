package client.minecraft;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;

public enum ModelPartField {
   POS_X("tx"),
   POS_Y("ty"),
   POS_Z("tz"),
   ANGLE_X("rx"),
   ANGLE_Y("ry"),
   ANGLE_Z("rz"),
   OFFSET_X("ox"),
   OFFSET_Y("oy"),
   OFFSET_Z("oz"),
   SCALE_X("sx"),
   SCALE_Y("sy"),
   SCALE_Z("sz");

   public String key;
   public static ModelPartField[] VALUES = values();
   public static final ModelPartField[] modelPartFieldArray = getModelPartFieldArray();

   ModelPartField(String arg2) {
      this.key = arg2;
   }

   public String getText() {
      return this.key;
   }

   public float getFloatForModelRenderer(ModelRenderer var1) {
      switch (this) {
         case POS_X:
            return var1.rotationPointX;
         case POS_Y:
            return var1.rotationPointY;
         case POS_Z:
            return var1.rotationPointZ;
         case ANGLE_X:
            return var1.rotateAngleX;
         case ANGLE_Y:
            return var1.rotateAngleY;
         case ANGLE_Z:
            return var1.rotateAngleZ;
         case OFFSET_X:
            return var1.c;
         case OFFSET_Y:
            return var1.u;
         case OFFSET_Z:
            return var1.X;
         case SCALE_X:
            return var1.G;
         case SCALE_Y:
            return var1.z;
         case SCALE_Z:
            return var1.o;
         default:
            Config.warn("GetFloat not supported for: " + this);
            return 0.0F;
      }
   }

   public void setFloatForModelRenderer(ModelRenderer var1, float var2) {
      switch (this) {
         case POS_X:
            var1.rotationPointX = var2;
            return;
         case POS_Y:
            var1.rotationPointY = var2;
            return;
         case POS_Z:
            var1.rotationPointZ = var2;
            return;
         case ANGLE_X:
            var1.rotateAngleX = var2;
            return;
         case ANGLE_Y:
            var1.rotateAngleY = var2;
            return;
         case ANGLE_Z:
            var1.rotateAngleZ = var2;
            return;
         case OFFSET_X:
            var1.c = var2;
            return;
         case OFFSET_Y:
            var1.u = var2;
            return;
         case OFFSET_Z:
            var1.X = var2;
            return;
         case SCALE_X:
            var1.G = var2;
            return;
         case SCALE_Y:
            var1.z = var2;
            return;
         case SCALE_Z:
            var1.o = var2;
            return;
         default:
            Config.warn("SetFloat not supported for: " + this);
      }
   }

   public static ModelPartField computeModelPartField(String var0) {
      for (int var2 = 0; var2 < VALUES.length; var2++) {
         ModelPartField var3 = VALUES[var2];
         if (var3.getText().equals(var0)) {
            return var3;
         }
      }

      return null;
   }

   public static ModelPartField[] getModelPartFieldArray() {
      return new ModelPartField[]{POS_X, POS_Y, POS_Z, ANGLE_X, ANGLE_Y, ANGLE_Z, OFFSET_X, OFFSET_Y, OFFSET_Z, SCALE_X, SCALE_Y, SCALE_Z};
   }
}
