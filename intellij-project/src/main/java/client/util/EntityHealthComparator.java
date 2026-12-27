package client.util;

import client.minecraft.MinecraftHolder;
import exhibition.module.impl.combat.TPAura;
import java.util.Comparator;
import net.minecraft.entity.EntityLivingBase;

public class EntityHealthComparator implements Comparator {
   public EntityHealthComparator(TPAura var1) {
   }

   public int compareByDistance(EntityLivingBase var1, EntityLivingBase var2) {
      if (MinecraftHolder.mc.thePlayer.getDistanceToEntity(var1) > MinecraftHolder.mc.thePlayer.getDistanceToEntity(var2)) {
         return 1;
      } else if (MinecraftHolder.mc.thePlayer.getDistanceToEntity(var1) < MinecraftHolder.mc.thePlayer.getDistanceToEntity(var2)) {
         return -1;
      } else {
         return MinecraftHolder.mc.thePlayer.getDistanceToEntity(var1) == MinecraftHolder.mc.thePlayer.getDistanceToEntity(var2) ? 0 : 0;
      }
   }

   public int compare(Object var1, Object var2) {
      return this.compareByDistance((EntityLivingBase)var1, (EntityLivingBase)var2);
   }
}
