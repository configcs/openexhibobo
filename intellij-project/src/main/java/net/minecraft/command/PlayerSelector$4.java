package net.minecraft.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

public class PlayerSelector$4 implements Predicate {
   final int val$i;

   PlayerSelector$4(int var1) {
      this.val$i = var1;
   }

   public boolean apply(Entity var1) {
      if (!(var1 instanceof EntityPlayerMP var2)) {
         return false;
      } else {
         return var2.theItemInWorldManager.getGameType().getID() == this.val$i;
      }
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
