package net.minecraft.entity;

import net.minecraft.block.BlockFence;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntityLeashKnot extends EntityHanging {
   public EntityLeashKnot(World var1) {
      super(var1);
   }

   public EntityLeashKnot(World var1, BlockPos var2) {
      super(var1, var2);
      this.setPosition((double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)0.5F, (double)var2.getZ() + (double)0.5F);
      float var3 = 0.125F;
      float var4 = 0.1875F;
      float var5 = 0.25F;
      this.setEntityBoundingBox(new AxisAlignedBB(this.posX - (double)0.1875F, this.posY - (double)0.25F + (double)0.125F, this.posZ - (double)0.1875F, this.posX + (double)0.1875F, this.posY + (double)0.25F + (double)0.125F, this.posZ + (double)0.1875F));
   }

   public void entityInit() {
      super.entityInit();
   }

   public void updateFacingWithBoundingBox(EnumFacing var1) {
   }

   public int B() {
      return 9;
   }

   public int X() {
      return 9;
   }

   public float getEyeHeight() {
      return -0.0625F;
   }

   public boolean isInRangeToRenderDist(double var1) {
      return var1 < (double)1024.0F;
   }

   public void onBroken(Entity var1) {
   }

   public boolean writeToNBTOptional(NBTTagCompound var1) {
      return false;
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
   }

   public boolean interactFirst(EntityPlayer var1) {
      ItemStack var3 = var1.getHeldItem();
      boolean var4 = false;
      if (var3 != null && var3.getItem() == Items.lead && !this.worldObj.isRemote) {
         double var5 = (double)7.0F;

         for(EntityLiving var8 : client.util.DecompilerRuntime.<EntityLiving>asIterable(this.worldObj.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(this.posX - var5, this.posY - var5, this.posZ - var5, this.posX + var5, this.posY + var5, this.posZ + var5)))) {
            if (var8.getLeashed() && var8.getLeashedToEntity() == var1) {
               var8.setLeashedToEntity(this, true);
               var4 = true;
            }
         }
      }

      if (!this.worldObj.isRemote && !var4) {
         this.setDead();
         if (var1.capabilities.isCreativeMode) {
            double var9 = (double)7.0F;

            for(EntityLiving var11 : client.util.DecompilerRuntime.<EntityLiving>asIterable(this.worldObj.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB(this.posX - var9, this.posY - var9, this.posZ - var9, this.posX + var9, this.posY + var9, this.posZ + var9)))) {
               if (var11.getLeashed() && var11.getLeashedToEntity() == this) {
                  var11.clearLeashed(true, false);
               }
            }
         }
      }

      return true;
   }

   public boolean onValidSurface() {
      return this.worldObj.getBlockState(this.hangingPosition).getBlock() instanceof BlockFence;
   }

   public static EntityLeashKnot createKnot(World var0, BlockPos var1) {
      EntityLeashKnot var2 = new EntityLeashKnot(var0, var1);
      var2.forceSpawn = true;
      var0.spawnEntityInWorld(var2);
      return var2;
   }

   public static EntityLeashKnot getKnotForPosition(World var0, BlockPos var1) {
      int var3 = var1.getX();
      int var4 = var1.getY();
      int var5 = var1.getZ();

      for(EntityLeashKnot var7 : client.util.DecompilerRuntime.<EntityLeashKnot>asIterable(var0.getEntitiesWithinAABB(EntityLeashKnot.class, new AxisAlignedBB((double)var3 - (double)1.0F, (double)var4 - (double)1.0F, (double)var5 - (double)1.0F, (double)var3 + (double)1.0F, (double)var4 + (double)1.0F, (double)var5 + (double)1.0F)))) {
         if (var7.getHangingPosition().equals(var1)) {
            return var7;
         }
      }

      return null;
   }
}
