package net.minecraft.item;

import net.minecraft.block.material.MapColor;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IStringSerializable;

public enum EnumDyeColor implements IStringSerializable {
   WHITE(0, 15, "white", "white", MapColor.p, EnumChatFormatting.WHITE),
   ORANGE(1, 14, "orange", "orange", MapColor.adobeColor, EnumChatFormatting.GOLD),
   MAGENTA(2, 13, "magenta", "magenta", MapColor.Q, EnumChatFormatting.AQUA),
   LIGHT_BLUE(3, 12, "light_blue", "lightBlue", MapColor.H, EnumChatFormatting.BLUE),
   YELLOW(4, 11, "yellow", "yellow", MapColor.yellowColor, EnumChatFormatting.YELLOW),
   LIME(5, 10, "lime", "lime", MapColor.limeColor, EnumChatFormatting.GREEN),
   PINK(6, 9, "pink", "pink", MapColor.a, EnumChatFormatting.LIGHT_PURPLE),
   GRAY(7, 8, "gray", "gray", MapColor.U, EnumChatFormatting.DARK_GRAY),
   SILVER(8, 7, "silver", "silver", MapColor.L, EnumChatFormatting.GRAY),
   CYAN(9, 6, "cyan", "cyan", MapColor.y, EnumChatFormatting.DARK_AQUA),
   PURPLE(10, 5, "purple", "purple", MapColor.purpleColor, EnumChatFormatting.DARK_PURPLE),
   BLUE(11, 4, "blue", "blue", MapColor.s, EnumChatFormatting.DARK_BLUE),
   BROWN(12, 3, "brown", "brown", MapColor.brownColor, EnumChatFormatting.GOLD),
   GREEN(13, 2, "green", "green", MapColor.greenColor, EnumChatFormatting.DARK_GREEN),
   RED(14, 1, "red", "red", MapColor.redColor, EnumChatFormatting.DARK_RED),
   BLACK(15, 0, "black", "black", MapColor.blackColor, EnumChatFormatting.BLACK);

   public static final EnumDyeColor[] META_LOOKUP = new EnumDyeColor[values().length];
   public static final EnumDyeColor[] DYE_DMG_LOOKUP = new EnumDyeColor[values().length];
   public final int i;
   public final int c;
   public final String name;
   public final String x;
   public final MapColor mapColor;
   public final EnumChatFormatting chatColor;

   EnumDyeColor(int arg2, int arg3, String arg4, String arg5, MapColor arg6, EnumChatFormatting arg7) {
      this.i = arg2;
      this.c = arg3;
      this.name = arg4;
      this.x = arg5;
      this.mapColor = arg6;
      this.chatColor = arg7;
   }

   public int S() {
      return this.i;
   }

   public int k() {
      return this.c;
   }

   public String I() {
      return this.x;
   }

   public MapColor getMapColor() {
      return this.mapColor;
   }

   public static EnumDyeColor byDyeDamage(int var0) {
      if (var0 < 0 || var0 >= DYE_DMG_LOOKUP.length) {
         var0 = 0;
      }

      return DYE_DMG_LOOKUP[var0];
   }

   public static EnumDyeColor byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String toString() {
      return this.x;
   }

   @Override
   public String getName() {
      return this.name;
   }

   static {
      for (EnumDyeColor var9 : values()) {
         META_LOOKUP[var9.S()] = var9;
         DYE_DMG_LOOKUP[var9.k()] = var9;
      }
   }
}
