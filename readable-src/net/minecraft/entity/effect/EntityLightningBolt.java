package net.minecraft.entity.effect;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityLightningBolt extends EntityWeatherEffect {
   public int lightningState;
   public long boltVertex;
   public int boltLivingTime;
   public static final long cb = -382521233469603838L;

   public EntityLightningBolt(World var1, double var2, double var4, double var6) {
      super(var1);
      this.setLocationAndAngles(var2, var4, var6, 0.0F, 0.0F);
      this.lightningState = (int)cb;
      this.boltVertex = this.rand.nextLong();
      this.boltLivingTime = this.rand.nextInt(3) + 1;
      BlockPos var9 = new BlockPos(this);
      if (!var1.isRemote && var1.getGameRules().getBoolean("doFireTick") && (var1.getDifficulty() == EnumDifficulty.NORMAL || var1.getDifficulty() == EnumDifficulty.HARD) && var1.isAreaLoaded(var9, 10)) {
         if (var1.getBlockState(var9).getBlock().getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(var1, var9)) {
            var1.setBlockState(var9, Blocks.fire.getDefaultState());
         }

         for(int var10 = 0; var10 < 4; ++var10) {
            BlockPos var11 = var9.add(this.rand.nextInt(3) - 1, this.rand.nextInt(3) - 1, this.rand.nextInt(3) - 1);
            if (var1.getBlockState(var11).getBlock().getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(var1, var11)) {
               var1.setBlockState(var11, Blocks.fire.getDefaultState());
            }
         }
      }

   }

   public void onUpdate() {
      super.onUpdate();
      if (this.lightningState == 2) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "ambient.weather.thunder", 10000.0F, 0.8F + this.rand.nextFloat() * 0.2F);
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.explode", 2.0F, 0.5F + this.rand.nextFloat() * 0.2F);
      }

      --this.lightningState;
      if (this.lightningState < 0) {
         if (this.boltLivingTime == 0) {
            this.setDead();
         } else if (this.lightningState < -this.rand.nextInt(10)) {
            --this.boltLivingTime;
            this.lightningState = 1;
            this.boltVertex = this.rand.nextLong();
            BlockPos var2 = new BlockPos(this);
            if (!this.worldObj.isRemote && this.worldObj.getGameRules().getBoolean("doFireTick") && this.worldObj.isAreaLoaded(var2, 10) && this.worldObj.getBlockState(var2).getBlock().getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(this.worldObj, var2)) {
               this.worldObj.setBlockState(var2, Blocks.fire.getDefaultState());
            }
         }
      }

      if (this.lightningState >= 0) {
         if (this.worldObj.isRemote) {
            this.worldObj.setLastLightningBolt(2);
         } else {
            double var7 = (double)3.0F;
            List var4 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, new AxisAlignedBB(this.posX - var7, this.posY - var7, this.posZ - var7, this.posX + var7, this.posY + (double)6.0F + var7, this.posZ + var7));

            for(int var5 = 0; var5 < var4.size(); ++var5) {
               Entity var6 = (Entity)var4.get(var5);
               var6.onStruckByLightning(this);
            }
         }
      }

   }

   public void entityInit() {
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
   }
}
