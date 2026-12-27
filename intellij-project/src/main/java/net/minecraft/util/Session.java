package net.minecraft.util;

import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.util.UUID;

public class Session {
   public final String a;
   public final String playerID;
   public final String token;
   public final Session$Type sessionType;
   public static final String b = "token:";

   public Session(String var1, String var2, String var3, String var4) {
      this.a = var1;
      this.playerID = var2;
      this.token = var3;
      this.sessionType = Session$Type.setSessionType(var4);
   }

   public String getSessionID() {
      return "token:" + this.token + ":" + this.playerID;
   }

   public String getPlayerID() {
      return this.playerID;
   }

   public String N() {
      return this.a;
   }

   public String getToken() {
      return this.token;
   }

   public GameProfile getProfile() {
      try {
         UUID var1 = UUIDTypeAdapter.fromString(this.getPlayerID());
         return new GameProfile(var1, this.N());
      } catch (IllegalArgumentException var2) {
         return new GameProfile((UUID)null, this.N());
      }
   }

   public Session$Type getSessionType() {
      return this.sessionType;
   }
}
