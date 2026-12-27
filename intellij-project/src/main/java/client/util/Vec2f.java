package client.util;

import net.minecraft.entity.EntityLivingBase;

public class Vec2f {
   public static final Vec2f INSTANCE = new Vec2f(0.0F, 0.0F);
   public static final Vec2f INSTANCE_2 = new Vec2f(1.0F, 1.0F);
   public static final Vec2f INSTANCE_3 = new Vec2f(1.0F, 0.0F);
   public static final Vec2f INSTANCE_4 = new Vec2f(-1.0F, 0.0F);
   public static final Vec2f INSTANCE_5 = new Vec2f(0.0F, 1.0F);
   public static final Vec2f INSTANCE_6 = new Vec2f(0.0F, -1.0F);
   public static final Vec2f INSTANCE_7 = new Vec2f(Float.MAX_VALUE, Float.MAX_VALUE);
   public static final Vec2f INSTANCE_8 = new Vec2f(Float.MIN_VALUE, Float.MIN_VALUE);
   public final float x;
   public final float y;

   public Vec2f(float var1, float var2) {
      this.x = var1;
      this.y = var2;
   }

   public Vec2f computeVec2f(float var1) {
      return new Vec2f(this.x * var1, this.y * var1);
   }

   public float getFloatForVec2f_2(Vec2f var1) {
      return this.x * var1.x + this.y * var1.y;
   }

   public Vec2f getVec2fForVec2f(Vec2f var1) {
      return new Vec2f(this.x + var1.x, this.y + var1.y);
   }

   public Vec2f computeVec2f_2(float var1) {
      return new Vec2f(this.x + var1, this.y + var1);
   }

   public boolean isVec2f(Vec2f var1) {
      return this.x == var1.x && this.y == var1.y;
   }

   public Vec2f getVec2f() {
      float var1 = EntityLivingBase.u(this.x * this.x + this.y * this.y);
      return var1 < 1.0E-4F ? INSTANCE : new Vec2f(this.x / var1, this.y / var1);
   }

   public float length() {
      return EntityLivingBase.u(this.x * this.x + this.y * this.y);
   }

   public float lengthSquared() {
      return this.x * this.x + this.y * this.y;
   }

   public float getFloatForVec2f(Vec2f var1) {
      float var2 = var1.x - this.x;
      float var3 = var1.y - this.y;
      return var2 * var2 + var3 * var3;
   }

   public Vec2f getVec2f_2() {
      return new Vec2f(-this.x, -this.y);
   }
}
