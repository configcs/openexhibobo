package client.util;

import java.util.function.Predicate;
import net.minecraft.scoreboard.Score;

public class ScoreboardObjectiveFilter implements Predicate {
   public boolean isScore(Score var1) {
      return var1.getPlayerName() != null && !var1.getPlayerName().startsWith("#");
   }

   public boolean test(Object var1) {
      return this.isScore((Score)var1);
   }
}
