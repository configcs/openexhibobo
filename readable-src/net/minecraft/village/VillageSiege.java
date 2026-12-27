package net.minecraft.village;

import net.minecraft.entity.EntityLiving$SpawnPlacementType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;

public class VillageSiege {
   public World worldObj;
   public boolean J;
   public int s = -1;
   public int C;
   public int q;
   public Village theVillage;
   public int k;
   public int D;
   public int f;

   public VillageSiege(World var1) {
      this.worldObj = var1;
   }

   public void tick() {
      if (this.worldObj.b()) {
         this.s = 0;
      } else if (this.s != 2) {
         if (this.s == 0) {
            float var2 = this.worldObj.getCelestialAngle(0.0F);
            if ((double)var2 < (double)0.5F || (double)var2 > 0.501) {
               return;
            }

            this.s = this.worldObj.rand.nextInt(10) == 0 ? 1 : 2;
            this.J = false;
            if (this.s == 2) {
               return;
            }
         }

         if (this.s != -1) {
            if (!this.J) {
               if (!this.m()) {
                  return;
               }

               this.J = true;
            }

            if (this.q > 0) {
               --this.q;
            } else {
               this.q = 2;
               if (this.C > 0) {
                  this.spawnZombie();
                  --this.C;
               } else {
                  this.s = 2;
               }
            }
         }
      }

   }

   public boolean m() {
      for(EntityPlayer var4 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.worldObj.playerEntities)) {
         if (!var4.isSpectator()) {
            this.theVillage = this.worldObj.getVillageCollection().getNearestVillage(new BlockPos(var4), 1);
            if (this.theVillage != null && this.theVillage.getNumVillageDoors() >= 10 && this.theVillage.getTicksSinceLastDoorAdding() >= 20 && this.theVillage.getNumVillagers() >= 20) {
               BlockPos var5 = this.theVillage.getCenter();
               float var6 = (float)this.theVillage.getVillageRadius();
               boolean var7 = false;

               for(int var8 = 0; var8 < 10; ++var8) {
                  float var9 = this.worldObj.rand.nextFloat() * (float)Math.PI * 2.0F;
                  this.k = var5.getX() + (int)((double)(MathHelper.cos(var9) * var6) * 0.9);
                  this.D = var5.getY();
                  this.f = var5.getZ() + (int)((double)(MathHelper.sin(var9) * var6) * 0.9);
                  var7 = false;

                  for(Village var11 : client.util.DecompilerRuntime.<Village>asIterable(this.worldObj.getVillageCollection().getVillageList())) {
                     if (var11 != this.theVillage && var11.z(new BlockPos(this.k, this.D, this.f))) {
                        var7 = true;
                        break;
                     }
                  }

                  if (!var7) {
                     break;
                  }
               }

               if (var7) {
                  return false;
               }

               Vec3 var12 = this.s(new BlockPos(this.k, this.D, this.f));
               if (var12 != null) {
                  this.q = 0;
                  this.C = 20;
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean spawnZombie() {
      Vec3 var1 = this.s(new BlockPos(this.k, this.D, this.f));
      if (var1 == null) {
         return false;
      } else {
         EntityZombie var2;
         try {
            var2 = new EntityZombie(this.worldObj);
            var2.onInitialSpawn(this.worldObj.getDifficultyForLocation(new BlockPos(var2)), (IEntityLivingData)null);
            var2.setVillager(false);
         } catch (Exception var4) {
            var4.printStackTrace();
            return false;
         }

         var2.setLocationAndAngles(var1.xCoord, var1.yCoord, var1.zCoord, this.worldObj.rand.nextFloat() * 360.0F, 0.0F);
         this.worldObj.spawnEntityInWorld(var2);
         BlockPos var3 = this.theVillage.getCenter();
         var2.setHomePosAndDistance(var3, this.theVillage.getVillageRadius());
         return true;
      }
   }

   public Vec3 s(BlockPos var1) {
      for(int var3 = 0; var3 < 10; ++var3) {
         BlockPos var4 = var1.add(this.worldObj.rand.nextInt(16) - 8, this.worldObj.rand.nextInt(6) - 3, this.worldObj.rand.nextInt(16) - 8);
         if (this.theVillage.z(var4) && SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntityLiving$SpawnPlacementType.ON_GROUND, this.worldObj, var4)) {
            return new Vec3((double)var4.getX(), (double)var4.getY(), (double)var4.getZ());
         }
      }

      return null;
   }
}
