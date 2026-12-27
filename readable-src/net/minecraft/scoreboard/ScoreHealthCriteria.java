package net.minecraft.scoreboard;

import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class ScoreHealthCriteria extends ScoreDummyCriteria {
   public ScoreHealthCriteria(String var1) {
      super(var1);
   }

   public int setScore(List var1) {
      float var3 = 0.0F;
      Iterator var4 = var1.iterator();
      if (var4.hasNext()) {
         EntityPlayer var5 = (EntityPlayer)var4.next();
         var3 += var5.getHealth() + var5.getAbsorptionAmount();
      }

      if (var1.size() > 0) {
         var3 /= (float)var1.size();
      }

      return MathHelper.ceilFloat(var3);
   }

   public boolean isReadOnly() {
      return true;
   }

   public IScoreObjectiveCriteria$EnumRenderType getRenderType() {
      return IScoreObjectiveCriteria$EnumRenderType.HEARTS;
   }
}
