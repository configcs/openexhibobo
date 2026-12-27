package net.minecraft.entity.item;

import net.minecraft.block.BlockFurnace;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMinecartFurnace extends EntityMinecart {
   public int fuel;
   public double pushX;
   public double pushZ;

   public EntityMinecartFurnace(World var1) {
      super(var1);
   }

   public EntityMinecartFurnace(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public EntityMinecart$EnumMinecartType getMinecartType() {
      return EntityMinecart$EnumMinecartType.FURNACE;
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.fuel > 0) {
         --this.fuel;
      }

      if (this.fuel <= 0) {
         this.pushX = this.pushZ = (double)0.0F;
      }

      this.setMinecartPowered(this.fuel > 0);
      if (this.isMinecartPowered() && this.rand.nextInt(4) == 0) {
         this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_LARGE, this.posX, this.posY + 0.8, this.posZ, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   public double getMaximumSpeed() {
      return 0.2;
   }

   public void killMinecart(DamageSource var1) {
      super.killMinecart(var1);
      if (!var1.G() && this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         this.entityDropItem(new ItemStack(Blocks.furnace, 1), 0.0F);
      }

   }

   public void w(BlockPos var1, IBlockState var2) {
      super.w(var1, var2);
      double var4 = this.pushX * this.pushX + this.pushZ * this.pushZ;
      if (var4 > 1.0E-4 && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.001) {
         var4 = (double)MathHelper.sqrt_double(var4);
         this.pushX /= var4;
         this.pushZ /= var4;
         if (this.pushX * this.motionX + this.pushZ * this.motionZ < (double)0.0F) {
            this.pushX = (double)0.0F;
            this.pushZ = (double)0.0F;
         }

         double var6 = var4 / this.getMaximumSpeed();
         this.pushX *= var6;
         this.pushZ *= var6;
      }

   }

   public void applyDrag() {
      double var2 = this.pushX * this.pushX + this.pushZ * this.pushZ;
      if (var2 > 1.0E-4) {
         var2 = (double)MathHelper.sqrt_double(var2);
         this.pushX /= var2;
         this.pushZ /= var2;
         double var4 = (double)1.0F;
         this.motionX *= (double)0.8F;
         this.motionY *= (double)0.0F;
         this.motionZ *= (double)0.8F;
         this.motionX += this.pushX * var4;
         this.motionZ += this.pushZ * var4;
      } else {
         this.motionX *= (double)0.98F;
         this.motionY *= (double)0.0F;
         this.motionZ *= (double)0.98F;
      }

      super.applyDrag();
   }

   public boolean interactFirst(EntityPlayer var1) {
      ItemStack var2 = var1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.coal) {
         if (!var1.capabilities.isCreativeMode && --var2.stackSize == 0) {
            var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
         }

         this.fuel += 3600;
      }

      this.pushX = this.posX - var1.posX;
      this.pushZ = this.posZ - var1.posZ;
      return true;
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setDouble("PushX", this.pushX);
      var1.setDouble("PushZ", this.pushZ);
      var1.setShort("Fuel", (short)this.fuel);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.pushX = var1.getDouble("PushX");
      this.pushZ = var1.getDouble("PushZ");
      this.fuel = var1.getShort("Fuel");
   }

   public boolean isMinecartPowered() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setMinecartPowered(boolean var1) {
      if (var1) {
         this.dataWatcher.updateObject(16, (byte)(this.dataWatcher.getWatchableObjectByte(16) | 1));
      }

      this.dataWatcher.updateObject(16, (byte)(this.dataWatcher.getWatchableObjectByte(16) & -2));
   }

   public IBlockState getDefaultDisplayTile() {
      return (this.isMinecartPowered() ? Blocks.lit_furnace : Blocks.furnace).getDefaultState().withProperty(BlockFurnace.FACING, EnumFacing.NORTH);
   }
}
