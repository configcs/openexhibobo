package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StringUtils;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.World;

public abstract class MobSpawnerBaseLogic {
   public int spawnDelay = 20;
   public String mobID = "Pig";
   public final List minecartToSpawn = Lists.newArrayList();
   public MobSpawnerBaseLogic$WeightedRandomMinecart randomEntity;
   public double mobRotation;
   public double C;
   public int minSpawnDelay = 200;
   public int maxSpawnDelay = 800;
   public int spawnCount = 4;
   public Entity cachedEntity;
   public int maxNearbyEntities = 6;
   public int activatingRangeFromPlayer = 16;
   public int spawnRange = 4;

   public String getEntityNameToSpawn() {
      if (this.getRandomEntity() == null) {
         if (this.mobID != null && this.mobID.equals("Minecart")) {
            this.mobID = "MinecartRideable";
         }

         return this.mobID;
      } else {
         return this.getRandomEntity().entityType;
      }
   }

   public void setEntityName(String var1) {
      this.mobID = var1;
   }

   public boolean isActivated() {
      BlockPos var1 = this.getSpawnerPosition();
      return this.getSpawnerWorld().isAnyPlayerWithinRangeAt((double)var1.getX() + (double)0.5F, (double)var1.getY() + (double)0.5F, (double)var1.getZ() + (double)0.5F, (double)this.activatingRangeFromPlayer);
   }

