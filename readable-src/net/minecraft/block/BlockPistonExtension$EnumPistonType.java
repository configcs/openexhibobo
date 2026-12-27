package net.minecraft.block;

import net.minecraft.util.IStringSerializable;

public enum BlockPistonExtension$EnumPistonType implements IStringSerializable {
   DEFAULT("normal"),
   STICKY("sticky");

   public final String VARIANT;
   public static final BlockPistonExtension$EnumPistonType[] $VALUES = H();

   BlockPistonExtension$EnumPistonType(String arg2) {
      this.VARIANT = arg2;
   }

   @Override
   public String toString() {
      return this.VARIANT;
   }

   @Override
   public String getName() {
      return this.VARIANT;
   }

   public static BlockPistonExtension$EnumPistonType[] H() {
      return new BlockPistonExtension$EnumPistonType[]{DEFAULT, STICKY};
   }
}
