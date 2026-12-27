package net.minecraft.util;

import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;

public class ChatComponentScore extends ChatComponentStyle {
   public final String name;
   public final String objective;
   public String value = "";

   public ChatComponentScore(String var1, String var2) {
      this.name = var1;
      this.objective = var2;
   }

   public String getName() {
      return this.name;
   }

   public String getObjective() {
      return this.objective;
   }

   public void setValue(String var1) {
      this.value = var1;
   }

   public String getUnformattedTextForChat() {
      MinecraftServer var2 = MinecraftServer.getServer();
      if (var2 != null && var2.isAnvilFileSet() && StringUtils.isNullOrEmpty(this.value)) {
         Scoreboard var3 = var2.worldServerForDimension(0).getScoreboard();
         ScoreObjective var4 = var3.getObjective(this.objective);
         if (var3.entityHasObjective(this.name, var4)) {
            Score var5 = var3.getValueFromObjective(this.name, var4);
            this.setValue(String.format("%d", var5.getScorePoints()));
         } else {
            this.value = "";
         }
      }

      return this.value;
   }

   public ChatComponentScore createCopy() {
      ChatComponentScore var2 = new ChatComponentScore(this.name, this.objective);
      var2.setValue(this.value);
      var2.setChatStyle(this.getChatStyle().createShallowCopy());

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.getSiblings())) {
         var2.appendSibling(var4.createCopy());
      }

      return var2;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatComponentScore)) {
         return false;
      } else {
         ChatComponentScore var2 = (ChatComponentScore)var1;
         return this.name.equals(var2.name) && this.objective.equals(var2.objective) && super.equals(var1);
      }
   }

   public String toString() {
      String var10000 = this.name;
      String var10001 = this.objective;
      String var10002 = String.valueOf(this.siblings);
      String var1 = String.valueOf(this.getChatStyle());
      String var2 = var10002;
      String var3 = var10001;
      String var4 = var10000;
      return "ScoreComponent{name='" + var4 + "'objective='" + var3 + "', siblings=" + var2 + ", style=" + var1 + "}";
   }

   public IChatComponent createCopy2() {
      return this.createCopy();
   }
}
