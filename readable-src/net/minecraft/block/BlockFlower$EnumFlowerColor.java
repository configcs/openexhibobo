package net.minecraft.block;

import net.minecraft.init.Blocks;

public enum BlockFlower$EnumFlowerColor {
   YELLOW,
   RED;

   public static final BlockFlower$EnumFlowerColor[] $VALUES = c();

   public BlockFlower getBlock() {
      return this == YELLOW ? Blocks.yellow_flower : Blocks.red_flower;
   }

   public static BlockFlower$EnumFlowerColor[] c() {
      return new BlockFlower$EnumFlowerColor[]{YELLOW, RED};
   }
}