   public void updateSpawner() {
      if (this.isActivated()) {
         BlockPos var2 = this.getSpawnerPosition();
         if (this.getSpawnerWorld().isRemote) {
            double var3 = (double)((float)var2.getX() + this.getSpawnerWorld().rand.nextFloat());
            double var5 = (double)((float)var2.getY() + this.getSpawnerWorld().rand.nextFloat());
            double var7 = (double)((float)var2.getZ() + this.getSpawnerWorld().rand.nextFloat());
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var3, var5, var7, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            this.getSpawnerWorld().spawnParticle(EnumParticleTypes.FLAME, var3, var5, var7, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            if (this.spawnDelay > 0) {
               --this.spawnDelay;
            }

            this.C = this.mobRotation;
            this.mobRotation = (this.mobRotation + (double)(1000.0F / ((float)this.spawnDelay + 200.0F))) % (double)360.0F;
         }

         if (this.spawnDelay == -1) {
            this.resetTimer();
         }

         if (this.spawnDelay > 0) {
            --this.spawnDelay;
            return;
         }

         boolean var14 = false;
         int var4 = 0;
         if (var4 < this.spawnCount) {
            Entity var16 = EntityList.createEntityByName(this.getEntityNameToSpawn(), this.getSpawnerWorld());
            if (var16 == null) {
               return;
            }

            int var6 = this.getSpawnerWorld().getEntitiesWithinAABB(var16.getClass(), (new AxisAlignedBB((double)var2.getX(), (double)var2.getY(), (double)var2.getZ(), (double)(var2.getX() + 1), (double)(var2.getY() + 1), (double)(var2.getZ() + 1))).p((double)this.spawnRange, (double)this.spawnRange, (double)this.spawnRange)).size();
            if (var6 >= this.maxNearbyEntities) {
               this.resetTimer();
               return;
            }

            double var17 = (double)var2.getX() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange + (double)0.5F;
            double var9 = (double)(var2.getY() + this.getSpawnerWorld().rand.nextInt(3) - 1);
            double var11 = (double)var2.getZ() + (this.getSpawnerWorld().rand.nextDouble() - this.getSpawnerWorld().rand.nextDouble()) * (double)this.spawnRange + (double)0.5F;
            EntityLiving var13 = var16 instanceof EntityLiving ? (EntityLiving)var16 : null;
            var16.setLocationAndAngles(var17, var9, var11, this.getSpawnerWorld().rand.nextFloat() * 360.0F, 0.0F);
            if (var13 == null || var13.getCanSpawnHere() && var13.isNotColliding()) {
               this.spawnNewEntity(var16, true);
               this.getSpawnerWorld().playAuxSFX(2004, var2, 0);
               if (var13 != null) {
                  var13.spawnExplosionParticle();
               }

               var14 = true;
            }

            ++var4;
         }

         if (var14) {
            this.resetTimer();
         }
      }

   }

   public Entity spawnNewEntity(Entity var1, boolean var2) {
      if (this.getRandomEntity() != null) {
         NBTTagCompound var4 = new NBTTagCompound();
         var1.writeToNBTOptional(var4);
         Iterator var5 = this.getRandomEntity().nbtData.getKeySet().iterator();
         if (var5.hasNext()) {
            String var6 = (String)var5.next();
            NBTBase var7 = this.getRandomEntity().nbtData.getTag(var6);
            var4.setTag(var6, var7.copy());
         }

         var1.readFromNBT(var4);
         if (var1.worldObj != null && var2) {
            var1.worldObj.spawnEntityInWorld(var1);
         }

         if (var4.hasKey("Riding", 10)) {
            NBTTagCompound var12 = var4.getCompoundTag("Riding");
            Entity var13 = EntityList.createEntityByName(var12.getString("id"), var1.worldObj);
            if (var13 != null) {
               NBTTagCompound var8 = new NBTTagCompound();
               var13.writeToNBTOptional(var8);
               Iterator var9 = var12.getKeySet().iterator();
               if (var9.hasNext()) {
                  String var10 = (String)var9.next();
                  NBTBase var11 = var12.getTag(var10);
                  var8.setTag(var10, var11.copy());
               }

               var13.readFromNBT(var8);
               var13.setLocationAndAngles(var1.posX, var1.posY, var1.posZ, var1.rotationYaw, var1.rotationPitch);
               if (var1.worldObj != null && var2) {
                  var1.worldObj.spawnEntityInWorld(var13);
               }

               var1.mountEntity(var13);
            }
         }
      }

      if (var1 instanceof EntityLivingBase && var1.worldObj != null && var2) {
         if (var1 instanceof EntityLiving) {
            ((EntityLiving)var1).onInitialSpawn(var1.worldObj.getDifficultyForLocation(new BlockPos(var1)), (IEntityLivingData)null);
         }

         var1.worldObj.spawnEntityInWorld(var1);
      }

      return var1;
   }

   public void resetTimer() {
      if (this.maxSpawnDelay <= this.minSpawnDelay) {
         this.spawnDelay = this.minSpawnDelay;
      }

      int var2 = this.maxSpawnDelay - this.minSpawnDelay;
      this.spawnDelay = this.minSpawnDelay + this.getSpawnerWorld().rand.nextInt(var2);
      if (this.minecartToSpawn.size() > 0) {
         this.setRandomEntity((MobSpawnerBaseLogic$WeightedRandomMinecart)WeightedRandom.getRandomItem(this.getSpawnerWorld().rand, this.minecartToSpawn));
      }

      this.T(1);
   }

   public void readFromNBT(NBTTagCompound var1) {
      this.mobID = var1.getString("EntityId");
      this.spawnDelay = var1.getShort("Delay");
      this.minecartToSpawn.clear();
      if (var1.hasKey("SpawnPotentials", 9)) {
         NBTTagList var3 = var1.getTagList("SpawnPotentials", 10);
         int var4 = 0;
         if (var4 < var3.tagCount()) {
            this.minecartToSpawn.add(new MobSpawnerBaseLogic$WeightedRandomMinecart(this, var3.getCompoundTagAt(var4)));
            ++var4;
         }
      }

      if (var1.hasKey("SpawnData", 10)) {
         this.setRandomEntity(new MobSpawnerBaseLogic$WeightedRandomMinecart(this, var1.getCompoundTag("SpawnData"), this.mobID));
      }

      this.setRandomEntity((MobSpawnerBaseLogic$WeightedRandomMinecart)null);
      if (var1.hasKey("MinSpawnDelay", 99)) {
         this.minSpawnDelay = var1.getShort("MinSpawnDelay");
         this.maxSpawnDelay = var1.getShort("MaxSpawnDelay");
         this.spawnCount = var1.getShort("SpawnCount");
      }

      if (var1.hasKey("MaxNearbyEntities", 99)) {
         this.maxNearbyEntities = var1.getShort("MaxNearbyEntities");
         this.activatingRangeFromPlayer = var1.getShort("RequiredPlayerRange");
      }

      if (var1.hasKey("SpawnRange", 99)) {
         this.spawnRange = var1.getShort("SpawnRange");
      }

      if (this.getSpawnerWorld() != null) {
         this.cachedEntity = null;
      }

   }

   public void writeToNBT(NBTTagCompound var1) {
      String var3 = this.getEntityNameToSpawn();
      if (!StringUtils.isNullOrEmpty(var3)) {
         var1.setString("EntityId", var3);
         var1.setShort("Delay", (short)this.spawnDelay);
         var1.setShort("MinSpawnDelay", (short)this.minSpawnDelay);
         var1.setShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
         var1.setShort("SpawnCount", (short)this.spawnCount);
         var1.setShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
         var1.setShort("RequiredPlayerRange", (short)this.activatingRangeFromPlayer);
         var1.setShort("SpawnRange", (short)this.spawnRange);
         if (this.getRandomEntity() != null) {
            var1.setTag("SpawnData", this.getRandomEntity().nbtData.copy());
         }

         if (this.getRandomEntity() != null || this.minecartToSpawn.size() > 0) {
            NBTTagList var4 = new NBTTagList();
            if (this.minecartToSpawn.size() > 0) {
               Iterator var5 = this.minecartToSpawn.iterator();
               if (var5.hasNext()) {
                  MobSpawnerBaseLogic$WeightedRandomMinecart var6 = (MobSpawnerBaseLogic$WeightedRandomMinecart)var5.next();
                  var4.appendTag(var6.toNBT());
               }
            }

            var4.appendTag(this.getRandomEntity().toNBT());
            var1.setTag("SpawnPotentials", var4);
         }
      }

   }

   public Entity d(World var1) {
      if (this.cachedEntity == null) {
         Entity var2 = EntityList.createEntityByName(this.getEntityNameToSpawn(), var1);
         if (var2 != null) {
            var2 = this.spawnNewEntity(var2, false);
            this.cachedEntity = var2;
         }
      }

      return this.cachedEntity;
   }

   public boolean setDelayToMin(int var1) {
      if (var1 == 1 && this.getSpawnerWorld().isRemote) {
         this.spawnDelay = this.minSpawnDelay;
         return true;
      } else {
         return false;
      }
   }

   public MobSpawnerBaseLogic$WeightedRandomMinecart getRandomEntity() {
      return this.randomEntity;
   }

   public void setRandomEntity(MobSpawnerBaseLogic$WeightedRandomMinecart var1) {
      this.randomEntity = var1;
   }

   public abstract void T(int var1);

   public abstract World getSpawnerWorld();

   public abstract BlockPos getSpawnerPosition();

   public double getMobRotation() {
      return this.mobRotation;
   }

   public double T() {
      return this.C;
   }
}
