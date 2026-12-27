package net.minecraft.network.play.server;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings$GameType;

public class S38PacketPlayerListItem implements Packet {
   public S38PacketPlayerListItem$Action action;
   public final List players = Lists.newArrayList();

   public S38PacketPlayerListItem() {
   }

   public S38PacketPlayerListItem(S38PacketPlayerListItem$Action var1, EntityPlayerMP[] var2) {
      this.action = var1;
      int var5 = var2.length;
      int var6 = 0;
      if (var6 < var5) {
         EntityPlayerMP var7 = var2[var6];
         this.players.add(new S38PacketPlayerListItem$AddPlayerData(this, var7.getGameProfile(), var7.ping, var7.theItemInWorldManager.getGameType(), var7.getTabListDisplayName()));
         ++var6;
      }

   }

   public S38PacketPlayerListItem(S38PacketPlayerListItem$Action var1, Iterable var2) {
      this.action = var1;
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         EntityPlayerMP var5 = (EntityPlayerMP)var4.next();
         this.players.add(new S38PacketPlayerListItem$AddPlayerData(this, var5.getGameProfile(), var5.ping, var5.theItemInWorldManager.getGameType(), var5.getTabListDisplayName()));
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.action = (S38PacketPlayerListItem$Action)var1.readEnumValue(S38PacketPlayerListItem$Action.class);
      int var3 = var1.readVarIntFromBuffer();
      int var4 = 0;
      if (var4 < var3) {
         GameProfile var5 = null;
         int var6 = 0;
         WorldSettings$GameType var7 = null;
         IChatComponent var8 = null;
         switch (this.action.ordinal()) {
            case 0:
               var5 = new GameProfile(var1.readUuid(), var1.readStringFromBuffer(16));
               int var9 = var1.readVarIntFromBuffer();
               int var10 = 0;
               if (var10 < var9) {
                  String var11 = var1.readStringFromBuffer(32767);
                  String var12 = var1.readStringFromBuffer(32767);
                  if (var1.readBoolean()) {
                     var5.getProperties().put(var11, new Property(var11, var12, var1.readStringFromBuffer(32767)));
                  }

                  var5.getProperties().put(var11, new Property(var11, var12));
                  ++var10;
               }

               var7 = WorldSettings$GameType.getByID(var1.readVarIntFromBuffer());
               var6 = var1.readVarIntFromBuffer();
               if (var1.readBoolean()) {
                  var8 = var1.readChatComponent();
               }
               break;
            case 1:
               var5 = new GameProfile(var1.readUuid(), (String)null);
               var7 = WorldSettings$GameType.getByID(var1.readVarIntFromBuffer());
               break;
            case 2:
               var5 = new GameProfile(var1.readUuid(), (String)null);
               var6 = var1.readVarIntFromBuffer();
               break;
            case 3:
               var5 = new GameProfile(var1.readUuid(), (String)null);
               if (var1.readBoolean()) {
                  var8 = var1.readChatComponent();
               }
               break;
            case 4:
               var5 = new GameProfile(var1.readUuid(), (String)null);
         }

         this.players.add(new S38PacketPlayerListItem$AddPlayerData(this, var5, var6, var7, var8));
         ++var4;
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeEnumValue(this.action);
      var1.writeVarIntToBuffer(this.players.size());
      Iterator var3 = this.players.iterator();
      if (var3.hasNext()) {
         S38PacketPlayerListItem$AddPlayerData var4 = (S38PacketPlayerListItem$AddPlayerData)var3.next();
         switch (this.action.ordinal()) {
            case 0:
               var1.writeUuid(var4.getProfile().getId());
               var1.writeString(var4.getProfile().getName());
               var1.writeVarIntToBuffer(var4.getProfile().getProperties().size());
               Iterator var5 = var4.getProfile().getProperties().values().iterator();
               if (var5.hasNext()) {
                  Property var6 = (Property)var5.next();
                  var1.writeString(var6.getName());
                  var1.writeString(var6.getValue());
                  if (var6.hasSignature()) {
                     var1.writeBoolean(true);
                     var1.writeString(var6.getSignature());
                  }

                  var1.writeBoolean(false);
               }

               var1.writeVarIntToBuffer(var4.getGameMode().getID());
               var1.writeVarIntToBuffer(var4.getPing());
               if (var4.getDisplayName() == null) {
                  var1.writeBoolean(false);
               }

               var1.writeBoolean(true);
               var1.writeChatComponent(var4.getDisplayName());
            case 1:
               var1.writeUuid(var4.getProfile().getId());
               var1.writeVarIntToBuffer(var4.getGameMode().getID());
            case 2:
               var1.writeUuid(var4.getProfile().getId());
               var1.writeVarIntToBuffer(var4.getPing());
            case 3:
               var1.writeUuid(var4.getProfile().getId());
               if (var4.getDisplayName() == null) {
                  var1.writeBoolean(false);
               }

               var1.writeBoolean(true);
               var1.writeChatComponent(var4.getDisplayName());
            case 4:
               var1.writeUuid(var4.getProfile().getId());
         }
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handlePlayerListItem(this);
   }

   public List getEntries() {
      return this.players;
   }

   public List f() {
      return this.players;
   }

   public S38PacketPlayerListItem$Action getAction() {
      return this.action;
   }

   public String toString() {
      return Objects.toStringHelper(this).add("action", this.action).add("entries", this.players).toString();
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
