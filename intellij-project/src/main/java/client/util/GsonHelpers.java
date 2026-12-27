package client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class GsonHelpers {
   public static void putElement(JsonObject var0, String var1, JsonElement var2) {
      var0.add(var1, var2);
   }

   public static void putChar(JsonObject var0, String var1, char var2) {
      var0.addProperty(var1, var2);
   }

   public static void putNumber(JsonObject var0, String var1, Number var2) {
      var0.addProperty(var1, var2);
   }

   public static void putString(JsonObject var0, String var1, String var2) {
      var0.addProperty(var1, var2);
   }

   public static void putBoolean(JsonObject var0, String var1, boolean var2) {
      var0.addProperty(var1, var2);
   }

   public static String getString(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.get(var1).getAsString() : null;
   }

   public static JsonObject computeJsonObject(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.get(var1).getAsJsonObject() : null;
   }

   public static JsonArray computeJsonArray(JsonObject var0, String var1) {
      return var0.has(var1) ? var0.get(var1).getAsJsonArray() : null;
   }

   public static String getString(JsonArray var0, int var1) {
      return var0.size() > var1 ? var0.get(var1).getAsString() : null;
   }

   public static JsonObject computeJsonObject(JsonArray var0, int var1) {
      return var0.size() > var1 ? var0.get(var1).getAsJsonObject() : null;
   }

   public static JsonArray computeJsonArray(JsonArray var0, int var1) {
      return var0.size() > var1 ? var0.get(var1).getAsJsonArray() : null;
   }
}
