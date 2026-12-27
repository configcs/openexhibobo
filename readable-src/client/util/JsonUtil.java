package client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class JsonUtil {
   public static float getFloat(JsonObject var0, String var1, float var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsFloat();
   }

   public static boolean isJsonObject(JsonObject var0, String var1, boolean var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsBoolean();
   }

   public static String getString(JsonObject var0, String var1) {
      return getString(var0, var1, (String)null);
   }

   public static String getString(JsonObject var0, String var1, String var2) {
      JsonElement var3 = var0.get(var1);
      return var3 == null ? var2 : var3.getAsString();
   }

   public static float[] computeAmountArray(JsonElement var0, int var1) {
      return computeAmountArray(var0, var1, (float[])null);
   }

   public static float[] computeAmountArray(JsonElement var0, int var1, float[] var2) {
      if (var0 == null) {
         return var2;
      } else {
         JsonArray var4 = var0.getAsJsonArray();
         if (var4.size() != var1) {
            int var10002 = var4.size();
            String var7 = String.valueOf(var4);
            int var9 = var10002;
            throw new JsonParseException("Wrong array length: " + var9 + ", should be: " + var1 + ", array: " + var7);
         } else {
            float[] var5 = new float[var4.size()];
            int var6 = 0;
            if (var6 < var5.length) {
               var5[var6] = var4.get(var6).getAsFloat();
               ++var6;
            }

            return var5;
         }
      }
   }

   public static int[] computeValueArray(JsonElement var0, int var1) {
      return computeValueArray(var0, var1, (int[])null);
   }

   public static int[] computeValueArray(JsonElement var0, int var1, int[] var2) {
      if (var0 == null) {
         return var2;
      } else {
         JsonArray var4 = var0.getAsJsonArray();
         if (var4.size() != var1) {
            int var10002 = var4.size();
            String var7 = String.valueOf(var4);
            int var9 = var10002;
            throw new JsonParseException("Wrong array length: " + var9 + ", should be: " + var1 + ", array: " + var7);
         } else {
            int[] var5 = new int[var4.size()];
            int var6 = 0;
            if (var6 < var5.length) {
               var5[var6] = var4.get(var6).getAsInt();
               ++var6;
            }

            return var5;
         }
      }
   }
}
