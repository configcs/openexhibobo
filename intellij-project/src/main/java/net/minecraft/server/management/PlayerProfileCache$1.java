package net.minecraft.server.management;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;

public class PlayerProfileCache$1 implements ProfileLookupCallback {
   final GameProfile[] t;

   PlayerProfileCache$1(GameProfile[] var1) {
      this.t = var1;
   }

   public void onProfileLookupSucceeded(GameProfile var1) {
      this.t[0] = var1;
   }

   public void onProfileLookupFailed(GameProfile var1, Exception var2) {
      this.t[0] = null;
   }
}
