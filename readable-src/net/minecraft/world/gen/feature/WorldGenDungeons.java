package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenDungeons extends WorldGenerator {
   public static final Logger A = LogManager.getLogger();
   public static final String[] SPAWNERTYPES = new String[]{"Skeleton", "Zombie", "Zombie", "Spider"};
   public static final List CHESTCONTENT;

   public boolean generate(World var1, Random var2, BlockPos var3) {
      boolean var5 = true;
      int var6 = var2.nextInt(2) + 2;
      int var7 = -var6 - 1;
      int var8 = var6 + 1;
      boolean var9 = true;
      boolean var10 = true;
      int var11 = var2.nextInt(2) + 2;
      int var12 = -var11 - 1;
      int var13 = var11 + 1;
      int var14 = 0;

      for(int var15 = var7; var15 <= var8; ++var15) {
         for(int var16 = -1; var16 <= 4; ++var16) {
            for(int var17 = var12; var17 <= var13; ++var17) {
               BlockPos var18 = var3.add(var15, var16, var17);
               Material var19 = var1.getBlockState(var18).getBlock().getMaterial();
               boolean var20 = var19.isSolid();
               if (var16 == -1 && !var20) {
                  return false;
               }

               if (var16 == 4 && !var20) {
                  return false;
               }

               if ((var15 == var7 || var15 == var8 || var17 == var12 || var17 == var13) && var16 == 0 && var1.isAirBlock(var18) && var1.isAirBlock(var18.up())) {
                  ++var14;
               }
            }
         }
      }

      if (var14 >= 1 && var14 <= 5) {
         for(int var27 = var7; var27 <= var8; ++var27) {
            for(int var30 = 3; var30 >= -1; --var30) {
               for(int var32 = var12; var32 <= var13; ++var32) {
                  BlockPos var34 = var3.add(var27, var30, var32);
                  if (var27 != var7 && var30 != -1 && var32 != var12 && var27 != var8 && var30 != 4 && var32 != var13) {
                     if (var1.getBlockState(var34).getBlock() != Blocks.chest) {
                        var1.setBlockToAir(var34);
                     }
                  } else if (var34.getY() >= 0 && !var1.getBlockState(var34.down()).getBlock().getMaterial().isSolid()) {
                     var1.setBlockToAir(var34);
                  } else if (var1.getBlockState(var34).getBlock().getMaterial().isSolid() && var1.getBlockState(var34).getBlock() != Blocks.chest) {
                     if (var30 == -1 && var2.nextInt(4) != 0) {
                        var1.setBlockState(var34, Blocks.mossy_cobblestone.getDefaultState(), 2);
                     } else {
                        var1.setBlockState(var34, Blocks.cobblestone.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         for(int var28 = 0; var28 < 2; ++var28) {
            for(int var31 = 0; var31 < 3; ++var31) {
               int var33 = var3.getX() + var2.nextInt(var6 * 2 + 1) - var6;
               int var35 = var3.getY();
               int var36 = var3.getZ() + var2.nextInt(var11 * 2 + 1) - var11;
               BlockPos var37 = new BlockPos(var33, var35, var36);
               if (var1.isAirBlock(var37)) {
                  int var21 = 0;

                  for(EnumFacing var23 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                     if (var1.getBlockState(var37.offset(var23)).getBlock().getMaterial().isSolid()) {
                        ++var21;
                     }
                  }

                  if (var21 == 1) {
                     var1.setBlockState(var37, Blocks.chest.correctFacing(var1, var37, Blocks.chest.getDefaultState()), 2);
                     List var38 = WeightedRandomChestContent.j(CHESTCONTENT, new WeightedRandomChestContent[]{Items.enchanted_book.getRandom(var2)});
                     TileEntity var39 = var1.getTileEntity(var37);
                     if (var39 instanceof TileEntityChest) {
                        WeightedRandomChestContent.generateChestContents(var2, var38, (TileEntityChest)var39, 8);
                     }
                     break;
                  }
               }
            }
         }

         var1.setBlockState(var3, Blocks.mob_spawner.getDefaultState(), 2);
         TileEntity var29 = var1.getTileEntity(var3);
         if (var29 instanceof TileEntityMobSpawner) {
            ((TileEntityMobSpawner)var29).getSpawnerBaseLogic().setEntityName(this.pickMobSpawner(var2));
         } else {
            Logger var10000 = A;
            int var10001 = var3.getX();
            int var10002 = var3.getY();
            int var24 = var3.getZ();
            int var25 = var10002;
            int var26 = var10001;
            var10000.error("Failed to fetch mob spawner entity at (" + var26 + ", " + var25 + ", " + var24 + ")");
         }

         return true;
      } else {
         return false;
      }
   }

   public String pickMobSpawner(Random var1) {
      return SPAWNERTYPES[var1.nextInt(SPAWNERTYPES.length)];
   }

   static {
      CHESTCONTENT = Lists.newArrayList(new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10), new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 4, 10), new WeightedRandomChestContent(Items.bread, 0, 1, 1, 10), new WeightedRandomChestContent(Items.wheat, 0, 1, 4, 10), new WeightedRandomChestContent(Items.gunpowder, 0, 1, 4, 10), new WeightedRandomChestContent(Items.string, 0, 1, 4, 10), new WeightedRandomChestContent(Items.bucket, 0, 1, 1, 10), new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1), new WeightedRandomChestContent(Items.redstone, 0, 1, 4, 10), new WeightedRandomChestContent(Items.record_13, 0, 1, 1, 4), new WeightedRandomChestContent(Items.record_cat, 0, 1, 1, 4), new WeightedRandomChestContent(Items.name_tag, 0, 1, 1, 10), new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 2), new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5), new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)});
   }
}
