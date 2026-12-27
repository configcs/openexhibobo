package net.minecraft.network.login.server;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;

public class S02PacketLoginSuccess implements Packet {
   public GameProfile profile;

   public S02PacketLoginSuccess() {
   }

   public S02PacketLoginSuccess(GameProfile var1) {
      this.profile = var1;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      String var3 = var1.readStringFromBuffer(36);
      String var4 = var1.readStringFromBuffer(16);
      UUID var5 = UUID.fromString(var3);
      this.profile = new GameProfile(var5, var4);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      UUID var3 = this.profile.getId();
      var1.writeString(var3 == null ? "" : var3.toString());
      var1.writeString(this.profile.getName());
   }

   public void processPacket(INetHandlerLoginClient var1) {
      var1.handleLoginSuccess(this);
   }

   public GameProfile getProfile() {
      return this.profile;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerLoginClient)var1);
   }
}
