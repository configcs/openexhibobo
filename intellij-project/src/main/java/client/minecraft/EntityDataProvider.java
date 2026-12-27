package client.minecraft;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

public class EntityDataProvider implements IRandomEntity {
   public Entity entity;
   public static final long HASH_MASK = 2147483647L;

   public int getSeed() {
      UUID var1 = this.entity.getUniqueID();
      long var2 = var1.getLeastSignificantBits();
      int var4 = (int)(var2 & HASH_MASK);
      return var4;
   }

   public BlockPos getBlockPos() {
      return this.entity.getDataWatcher().t;
   }

   public BiomeGenBase getBiomeGenBase() {
      return this.entity.getDataWatcher().E;
   }

   public String getName() {
      return this.entity.hasCustomName() ? this.entity.getCustomNameTag() : null;
   }

   public int getHealth() {
      if (!(this.entity instanceof EntityLiving)) {
         return 0;
      } else {
         EntityLiving var1 = (EntityLiving)this.entity;
         return (int)var1.getHealth();
      }
   }

   public int getMaxHealth() {
      if (!(this.entity instanceof EntityLiving)) {
         return 0;
      } else {
         EntityLiving var1 = (EntityLiving)this.entity;
         return (int)var1.getMaxHealth();
      }
   }

   public Entity getEntity() {
      return this.entity;
   }

   public void setEntity(Entity var1) {
      this.entity = var1;
   }
}
