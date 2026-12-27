package net.minecraft.server.management;

import com.mojang.authlib.GameProfile;
import java.util.Date;

public class PlayerProfileCache$ProfileEntry {
   public final GameProfile gameProfile;
   public final Date expirationDate;

   public PlayerProfileCache$ProfileEntry(PlayerProfileCache var1, GameProfile var2, Date var3) {
      this.gameProfile = var2;
      this.expirationDate = var3;
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public Date getExpirationDate() {
      return this.expirationDate;
   }
}
