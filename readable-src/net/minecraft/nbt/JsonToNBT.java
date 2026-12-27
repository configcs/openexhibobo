package net.minecraft.nbt;

import java.util.Stack;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonToNBT {
   public static final Logger logger = LogManager.getLogger();
   public static final Pattern o = Pattern.compile("\\[[-+\\d|,\\s]+\\]");

   public static NBTTagCompound getTagFromJson(String var0) throws NBTException {
      var0 = var0.trim();
      if (!var0.startsWith("{")) {
         throw new NBTException("Invalid tag encountered, expected '{' as first char.");
      } else if (c(var0) != 1) {
         throw new NBTException("Encountered multiple top tags, only one expected");
      } else {
         return (NBTTagCompound)A("tag", var0).parse();
      }
   }

   static int c(String var0) throws NBTException {
      int var2 = 0;
      boolean var3 = false;
      Stack var4 = new Stack();
      int var5 = 0;
      if (var5 < var0.length()) {
         label75: {
            char var6 = var0.charAt(var5);
            if (var6 == '"') {
               if (b(var0, var5)) {
                  if (!var3) {
                     throw new NBTException("Illegal use of \\\": " + var0);
                  }
                  break label75;
               }

               var3 = !var3;
            }

            if (!var3) {
               if (var6 != '{' && var6 != '[') {
                  if (var6 == '}' && (var4.isEmpty() || (Character)var4.pop() != '{')) {
                     throw new NBTException("Unbalanced curly brackets {}: " + var0);
                  }

                  if (var6 == ']' && (var4.isEmpty() || (Character)var4.pop() != '[')) {
                     throw new NBTException("Unbalanced square brackets []: " + var0);
                  }
               } else {
                  if (var4.isEmpty()) {
                     var2++;
                  }

                  var4.push(var6);
               }
            }
         }

         var5++;
      }

      if (var3) {
         throw new NBTException("Unbalanced quotation: " + var0);
      }

      if (!var4.isEmpty()) {
         throw new NBTException("Unbalanced brackets: " + var0);
      }

      if (var2 == 0 && !var0.isEmpty()) {
         var2 = 1;
      }

      return var2;
   }

   static JsonToNBT$Any S(String[] var0) throws NBTException {
      return A(var0[0], var0[1]);
   }

   static JsonToNBT$Any A(String var0, String var1) throws NBTException {
      var1 = var1.trim();
      if (var1.startsWith("{")) {
         var1 = var1.substring(1, var1.length() - 1);
         JsonToNBT$Compound var9 = new JsonToNBT$Compound(var0);

         while (var1.length() > 0) {
            String var10 = m(var1, true);
            if (var10.length() > 0) {
               boolean var12 = false;
               var9.q.add(H(var10, var12));
            }

            if (var1.length() < var10.length() + 1) {
               break;
            }

            char var13 = var1.charAt(var10.length());
            if (var13 != ',' && var13 != '{' && var13 != '}' && var13 != '[' && var13 != ']') {
               throw new NBTException("Unexpected token '" + var13 + "' at: " + var1.substring(var10.length()));
            }

            var1 = var1.substring(var10.length() + 1);
         }

         return var9;
      } else if (var1.startsWith("[") && !o.matcher(var1).matches()) {
         var1 = var1.substring(1, var1.length() - 1);
         JsonToNBT$List var3 = new JsonToNBT$List(var0);

         while (var1.length() > 0) {
            String var4 = m(var1, false);
            if (var4.length() > 0) {
               boolean var5 = true;
               var3.P.add(H(var4, var5));
            }

            if (var1.length() < var4.length() + 1) {
               break;
            }

            char var11 = var1.charAt(var4.length());
            if (var11 != ',' && var11 != '{' && var11 != '}' && var11 != '[' && var11 != ']') {
               throw new NBTException("Unexpected token '" + var11 + "' at: " + var1.substring(var4.length()));
            }

            var1 = var1.substring(var4.length() + 1);
         }

         return var3;
      } else {
         return new JsonToNBT$Primitive(var0, var1);
      }
   }

   public static JsonToNBT$Any H(String var0, boolean var1) throws NBTException {
      String var2 = I(var0, var1);
      String var3 = L(var0, var1);
      return S(new String[]{var2, var3});
   }

   public static String m(String var0, boolean var1) throws NBTException {
      int var2 = H(var0, ':');
      int var3 = H(var0, ',');
      if (var1) {
         if (var2 == -1) {
            throw new NBTException("Unable to locate name/value separator for string: " + var0);
         }

         if (var3 != -1 && var3 < var2) {
            throw new NBTException("Name error at: " + var0);
         }
      } else if (var2 == -1 || var2 > var3) {
         var2 = -1;
      }

      return l(var0, var2);
   }

   public static String l(String var0, int var1) throws NBTException {
      Stack var3 = new Stack();
      int var4 = var1 + 1;
      boolean var5 = false;
      boolean var6 = false;
      boolean var7 = false;
      int var8 = 0;

      while (var4 < var0.length()) {
         char var9 = var0.charAt(var4);
         if (var9 == '"') {
            if (b(var0, var4)) {
               if (!var5) {
                  throw new NBTException("Illegal use of \\\": " + var0);
               }
            } else {
               var5 = !var5;
               if (var5 && !var7) {
                  var6 = true;
               }

               if (!var5) {
                  var8 = var4;
               }
            }
         } else if (!var5) {
            if (var9 != '{' && var9 != '[') {
               if (var9 == '}' && (var3.isEmpty() || (Character)var3.pop() != '{')) {
                  throw new NBTException("Unbalanced curly brackets {}: " + var0);
               }

               if (var9 == ']' && (var3.isEmpty() || (Character)var3.pop() != '[')) {
                  throw new NBTException("Unbalanced square brackets []: " + var0);
               }

               if (var9 == ',' && var3.isEmpty()) {
                  return var0.substring(0, var4);
               }
            } else {
               var3.push(var9);
            }
         }

         if (!Character.isWhitespace(var9)) {
            if (!var5 && var6 && var8 != var4) {
               return var0.substring(0, var8 + 1);
            }

            var7 = true;
         }

         var4++;
      }

      return var0.substring(0, var4);
   }

   public static String I(String var0, boolean var1) throws NBTException {
      if (var1) {
         var0 = var0.trim();
         if (var0.startsWith("{") || var0.startsWith("[")) {
            return "";
         }
      }

      int var2 = H(var0, ':');
      if (var2 != -1) {
         return var0.substring(0, var2).trim();
      } else if (var1) {
         return "";
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + var0);
      }
   }

   public static String L(String var0, boolean var1) throws NBTException {
      if (var1) {
         var0 = var0.trim();
         if (var0.startsWith("{") || var0.startsWith("[")) {
            return var0;
         }
      }

      int var2 = H(var0, ':');
      if (var2 != -1) {
         return var0.substring(var2 + 1).trim();
      } else if (var1) {
         return var0;
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + var0);
      }
   }

   public static int H(String var0, char var1) {
      int var3 = 0;
      boolean var4 = true;

      while (var3 < var0.length()) {
         char var5 = var0.charAt(var3);
         if (var5 == '"') {
            if (!b(var0, var3)) {
               var4 = !var4;
            }
         } else if (var4) {
            if (var5 == var1) {
               return var3;
            }

            if (var5 == '{' || var5 == '[') {
               return -1;
            }
         }

         var3++;
      }

      return -1;
   }

   public static boolean b(String var0, int var1) {
      return var1 > 0 && var0.charAt(var1 - 1) == '\\' && !b(var0, var1 - 1);
   }
}
