package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;

public class ItemCameraTransforms$Deserializer implements JsonDeserializer {
   public ItemCameraTransforms deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var4 = var1.getAsJsonObject();
      ItemTransformVec3f var5 = this.m(var3, var4, "thirdperson");
      ItemTransformVec3f var6 = this.m(var3, var4, "firstperson");
      ItemTransformVec3f var7 = this.m(var3, var4, "head");
      ItemTransformVec3f var8 = this.m(var3, var4, "gui");
      ItemTransformVec3f var9 = this.m(var3, var4, "ground");
      ItemTransformVec3f var10 = this.m(var3, var4, "fixed");
      return new ItemCameraTransforms(var5, var6, var7, var8, var9, var10);
   }

   public ItemTransformVec3f m(JsonDeserializationContext var1, JsonObject var2, String var3) {
      return var2.has(var3) ? (ItemTransformVec3f)var1.deserialize(var2.get(var3), ItemTransformVec3f.class) : ItemTransformVec3f.DEFAULT;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
