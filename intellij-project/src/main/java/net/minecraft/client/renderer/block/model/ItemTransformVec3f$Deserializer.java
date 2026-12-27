package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector3f;

public class ItemTransformVec3f$Deserializer implements JsonDeserializer {
   public static final Vector3f ROTATION_DEFAULT = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Vector3f TRANSLATION_DEFAULT = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final Vector3f SCALE_DEFAULT = new Vector3f(1.0F, 1.0F, 1.0F);

   public ItemTransformVec3f deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = var1.getAsJsonObject();
      Vector3f var6 = this.parseVector3f(var5, "rotation", ROTATION_DEFAULT);
      Vector3f var7 = this.parseVector3f(var5, "translation", TRANSLATION_DEFAULT);
      var7.scale(0.0625F);
      var7.x = MathHelper.clamp_float(var7.x, -1.5F, 1.5F);
      var7.y = MathHelper.clamp_float(var7.y, -1.5F, 1.5F);
      var7.z = MathHelper.clamp_float(var7.z, -1.5F, 1.5F);
      Vector3f var8 = this.parseVector3f(var5, "scale", SCALE_DEFAULT);
      var8.x = MathHelper.clamp_float(var8.x, -4.0F, 4.0F);
      var8.y = MathHelper.clamp_float(var8.y, -4.0F, 4.0F);
      var8.z = MathHelper.clamp_float(var8.z, -4.0F, 4.0F);
      return new ItemTransformVec3f(var6, var7, var8);
   }

   public Vector3f parseVector3f(JsonObject var1, String var2, Vector3f var3) {
      if (!var1.has(var2)) {
         return var3;
      } else {
         JsonArray var5 = JsonUtils.getJsonArray(var1, var2);
         if (var5.size() != 3) {
            throw new JsonParseException("Expected 3 " + var2 + " values, found: " + var5.size());
         } else {
            float[] var6 = new float[3];

            for(int var7 = 0; var7 < var6.length; ++var7) {
               var6[var7] = JsonUtils.getFloat(var5.get(var7), var2 + "[" + var7 + "]");
            }

            return new Vector3f(var6[0], var6[1], var6[2]);
         }
      }
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }
}
