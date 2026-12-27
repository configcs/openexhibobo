package net.minecraft.command.server;

import com.google.common.base.Predicate;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;

public class CommandAchievement$1 implements Predicate {
   final EntityPlayerMP f;
   final StatBase Z;

   CommandAchievement$1(CommandAchievement var1, EntityPlayerMP var2, StatBase var3) {
      this.f = var2;
      this.Z = var3;
   }

   public boolean apply(Achievement var1) {
      return this.f.getStatFile().hasAchievementUnlocked(var1) && var1 != this.Z;
   }

   public boolean apply(Object var1) {
      return this.apply((Achievement)var1);
   }
}
