package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockBed$EnumPartType implements IStringSerializable {
   HEAD("head"),
   FOOT("foot");

   public final String name;
   public static final BlockBed$EnumPartType[] $VALUES = f();

   BlockBed$EnumPartType(String arg2) {
      this.name = arg2;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static BlockBed$EnumPartType[] f() {
      return new BlockBed$EnumPartType[]{HEAD, FOOT};
   }
}
