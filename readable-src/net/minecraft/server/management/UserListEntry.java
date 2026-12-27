package net.minecraft.server.management;

import com.google.gson.JsonObject;

public class UserListEntry {
   public final Object value;

   public UserListEntry(Object var1) {
      this.value = var1;
   }

   public UserListEntry(Object var1, JsonObject var2) {
      this.value = var1;
   }

   Object getValue() {
      return this.value;
   }

   boolean hasBanExpired() {
      return false;
   }

   public void onSerialization(JsonObject var1) {
   }
}
