package net.minecraft.network;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;

public class ServerStatusResponse$MinecraftProtocolVersionIdentifier$Serializer implements JsonDeserializer, JsonSerializer {
   public ServerStatusResponse$MinecraftProtocolVersionIdentifier deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var4 = JsonUtils.getJsonObject(var1, "version");
      return new ServerStatusResponse$MinecraftProtocolVersionIdentifier(JsonUtils.getString(var4, "name"), JsonUtils.getInt(var4, "protocol"));
   }

   public JsonElement serialize(ServerStatusResponse$MinecraftProtocolVersionIdentifier var1, Type var2, JsonSerializationContext var3) {
      JsonObject var4 = new JsonObject();
      var4.addProperty("name", var1.getName());
      var4.addProperty("protocol", var1.getProtocol());
      return var4;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((ServerStatusResponse$MinecraftProtocolVersionIdentifier)var1, var2, var3);
   }
}
