package net.minecraft.network;

import com.mojang.authlib.GameProfile;

public class ServerStatusResponse$PlayerCountData {
   public final int U;
   public final int f;
   public GameProfile[] players;

   public ServerStatusResponse$PlayerCountData(int var1, int var2) {
      this.U = var1;
      this.f = var2;
   }

   public int V() {
      return this.U;
   }

   public int J() {
      return this.f;
   }

   public GameProfile[] getPlayers() {
      return this.players;
   }

   public void setPlayers(GameProfile[] var1) {
      this.players = var1;
   }
}
