package client.util;

import client.minecraft.MinecraftHolder;
import net.minecraft.entity.EntityLivingBase;

public class HealthUtil implements MinecraftHolder {
   public static float getFloatForEntityLivingBase(EntityLivingBase var0) {
      if (!var0.isDead && !Float.isNaN(var0.getHealth())) {
         float var1 = Float.isNaN(var0.getHealth()) ? 0.0F : var0.getHealth();
         return Math.max(var1, Math.max(var0.getMaxHealth(), 1.0F));
      } else {
         return 20.0F;
      }
   }

   public static float getFloatForEntityLivingBase_2(EntityLivingBase var0) {
      if (!var0.isDead && !Float.isNaN(var0.getHealth())) {
         float var1 = Float.isNaN(var0.getHealth()) ? 0.0F : var0.getHealth();
         return Math.min(1.0F, Math.max(0.0F, var1 / getFloatForEntityLivingBase(var0)));
      } else {
         return 0.0F;
      }
   }
}
