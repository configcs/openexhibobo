package net.minecraft.command;

import com.google.common.base.Predicate;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;

public class PlayerSelector$6 implements Predicate {
   final Map val$map;
   public static final String a = "_min";

   PlayerSelector$6(Map var1) {
      this.val$map = var1;
   }

   public boolean apply(Entity var1) {
      Scoreboard var3 = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
      Iterator var4 = this.val$map.entrySet().iterator();
      if (var4.hasNext()) {
         Map.Entry var5 = (Map.Entry)var4.next();
         String var6 = (String)var5.getKey();
         boolean var7 = false;
         if (var6.endsWith("_min") && var6.length() > 4) {
            var7 = true;
            var6 = var6.substring(0, var6.length() - 4);
         }

         ScoreObjective var8 = var3.getObjective(var6);
         if (var8 == null) {
            return false;
         }

         String var9 = var1 instanceof EntityPlayerMP ? var1.getName() : var1.getUniqueID().toString();
         if (!var3.entityHasObjective(var9, var8)) {
            return false;
         }

         Score var10 = var3.getValueFromObjective(var9, var8);
         int var11 = var10.getScorePoints();
         if (var11 < (Integer)var5.getValue() && var7) {
            return false;
         }

         if (var11 > (Integer)var5.getValue() && !var7) {
            return false;
         }
      }

      return true;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
