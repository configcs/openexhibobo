package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;

public class BlockFaceUV$Deserializer implements JsonDeserializer {
   public BlockFaceUV deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var4 = var1.getAsJsonObject();
      float[] var5 = this.parseUV(var4);
      int var6 = this.parseRotation(var4);
      return new BlockFaceUV(var5, var6);
   }

   public int parseRotation(JsonObject var1) {
      int var2 = JsonUtils.getInt(var1, "rotation", 0);
      if (var2 >= 0 && var2 % 90 == 0 && var2 / 90 <= 3) {
         return var2;
      } else {
         throw new JsonParseException("Invalid rotation " + var2 + " found, only 0/90/180/270 allowed");
      }
   }

   public float[] parseUV(JsonObject var1) {
      if (!var1.has("uv")) {
         return null;
      } else {
         JsonArray var3 = JsonUtils.getJsonArray(var1, "uv");
         if (var3.size() != 4) {
            throw new JsonParseException("Expected 4 uv values, found: " + var3.size());
         } else {
            float[] var4 = new float[4];

            for(int var5 = 0; var5 < var4.length; ++var5) {
               var4[var5] = JsonUtils.getFloat(var3.get(var5), "uv[" + var5 + "]");
            }

            return var4;
         }
      }
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
