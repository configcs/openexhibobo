package net.minecraft.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class PlayerSelector$9 implements Predicate {
   final int E;
   final int d;

   PlayerSelector$9(int var1, int var2) {
      this.E = var1;
      this.d = var2;
   }

   public boolean apply(Entity var1) {
      int var2 = PlayerSelector.M((int)Math.floor((double)var1.rotationYaw));
      return this.E > this.d ? var2 >= this.E || var2 <= this.d : var2 >= this.E && var2 <= this.d;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
