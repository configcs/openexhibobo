package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListOps extends UserList {
   public UserListOps(File var1) {
      super(var1);
   }

   public UserListEntry createEntry(JsonObject var1) {
      return new UserListOpsEntry(var1);
   }

   public String[] getKeys() {
      String[] var2 = new String[this.getValues().size()];
      int var3 = 0;

      for(UserListOpsEntry var5 : client.util.DecompilerRuntime.<UserListOpsEntry>asIterable(this.getValues().values())) {
         var2[var3++] = ((GameProfile)var5.getValue()).getName();
      }

      return var2;
   }

   public boolean bypassesPlayerLimit(GameProfile var1) {
      UserListOpsEntry var2 = (UserListOpsEntry)this.getEntry(var1);
      return var2 != null ? var2.bypassesPlayerLimit() : false;
   }

   public String getObjectKey(GameProfile var1) {
      return var1.getId().toString();
   }

   public GameProfile getGameProfileFromName(String var1) {
      for(UserListOpsEntry var4 : client.util.DecompilerRuntime.<UserListOpsEntry>asIterable(this.getValues().values())) {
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
