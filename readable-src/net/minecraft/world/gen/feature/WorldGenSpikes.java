package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;

public class WorldGenSpikes extends WorldGenerator {
   public Block baseBlockRequired;

   public WorldGenSpikes(Block var1) {
      this.baseBlockRequired = var1;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      if (var1.isAirBlock(var3) && var1.getBlockState(var3.down()).getBlock() == this.baseBlockRequired) {
         int var5 = var2.nextInt(32) + 6;
         int var6 = var2.nextInt(4) + 1;
         BlockPos$MutableBlockPos var7 = new BlockPos$MutableBlockPos();

         for(int var8 = var3.getX() - var6; var8 <= var3.getX() + var6; ++var8) {
            for(int var9 = var3.getZ() - var6; var9 <= var3.getZ() + var6; ++var9) {
               int var10 = var8 - var3.getX();
               int var11 = var9 - var3.getZ();
               if (var10 * var10 + var11 * var11 <= var6 * var6 + 1 && var1.getBlockState(var7.set(var8, var3.getY() - 1, var9)).getBlock() != this.baseBlockRequired) {
                  return false;
               }
            }
         }

         for(int var13 = var3.getY(); var13 < var3.getY() + var5 && var13 < 256; ++var13) {
            for(int var15 = var3.getX() - var6; var15 <= var3.getX() + var6; ++var15) {
               for(int var16 = var3.getZ() - var6; var16 <= var3.getZ() + var6; ++var16) {
                  int var17 = var15 - var3.getX();
                  int var12 = var16 - var3.getZ();
                  if (var17 * var17 + var12 * var12 <= var6 * var6 + 1) {
                     var1.setBlockState(new BlockPos(var15, var13, var16), Blocks.obsidian.getDefaultState(), 2);
                  }
               }
            }
         }

         EntityEnderCrystal var14 = new EntityEnderCrystal(var1);
         ((Entity)var14).setLocationAndAngles((double)((float)var3.getX() + 0.5F), (double)(var3.getY() + var5), (double)((float)var3.getZ() + 0.5F), var2.nextFloat() * 360.0F, 0.0F);
         var1.spawnEntityInWorld(var14);
         var1.setBlockState(var3.up(var5), Blocks.bedrock.getDefaultState(), 2);
         return true;
      } else {
         return false;
      }
   }
}
