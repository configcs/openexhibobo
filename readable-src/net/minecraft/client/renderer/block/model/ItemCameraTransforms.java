package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.GlStateManager;

public class ItemCameraTransforms {
   public static final ItemCameraTransforms DEFAULT = new ItemCameraTransforms();
   public static float Y = 0.0F;
   public static float N = 0.0F;
   public static float y = 0.0F;
   public static float R = 0.0F;
   public static float C = 0.0F;
   public static float O = 0.0F;
   public static float s = 0.0F;
   public static float a = 0.0F;
   public static float b = 0.0F;
   public final ItemTransformVec3f thirdPerson;
   public final ItemTransformVec3f firstPerson;
   public final ItemTransformVec3f head;
   public final ItemTransformVec3f gui;
   public final ItemTransformVec3f ground;
   public final ItemTransformVec3f fixed;

   public ItemCameraTransforms() {
      this(ItemTransformVec3f.DEFAULT, ItemTransformVec3f.DEFAULT, ItemTransformVec3f.DEFAULT, ItemTransformVec3f.DEFAULT, ItemTransformVec3f.DEFAULT, ItemTransformVec3f.DEFAULT);
   }

   public ItemCameraTransforms(ItemCameraTransforms var1) {
      this.thirdPerson = var1.thirdPerson;
      this.firstPerson = var1.firstPerson;
      this.head = var1.head;
      this.gui = var1.gui;
      this.ground = var1.ground;
      this.fixed = var1.fixed;
   }

   public ItemCameraTransforms(ItemTransformVec3f var1, ItemTransformVec3f var2, ItemTransformVec3f var3, ItemTransformVec3f var4, ItemTransformVec3f var5, ItemTransformVec3f var6) {
      this.thirdPerson = var1;
      this.firstPerson = var2;
      this.head = var3;
      this.gui = var4;
      this.ground = var5;
      this.fixed = var6;
   }

   public void applyTransform(ItemCameraTransforms$TransformType var1) {
      ItemTransformVec3f var2 = this.getTransform(var1);
      if (var2 != ItemTransformVec3f.DEFAULT) {
         GlStateManager.translate(var2.g.x + Y, var2.g.y + N, var2.g.z + y);
         GlStateManager.rotate(var2.L.y + C, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(var2.L.x + R, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(var2.L.z + O, 0.0F, 0.0F, 1.0F);
         GlStateManager.scale(var2.scale.x + s, var2.scale.y + a, var2.scale.z + b);
      }

   }

   public ItemTransformVec3f getTransform(ItemCameraTransforms$TransformType var1) {
      switch (var1.ordinal()) {
         case 1 -> {
            return this.thirdPerson;
         }
         case 2 -> {
            return this.firstPerson;
         }
         case 3 -> {
            return this.head;
         }
         case 4 -> {
            return this.gui;
         }
         case 5 -> {
            return this.ground;
         }
         case 6 -> {
            return this.fixed;
         }
         default -> {
            return ItemTransformVec3f.DEFAULT;
         }
      }
   }

   public boolean l(ItemCameraTransforms$TransformType var1) {
      return !this.getTransform(var1).equals(ItemTransformVec3f.DEFAULT);
   }
}
