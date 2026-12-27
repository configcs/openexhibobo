package net.minecraft.util;

public enum MovingObjectPosition$MovingObjectType {
   MISS,
   BLOCK,
   ENTITY;

   public static final MovingObjectPosition$MovingObjectType[] $VALUES = G();

   public static MovingObjectPosition$MovingObjectType[] G() {
      return new MovingObjectPosition$MovingObjectType[]{MISS, BLOCK, ENTITY};
   }
}
