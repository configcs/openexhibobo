package net.minecraft.world.chunk;

public enum Chunk$EnumCreateEntityType {
   IMMEDIATE,
   QUEUED,
   CHECK;

   public static final Chunk$EnumCreateEntityType[] $VALUES = y();

   public static Chunk$EnumCreateEntityType[] y() {
      return new Chunk$EnumCreateEntityType[]{IMMEDIATE, QUEUED, CHECK};
   }
}
