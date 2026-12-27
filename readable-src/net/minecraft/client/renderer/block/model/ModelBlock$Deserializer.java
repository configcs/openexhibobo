package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

public class ModelBlock$Deserializer implements JsonDeserializer {
   public ModelBlock deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var4 = var1.getAsJsonObject();
      List var5 = this.getModelElements(var3, var4);
      String var6 = this.getParent(var4);
      boolean var7 = StringUtils.isEmpty(var6);
      boolean var8 = var5.isEmpty();
      if (var8 && var7) {
         throw new JsonParseException("BlockModel requires either elements or parent, found neither");
      } else if (!var7 && !var8) {
         throw new JsonParseException("BlockModel requires either elements or parent, found both");
      } else {
         Map var9 = this.getTextures(var4);
         boolean var10 = this.getAmbientOcclusionEnabled(var4);
         ItemCameraTransforms var11 = ItemCameraTransforms.DEFAULT;
         if (var4.has("display")) {
            JsonObject var12 = JsonUtils.getJsonObject(var4, "display");
            var11 = (ItemCameraTransforms)var3.deserialize(var12, ItemCameraTransforms.class);
         }

         return var8 ? new ModelBlock(new ResourceLocation(var6), var9, var10, true, var11) : new ModelBlock(var5, var9, var10, true, var11);
      }
   }

   public Map getTextures(JsonObject var1) {
      HashMap var3 = Maps.newHashMap();
      if (var1.has("textures")) {
         JsonObject var4 = var1.getAsJsonObject("textures");

         for(Map.Entry var6 : var4.entrySet()) {
            var3.put((String)var6.getKey(), ((JsonElement)var6.getValue()).getAsString());
         }
      }

      return var3;
   }

   public String getParent(JsonObject var1) {
      return JsonUtils.getString(var1, "parent", "");
   }

   public boolean getAmbientOcclusionEnabled(JsonObject var1) {
      return JsonUtils.getBoolean(var1, "ambientocclusion", true);
   }

   public List getModelElements(JsonDeserializationContext var1, JsonObject var2) {
      ArrayList var4 = Lists.newArrayList();
      if (var2.has("elements")) {
         for(JsonElement var6 : JsonUtils.getJsonArray(var2, "elements")) {
            var4.add((BlockPart)var1.deserialize(var6, BlockPart.class));
         }
      }

      return var4;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
