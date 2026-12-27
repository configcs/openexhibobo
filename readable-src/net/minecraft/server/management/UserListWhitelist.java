package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListWhitelist extends UserList {
   public UserListWhitelist(File var1) {
      super(var1);
   }

   public UserListEntry createEntry(JsonObject var1) {
      return new UserListWhitelistEntry(var1);
   }

   public String[] getKeys() {
      String[] var2 = new String[this.getValues().size()];
      int var3 = 0;

      for(UserListWhitelistEntry var5 : client.util.DecompilerRuntime.<UserListWhitelistEntry>asIterable(this.getValues().values())) {
         var2[var3++] = ((GameProfile)var5.getValue()).getName();
      }

      return var2;
   }

   public String getObjectKey(GameProfile var1) {
      return var1.getId().toString();
   }

   public GameProfile getBannedProfile(String var1) {
      for(UserListWhitelistEntry var4 : client.util.DecompilerRuntime.<UserListWhitelistEntry>asIterable(this.getValues().values())) {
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
