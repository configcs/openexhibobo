package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import java.util.regex.Pattern;

public class JsonToNBT$Primitive extends JsonToNBT$Any {
   public static final Pattern DOUBLE = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
   public static final Pattern FLOAT = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
   public static final Pattern BYTE = Pattern.compile("[-+]?[0-9]+[b|B]");
   public static final Pattern LONG = Pattern.compile("[-+]?[0-9]+[l|L]");
   public static final Pattern SHORT = Pattern.compile("[-+]?[0-9]+[s|S]");
   public static final Pattern INTEGER = Pattern.compile("[-+]?[0-9]+");
   public static final Pattern DOUBLE_UNTYPED = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
   public static final Splitter SPLITTER = Splitter.on(',').omitEmptyStrings();
   public String jsonValue;

   public JsonToNBT$Primitive(String var1, String var2) {
      this.json = var1;
      this.jsonValue = var2;
   }

   @Override
   public NBTBase parse() throws NBTException {
      try {
         if (DOUBLE.matcher(this.jsonValue).matches()) {
            return new NBTTagDouble(Double.parseDouble(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
         }

         if (FLOAT.matcher(this.jsonValue).matches()) {
            return new NBTTagFloat(Float.parseFloat(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
         }

         if (BYTE.matcher(this.jsonValue).matches()) {
            return new NBTTagByte(Byte.parseByte(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
         }

         if (LONG.matcher(this.jsonValue).matches()) {
            return new NBTTagLong(Long.parseLong(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
         }

         if (SHORT.matcher(this.jsonValue).matches()) {
            return new NBTTagShort(Short.parseShort(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
         }

         if (INTEGER.matcher(this.jsonValue).matches()) {
            return new NBTTagInt(Integer.parseInt(this.jsonValue));
         }

         if (DOUBLE_UNTYPED.matcher(this.jsonValue).matches()) {
            return new NBTTagDouble(Double.parseDouble(this.jsonValue));
         }

         if (this.jsonValue.equalsIgnoreCase("true") || this.jsonValue.equalsIgnoreCase("false")) {
            return new NBTTagByte((byte)(Boolean.parseBoolean(this.jsonValue) ? 1 : 0));
         }
      } catch (NumberFormatException var7) {
         this.jsonValue = this.jsonValue.replaceAll("\\\\\"", "\"");
         return new NBTTagString(this.jsonValue);
      }

      if (this.jsonValue.startsWith("[") && this.jsonValue.endsWith("]")) {
         String var8 = this.jsonValue.substring(1, this.jsonValue.length() - 1);
         String[] var10 = (String[])Iterables.toArray(SPLITTER.split(var8), String.class);

         try {
            int[] var4 = new int[var10.length];
            int var5 = 0;
            if (var5 < var10.length) {
               var4[var5] = Integer.parseInt(var10[var5].trim());
               var5++;
            }

            return new NBTTagIntArray(var4);
         } catch (NumberFormatException var6) {
            return new NBTTagString(this.jsonValue);
         }
      } else {
         if (this.jsonValue.startsWith("\"") && this.jsonValue.endsWith("\"")) {
            this.jsonValue = this.jsonValue.substring(1, this.jsonValue.length() - 1);
         }

         this.jsonValue = this.jsonValue.replaceAll("\\\\\"", "\"");
         StringBuilder var2 = new StringBuilder();
         int var3 = 0;
         if (var3 < this.jsonValue.length()) {
            if (var3 < this.jsonValue.length() - 1 && this.jsonValue.charAt(var3) == '\\' && this.jsonValue.charAt(var3 + 1) == '\\') {
               var2.append('\\');
               var3++;
            }

            var2.append(this.jsonValue.charAt(var3));
            var3++;
         }

         return new NBTTagString(var2.toString());
      }
   }
}
