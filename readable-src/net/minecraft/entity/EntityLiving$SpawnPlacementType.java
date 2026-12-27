package net.minecraft.entity;

public enum EntityLiving$SpawnPlacementType {
   ON_GROUND,
   IN_AIR,
   IN_WATER;

   public static final EntityLiving$SpawnPlacementType[] $VALUES = k();

   public static EntityLiving$SpawnPlacementType[] k() {
      return new EntityLiving$SpawnPlacementType[]{ON_GROUND, IN_AIR, IN_WATER};
   }
}
