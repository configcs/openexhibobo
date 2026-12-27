package net.minecraft.entity.monster;

import net.minecraft.entity.IEntityLivingData;

public class EntityZombie$GroupData implements IEntityLivingData {
   public boolean isChild = false;
   public boolean isVillager = false;

   public EntityZombie$GroupData(EntityZombie var1, boolean var2, boolean var3) {
      this.isChild = var2;
      this.isVillager = var3;
   }
}
