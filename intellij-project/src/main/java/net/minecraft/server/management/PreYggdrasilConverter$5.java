package net.minecraft.server.management;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class PreYggdrasilConverter$5 implements ProfileLookupCallback {
   final MinecraftServer r;
   final List u;
   public static final String a = "Could not lookup user whitelist entry for ";

   PreYggdrasilConverter$5(MinecraftServer var1, List var2) {
      this.r = var1;
      this.u = var2;
   }

   public void onProfileLookupSucceeded(GameProfile var1) {
      this.r.getPlayerProfileCache().addEntry(var1);
      this.u.add(var1);
   }

   public void onProfileLookupFailed(GameProfile var1, Exception var2) {
      PreYggdrasilConverter.LOGGER.warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
   }
}
