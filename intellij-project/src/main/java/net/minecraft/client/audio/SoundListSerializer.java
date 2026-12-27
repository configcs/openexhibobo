package net.minecraft.client.audio;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class SoundListSerializer implements JsonDeserializer {
   public SoundList deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = JsonUtils.getJsonObject(var1, "entry");
      SoundList var6 = new SoundList();
      var6.setReplaceExisting(JsonUtils.getBoolean(var5, "replace", false));
      SoundCategory var7 = SoundCategory.getCategory(JsonUtils.getString(var5, "category", SoundCategory.MASTER.getCategoryName()));
      var6.setSoundCategory(var7);
      Validate.notNull(var7, "Invalid category", new Object[0]);
      if (var5.has("sounds")) {
         JsonArray var8 = JsonUtils.getJsonArray(var5, "sounds");

         for(int var9 = 0; var9 < var8.size(); ++var9) {
            JsonElement var10 = var8.get(var9);
            SoundList$SoundEntry var11 = new SoundList$SoundEntry();
            if (JsonUtils.isString(var10)) {
               var11.setSoundEntryName(JsonUtils.getString(var10, "sound"));
            } else {
               JsonObject var12 = JsonUtils.getJsonObject(var10, "sound");
               var11.setSoundEntryName(JsonUtils.getString(var12, "name"));
               if (var12.has("type")) {
                  SoundList$SoundEntry$Type var13 = SoundList$SoundEntry$Type.getType(JsonUtils.getString(var12, "type"));
                  Validate.notNull(var13, "Invalid type", new Object[0]);
                  var11.setSoundEntryType(var13);
               }

               if (var12.has("volume")) {
                  float var14 = JsonUtils.getFloat(var12, "volume");
                  Validate.isTrue(var14 > 0.0F, "Invalid volume", new Object[0]);
                  var11.N(var14);
               }

               if (var12.has("pitch")) {
                  float var15 = JsonUtils.getFloat(var12, "pitch");
                  Validate.isTrue(var15 > 0.0F, "Invalid pitch", new Object[0]);
                  var11.C(var15);
               }

               if (var12.has("weight")) {
                  int var16 = JsonUtils.getInt(var12, "weight");
                  Validate.isTrue(var16 > 0, "Invalid weight", new Object[0]);
                  var11.setSoundEntryWeight(var16);
               }

               if (var12.has("stream")) {
                  var11.setStreaming(JsonUtils.getBoolean(var12, "stream"));
               }
            }

            var6.getSoundList().add(var11);
         }
      }

      return var6;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
