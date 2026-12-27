package net.minecraft.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class PlayerSelector$10 implements Predicate {
   final int i;
   final int l;

   PlayerSelector$10(int var1, int var2) {
      this.i = var1;
      this.l = var2;
   }

   public boolean apply(Entity var1) {
      int var2 = PlayerSelector.M((int)Math.floor((double)var1.rotationPitch));
      return this.i > this.l ? var2 >= this.i || var2 <= this.l : var2 >= this.i && var2 <= this.l;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
