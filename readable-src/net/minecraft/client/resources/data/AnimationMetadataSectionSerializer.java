package net.minecraft.client.resources.data;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class AnimationMetadataSectionSerializer extends BaseMetadataSectionSerializer implements JsonSerializer {
   public AnimationMetadataSection deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      ArrayList var5 = Lists.newArrayList();
      JsonObject var6 = JsonUtils.getJsonObject(var1, "metadata section");
      int var7 = JsonUtils.getInt(var6, "frametime", 1);
      if (var7 != 1) {
         Validate.inclusiveBetween(1L, 2147483647L, (long)var7, "Invalid default frame time");
      }

      if (var6.has("frames")) {
         try {
            JsonArray var8 = JsonUtils.getJsonArray(var6, "frames");

            for(int var9 = 0; var9 < var8.size(); ++var9) {
               JsonElement var10 = var8.get(var9);
               AnimationFrame var11 = this.parseAnimationFrame(var9, var10);
               if (var11 != null) {
                  var5.add(var11);
               }
            }
         } catch (ClassCastException var12) {
            throw new JsonParseException("Invalid animation->frames: expected array, was " + String.valueOf(var6.get("frames")), var12);
         }
      }

      int var13 = JsonUtils.getInt(var6, "width", -1);
      int var14 = JsonUtils.getInt(var6, "height", -1);
      if (var13 != -1) {
         Validate.inclusiveBetween(1L, 2147483647L, (long)var13, "Invalid width");
      }

      if (var14 != -1) {
         Validate.inclusiveBetween(1L, 2147483647L, (long)var14, "Invalid height");
      }

      boolean var15 = JsonUtils.getBoolean(var6, "interpolate", false);
      return new AnimationMetadataSection(var5, var13, var14, var7, var15);
   }

   public AnimationFrame parseAnimationFrame(int var1, JsonElement var2) {
      if (var2.isJsonPrimitive()) {
         return new AnimationFrame(JsonUtils.getInt(var2, "frames[" + var1 + "]"));
      } else if (var2.isJsonObject()) {
         JsonObject var3 = JsonUtils.getJsonObject(var2, "frames[" + var1 + "]");
         int var4 = JsonUtils.getInt(var3, "time", -1);
         if (var3.has("time")) {
            Validate.inclusiveBetween(1L, 2147483647L, (long)var4, "Invalid frame time");
         }

         int var5 = JsonUtils.getInt(var3, "index");
         Validate.inclusiveBetween(0L, 2147483647L, (long)var5, "Invalid frame index");
         return new AnimationFrame(var5, var4);
      } else {
         return null;
      }
   }

   public JsonElement serialize(AnimationMetadataSection var1, Type var2, JsonSerializationContext var3) {
      JsonObject var5 = new JsonObject();
      var5.addProperty("frametime", var1.getFrameTime());
      if (var1.H() != -1) {
         var5.addProperty("width", var1.H());
      }

      if (var1.S() != -1) {
         var5.addProperty("height", var1.S());
      }

      if (var1.getFrameCount() > 0) {
         JsonArray var6 = new JsonArray();

         for(int var7 = 0; var7 < var1.getFrameCount(); ++var7) {
            if (var1.frameHasTime(var7)) {
               JsonObject var8 = new JsonObject();
               var8.addProperty("index", var1.getFrameIndex(var7));
               var8.addProperty("time", var1.getFrameTimeSingle(var7));
               var6.add(var8);
            } else {
               var6.add(new JsonPrimitive(var1.getFrameIndex(var7)));
            }
         }

         var5.add("frames", var6);
      }

      return var5;
   }

   public String getSectionName() {
      return "animation";
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((AnimationMetadataSection)var1, var2, var3);
   }
}
