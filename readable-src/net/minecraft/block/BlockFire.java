package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

public class BlockFire extends Block {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 15);
   public static final PropertyBool FLIP = PropertyBool.create("flip");
   public static final PropertyBool ALT = PropertyBool.create("alt");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyInteger UPPER = PropertyInteger.create("upper", 0, 2);
   public final Map encouragements = Maps.newIdentityHashMap();
   public final Map flammabilities = Maps.newIdentityHashMap();

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      int var4 = var3.getX();
      int var5 = var3.getY();
      int var6 = var3.getZ();
      if (!World.P(var2, var3.down()) && !Blocks.fire.canCatchFire(var2, var3.down())) {
         boolean var7 = (var4 + var5 + var6 & 1) == 1;
         boolean var8 = (var4 / 2 + var5 / 2 + var6 / 2 & 1) == 1;
         int var9 = 0;
         if (this.canCatchFire(var2, var3.up())) {
            var9 = var7 ? 1 : 2;
         }

         return var1.withProperty(NORTH, this.canCatchFire(var2, var3.north())).withProperty(EAST, this.canCatchFire(var2, var3.east())).withProperty(SOUTH, this.canCatchFire(var2, var3.south())).withProperty(WEST, this.canCatchFire(var2, var3.west())).withProperty(UPPER, var9).withProperty(FLIP, var8).withProperty(ALT, var7);
      } else {
         return this.getDefaultState();
      }
   }

   public BlockFire() {
      super(Material.fire);
      this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0).withProperty(FLIP, false).withProperty(ALT, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false).withProperty(UPPER, 0));
      this.setTickRandomly(true);
   }

   public static void init() {
      Blocks.fire.setFireInfo(Blocks.planks, 5, 20);
      Blocks.fire.setFireInfo(Blocks.double_wooden_slab, 5, 20);
      Blocks.fire.setFireInfo(Blocks.wooden_slab, 5, 20);
      Blocks.fire.setFireInfo(Blocks.oak_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.spruce_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.birch_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.jungle_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.dark_oak_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.acacia_fence_gate, 5, 20);
      Blocks.fire.setFireInfo(Blocks.oak_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.spruce_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.birch_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.jungle_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.dark_oak_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.acacia_fence, 5, 20);
      Blocks.fire.setFireInfo(Blocks.oak_stairs, 5, 20);
      Blocks.fire.setFireInfo(Blocks.birch_stairs, 5, 20);
      Blocks.fire.setFireInfo(Blocks.spruce_stairs, 5, 20);
      Blocks.fire.setFireInfo(Blocks.jungle_stairs, 5, 20);
      Blocks.fire.setFireInfo(Blocks.log, 5, 5);
      Blocks.fire.setFireInfo(Blocks.log2, 5, 5);
      Blocks.fire.setFireInfo(Blocks.leaves, 30, 60);
      Blocks.fire.setFireInfo(Blocks.leaves2, 30, 60);
      Blocks.fire.setFireInfo(Blocks.bookshelf, 30, 20);
      Blocks.fire.setFireInfo(Blocks.tnt, 15, 100);
      Blocks.fire.setFireInfo(Blocks.tallgrass, 60, 100);
      Blocks.fire.setFireInfo(Blocks.double_plant, 60, 100);
      Blocks.fire.setFireInfo(Blocks.yellow_flower, 60, 100);
      Blocks.fire.setFireInfo(Blocks.red_flower, 60, 100);
      Blocks.fire.setFireInfo(Blocks.deadbush, 60, 100);
      Blocks.fire.setFireInfo(Blocks.wool, 30, 60);
      Blocks.fire.setFireInfo(Blocks.vine, 15, 100);
      Blocks.fire.setFireInfo(Blocks.coal_block, 5, 5);
      Blocks.fire.setFireInfo(Blocks.hay_block, 60, 20);
      Blocks.fire.setFireInfo(Blocks.carpet, 60, 20);
   }

   public void setFireInfo(Block var1, int var2, int var3) {
      this.encouragements.put(var1, var2);
      this.flammabilities.put(var1, var3);
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public int quantityDropped(Random var1) {
      return 0;
   }

   public int tickRate(World var1) {
      return 30;
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (var1.getGameRules().getBoolean("doFireTick")) {
         if (!this.canPlaceBlockAt(var1, var2)) {
            var1.setBlockToAir(var2);
         }

         Block var6 = var1.getBlockState(var2.down()).getBlock();
         boolean var7 = var6 == Blocks.netherrack;
         if (var1.provider instanceof WorldProviderEnd && var6 == Blocks.bedrock) {
            var7 = true;
         }

         if (!var7 && var1.isRaining() && this.canDie(var1, var2)) {
            var1.setBlockToAir(var2);
         } else {
            int var8 = (Integer)var3.getValue(AGE);
            if (var8 < 15) {
               var3 = var3.withProperty(AGE, var8 + var4.nextInt(3) / 2);
               var1.setBlockState(var2, var3, 4);
            }

            var1.scheduleUpdate(var2, this, this.tickRate(var1) + var4.nextInt(10));
            if (!var7) {
               if (!this.canNeighborCatchFire(var1, var2)) {
                  if (!World.P(var1, var2.down()) || var8 > 3) {
                     var1.setBlockToAir(var2);
                  }

                  return;
               }

               if (!this.canCatchFire(var1, var2.down()) && var8 == 15 && var4.nextInt(4) == 0) {
                  var1.setBlockToAir(var2);
                  return;
               }
            }

            boolean var9 = var1.b(var2);
            byte var10 = 0;
            if (var9) {
               var10 = -50;
            }

            this.I(var1, var2.east(), 300 + var10, var4, var8);
            this.I(var1, var2.west(), 300 + var10, var4, var8);
            this.I(var1, var2.down(), 250 + var10, var4, var8);
            this.I(var1, var2.up(), 250 + var10, var4, var8);
            this.I(var1, var2.north(), 300 + var10, var4, var8);
            this.I(var1, var2.south(), 300 + var10, var4, var8);

            for(int var11 = -1; var11 <= 1; ++var11) {
               for(int var12 = -1; var12 <= 1; ++var12) {
                  for(int var13 = -1; var13 <= 4; ++var13) {
                     if (var11 != 0 || var13 != 0 || var12 != 0) {
                        int var14 = 100;
                        if (var13 > 1) {
                           var14 += (var13 - 1) * 100;
                        }

                        BlockPos var15 = var2.add(var11, var13, var12);
                        int var16 = this.getNeighborEncouragement(var1, var15);
                        if (var16 > 0) {
                           int var17 = (var16 + 40 + var1.getDifficulty().getDifficultyId() * 7) / (var8 + 30);
                           if (var9) {
                              var17 /= 2;
                           }

                           if (var17 > 0 && var4.nextInt(var14) <= var17 && (!var1.isRaining() || !this.canDie(var1, var15))) {
                              int var18 = var8 + var4.nextInt(5) / 4;
                              if (var18 > 15) {
                                 var18 = 15;
                              }

                              var1.setBlockState(var15, var3.withProperty(AGE, var18), 3);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

   }

   public boolean canDie(World var1, BlockPos var2) {
      return var1.isRainingAt(var2) || var1.isRainingAt(var2.west()) || var1.isRainingAt(var2.east()) || var1.isRainingAt(var2.north()) || var1.isRainingAt(var2.south());
   }

   public boolean m() {
      return false;
   }

   public int getFlammability(Block var1) {
      Integer var2 = (Integer)this.flammabilities.get(var1);
      return var2 == null ? 0 : var2;
   }

   public int getEncouragement(Block var1) {
      Integer var2 = (Integer)this.encouragements.get(var1);
      return var2 == null ? 0 : var2;
   }

   public void I(World var1, BlockPos var2, int var3, Random var4, int var5) {
      int var7 = this.getFlammability(var1.getBlockState(var2).getBlock());
      if (var4.nextInt(var3) < var7) {
         IBlockState var8 = var1.getBlockState(var2);
         if (var4.nextInt(var5 + 10) < 5 && !var1.isRainingAt(var2)) {
            int var9 = var5 + var4.nextInt(5) / 4;
            if (var9 > 15) {
               var9 = 15;
            }

            var1.setBlockState(var2, this.getDefaultState().withProperty(AGE, var9), 3);
         } else {
            var1.setBlockToAir(var2);
         }

         if (var8.getBlock() == Blocks.tnt) {
            Blocks.tnt.onBlockDestroyedByPlayer(var1, var2, var8.withProperty(BlockTNT.EXPLODE, true));
         }
      }

   }

   public boolean canNeighborCatchFire(World var1, BlockPos var2) {
      for(EnumFacing var7 : EnumFacing.values()) {
         if (this.canCatchFire(var1, var2.offset(var7))) {
            return true;
         }
      }

      return false;
   }

   public int getNeighborEncouragement(World var1, BlockPos var2) {
      if (!var1.isAirBlock(var2)) {
         return 0;
      } else {
         int var4 = 0;

         for(EnumFacing var8 : EnumFacing.values()) {
            var4 = Math.max(this.getEncouragement(var1.getBlockState(var2.offset(var8)).getBlock()), var4);
         }

         return var4;
      }
   }

   public boolean isCollidable() {
      return false;
   }

   public boolean canCatchFire(IBlockAccess var1, BlockPos var2) {
      return this.getEncouragement(var1.getBlockState(var2).getBlock()) > 0;
   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return World.P(var1, var2.down()) || this.canNeighborCatchFire(var1, var2);
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!World.P(var1, var2.down()) && !this.canNeighborCatchFire(var1, var2)) {
         var1.setBlockToAir(var2);
      }

   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      if (var1.provider.getDimensionId() > 0 || !Blocks.portal.Y(var1, var2)) {
         if (!World.P(var1, var2.down()) && !this.canNeighborCatchFire(var1, var2)) {
            var1.setBlockToAir(var2);
         } else {
            var1.scheduleUpdate(var2, this, this.tickRate(var1) + var1.rand.nextInt(10));
         }
      }

   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (var4.nextInt(24) == 0) {
         var1.playSound((double)((float)var2.getX() + 0.5F), (double)((float)var2.getY() + 0.5F), (double)((float)var2.getZ() + 0.5F), "fire.fire", 1.0F + var4.nextFloat(), var4.nextFloat() * 0.7F + 0.3F, false);
      }

      if (!World.P(var1, var2.down()) && !Blocks.fire.canCatchFire(var1, var2.down())) {
         if (Blocks.fire.canCatchFire(var1, var2.west())) {
            for(int var13 = 0; var13 < 2; ++var13) {
               double var18 = (double)var2.getX() + var4.nextDouble() * (double)0.1F;
               double var23 = (double)var2.getY() + var4.nextDouble();
               double var28 = (double)var2.getZ() + var4.nextDouble();
               var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var18, var23, var28, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

         if (Blocks.fire.canCatchFire(var1, var2.east())) {
            for(int var14 = 0; var14 < 2; ++var14) {
               double var19 = (double)(var2.getX() + 1) - var4.nextDouble() * (double)0.1F;
               double var24 = (double)var2.getY() + var4.nextDouble();
               double var29 = (double)var2.getZ() + var4.nextDouble();
               var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var19, var24, var29, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

         if (Blocks.fire.canCatchFire(var1, var2.north())) {
            for(int var15 = 0; var15 < 2; ++var15) {
               double var20 = (double)var2.getX() + var4.nextDouble();
               double var25 = (double)var2.getY() + var4.nextDouble();
               double var30 = (double)var2.getZ() + var4.nextDouble() * (double)0.1F;
               var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var20, var25, var30, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

         if (Blocks.fire.canCatchFire(var1, var2.south())) {
            for(int var16 = 0; var16 < 2; ++var16) {
               double var21 = (double)var2.getX() + var4.nextDouble();
               double var26 = (double)var2.getY() + var4.nextDouble();
               double var31 = (double)(var2.getZ() + 1) - var4.nextDouble() * (double)0.1F;
               var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var21, var26, var31, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

         if (Blocks.fire.canCatchFire(var1, var2.up())) {
            for(int var17 = 0; var17 < 2; ++var17) {
               double var22 = (double)var2.getX() + var4.nextDouble();
               double var27 = (double)(var2.getY() + 1) - var4.nextDouble() * (double)0.1F;
               double var32 = (double)var2.getZ() + var4.nextDouble();
               var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var22, var27, var32, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }
      } else {
         for(int var6 = 0; var6 < 3; ++var6) {
            double var7 = (double)var2.getX() + var4.nextDouble();
            double var9 = (double)var2.getY() + var4.nextDouble() * (double)0.5F + (double)0.5F;
            double var11 = (double)var2.getZ() + var4.nextDouble();
            var1.spawnParticle(EnumParticleTypes.SMOKE_LARGE, var7, var9, var11, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

   }

   public MapColor getMapColor(IBlockState var1) {
      return MapColor.tntColor;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(AGE, var1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(AGE);
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{AGE, NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT});
   }
}
