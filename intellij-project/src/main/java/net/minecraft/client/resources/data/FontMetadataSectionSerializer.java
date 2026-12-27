package net.minecraft.client.resources.data;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class FontMetadataSectionSerializer extends BaseMetadataSectionSerializer {
   public FontMetadataSection deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = var1.getAsJsonObject();
      float[] var6 = new float[256];
      float[] var7 = new float[256];
      float[] var8 = new float[256];
      float var9 = 1.0F;
      float var10 = 0.0F;
      float var11 = 0.0F;
      if (var5.has("characters")) {
         if (!var5.get("characters").isJsonObject()) {
            throw new JsonParseException("Invalid font->characters: expected object, was " + String.valueOf(var5.get("characters")));
         }

         JsonObject var12 = var5.getAsJsonObject("characters");
         if (var12.has("default")) {
            if (!var12.get("default").isJsonObject()) {
               throw new JsonParseException("Invalid font->characters->default: expected object, was " + String.valueOf(var12.get("default")));
            }

            JsonObject var13 = var12.getAsJsonObject("default");
            var9 = JsonUtils.getFloat(var13, "width", var9);
            Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var9, "Invalid default width");
            var10 = JsonUtils.getFloat(var13, "spacing", var10);
            Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var10, "Invalid default spacing");
            var11 = JsonUtils.getFloat(var13, "left", var10);
            Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var11, "Invalid default left");
         }

         for(int var19 = 0; var19 < 256; ++var19) {
            JsonElement var14 = var12.get(Integer.toString(var19));
            float var15 = var9;
            float var16 = var10;
            float var17 = var11;
            if (var14 != null) {
               JsonObject var18 = JsonUtils.getJsonObject(var14, "characters[" + var19 + "]");
               var15 = JsonUtils.getFloat(var18, "width", var9);
               Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var15, "Invalid width");
               var16 = JsonUtils.getFloat(var18, "spacing", var10);
               Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var16, "Invalid spacing");
               var17 = JsonUtils.getFloat(var18, "left", var11);
               Validate.inclusiveBetween((double)0.0F, (double)Float.MAX_VALUE, (double)var17, "Invalid left");
            }

            var6[var19] = var15;
            var7[var19] = var16;
            var8[var19] = var17;
         }
      }

      return new FontMetadataSection(var6, var8, var7);
   }

   public String getSectionName() {
      return "font";
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
