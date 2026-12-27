package net.minecraft.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;

public enum EnumChatFormatting {
   BLACK("BLACK", '0', 0),
   DARK_BLUE("DARK_BLUE", '1', 1),
   DARK_GREEN("DARK_GREEN", '2', 2),
   DARK_AQUA("DARK_AQUA", '3', 3),
   DARK_RED("DARK_RED", '4', 4),
   DARK_PURPLE("DARK_PURPLE", '5', 5),
   GOLD("GOLD", '6', 6),
   GRAY("GRAY", '7', 7),
   DARK_GRAY("DARK_GRAY", '8', 8),
   BLUE("BLUE", '9', 9),
   GREEN("GREEN", 'a', 10),
   AQUA("AQUA", 'b', 11),
   RED("RED", 'c', 12),
   LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13),
   YELLOW("YELLOW", 'e', 14),
   WHITE("WHITE", 'f', 15),
   OBFUSCATED("OBFUSCATED", 'k', true),
   BOLD("BOLD", 'l', true),
   STRIKETHROUGH("STRIKETHROUGH", 'm', true),
   UNDERLINE("UNDERLINE", 'n', true),
   ITALIC("ITALIC", 'o', true),
   RESET("RESET", 'r', -1);

   public static final Map nameMapping = Maps.newHashMap();
   public static final Pattern formattingCodePattern = Pattern.compile("(?i)" + '§' + "[0-9A-FK-OR]");
   public final String name;
   public final char formattingCode;
   public final boolean fancyStyling;
   public final String s;
   public final int colorIndex;
   public static final EnumChatFormatting[] $VALUES = a();

   public static String H(String var0) {
      return var0.toLowerCase().replaceAll("[^a-z]", "");
   }

   EnumChatFormatting(String arg2, char arg3, int arg4) {
      this(arg2, arg3, false, arg4);
   }

   EnumChatFormatting(String arg2, char arg3, boolean arg4) {
      this(arg2, arg3, arg4, -1);
   }

   EnumChatFormatting(String arg2, char arg3, boolean arg4, int arg5) {
      this.name = arg2;
      this.formattingCode = arg3;
      this.fancyStyling = arg4;
      this.colorIndex = arg5;
      this.s = "§" + arg3;
   }

   public int getColorIndex() {
      return this.colorIndex;
   }

   public boolean isFancyStyling() {
      return this.fancyStyling;
   }

   public boolean isColor() {
      return !this.fancyStyling && this != RESET;
   }

   public String getFriendlyName() {
      return this.name().toLowerCase();
   }

   @Override
   public String toString() {
      return this.s;
   }

   public static String getTextWithoutFormattingCodes(String var0) {
      return var0 == null ? null : formattingCodePattern.matcher(var0).replaceAll("");
   }

   public static EnumChatFormatting getValueByName(String var0) {
      return var0 == null ? null : (EnumChatFormatting)nameMapping.get(H(var0));
   }

   public static EnumChatFormatting r(int var0) {
      if (var0 < 0) {
         return RESET;
      }

      for (EnumChatFormatting var5 : values()) {
         if (var5.getColorIndex() == var0) {
            return var5;
         }
      }

      return null;
   }

   public static Collection getValidValues(boolean var0, boolean var1) {
      ArrayList var3 = Lists.newArrayList();

      for (EnumChatFormatting var7 : values()) {
         if ((!var7.isColor() || var0) && (!var7.isFancyStyling() || var1)) {
            var3.add(var7.getFriendlyName());
         }
      }

      return var3;
   }

   public static EnumChatFormatting[] a() {
      return new EnumChatFormatting[]{
         BLACK,
         DARK_BLUE,
         DARK_GREEN,
         DARK_AQUA,
         DARK_RED,
         DARK_PURPLE,
         GOLD,
         GRAY,
         DARK_GRAY,
         BLUE,
         GREEN,
         AQUA,
         RED,
         LIGHT_PURPLE,
         YELLOW,
         WHITE,
         OBFUSCATED,
         BOLD,
         STRIKETHROUGH,
         UNDERLINE,
         ITALIC,
         RESET
      };
   }

   static {
      for (EnumChatFormatting var9 : values()) {
         nameMapping.put(H(var9.name), var9);
      }
   }
}
