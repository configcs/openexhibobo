package net.minecraft.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.util.UUID;
import net.minecraft.util.JsonUtils;

public class ServerStatusResponse$PlayerCountData$Serializer implements JsonDeserializer, JsonSerializer {
   public ServerStatusResponse$PlayerCountData deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = JsonUtils.getJsonObject(var1, "players");
      ServerStatusResponse$PlayerCountData var6 = new ServerStatusResponse$PlayerCountData(JsonUtils.getInt(var5, "max"), JsonUtils.getInt(var5, "online"));
      if (JsonUtils.isJsonArray(var5, "sample")) {
         JsonArray var7 = JsonUtils.getJsonArray(var5, "sample");
         if (var7.size() > 0) {
            GameProfile[] var8 = new GameProfile[var7.size()];

            for(int var9 = 0; var9 < var8.length; ++var9) {
               JsonObject var10 = JsonUtils.getJsonObject(var7.get(var9), "player[" + var9 + "]");
               String var11 = JsonUtils.getString(var10, "id");
               var8[var9] = new GameProfile(UUID.fromString(var11), JsonUtils.getString(var10, "name"));
            }

            var6.setPlayers(var8);
         }
      }

      return var6;
   }

   public JsonElement serialize(ServerStatusResponse$PlayerCountData var1, Type var2, JsonSerializationContext var3) {
      JsonObject var5 = new JsonObject();
      var5.addProperty("max", var1.V());
      var5.addProperty("online", var1.J());
      if (var1.getPlayers() != null && var1.getPlayers().length > 0) {
         JsonArray var6 = new JsonArray();

         for(int var7 = 0; var7 < var1.getPlayers().length; ++var7) {
            JsonObject var8 = new JsonObject();
            UUID var9 = var1.getPlayers()[var7].getId();
            var8.addProperty("id", var9 == null ? "" : var9.toString());
            var8.addProperty("name", var1.getPlayers()[var7].getName());
            var6.add(var8);
         }

         var5.add("sample", var6);
      }

      return var5;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((ServerStatusResponse$PlayerCountData)var1, var2, var3);
   }
}
