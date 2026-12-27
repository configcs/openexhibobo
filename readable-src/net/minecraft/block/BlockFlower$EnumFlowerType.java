package net.minecraft.block;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.util.IStringSerializable;

public enum BlockFlower$EnumFlowerType implements IStringSerializable {
   DANDELION(BlockFlower$EnumFlowerColor.YELLOW, 0, "dandelion"),
   POPPY(BlockFlower$EnumFlowerColor.RED, 0, "poppy"),
   BLUE_ORCHID(BlockFlower$EnumFlowerColor.RED, 1, "blue_orchid", "blueOrchid"),
   ALLIUM(BlockFlower$EnumFlowerColor.RED, 2, "allium"),
   HOUSTONIA(BlockFlower$EnumFlowerColor.RED, 3, "houstonia"),
   RED_TULIP(BlockFlower$EnumFlowerColor.RED, 4, "red_tulip", "tulipRed"),
   ORANGE_TULIP(BlockFlower$EnumFlowerColor.RED, 5, "orange_tulip", "tulipOrange"),
   WHITE_TULIP(BlockFlower$EnumFlowerColor.RED, 6, "white_tulip", "tulipWhite"),
   PINK_TULIP(BlockFlower$EnumFlowerColor.RED, 7, "pink_tulip", "tulipPink"),
   OXEYE_DAISY(BlockFlower$EnumFlowerColor.RED, 8, "oxeye_daisy", "oxeyeDaisy");

   public static final BlockFlower$EnumFlowerType[][] TYPES_FOR_BLOCK = new BlockFlower$EnumFlowerType[BlockFlower$EnumFlowerColor.values().length][];
   public final BlockFlower$EnumFlowerColor blockType;
   public final int meta;
   public final String name;
   public final String H;
   public static final BlockFlower$EnumFlowerType[] $VALUES = P();

   BlockFlower$EnumFlowerType(BlockFlower$EnumFlowerColor arg2, int arg3, String arg4) {
      this(arg2, arg3, arg4, arg4);
   }

   BlockFlower$EnumFlowerType(BlockFlower$EnumFlowerColor arg2, int arg3, String arg4, String arg5) {
      this.blockType = arg2;
      this.meta = arg3;
      this.name = arg4;
      this.H = arg5;
   }

   public BlockFlower$EnumFlowerColor getBlockType() {
      return this.blockType;
   }

   public int getMeta() {
      return this.meta;
   }

   public static BlockFlower$EnumFlowerType getType(BlockFlower$EnumFlowerColor var0, int var1) {
      BlockFlower$EnumFlowerType[] var2 = TYPES_FOR_BLOCK[var0.ordinal()];
      if (var1 < 0 || var1 >= var2.length) {
         var1 = 0;
      }

      return var2[var1];
   }

   public static BlockFlower$EnumFlowerType[] getTypes(BlockFlower$EnumFlowerColor var0) {
      return TYPES_FOR_BLOCK[var0.ordinal()];
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String Q() {
      return this.H;
   }

   public static BlockFlower$EnumFlowerType[] P() {
      return new BlockFlower$EnumFlowerType[]{DANDELION, POPPY, BLUE_ORCHID, ALLIUM, HOUSTONIA, RED_TULIP, ORANGE_TULIP, WHITE_TULIP, PINK_TULIP, OXEYE_DAISY};
   }

   static {
      for (BlockFlower$EnumFlowerColor var9 : BlockFlower$EnumFlowerColor.values()) {
         Collection var10 = Collections2.filter(Lists.newArrayList(values()), new BlockFlower$EnumFlowerType$1(var9));
         TYPES_FOR_BLOCK[var9.ordinal()] = (BlockFlower$EnumFlowerType[]) var10.toArray(new BlockFlower$EnumFlowerType[var10.size()]);
   }
   }
}
