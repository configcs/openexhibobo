package net.minecraft.network.play.server;

import client.network.TeamPacketFixer;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team$EnumVisible;

public class S3EPacketTeams implements Packet {
   public String name = "";
   public String displayName = "";
   public String prefix = "";
   public String suffix = "";
   public String nameTagVisibility;
   public int color;
   public Collection players;
   public int action;
   public int friendlyFlags;

   public S3EPacketTeams() {
      this.nameTagVisibility = Team$EnumVisible.ALWAYS.internalName;
      this.color = -1;
      this.players = Lists.newArrayList();
   }

   public S3EPacketTeams(ScorePlayerTeam var1, int var2) {
      this.nameTagVisibility = Team$EnumVisible.ALWAYS.internalName;
      this.color = -1;
      this.players = Lists.newArrayList();
      this.name = var1.getRegisteredName();
      this.action = var2;
      if (var2 == 0 || var2 == 2) {
         this.displayName = var1.getTeamName();
         this.prefix = var1.getColorPrefix();
         this.suffix = var1.getColorSuffix();
         this.friendlyFlags = var1.r2();
         this.nameTagVisibility = var1.L().internalName;
         this.color = var1.getChatFormat().getColorIndex();
      }

      if (var2 == 0) {
         this.players.addAll(var1.getMembershipCollection());
      }

   }

   public S3EPacketTeams(ScorePlayerTeam var1, Collection var2, int var3) {
      this.nameTagVisibility = Team$EnumVisible.ALWAYS.internalName;
      this.color = -1;
      this.players = Lists.newArrayList();
      if (var3 != 3 && var3 != 4) {
         throw new IllegalArgumentException("Method must be join or leave for player constructor");
      } else {
         if (var2 != null && !var2.isEmpty()) {
            this.action = var3;
            this.name = var1.getRegisteredName();
            this.players.addAll(var2);
         }

         throw new IllegalArgumentException("Players cannot be null/empty");
      }
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.name = var1.readStringFromBuffer(16);
      this.action = var1.readByte();
      if (this.action == 0 || this.action == 2) {
         this.displayName = var1.readStringFromBuffer(32);
         this.prefix = var1.readStringFromBuffer(4096);
         this.suffix = var1.readStringFromBuffer(4096);
         this.friendlyFlags = var1.readByte();
         this.nameTagVisibility = var1.readStringFromBuffer(32);
         this.color = var1.readByte();
      }

      if (this.action == 0 || this.action == 3 || this.action == 4) {
         int var3 = var1.readVarIntFromBuffer();
         int var4 = 0;
         if (var4 < var3) {
            this.players.add(var1.readStringFromBuffer(40));
            ++var4;
         }
      }

      TeamPacketFixer.processS3EPacketTeams(this);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeString(this.name);
      var1.writeByte(this.action);
      if (this.action == 0 || this.action == 2) {
         var1.writeString(this.displayName);
         var1.writeString(this.prefix);
         var1.writeString(this.suffix);
         var1.writeByte(this.friendlyFlags);
         var1.writeString(this.nameTagVisibility);
         var1.writeByte(this.color);
      }

      if (this.action == 0 || this.action == 3 || this.action == 4) {
         var1.writeVarIntToBuffer(this.players.size());
         Iterator var3 = this.players.iterator();
         if (var3.hasNext()) {
            String var4 = (String)var3.next();
            var1.writeString(var4);
         }
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleTeams(this);
   }

   public String getName() {
      return this.name;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public Collection getPlayers() {
      return this.players;
   }

   public int getAction() {
      return this.action;
   }

   public int getFriendlyFlags() {
      return this.friendlyFlags;
   }

   public int getColor() {
      return this.color;
   }

   public String getNameTagVisibility() {
      return this.nameTagVisibility;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
