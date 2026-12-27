package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.util.JsonUtils;

public class ModelBlockDefinition$Deserializer implements JsonDeserializer {
   public static final String a = "variants";

   public ModelBlockDefinition deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var4 = var1.getAsJsonObject();
      List var5 = this.parseVariantsList(var3, var4);
      return new ModelBlockDefinition(var5);
   }

   public List parseVariantsList(JsonDeserializationContext var1, JsonObject var2) {
      JsonObject var4 = JsonUtils.getJsonObject(var2, "variants");
      ArrayList var5 = Lists.newArrayList();

      for(Map.Entry var7 : var4.entrySet()) {
         var5.add(this.parseVariants(var1, var7));
      }

      return var5;
   }

   public ModelBlockDefinition$Variants parseVariants(JsonDeserializationContext var1, Map.Entry var2) {
      String var4 = (String)var2.getKey();
      ArrayList var5 = Lists.newArrayList();
      JsonElement var6 = (JsonElement)var2.getValue();
      if (var6.isJsonArray()) {
         for(JsonElement var8 : var6.getAsJsonArray()) {
            var5.add((ModelBlockDefinition$Variant)var1.deserialize(var8, ModelBlockDefinition$Variant.class));
         }
      } else {
         var5.add((ModelBlockDefinition$Variant)var1.deserialize(var6, ModelBlockDefinition$Variant.class));
      }

      return new ModelBlockDefinition$Variants(var4, var5);
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
