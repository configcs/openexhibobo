package net.minecraft.scoreboard;

import java.util.Comparator;

public class Score$1 implements Comparator {
   public int compare(Score var1, Score var2) {
      return var1.getScorePoints() > var2.getScorePoints() ? 1 : (var1.getScorePoints() < var2.getScorePoints() ? -1 : var2.getPlayerName().compareToIgnoreCase(var1.getPlayerName()));
   }

   public int compare(Object var1, Object var2) {
      return this.compare((Score)var1, (Score)var2);
   }
}
