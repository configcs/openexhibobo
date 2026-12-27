package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.world.WorldSettings$GameType;

public class GuiPlayerTabOverlay$PlayerComparator implements Comparator {
   public GuiPlayerTabOverlay$PlayerComparator() {
   }

   public int compare(NetworkPlayerInfo var1, NetworkPlayerInfo var2) {
      ScorePlayerTeam var3 = var1.getPlayerTeam();
      ScorePlayerTeam var4 = var2.getPlayerTeam();
      return ComparisonChain.start().compareTrueFirst(var1.getGameType() != WorldSettings$GameType.SPECTATOR, var2.getGameType() != WorldSettings$GameType.SPECTATOR).compare(var3 != null ? var3.getRegisteredName() : "", var4 != null ? var4.getRegisteredName() : "").compare(var1.getGameProfile().getName(), var2.getGameProfile().getName()).result();
   }

   public int compare(Object var1, Object var2) {
      return this.compare((NetworkPlayerInfo)var1, (NetworkPlayerInfo)var2);
   }
}
