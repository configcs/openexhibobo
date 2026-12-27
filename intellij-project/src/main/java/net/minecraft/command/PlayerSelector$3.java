package net.minecraft.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

public class PlayerSelector$3 implements Predicate {
   final int val$i;
   final int val$j;

   PlayerSelector$3(int var1, int var2) {
      this.val$i = var1;
      this.val$j = var2;
   }

   public boolean apply(Entity var1) {
      if (!(var1 instanceof EntityPlayerMP var2)) {
         return false;
      } else {
         return (this.val$i <= -1 || var2.experienceLevel >= this.val$i) && (this.val$j <= -1 || var2.experienceLevel <= this.val$j);
      }
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
