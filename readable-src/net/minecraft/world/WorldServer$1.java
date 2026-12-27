package net.minecraft.world;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;

public class WorldServer$1 implements Predicate {
   final WorldServer this$0;

   WorldServer$1(WorldServer var1) {
      this.this$0 = var1;
   }

   public boolean apply(EntityLivingBase var1) {
      return var1 != null && var1.isEntityAlive() && this.this$0.canSeeSky(var1.getPosition());
   }

   public boolean apply(Object var1) {
      return this.apply((EntityLivingBase)var1);
   }
}
