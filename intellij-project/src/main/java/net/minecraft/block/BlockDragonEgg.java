package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDragonEgg extends Block {
   public BlockDragonEgg() {
      super(Material.dragonEgg, MapColor.blackColor);
      this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 1.0F, 0.9375F);
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      var1.scheduleUpdate(var2, this, this.tickRate(var1));
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      var1.scheduleUpdate(var2, this, this.tickRate(var1));
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      this.checkFall(var1, var2);
   }

   public void checkFall(World var1, BlockPos var2) {
      if (BlockFalling.canFallInto(var1, var2.down()) && var2.getY() >= 0) {
         byte var4 = 32;
         if (!BlockFalling.fallInstantly && var1.isAreaLoaded(var2.add(-var4, -var4, -var4), var2.add(var4, var4, var4))) {
            var1.spawnEntityInWorld(new EntityFallingBlock(var1, (double)((float)var2.getX() + 0.5F), (double)var2.getY(), (double)((float)var2.getZ() + 0.5F), this.getDefaultState()));
         } else {
            var1.setBlockToAir(var2);

            BlockPos var5;
            for(var5 = var2; BlockFalling.canFallInto(var1, var5) && var5.getY() > 0; var5 = var5.down()) {
            }

            if (var5.getY() > 0) {
               var1.setBlockState(var5, this.getDefaultState(), 2);
            }
         }
      }

   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      this.teleport(var1, var2);
      return true;
   }

   public void onBlockClicked(World var1, BlockPos var2, EntityPlayer var3) {
      this.teleport(var1, var2);
   }

   public void teleport(World var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      if (var4.getBlock() == this) {
         for(int var5 = 0; var5 < 1000; ++var5) {
            BlockPos var6 = var2.add(var1.rand.nextInt(16) - var1.rand.nextInt(16), var1.rand.nextInt(8) - var1.rand.nextInt(8), var1.rand.nextInt(16) - var1.rand.nextInt(16));
            if (var1.getBlockState(var6).getBlock().blockMaterial == Material.air) {
               if (var1.isRemote) {
                  for(int var7 = 0; var7 < 128; ++var7) {
                     double var8 = var1.rand.nextDouble();
                     float var10 = (var1.rand.nextFloat() - 0.5F) * 0.2F;
                     float var11 = (var1.rand.nextFloat() - 0.5F) * 0.2F;
                     float var12 = (var1.rand.nextFloat() - 0.5F) * 0.2F;
                     double var13 = (double)var6.getX() + (double)(var2.getX() - var6.getX()) * var8 + (var1.rand.nextDouble() - (double)0.5F) * (double)1.0F + (double)0.5F;
                     double var15 = (double)var6.getY() + (double)(var2.getY() - var6.getY()) * var8 + var1.rand.nextDouble() * (double)1.0F - (double)0.5F;
                     double var17 = (double)var6.getZ() + (double)(var2.getZ() - var6.getZ()) * var8 + (var1.rand.nextDouble() - (double)0.5F) * (double)1.0F + (double)0.5F;
                     var1.spawnParticle(EnumParticleTypes.PORTAL, var13, var15, var17, (double)var10, (double)var11, (double)var12, new int[0]);
                  }
               } else {
                  var1.setBlockState(var6, var4, 2);
                  var1.setBlockToAir(var2);
               }

               return;
            }
         }
      }

   }

   public int tickRate(World var1) {
      return 5;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      return true;
   }

   public Item getItem(World var1, BlockPos var2) {
      return null;
   }
}
