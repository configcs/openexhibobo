package net.minecraft.world.gen.feature;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class WorldGeneratorBonusChest extends WorldGenerator {
   public final List chestItems;
   public final int itemsToGenerateInBonusChest;

   public WorldGeneratorBonusChest(List var1, int var2) {
      this.chestItems = var1;
      this.itemsToGenerateInBonusChest = var2;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      Block var5;
      while(((var5 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.air || var5.getMaterial() == Material.leaves) && var3.getY() > 1) {
         var3 = var3.down();
      }

      if (var3.getY() < 1) {
         return false;
      } else {
         var3 = var3.up();

         for(int var6 = 0; var6 < 4; ++var6) {
            BlockPos var7 = var3.add(var2.nextInt(4) - var2.nextInt(4), var2.nextInt(3) - var2.nextInt(3), var2.nextInt(4) - var2.nextInt(4));
            if (var1.isAirBlock(var7) && World.P(var1, var7.down())) {
               var1.setBlockState(var7, Blocks.chest.getDefaultState(), 2);
               TileEntity var8 = var1.getTileEntity(var7);
               if (var8 instanceof TileEntityChest) {
                  WeightedRandomChestContent.generateChestContents(var2, this.chestItems, (TileEntityChest)var8, this.itemsToGenerateInBonusChest);
               }

               BlockPos var9 = var7.east();
               BlockPos var10 = var7.west();
               BlockPos var11 = var7.north();
               BlockPos var12 = var7.south();
               if (var1.isAirBlock(var10) && World.P(var1, var10.down())) {
                  var1.setBlockState(var10, Blocks.torch.getDefaultState(), 2);
               }

               if (var1.isAirBlock(var9) && World.P(var1, var9.down())) {
                  var1.setBlockState(var9, Blocks.torch.getDefaultState(), 2);
               }

               if (var1.isAirBlock(var11) && World.P(var1, var11.down())) {
                  var1.setBlockState(var11, Blocks.torch.getDefaultState(), 2);
               }

               if (var1.isAirBlock(var12) && World.P(var1, var12.down())) {
                  var1.setBlockState(var12, Blocks.torch.getDefaultState(), 2);
               }

               return true;
            }
         }

         return false;
      }
   }
}
