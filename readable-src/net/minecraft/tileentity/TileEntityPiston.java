package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityPiston extends TileEntity implements ITickable {
   public IBlockState pistonState;
   public EnumFacing pistonFacing;
   public boolean extending;
   public boolean E;
   public float progress;
   public float lastProgress;
   public List L = Lists.newArrayList();

   public TileEntityPiston() {
   }

   public TileEntityPiston(IBlockState var1, EnumFacing var2, boolean var3, boolean var4) {
      this.pistonState = var1;
      this.pistonFacing = var2;
      this.extending = var3;
      this.E = var4;
   }

   public IBlockState getPistonState() {
      return this.pistonState;
   }

   @Override
   public int getBlockMetadata() {
      return 0;
   }

   public boolean isExtending() {
      return this.extending;
   }

   public EnumFacing getFacing() {
      return this.pistonFacing;
   }

   public boolean N() {
      return this.E;
   }

   public float getProgress(float var1) {
      if (var1 > 1.0F) {
         var1 = 1.0F;
      }

      return this.lastProgress + (this.progress - this.lastProgress) * var1;
   }

   public float i(float var1) {
      return this.extending ? (this.getProgress(var1) - 1.0F) * this.pistonFacing.G() : (1.0F - this.getProgress(var1)) * this.pistonFacing.G();
   }

   public float K(float var1) {
      return this.extending ? (this.getProgress(var1) - 1.0F) * this.pistonFacing.W() : (1.0F - this.getProgress(var1)) * this.pistonFacing.W();
   }

   public float r(float var1) {
      return this.extending ? (this.getProgress(var1) - 1.0F) * this.pistonFacing.m() : (1.0F - this.getProgress(var1)) * this.pistonFacing.m();
   }

   public void launchWithSlimeBlock(float var1, float var2) {
      if (this.extending) {
         var1 = 1.0F - var1;
      }

      AxisAlignedBB var4 = Blocks.piston_extension.getBoundingBox(this.worldObj, this.pos, this.pistonState, --var1, this.pistonFacing);
      if (var4 != null) {
         List var5 = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)null, var4);
         if (!var5.isEmpty()) {
            this.L.addAll(var5);
            Iterator var6 = this.L.iterator();
            if (var6.hasNext()) {
               Entity var7 = (Entity)var6.next();
               if (this.pistonState.getBlock() == Blocks.slime_block && this.extending) {
                  switch (TileEntityPiston$1.$SwitchMap$net$minecraft$util$EnumFacing$Axis[this.pistonFacing.getAxis().ordinal()]) {
                     case 1:
                        var7.motionX = this.pistonFacing.G();
                     case 2:
                        var7.motionY = this.pistonFacing.W();
                     case 3:
                        var7.motionZ = this.pistonFacing.m();
                  }
               }

               var7.moveEntity(var2 * this.pistonFacing.G(), var2 * this.pistonFacing.W(), var2 * this.pistonFacing.m());
            }

            this.L.clear();
         }
      }
   }

   public void e() {
      if (this.lastProgress < 1.0F && this.worldObj != null) {
         this.lastProgress = this.progress = 1.0F;
         this.worldObj.removeTileEntity(this.pos);
         this.invalidate();
         if (this.worldObj.getBlockState(this.pos).getBlock() == Blocks.piston_extension) {
            this.worldObj.setBlockState(this.pos, this.pistonState, 3);
            this.worldObj.notifyBlockOfStateChange(this.pos, this.pistonState.getBlock());
         }
      }
   }

   @Override
   public void update() {
      this.lastProgress = this.progress;
      if (this.lastProgress >= 1.0F) {
         this.launchWithSlimeBlock(1.0F, 0.25F);
         this.worldObj.removeTileEntity(this.pos);
         this.invalidate();
         if (this.worldObj.getBlockState(this.pos).getBlock() == Blocks.piston_extension) {
            this.worldObj.setBlockState(this.pos, this.pistonState, 3);
            this.worldObj.notifyBlockOfStateChange(this.pos, this.pistonState.getBlock());
         }
      } else {
         this.progress += 0.5F;
         if (this.progress >= 1.0F) {
            this.progress = 1.0F;
         }

         if (this.extending) {
            this.launchWithSlimeBlock(this.progress, this.progress - this.lastProgress + 0.0625F);
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound var1) {
      super.readFromNBT(var1);
      this.pistonState = Block.getBlockById(var1.getInteger("blockId")).getStateFromMeta(var1.getInteger("blockData"));
      this.pistonFacing = EnumFacing.a(var1.getInteger("facing"));
      this.lastProgress = this.progress = var1.getFloat("progress");
      this.extending = var1.getBoolean("extending");
   }

   @Override
   public void writeToNBT(NBTTagCompound var1) {
      super.writeToNBT(var1);
      var1.setInteger("blockId", Block.getIdFromBlock(this.pistonState.getBlock()));
      var1.setInteger("blockData", this.pistonState.getBlock().getMetaFromState(this.pistonState));
      var1.setInteger("facing", this.pistonFacing.getIndex());
      var1.setFloat("progress", this.lastProgress);
      var1.setBoolean("extending", this.extending);
   }
}
