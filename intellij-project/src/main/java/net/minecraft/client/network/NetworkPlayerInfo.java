package net.minecraft.client.network;

import com.google.common.base.Objects;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.play.server.S38PacketPlayerListItem$AddPlayerData;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldSettings$GameType;

public class NetworkPlayerInfo {
   public final GameProfile gameProfile;
   public WorldSettings$GameType gameType;
   public int T;
   public boolean playerTexturesLoaded = false;
   public ResourceLocation locationSkin;
   public ResourceLocation locationCape;
   public String skinType;
   public IChatComponent displayName;
   public int A = 0;
   public int H = 0;
   public long t = 0L;
   public long L = 0L;
   public long b = 0L;

   public NetworkPlayerInfo(GameProfile var1) {
      this.gameProfile = var1;
   }

   public NetworkPlayerInfo(S38PacketPlayerListItem$AddPlayerData var1) {
      this.gameProfile = var1.getProfile();
      this.gameType = var1.getGameMode();
      this.T = var1.getPing();
      this.displayName = var1.getDisplayName();
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public WorldSettings$GameType getGameType() {
      return this.gameType;
   }

   public int N() {
      return this.T;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.gameType = var1;
   }

   public void u(int var1) {
      this.T = var1;
   }

   public boolean hasLocationSkin() {
      return this.locationSkin != null;
   }

   public String getSkinType() {
      return this.skinType == null ? DefaultPlayerSkin.getSkinType(this.gameProfile.getId()) : this.skinType;
   }

   public ResourceLocation getLocationSkin() {
      if (this.locationSkin == null) {
         this.loadPlayerTextures();
      }

      return (ResourceLocation)Objects.firstNonNull(this.locationSkin, DefaultPlayerSkin.getDefaultSkin(this.gameProfile.getId()));
   }

   public ResourceLocation getLocationCape() {
      if (this.locationCape == null) {
         this.loadPlayerTextures();
      }

      return this.locationCape;
   }

   public ScorePlayerTeam getPlayerTeam() {
      return Minecraft.getMinecraft().theWorld.getScoreboard().getPlayersTeam(this.getGameProfile().getName());
   }

   public void loadPlayerTextures() {
      synchronized(this) {
         if (!this.playerTexturesLoaded) {
            this.playerTexturesLoaded = true;
            Minecraft.getMinecraft().getSkinManager().loadProfileTextures(this.gameProfile, new NetworkPlayerInfo$1(this), true);
         }

      }
   }

   public void setDisplayName(IChatComponent var1) {
      this.displayName = var1;
   }

   public IChatComponent getDisplayName() {
      return this.displayName;
   }

   public int f() {
      return this.A;
   }

   public void r(int var1) {
      this.A = var1;
   }

   public int M() {
      return this.H;
   }

   public void d(int var1) {
      this.H = var1;
   }

   public long m() {
      return this.t;
   }

   public void a(long var1) {
      this.t = var1;
   }

   public long k() {
      return this.L;
   }

   public void f(long var1) {
      this.L = var1;
   }

   public long b() {
      return this.b;
   }

   public void G(long var1) {
      this.b = var1;
   }
}
