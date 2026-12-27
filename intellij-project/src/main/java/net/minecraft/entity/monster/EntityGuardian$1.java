package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.player.EntityPlayerMP;

public class EntityGuardian$1 implements Predicate {
   final EntityGuardian T;

   EntityGuardian$1(EntityGuardian var1) {
      this.T = var1;
   }

   public boolean apply(EntityPlayerMP var1) {
      return this.T.getDistanceSqToEntity(var1) < (double)2500.0F && var1.theItemInWorldManager.w();
   }

   public boolean apply(Object var1) {
      return this.apply((EntityPlayerMP)var1);
   }
}
