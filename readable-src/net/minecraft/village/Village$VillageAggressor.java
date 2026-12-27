package net.minecraft.village;

import net.minecraft.entity.EntityLivingBase;

public class Village$VillageAggressor {
   public EntityLivingBase agressor;
   public int agressionTime;

   Village$VillageAggressor(Village var1, EntityLivingBase var2, int var3) {
      this.agressor = var2;
      this.agressionTime = var3;
   }
}
