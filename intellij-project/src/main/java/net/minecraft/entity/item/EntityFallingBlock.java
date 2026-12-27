package net.minecraft.entity.item;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityFallingBlock extends Entity {
   public IBlockState fallTile;
   public int fallTime;
   public boolean shouldDropItem = true;
   public boolean canSetAsBlock;
   public boolean hurtEntities;
   public int fallHurtMax = 40;
   public float fallHurtAmount = 2.0F;
   public NBTTagCompound tileEntityData;

   public EntityFallingBlock(World var1) {
      super(var1);
   }

   public EntityFallingBlock(World var1, double var2, double var4, double var6, IBlockState var8) {
      super(var1);
      this.fallTile = var8;
      this.preventEntitySpawning = true;
      this.setSize(0.98F, 0.98F);
      this.setPosition(var2, var4, var6);
      this.motionX = (double)0.0F;
      this.motionY = (double)0.0F;
      this.motionZ = (double)0.0F;
      this.prevPosX = var2;
      this.prevPosY = var4;
      this.prevPosZ = var6;
   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void entityInit() {
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   public void onUpdate() {
      Block var2 = this.fallTile.getBlock();
      if (var2.getMaterial() == Material.air) {
         this.setDead();
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.fallTime++ == 0) {
         BlockPos var3 = new BlockPos(this);
         if (this.worldObj.getBlockState(var3).getBlock() == var2) {
            this.worldObj.setBlockToAir(var3);
         }

         if (!this.worldObj.isRemote) {
            this.setDead();
            return;
         }
      }

      this.motionY -= (double)0.04F;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.98F;
      this.motionY *= (double)0.98F;
      this.motionZ *= (double)0.98F;
      if (!this.worldObj.isRemote) {
         BlockPos var9 = new BlockPos(this);
         if (this.onGround) {
            this.motionX *= (double)0.7F;
            this.motionZ *= (double)0.7F;
            this.motionY *= (double)-0.5F;
            if (this.worldObj.getBlockState(var9).getBlock() == Blocks.piston_extension) {
               return;
            }

            this.setDead();
            if (this.canSetAsBlock) {
               return;
            }

            if (this.worldObj.canBlockBePlaced(var2, var9, true, EnumFacing.UP, (Entity)null, (ItemStack)null) && !BlockFalling.canFallInto(this.worldObj, var9.down()) && this.worldObj.setBlockState(var9, this.fallTile, 3)) {
               if (var2 instanceof BlockFalling) {
                  ((BlockFalling)var2).onEndFalling(this.worldObj, var9);
               }

               if (this.tileEntityData == null || !(var2 instanceof ITileEntityProvider)) {
                  return;
               }

               TileEntity var4 = this.worldObj.getTileEntity(var9);
               if (var4 != null) {
                  NBTTagCompound var5 = new NBTTagCompound();
                  var4.writeToNBT(var5);
                  Iterator var6 = this.tileEntityData.getKeySet().iterator();
                  if (var6.hasNext()) {
                     String var7 = (String)var6.next();
                     NBTBase var8 = this.tileEntityData.getTag(var7);
                     if (!var7.equals("x") && !var7.equals("y") && !var7.equals("z")) {
                        var5.setTag(var7, var8.copy());
                     }
                  }

                  var4.readFromNBT(var5);
                  var4.markDirty();
               }
            }

            if (!this.shouldDropItem || !this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
               return;
            }

            this.entityDropItem(new ItemStack(var2, 1, var2.damageDropped(this.fallTile)), 0.0F);
         }

         if (this.fallTime > 100 && !this.worldObj.isRemote && (var9.getY() < 1 || var9.getY() > 256) || this.fallTime > 600) {
            if (this.shouldDropItem && this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
               this.entityDropItem(new ItemStack(var2, 1, var2.damageDropped(this.fallTile)), 0.0F);
            }

            this.setDead();
         }
      }

   }

   public void fall(float var1, float var2) {
      Block var4 = this.fallTile.getBlock();
      if (this.hurtEntities) {
         int var5 = MathHelper.ceilFloat(var1 - 1.0F);
         if (var5 > 0) {
            ArrayList var6 = Lists.newArrayList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox()));
            boolean var7 = var4 == Blocks.anvil;
            DamageSource var8 = var7 ? DamageSource.anvil : DamageSource.fallingBlock;
            Iterator var9 = var6.iterator();
            if (var9.hasNext()) {
               Entity var10 = (Entity)var9.next();
               var10.attackEntityFrom(var8, (float)Math.min(MathHelper.floorFloat((float)var5 * this.fallHurtAmount), this.fallHurtMax));
            }

            if (var7 && (double)this.rand.nextFloat() < (double)0.05F + (double)var5 * 0.05) {
               int var11 = (Integer)this.fallTile.getValue(BlockAnvil.DAMAGE);
               ++var11;
               if (var11 > 2) {
                  this.canSetAsBlock = true;
               }

               this.fallTile = this.fallTile.withProperty(BlockAnvil.DAMAGE, var11);
            }
         }
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      Block var2 = this.fallTile != null ? this.fallTile.getBlock() : Blocks.air;
      ResourceLocation var3 = (ResourceLocation)Block.blockRegistry.getNameForObject(var2);
      var1.setString("Block", var3 == null ? "" : var3.toString());
      var1.setByte("Data", (byte)var2.getMetaFromState(this.fallTile));
      var1.setByte("Time", (byte)this.fallTime);
      var1.setBoolean("DropItem", this.shouldDropItem);
      var1.setBoolean("HurtEntities", this.hurtEntities);
      var1.setFloat("FallHurtAmount", this.fallHurtAmount);
      var1.setInteger("FallHurtMax", this.fallHurtMax);
      if (this.tileEntityData != null) {
         var1.setTag("TileEntityData", this.tileEntityData);
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      int var3 = var1.getByte("Data") & 255;
      if (var1.hasKey("Block", 8)) {
         this.fallTile = Block.getBlockFromName(var1.getString("Block")).getStateFromMeta(var3);
      } else if (var1.hasKey("TileID", 99)) {
         this.fallTile = Block.getBlockById(var1.getInteger("TileID")).getStateFromMeta(var3);
      } else {
         this.fallTile = Block.getBlockById(var1.getByte("Tile") & 255).getStateFromMeta(var3);
      }

      this.fallTime = var1.getByte("Time") & 255;
      Block var4 = this.fallTile.getBlock();
      if (var1.hasKey("HurtEntities", 99)) {
         this.hurtEntities = var1.getBoolean("HurtEntities");
         this.fallHurtAmount = var1.getFloat("FallHurtAmount");
         this.fallHurtMax = var1.getInteger("FallHurtMax");
      } else if (var4 == Blocks.anvil) {
         this.hurtEntities = true;
      }

      if (var1.hasKey("DropItem", 99)) {
         this.shouldDropItem = var1.getBoolean("DropItem");
      }

      if (var1.hasKey("TileEntityData", 10)) {
         this.tileEntityData = var1.getCompoundTag("TileEntityData");
      }

      if (var4 == null || var4.getMaterial() == Material.air) {
         this.fallTile = Blocks.sand.getDefaultState();
      }

   }

   public World getWorldObj() {
      return this.worldObj;
   }

   public void setHurtEntities(boolean var1) {
      this.hurtEntities = var1;
   }

   public boolean canRenderOnFire() {
      return false;
   }

   public void addEntityCrashInfo(CrashReportCategory var1) {
      super.addEntityCrashInfo(var1);
      if (this.fallTile != null) {
         Block var2 = this.fallTile.getBlock();
         var1.addCrashSection("Immitating block ID", Block.getIdFromBlock(var2));
         var1.addCrashSection("Immitating block data", var2.getMetaFromState(this.fallTile));
      }

   }

   public IBlockState getBlock() {
      return this.fallTile;
   }
}
