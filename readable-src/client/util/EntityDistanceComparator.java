package client.util;

import client.module.combat.AimAssist;
import java.util.Comparator;
import net.minecraft.entity.Entity;

public class EntityDistanceComparator implements Comparator {
   final AimAssist aimAssist;

   public EntityDistanceComparator(AimAssist var1) {
      this.aimAssist = var1;
   }

   public int compareByDistance(Entity var1, Entity var2) {
      double var3 = this.aimAssist.getDoubleForEntity(var1);
      double var5 = this.aimAssist.getDoubleForEntity(var2);
      return Double.compare(var3, var5);
   }

   public int compare(Object var1, Object var2) {
      return this.compareByDistance((Entity)var1, (Entity)var2);
   }
}
