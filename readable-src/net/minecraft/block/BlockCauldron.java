package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.item.ItemBanner;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockCauldron extends Block {
   public static final PropertyInteger LEVEL;

   public BlockCauldron() {
      super(Material.iron, MapColor.stoneColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
   }

   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.3125F, 1.0F);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      float var7 = 0.125F;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, var7, 1.0F, 1.0F);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var7);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      this.setBlockBounds(1.0F - var7, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      this.setBlockBounds(0.0F, 0.0F, 1.0F - var7, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      this.setBlockBoundsForItemRender();
   }

   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public void onEntityCollidedWithBlock(World var1, BlockPos var2, IBlockState var3, Entity var4) {
      int var5 = (Integer)var3.getValue(LEVEL);
      float var6 = (float)var2.getY() + (6.0F + (float)(3 * var5)) / 16.0F;
      if (!var1.isRemote && var4.isBurning() && var5 > 0 && var4.getEntityBoundingBox().minY <= (double)var6) {
         var4.extinguish();
         this.setWaterLevel(var1, var2, var3, var5 - 1);
      }

   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      } else {
         ItemStack var10 = var4.inventory.getCurrentItem();
         if (var10 == null) {
            return true;
         } else {
            int var11 = (Integer)var3.getValue(LEVEL);
            Item var12 = var10.getItem();
            if (var12 == Items.water_bucket) {
               if (var11 < 3) {
                  if (!var4.capabilities.isCreativeMode) {
                     var4.inventory.setInventorySlotContents(var4.inventory.currentItem, new ItemStack(Items.bucket));
                  }

                  var4.triggerAchievement(StatList.L);
                  this.setWaterLevel(var1, var2, var3, 3);
               }

               return true;
            } else if (var12 == Items.glass_bottle) {
               if (var11 > 0) {
                  if (!var4.capabilities.isCreativeMode) {
                     ItemStack var15 = new ItemStack(Items.potionitem, 1, 0);
                     if (!var4.inventory.addItemStackToInventory(var15)) {
                        var1.spawnEntityInWorld(new EntityItem(var1, (double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)1.5F, (double)var2.getZ() + (double)0.5F, var15));
                     } else if (var4 instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)var4).sendContainerToPlayer(var4.inventoryContainer);
                     }

                     var4.triggerAchievement(StatList.B);
                     --var10.stackSize;
                     if (var10.stackSize <= 0) {
                        var4.inventory.setInventorySlotContents(var4.inventory.currentItem, (ItemStack)null);
                     }
                  }

                  this.setWaterLevel(var1, var2, var3, var11 - 1);
               }

               return true;
            } else {
               if (var11 > 0 && var12 instanceof ItemArmor) {
                  ItemArmor var13 = (ItemArmor)var12;
                  if (var13.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER && var13.hasColor(var10)) {
                     var13.removeColor(var10);
                     this.setWaterLevel(var1, var2, var3, var11 - 1);
                     var4.triggerAchievement(StatList.w);
                     return true;
                  }
               }

               if (var11 > 0 && var12 instanceof ItemBanner && TileEntityBanner.getPatterns(var10) > 0) {
                  ItemStack var14 = var10.copy();
                  var14.stackSize = 1;
                  TileEntityBanner.removeBannerData(var14);
                  if (var10.stackSize <= 1 && !var4.capabilities.isCreativeMode) {
                     var4.inventory.setInventorySlotContents(var4.inventory.currentItem, var14);
                  } else {
                     if (!var4.inventory.addItemStackToInventory(var14)) {
                        var1.spawnEntityInWorld(new EntityItem(var1, (double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)1.5F, (double)var2.getZ() + (double)0.5F, var14));
                     } else if (var4 instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)var4).sendContainerToPlayer(var4.inventoryContainer);
                     }

                     var4.triggerAchievement(StatList.P);
                     if (!var4.capabilities.isCreativeMode) {
                        --var10.stackSize;
                     }
                  }

                  if (!var4.capabilities.isCreativeMode) {
                     this.setWaterLevel(var1, var2, var3, var11 - 1);
                  }

                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   public void setWaterLevel(World var1, BlockPos var2, IBlockState var3, int var4) {
      var1.setBlockState(var2, var3.withProperty(LEVEL, MathHelper.clamp_int(var4, 0, 3)), 2);
      var1.updateComparatorOutputLevel(var2, this);
   }

   public void fillWithRain(World var1, BlockPos var2) {
      if (var1.rand.nextInt(20) == 1) {
         IBlockState var3 = var1.getBlockState(var2);
         if ((Integer)var3.getValue(LEVEL) < 3) {
            var1.setBlockState(var2, var3.cycleProperty(LEVEL), 2);
         }
      }

   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.cauldron;
   }

   public Item getItem(World var1, BlockPos var2) {
      return Items.cauldron;
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(World var1, BlockPos var2) {
      return (Integer)var1.getBlockState(var2).getValue(LEVEL);
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(LEVEL, var1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(LEVEL);
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{LEVEL});
   }

   static {
      String var0 = "level";
      LEVEL = PropertyInteger.create(var0, 0, 3);
   }
}
