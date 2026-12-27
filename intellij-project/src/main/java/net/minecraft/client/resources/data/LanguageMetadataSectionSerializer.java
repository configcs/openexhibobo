package net.minecraft.client.resources.data;

import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.client.resources.Language;
import net.minecraft.util.JsonUtils;

public class LanguageMetadataSectionSerializer extends BaseMetadataSectionSerializer {
   public LanguageMetadataSection deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = var1.getAsJsonObject();
      HashSet var6 = Sets.newHashSet();

      for(Map.Entry var8 : var5.entrySet()) {
         String var9 = (String)var8.getKey();
         JsonObject var10 = JsonUtils.getJsonObject((JsonElement)var8.getValue(), "language");
         String var11 = JsonUtils.getString(var10, "region");
         String var12 = JsonUtils.getString(var10, "name");
         boolean var13 = JsonUtils.getBoolean(var10, "bidirectional", false);
         if (var11.isEmpty()) {
            throw new JsonParseException("Invalid language->'" + var9 + "'->region: empty value");
         }

         if (var12.isEmpty()) {
            throw new JsonParseException("Invalid language->'" + var9 + "'->name: empty value");
         }

         if (!var6.add(new Language(var9, var11, var12, var13))) {
            throw new JsonParseException("Duplicate language->'" + var9 + "' defined");
         }
      }

      return new LanguageMetadataSection(var6);
   }

   public String getSectionName() {
      return "language";
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
