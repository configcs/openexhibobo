package net.minecraft.entity.passive;

public enum EntityRabbit$EnumMoveType {
   NONE(0.0F, 0.0F, 30, 1),
   HOP(0.8F, 0.2F, 20, 10),
   STEP(1.0F, 0.45F, 14, 14),
   SPRINT(1.75F, 0.4F, 1, 8),
   ATTACK(2.0F, 0.7F, 7, 8);

   public final float n;
   public final float q;
   public final int r;
   public final int L;
   public static final EntityRabbit$EnumMoveType[] $VALUES = L();

   EntityRabbit$EnumMoveType(float arg2, float arg3, int arg4, int arg5) {
      this.n = arg2;
      this.q = arg3;
      this.r = arg4;
      this.L = arg5;
   }

   public float l() {
      return this.n;
   }

   public float T() {
      return this.q;
   }

   public int n() {
      return this.r;
   }

   public int Y() {
      return this.L;
   }

   public static EntityRabbit$EnumMoveType[] L() {
      return new EntityRabbit$EnumMoveType[]{NONE, HOP, STEP, SPRINT, ATTACK};
   }
}
