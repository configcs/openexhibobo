package net.minecraft.scoreboard;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard extends Scoreboard {
   public final MinecraftServer scoreboardMCServer;
   public final Set Q = Sets.newHashSet();
   public ScoreboardSaveData scoreboardSaveData;

   public ServerScoreboard(MinecraftServer var1) {
      this.scoreboardMCServer = var1;
   }

   public void p(Score var1) {
      super.p(var1);
      if (this.Q.contains(var1.getObjective())) {
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(var1));
      }

      this.markSaveDataDirty();
   }

   public void c(String var1) {
      super.c(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(var1));
      this.markSaveDataDirty();
   }

   public void j(String var1, ScoreObjective var2) {
      super.j(var1, var2);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(var1, var2));
      this.markSaveDataDirty();
   }

   public void setObjectiveInDisplaySlot(int var1, ScoreObjective var2) {
      ScoreObjective var4 = this.getObjectiveInDisplaySlot(var1);
      super.setObjectiveInDisplaySlot(var1, var2);
      if (var4 != var2 && var4 != null) {
         if (this.g(var4) > 0) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(var1, var2));
         }

         this.sendDisplaySlotRemovalPackets(var4);
      }

      if (var2 != null) {
         if (this.Q.contains(var2)) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(var1, var2));
         }

         this.j(var2);
      }

      this.markSaveDataDirty();
   }

   public boolean addPlayerToTeam(String var1, String var2) {
      if (super.addPlayerToTeam(var1, var2)) {
         ScorePlayerTeam var3 = this.getTeam(var2);
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var3, Arrays.asList(var1), 3));
         this.markSaveDataDirty();
         return true;
      } else {
         return false;
      }
   }

   public void removePlayerFromTeam(String var1, ScorePlayerTeam var2) {
      super.removePlayerFromTeam(var1, var2);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var2, Arrays.asList(var1), 4));
      this.markSaveDataDirty();
   }

   public void onScoreObjectiveAdded(ScoreObjective var1) {
      super.onScoreObjectiveAdded(var1);
      this.markSaveDataDirty();
   }

   public void onObjectiveDisplayNameChanged(ScoreObjective var1) {
      super.onObjectiveDisplayNameChanged(var1);
      if (this.Q.contains(var1)) {
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3BPacketScoreboardObjective(var1, 2));
      }

      this.markSaveDataDirty();
   }

   public void onScoreObjectiveRemoved(ScoreObjective var1) {
      super.onScoreObjectiveRemoved(var1);
      if (this.Q.contains(var1)) {
         this.sendDisplaySlotRemovalPackets(var1);
      }

      this.markSaveDataDirty();
   }

   public void M(ScorePlayerTeam var1) {
      super.M(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 0));
      this.markSaveDataDirty();
   }

   public void S(ScorePlayerTeam var1) {
      super.S(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 2));
      this.markSaveDataDirty();
   }

   public void D(ScorePlayerTeam var1) {
      super.D(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 1));
      this.markSaveDataDirty();
   }

   public void A(ScoreboardSaveData var1) {
      this.scoreboardSaveData = var1;
   }

   public void markSaveDataDirty() {
      if (this.scoreboardSaveData != null) {
         this.scoreboardSaveData.markDirty();
      }

   }

   public List c(ScoreObjective var1) {
      ArrayList var3 = Lists.newArrayList();
      var3.add(new S3BPacketScoreboardObjective(var1, 0));
      int var4 = 0;
      if (var4 < 19) {
         if (this.getObjectiveInDisplaySlot(var4) == var1) {
            var3.add(new S3DPacketDisplayScoreboard(var4, var1));
         }

         ++var4;
      }

      Iterator var7 = this.getSortedScores(var1).iterator();
      if (var7.hasNext()) {
         Score var5 = (Score)var7.next();
         var3.add(new S3CPacketUpdateScore(var5));
      }

      return var3;
   }

   public void j(ScoreObjective var1) {
      List var3 = this.c(var1);
      Iterator var4 = this.scoreboardMCServer.getConfigurationManager().getPlayerList().iterator();
      if (var4.hasNext()) {
         EntityPlayerMP var5 = (EntityPlayerMP)var4.next();
         Iterator var6 = var3.iterator();
         if (var6.hasNext()) {
            Packet var7 = (Packet)var6.next();
            var5.playerNetServerHandler.sendPacket(var7);
         }
      }

      this.Q.add(var1);
   }

   public List w(ScoreObjective var1) {
      ArrayList var3 = Lists.newArrayList();
      var3.add(new S3BPacketScoreboardObjective(var1, 1));
      int var4 = 0;
      if (var4 < 19) {
         if (this.getObjectiveInDisplaySlot(var4) == var1) {
            var3.add(new S3DPacketDisplayScoreboard(var4, var1));
         }

         ++var4;
      }

      return var3;
   }

   public void sendDisplaySlotRemovalPackets(ScoreObjective var1) {
      List var3 = this.w(var1);
      Iterator var4 = this.scoreboardMCServer.getConfigurationManager().getPlayerList().iterator();
      if (var4.hasNext()) {
         EntityPlayerMP var5 = (EntityPlayerMP)var4.next();
         Iterator var6 = var3.iterator();
         if (var6.hasNext()) {
            Packet var7 = (Packet)var6.next();
            var5.playerNetServerHandler.sendPacket(var7);
         }
      }

      this.Q.remove(var1);
   }

   public int g(ScoreObjective var1) {
      int var3 = 0;
      int var4 = 0;
      if (var4 < 19) {
         if (this.getObjectiveInDisplaySlot(var4) == var1) {
            ++var3;
         }

         ++var4;
      }

      return var3;
   }
}
