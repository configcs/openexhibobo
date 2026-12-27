package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.World;

public class WorldGenTrees extends WorldGenAbstractTree {
   public static final IBlockState w;
   public static final IBlockState g;
   public final int minTreeHeight;
   public final boolean vinesGrow;
   public final IBlockState metaWood;
   public final IBlockState metaLeaves;

   public WorldGenTrees(boolean var1) {
      this(var1, 4, w, g, false);
   }

   public WorldGenTrees(boolean var1, int var2, IBlockState var3, IBlockState var4, boolean var5) {
      super(var1);
      this.minTreeHeight = var2;
      this.metaWood = var3;
      this.metaLeaves = var4;
      this.vinesGrow = var5;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      int var5 = var2.nextInt(3) + this.minTreeHeight;
      boolean var6 = true;
      if (var3.getY() >= 1 && var3.getY() + var5 + 1 <= 256) {
         for(int var7 = var3.getY(); var7 <= var3.getY() + 1 + var5; ++var7) {
            byte var8 = 1;
            if (var7 == var3.getY()) {
               var8 = 0;
            }

            if (var7 >= var3.getY() + 1 + var5 - 2) {
               var8 = 2;
            }

            BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();

            for(int var10 = var3.getX() - var8; var10 <= var3.getX() + var8 && var6; ++var10) {
               for(int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8 && var6; ++var11) {
                  if (var7 >= 0 && var7 < 256) {
                     if (!this.G(var1.getBlockState(var9.set(var10, var7, var11)).getBlock())) {
                        var6 = false;
                     }
                  } else {
                     var6 = false;
                  }
               }
            }
         }

         if (!var6) {
            return false;
         } else {
            Block var20 = var1.getBlockState(var3.down()).getBlock();
            if ((var20 == Blocks.grass || var20 == Blocks.dirt || var20 == Blocks.farmland) && var3.getY() < 256 - var5 - 1) {
               this.r(var1, var3.down());
               byte var21 = 3;
               byte var22 = 0;

               for(int var23 = var3.getY() - var21 + var5; var23 <= var3.getY() + var5; ++var23) {
                  int var27 = var23 - (var3.getY() + var5);
                  int var12 = var22 + 1 - var27 / 2;

                  for(int var13 = var3.getX() - var12; var13 <= var3.getX() + var12; ++var13) {
                     int var14 = var13 - var3.getX();

                     for(int var15 = var3.getZ() - var12; var15 <= var3.getZ() + var12; ++var15) {
                        int var16 = var15 - var3.getZ();
                        if (Math.abs(var14) != var12 || Math.abs(var16) != var12 || var2.nextInt(2) != 0 && var27 != 0) {
                           BlockPos var17 = new BlockPos(var13, var23, var15);
                           Block var18 = var1.getBlockState(var17).getBlock();
                           if (var18.getMaterial() == Material.air || var18.getMaterial() == Material.leaves || var18.getMaterial() == Material.vine) {
                              this.setBlockAndNotifyAdequately(var1, var17, this.metaLeaves);
                           }
                        }
                     }
                  }
               }

               for(int var24 = 0; var24 < var5; ++var24) {
                  Block var28 = var1.getBlockState(var3.up(var24)).getBlock();
                  if (var28.getMaterial() == Material.air || var28.getMaterial() == Material.leaves || var28.getMaterial() == Material.vine) {
                     this.setBlockAndNotifyAdequately(var1, var3.up(var24), this.metaWood);
                     if (this.vinesGrow && var24 > 0) {
                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3.add(-1, var24, 0))) {
                           this.X(var1, var3.add(-1, var24, 0), BlockVine.EAST);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3.add(1, var24, 0))) {
                           this.X(var1, var3.add(1, var24, 0), BlockVine.WEST);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3.add(0, var24, -1))) {
                           this.X(var1, var3.add(0, var24, -1), BlockVine.SOUTH);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3.add(0, var24, 1))) {
                           this.X(var1, var3.add(0, var24, 1), BlockVine.NORTH);
                        }
                     }
                  }
               }

               if (this.vinesGrow) {
                  for(int var25 = var3.getY() - 3 + var5; var25 <= var3.getY() + var5; ++var25) {
                     int var29 = var25 - (var3.getY() + var5);
                     int var31 = 2 - var29 / 2;
                     BlockPos$MutableBlockPos var33 = new BlockPos$MutableBlockPos();

                     for(int var35 = var3.getX() - var31; var35 <= var3.getX() + var31; ++var35) {
                        for(int var36 = var3.getZ() - var31; var36 <= var3.getZ() + var31; ++var36) {
                           var33.set(var35, var25, var36);
                           if (var1.getBlockState(var33).getBlock().getMaterial() == Material.leaves) {
                              BlockPos var37 = var33.west();
                              BlockPos var38 = var33.east();
                              BlockPos var39 = var33.north();
                              BlockPos var19 = var33.south();
                              if (var2.nextInt(4) == 0 && var1.getBlockState(var37).getBlock().getMaterial() == Material.air) {
                                 this.V(var1, var37, BlockVine.EAST);
                              }

                              if (var2.nextInt(4) == 0 && var1.getBlockState(var38).getBlock().getMaterial() == Material.air) {
                                 this.V(var1, var38, BlockVine.WEST);
                              }

                              if (var2.nextInt(4) == 0 && var1.getBlockState(var39).getBlock().getMaterial() == Material.air) {
                                 this.V(var1, var39, BlockVine.SOUTH);
                              }

                              if (var2.nextInt(4) == 0 && var1.getBlockState(var19).getBlock().getMaterial() == Material.air) {
                                 this.V(var1, var19, BlockVine.NORTH);
                              }
                           }
                        }
                     }
                  }

                  if (var2.nextInt(5) == 0 && var5 > 5) {
                     for(int var26 = 0; var26 < 2; ++var26) {
                        for(EnumFacing var32 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                           if (var2.nextInt(4 - var26) == 0) {
                              EnumFacing var34 = var32.getOpposite();
                              this.b(var1, var2.nextInt(3), var3.add(var34.G(), var5 - 5 + var26, var34.m()), var32);
                           }
                        }
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void b(World var1, int var2, BlockPos var3, EnumFacing var4) {
      this.setBlockAndNotifyAdequately(var1, var3, Blocks.cocoa.getDefaultState().withProperty(BlockCocoa.AGE, var2).withProperty(BlockCocoa.FACING, var4));
   }

   public void X(World var1, BlockPos var2, PropertyBool var3) {
      this.setBlockAndNotifyAdequately(var1, var2, Blocks.vine.getDefaultState().withProperty(var3, true));
   }

   public void V(World var1, BlockPos var2, PropertyBool var3) {
      this.X(var1, var2, var3);
      int var5 = 4;

      for(BlockPos var6 = var2.down(); var1.getBlockState(var6).getBlock().getMaterial() == Material.air && var5 > 0; --var5) {
         this.X(var1, var6, var3);
         var6 = var6.down();
      }

   }

   static {
      w = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks$EnumType.OAK);
      g = Blocks.leaves.getDefaultState().withProperty(BlockOldLeaf.VARIANT, BlockPlanks$EnumType.OAK).withProperty(BlockLeaves.CHECK_DECAY, false);
   }
}
