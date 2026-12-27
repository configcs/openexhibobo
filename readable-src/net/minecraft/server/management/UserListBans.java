package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListBans extends UserList {
   public UserListBans(File var1) {
      super(var1);
   }

   public UserListEntry createEntry(JsonObject var1) {
      return new UserListBansEntry(var1);
   }

   public boolean isBanned(GameProfile var1) {
      return this.hasEntry(var1);
   }

   public String[] getKeys() {
      String[] var2 = new String[this.getValues().size()];
      int var3 = 0;

      for(UserListBansEntry var5 : client.util.DecompilerRuntime.<UserListBansEntry>asIterable(this.getValues().values())) {
         var2[var3++] = ((GameProfile)var5.getValue()).getName();
      }

      return var2;
   }

   public String getObjectKey(GameProfile var1) {
      return var1.getId().toString();
   }

   public GameProfile isUsernameBanned(String var1) {
      for(UserListBansEntry var4 : client.util.DecompilerRuntime.<UserListBansEntry>asIterable(this.getValues().values())) {
         if (var1.equalsIgnoreCase(((GameProfile)var4.getValue()).getName())) {
            return (GameProfile)var4.getValue();
         }
      }

      return null;
   }

   public String getObjectKey(Object var1) {
      return this.getObjectKey((GameProfile)var1);
   }
}
