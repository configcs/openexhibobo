package net.minecraft.client.resources.data;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.minecraft.util.JsonUtils;

public class TextureMetadataSectionSerializer extends BaseMetadataSectionSerializer {
   public TextureMetadataSection deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = var1.getAsJsonObject();
      boolean var6 = JsonUtils.getBoolean(var5, "blur", false);
      boolean var7 = JsonUtils.getBoolean(var5, "clamp", false);
      ArrayList var8 = Lists.newArrayList();
      if (var5.has("mipmaps")) {
         try {
            JsonArray var9 = var5.getAsJsonArray("mipmaps");

            for(int var10 = 0; var10 < var9.size(); ++var10) {
               JsonElement var11 = var9.get(var10);
               if (var11.isJsonPrimitive()) {
                  try {
                     var8.add(var11.getAsInt());
                  } catch (NumberFormatException var13) {
                     throw new JsonParseException("Invalid texture->mipmap->" + var10 + ": expected number, was " + String.valueOf(var11), var13);
                  }
               } else if (var11.isJsonObject()) {
                  throw new JsonParseException("Invalid texture->mipmap->" + var10 + ": expected number, was " + String.valueOf(var11));
               }
            }
         } catch (ClassCastException var14) {
            throw new JsonParseException("Invalid texture->mipmaps: expected array, was " + String.valueOf(var5.get("mipmaps")), var14);
         }
      }

      return new TextureMetadataSection(var6, var7, var8);
   }

   public String getSectionName() {
      return "texture";
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
