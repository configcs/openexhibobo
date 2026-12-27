package net.minecraft.server.management;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class UserList$Serializer implements JsonDeserializer, JsonSerializer {
   final UserList c;

   public UserList$Serializer(UserList var1) {
      this.c = var1;
   }

   public JsonElement serialize(UserListEntry var1, Type var2, JsonSerializationContext var3) {
      JsonObject var4 = new JsonObject();
      var1.onSerialization(var4);
      return var4;
   }

   public UserListEntry deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      if (var1.isJsonObject()) {
         JsonObject var4 = var1.getAsJsonObject();
         UserListEntry var5 = this.c.createEntry(var4);
         return var5;
      } else {
         return null;
      }
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((UserListEntry)var1, var2, var3);
   }
}
