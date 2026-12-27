package client.minecraft;

import client.util.StringPathUtils;
import java.util.Arrays;
import java.util.regex.Pattern;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.src.Config;
import org.apache.commons.lang3.StringEscapeUtils;

public class NbtTagValue {
   public String[] textArray = null;
   public String tagName = null;
   public boolean isInverted = false;
   public int matchType = 0;
   public String pattern = null;
   public int hexColorMode = 0;
   public static final int MATCH_TYPE_EQUALS = 0;
   public static final int MATCH_TYPE_PATTERN = 1;
   public static final int MATCH_TYPE_IPATTERN = 2;
   public static final int MATCH_TYPE_REGEX = 3;
   public static final int MATCH_TYPE_IREGEX = 4;
   public static final String PREFIX_PATTERN = "pattern:";
   public static final String PREFIX_IPATTERN = "ipattern:";
   public static final String PREFIX_REGEX = "regex:";
   public static final String PREFIX_IREGEX = "iregex:";
   public static final int FORMAT_DECIMAL = 0;
   public static final int FORMAT_HEX = 1;
   public static final String HEX_PREFIX = "#";
   public static final Pattern PATTERN = Pattern.compile("^#[0-9a-f]{6}+$");

   public NbtTagValue(String var1, String var2) {
      String[] var4 = Config.tokenize(var1, ".");
      this.textArray = (String[])Arrays.copyOfRange(var4, 0, var4.length - 1);
      this.tagName = var4[var4.length - 1];
      if (var2.startsWith("!")) {
         this.isInverted = true;
         var2 = var2.substring(1);
      }

      if (var2.startsWith("pattern:")) {
         this.matchType = 1;
         var2 = var2.substring("pattern:".length());
      } else if (var2.startsWith("ipattern:")) {
         this.matchType = 2;
         var2 = var2.substring("ipattern:".length()).toLowerCase();
      } else if (var2.startsWith("regex:")) {
         this.matchType = 3;
         var2 = var2.substring("regex:".length());
      } else if (var2.startsWith("iregex:")) {
         this.matchType = 4;
         var2 = var2.substring("iregex:".length()).toLowerCase();
      } else {
         this.matchType = 0;
      }

      var2 = StringEscapeUtils.unescapeJava(var2);
      if (this.matchType == 0 && PATTERN.matcher(var2).matches()) {
         this.hexColorMode = 1;
      }

      this.pattern = var2;
   }

   public boolean isNBTTagCompound_2(NBTTagCompound var1) {
      return this.isInverted != this.isNBTTagCompound(var1);
   }

   public boolean isNBTTagCompound(NBTTagCompound var1) {
      if (var1 == null) {
         return false;
      } else {
         Object var3 = var1;

         for(int var4 = 0; var4 < this.textArray.length; ++var4) {
            String var5 = this.textArray[var4];
            var3 = computeNBTBase((NBTBase)var3, var5);
            if (var3 == null) {
               return false;
            }
         }

         if (this.tagName.equals("*")) {
            return this.isNBTBase_2((NBTBase)var3);
         } else {
            NBTBase var6 = computeNBTBase((NBTBase)var3, this.tagName);
            if (var6 == null) {
               return false;
            } else {
               return this.isNBTBase(var6);
            }
         }
      }
   }

   public boolean isNBTBase_2(NBTBase var1) {
      if (var1 instanceof NBTTagCompound var3) {
         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(var3.getKeySet())) {
            NBTBase var6 = var3.getTag(var5);
            if (this.isNBTBase(var6)) {
               return true;
            }
         }
      }

      if (var1 instanceof NBTTagList var7) {
         int var8 = var7.tagCount();

         for(int var9 = 0; var9 < var8; ++var9) {
            NBTBase var10 = var7.get(var9);
            if (this.isNBTBase(var10)) {
               return true;
            }
         }
      }

      return false;
   }

   public static NBTBase computeNBTBase(NBTBase var0, String var1) {
      if (var0 instanceof NBTTagCompound var4) {
         return var4.getTag(var1);
      } else if (var0 instanceof NBTTagList var2) {
         if (var1.equals("count")) {
            return new NBTTagInt(var2.tagCount());
         } else {
            int var3 = Config.parseInt(var1, -1);
            return var3 >= 0 && var3 < var2.tagCount() ? var2.get(var3) : null;
         }
      } else {
         return null;
      }
   }

   public boolean isNBTBase(NBTBase var1) {
      if (var1 == null) {
         return false;
      } else {
         String var2 = formatNbtValue(var1, this.hexColorMode);
         return this.matchesValue(var2);
      }
   }

   public boolean matchesValue(String var1) {
      if (var1 == null) {
         return false;
      } else {
         switch (this.matchType) {
            case 0 -> {
               return var1.equals(this.pattern);
            }
            case 1 -> {
               return this.matchesWildcard(var1, this.pattern);
            }
            case 2 -> {
               return this.matchesWildcard(var1.toLowerCase(), this.pattern);
            }
            case 3 -> {
               return this.matchesRegex(var1, this.pattern);
            }
            case 4 -> {
               return this.matchesRegex(var1.toLowerCase(), this.pattern);
            }
            default -> throw new IllegalArgumentException("Unknown NbtTagValue type: " + this.matchType);
         }
      }
   }

   public boolean matchesWildcard(String var1, String var2) {
      return StringPathUtils.matchesGlob(var1, var2, '*', '?');
   }

   public boolean matchesRegex(String var1, String var2) {
      return var1.matches(var2);
   }

   public static String formatNbtValue(NBTBase var0, int var1) {
      if (var0 == null) {
         return null;
      } else if (var0 instanceof NBTTagString) {
         NBTTagString var8 = (NBTTagString)var0;
         return var8.getString();
      } else if (var0 instanceof NBTTagInt) {
         NBTTagInt var7 = (NBTTagInt)var0;
         return var1 == 1 ? "#" + StringPathUtils.padLeft(Integer.toHexString(var7.getInt()), 6, '0') : Integer.toString(var7.getInt());
      } else if (var0 instanceof NBTTagByte) {
         NBTTagByte var6 = (NBTTagByte)var0;
         return Byte.toString(var6.getByte());
      } else if (var0 instanceof NBTTagShort) {
         NBTTagShort var5 = (NBTTagShort)var0;
         return Short.toString(var5.getShort());
      } else if (var0 instanceof NBTTagLong) {
         NBTTagLong var4 = (NBTTagLong)var0;
         return Long.toString(var4.getLong());
      } else if (var0 instanceof NBTTagFloat) {
         NBTTagFloat var3 = (NBTTagFloat)var0;
         return Float.toString(var3.getFloat());
      } else if (var0 instanceof NBTTagDouble) {
         NBTTagDouble var2 = (NBTTagDouble)var0;
         return Double.toString(var2.getDouble());
      } else {
         return var0.toString();
      }
   }

   public String toString() {
      StringBuffer var2 = new StringBuffer();

      for(int var3 = 0; var3 < this.textArray.length; ++var3) {
         String var4 = this.textArray[var3];
         if (var3 > 0) {
            var2.append(".");
         }

         var2.append(var4);
      }

      if (var2.length() > 0) {
         var2.append(".");
      }

      var2.append(this.tagName);
      var2.append(" = ");
      var2.append(this.pattern);
      return var2.toString();
   }
}
