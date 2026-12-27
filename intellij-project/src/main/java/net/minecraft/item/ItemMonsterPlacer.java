package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList$EntityEggInfo;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemMonsterPlacer extends Item {
   public static final long c = -6842706054468337665L;

   public ItemMonsterPlacer() {
      this.setHasSubtypes(true);
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   public String getItemStackDisplayName(ItemStack var1) {
      String var10000 = this.getUnlocalizedName();
      String var2 = ("" + StatCollector.translateToLocal(var10000 + ".name")).trim();
      String var3 = EntityList.getStringFromID(var1.getMetadata());
      if (var3 != null) {
         var2 = var2 + " " + StatCollector.translateToLocal("entity." + var3 + ".name");
      }

      return var2;
   }

   public int getColorFromItemStack(ItemStack var1, int var2) {
      EntityList$EntityEggInfo var3 = (EntityList$EntityEggInfo)EntityList.entityEggs.get(var1.getMetadata());
      return var3 != null ? (var2 == 0 ? var3.primaryColor : var3.secondaryColor) : (int)c;
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var3.isRemote) {
         return true;
      } else if (!var2.canPlayerEdit(var4.offset(var5), var5, var1)) {
         return false;
      } else {
         IBlockState var9 = var3.getBlockState(var4);
         if (var9.getBlock() == Blocks.mob_spawner) {
            TileEntity var10 = var3.getTileEntity(var4);
            if (var10 instanceof TileEntityMobSpawner) {
               MobSpawnerBaseLogic var11 = ((TileEntityMobSpawner)var10).getSpawnerBaseLogic();
               var11.setEntityName(EntityList.getStringFromID(var1.getMetadata()));
               var10.markDirty();
               var3.markBlockForUpdate(var4);
               if (!var2.capabilities.isCreativeMode) {
                  --var1.stackSize;
               }

               return true;
            }
         }

         var4 = var4.offset(var5);
         double var14 = (double)0.0F;
         if (var5 == EnumFacing.UP && var9 instanceof BlockFence) {
            var14 = (double)0.5F;
         }

         Entity var12 = h(var3, var1.getMetadata(), (double)var4.getX() + (double)0.5F, (double)var4.getY() + var14, (double)var4.getZ() + (double)0.5F);
         if (var12 != null) {
            if (var12 instanceof EntityLivingBase && var1.hasDisplayName()) {
               var12.setCustomNameTag(var1.getDisplayName());
            }

            if (!var2.capabilities.isCreativeMode) {
               --var1.stackSize;
            }
         }

         return true;
      }
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      if (var2.isRemote) {
         return var1;
      } else {
         MovingObjectPosition var4 = this.getMovingObjectPositionFromPlayer(var2, var3, true);
         if (var4 == null) {
            return var1;
         } else {
            if (var4.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
               BlockPos var5 = var4.getBlockPos();
               if (!var2.canMineBlockBody(var3, var5)) {
                  return var1;
               }

               if (!var3.canPlayerEdit(var5, var4.sideHit, var1)) {
                  return var1;
               }

               if (var2.getBlockState(var5).getBlock() instanceof BlockLiquid) {
                  Entity var6 = h(var2, var1.getMetadata(), (double)var5.getX() + (double)0.5F, (double)var5.getY() + (double)0.5F, (double)var5.getZ() + (double)0.5F);
                  if (var6 != null) {
                     if (var6 instanceof EntityLivingBase && var1.hasDisplayName()) {
                        ((EntityLiving)var6).setCustomNameTag(var1.getDisplayName());
                     }

                     if (!var3.capabilities.isCreativeMode) {
                        --var1.stackSize;
                     }

                     var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
                  }
               }
            }

            return var1;
         }
      }
   }

   public static Entity h(World var0, int var1, double var2, double var4, double var6) {
      if (!EntityList.entityEggs.containsKey(var1)) {
         return null;
      } else {
         Entity var9 = null;

         for(int var10 = 0; var10 < 1; ++var10) {
            var9 = EntityList.createEntityByID(var1, var0);
            if (var9 instanceof EntityLivingBase) {
               EntityLiving var11 = (EntityLiving)var9;
               var9.setLocationAndAngles(var2, var4, var6, MathHelper.wrapAngleTo180_float(var0.rand.nextFloat() * 360.0F), 0.0F);
               var11.rotationYawHead = var11.rotationYaw;
               var11.renderYawOffset = var11.rotationYaw;
               var11.onInitialSpawn(var0.getDifficultyForLocation(new BlockPos(var11)), (IEntityLivingData)null);
               var0.spawnEntityInWorld(var9);
               var11.playLivingSound();
            }
         }

         return var9;
      }
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      for(EntityList$EntityEggInfo var6 : client.util.DecompilerRuntime.<EntityList$EntityEggInfo>asIterable(EntityList.entityEggs.values())) {
         var3.add(new ItemStack(var1, 1, var6.spawnedID));
      }

   }
}
