package net.minecraft.block;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStairs extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing$Plane.HORIZONTAL);
   public static final PropertyEnum HALF = PropertyEnum.create("half", BlockStairs$EnumHalf.class);
   public static final PropertyEnum SHAPE = PropertyEnum.create("shape", BlockStairs$EnumShape.class);
   public static final int[][] A = new int[][]{{4, 5}, {5, 7}, {6, 7}, {4, 6}, {0, 1}, {1, 3}, {2, 3}, {0, 2}};
   public final Block modelBlock;
   public final IBlockState modelState;
   public boolean hasRaytraced;
   public int rayTracePass;

   public BlockStairs(IBlockState var1) {
      super(var1.getBlock().blockMaterial);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(HALF, BlockStairs$EnumHalf.BOTTOM)
            .withProperty(SHAPE, BlockStairs$EnumShape.STRAIGHT)
      );
      this.modelBlock = var1.getBlock();
      this.modelState = var1;
      this.setHardness(this.modelBlock.blockHardness);
      this.setResistance(this.modelBlock.blockResistance / 3.0F);
      this.setStepSound(this.modelBlock.stepSound);
      this.setLightOpacity(255);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      if (this.hasRaytraced) {
         this.setBlockBounds(
            0.5F * (this.rayTracePass % 2),
            0.5F * (this.rayTracePass / 4 % 2),
            0.5F * (this.rayTracePass / 2 % 2),
            0.5F + 0.5F * (this.rayTracePass % 2),
            0.5F + 0.5F * (this.rayTracePass / 4 % 2),
            0.5F + 0.5F * (this.rayTracePass / 2 % 2)
         );
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public void setBaseCollisionBounds(IBlockAccess var1, BlockPos var2) {
      if (var1.getBlockState(var2).getValue(HALF) == BlockStairs$EnumHalf.TOP) {
         this.setBlockBounds(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      }
   }

   public static boolean isBlockStairs(Block var0) {
      return var0 instanceof BlockStairs;
   }

   public static boolean isSameStair(IBlockAccess var0, BlockPos var1, IBlockState var2) {
      IBlockState var3 = var0.getBlockState(var1);
      Block var4 = var3.getBlock();
      return isBlockStairs(var4) && var3.getValue(HALF) == var2.getValue(HALF) && var3.getValue(FACING) == var2.getValue(FACING);
   }

   public int z(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      EnumFacing var5 = (EnumFacing)var4.getValue(FACING);
      BlockStairs$EnumHalf var6 = (BlockStairs$EnumHalf)var4.getValue(HALF);
      boolean var7 = var6 == BlockStairs$EnumHalf.TOP;
      if (var5 == EnumFacing.EAST) {
         IBlockState var8 = var1.getBlockState(var2.east());
         Block var9 = var8.getBlock();
         if (isBlockStairs(var9) && var6 == var8.getValue(HALF)) {
            EnumFacing var10 = (EnumFacing)var8.getValue(FACING);
            if (var10 == EnumFacing.NORTH && !isSameStair(var1, var2.south(), var4)) {
               return var7 ? 1 : 2;
            }

            if (var10 == EnumFacing.SOUTH && !isSameStair(var1, var2.north(), var4)) {
               return var7 ? 2 : 1;
            }
         }
      } else if (var5 == EnumFacing.WEST) {
         IBlockState var11 = var1.getBlockState(var2.west());
         Block var14 = var11.getBlock();
         if (isBlockStairs(var14) && var6 == var11.getValue(HALF)) {
            EnumFacing var17 = (EnumFacing)var11.getValue(FACING);
            if (var17 == EnumFacing.NORTH && !isSameStair(var1, var2.south(), var4)) {
               return var7 ? 2 : 1;
            }

            if (var17 == EnumFacing.SOUTH && !isSameStair(var1, var2.north(), var4)) {
               return var7 ? 1 : 2;
            }
         }
      } else if (var5 == EnumFacing.SOUTH) {
         IBlockState var12 = var1.getBlockState(var2.south());
         Block var15 = var12.getBlock();
         if (isBlockStairs(var15) && var6 == var12.getValue(HALF)) {
            EnumFacing var18 = (EnumFacing)var12.getValue(FACING);
            if (var18 == EnumFacing.WEST && !isSameStair(var1, var2.east(), var4)) {
               return var7 ? 2 : 1;
            }

            if (var18 == EnumFacing.EAST && !isSameStair(var1, var2.west(), var4)) {
               return var7 ? 1 : 2;
            }
         }
      } else if (var5 == EnumFacing.NORTH) {
         IBlockState var13 = var1.getBlockState(var2.north());
         Block var16 = var13.getBlock();
         if (isBlockStairs(var16) && var6 == var13.getValue(HALF)) {
            EnumFacing var19 = (EnumFacing)var13.getValue(FACING);
            if (var19 == EnumFacing.WEST && !isSameStair(var1, var2.east(), var4)) {
               return var7 ? 1 : 2;
            }

            if (var19 == EnumFacing.EAST && !isSameStair(var1, var2.west(), var4)) {
               return var7 ? 2 : 1;
            }
         }
      }

      return 0;
   }

   public int h(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      EnumFacing var5 = (EnumFacing)var4.getValue(FACING);
      BlockStairs$EnumHalf var6 = (BlockStairs$EnumHalf)var4.getValue(HALF);
      boolean var7 = var6 == BlockStairs$EnumHalf.TOP;
      if (var5 == EnumFacing.EAST) {
         IBlockState var8 = var1.getBlockState(var2.west());
         Block var9 = var8.getBlock();
         if (isBlockStairs(var9) && var6 == var8.getValue(HALF)) {
            EnumFacing var10 = (EnumFacing)var8.getValue(FACING);
            if (var10 == EnumFacing.NORTH && !isSameStair(var1, var2.north(), var4)) {
               return var7 ? 1 : 2;
            }

            if (var10 == EnumFacing.SOUTH && !isSameStair(var1, var2.south(), var4)) {
               return var7 ? 2 : 1;
            }
         }
      } else if (var5 == EnumFacing.WEST) {
         IBlockState var11 = var1.getBlockState(var2.east());
         Block var14 = var11.getBlock();
         if (isBlockStairs(var14) && var6 == var11.getValue(HALF)) {
            EnumFacing var17 = (EnumFacing)var11.getValue(FACING);
            if (var17 == EnumFacing.NORTH && !isSameStair(var1, var2.north(), var4)) {
               return var7 ? 2 : 1;
            }

            if (var17 == EnumFacing.SOUTH && !isSameStair(var1, var2.south(), var4)) {
               return var7 ? 1 : 2;
            }
         }
      } else if (var5 == EnumFacing.SOUTH) {
         IBlockState var12 = var1.getBlockState(var2.north());
         Block var15 = var12.getBlock();
         if (isBlockStairs(var15) && var6 == var12.getValue(HALF)) {
            EnumFacing var18 = (EnumFacing)var12.getValue(FACING);
            if (var18 == EnumFacing.WEST && !isSameStair(var1, var2.west(), var4)) {
               return var7 ? 2 : 1;
            }

            if (var18 == EnumFacing.EAST && !isSameStair(var1, var2.east(), var4)) {
               return var7 ? 1 : 2;
            }
         }
      } else if (var5 == EnumFacing.NORTH) {
         IBlockState var13 = var1.getBlockState(var2.south());
         Block var16 = var13.getBlock();
         if (isBlockStairs(var16) && var6 == var13.getValue(HALF)) {
            EnumFacing var19 = (EnumFacing)var13.getValue(FACING);
            if (var19 == EnumFacing.WEST && !isSameStair(var1, var2.west(), var4)) {
               return var7 ? 1 : 2;
            }

            if (var19 == EnumFacing.EAST && !isSameStair(var1, var2.east(), var4)) {
               return var7 ? 2 : 1;
            }
         }
      }

      return 0;
   }

   public boolean D(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      EnumFacing var5 = (EnumFacing)var4.getValue(FACING);
      BlockStairs$EnumHalf var6 = (BlockStairs$EnumHalf)var4.getValue(HALF);
      boolean var7 = var6 == BlockStairs$EnumHalf.TOP;
      float var8 = 0.5F;
      float var9 = 1.0F;
      if (var7) {
         var8 = 0.0F;
         var9 = 0.5F;
      }

      float var10 = 0.0F;
      float var11 = 1.0F;
      float var12 = 0.0F;
      float var13 = 0.5F;
      boolean var14 = true;
      if (var5 == EnumFacing.EAST) {
         var10 = 0.5F;
         var13 = 1.0F;
         IBlockState var15 = var1.getBlockState(var2.east());
         Block var16 = var15.getBlock();
         if (isBlockStairs(var16) && var6 == var15.getValue(HALF)) {
            EnumFacing var17 = (EnumFacing)var15.getValue(FACING);
            if (var17 == EnumFacing.NORTH && !isSameStair(var1, var2.south(), var4)) {
               var13 = 0.5F;
               var14 = false;
            } else if (var17 == EnumFacing.SOUTH && !isSameStair(var1, var2.north(), var4)) {
               var12 = 0.5F;
               var14 = false;
            }
         }
      } else if (var5 == EnumFacing.WEST) {
         var11 = 0.5F;
         var13 = 1.0F;
         IBlockState var18 = var1.getBlockState(var2.west());
         Block var21 = var18.getBlock();
         if (isBlockStairs(var21) && var6 == var18.getValue(HALF)) {
            EnumFacing var24 = (EnumFacing)var18.getValue(FACING);
            if (var24 == EnumFacing.NORTH && !isSameStair(var1, var2.south(), var4)) {
               var13 = 0.5F;
               var14 = false;
            } else if (var24 == EnumFacing.SOUTH && !isSameStair(var1, var2.north(), var4)) {
               var12 = 0.5F;
               var14 = false;
            }
         }
      } else if (var5 == EnumFacing.SOUTH) {
         var12 = 0.5F;
         var13 = 1.0F;
         IBlockState var19 = var1.getBlockState(var2.south());
         Block var22 = var19.getBlock();
         if (isBlockStairs(var22) && var6 == var19.getValue(HALF)) {
            EnumFacing var25 = (EnumFacing)var19.getValue(FACING);
            if (var25 == EnumFacing.WEST && !isSameStair(var1, var2.east(), var4)) {
               var11 = 0.5F;
               var14 = false;
            } else if (var25 == EnumFacing.EAST && !isSameStair(var1, var2.west(), var4)) {
               var10 = 0.5F;
               var14 = false;
            }
         }
      } else if (var5 == EnumFacing.NORTH) {
         IBlockState var20 = var1.getBlockState(var2.north());
         Block var23 = var20.getBlock();
         if (isBlockStairs(var23) && var6 == var20.getValue(HALF)) {
            EnumFacing var26 = (EnumFacing)var20.getValue(FACING);
            if (var26 == EnumFacing.WEST && !isSameStair(var1, var2.east(), var4)) {
               var11 = 0.5F;
               var14 = false;
            } else if (var26 == EnumFacing.EAST && !isSameStair(var1, var2.west(), var4)) {
               var10 = 0.5F;
               var14 = false;
            }
         }
      }

      this.setBlockBounds(var10, var8, var12, var11, var9, var13);
      return var14;
   }

   public boolean A(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      EnumFacing var5 = (EnumFacing)var4.getValue(FACING);
      BlockStairs$EnumHalf var6 = (BlockStairs$EnumHalf)var4.getValue(HALF);
      boolean var7 = var6 == BlockStairs$EnumHalf.TOP;
      float var8 = 0.5F;
      float var9 = 1.0F;
      if (var7) {
         var8 = 0.0F;
         var9 = 0.5F;
      }

      float var10 = 0.0F;
      float var11 = 0.5F;
      float var12 = 0.5F;
      float var13 = 1.0F;
      boolean var14 = false;
      if (var5 == EnumFacing.EAST) {
         IBlockState var15 = var1.getBlockState(var2.west());
         Block var16 = var15.getBlock();
         if (isBlockStairs(var16) && var6 == var15.getValue(HALF)) {
            EnumFacing var17 = (EnumFacing)var15.getValue(FACING);
            if (var17 == EnumFacing.NORTH && !isSameStair(var1, var2.north(), var4)) {
               var12 = 0.0F;
               var13 = 0.5F;
               var14 = true;
            } else if (var17 == EnumFacing.SOUTH && !isSameStair(var1, var2.south(), var4)) {
               var12 = 0.5F;
               var13 = 1.0F;
               var14 = true;
            }
         }
      } else if (var5 == EnumFacing.WEST) {
         IBlockState var18 = var1.getBlockState(var2.east());
         Block var21 = var18.getBlock();
         if (isBlockStairs(var21) && var6 == var18.getValue(HALF)) {
            var10 = 0.5F;
            var11 = 1.0F;
            EnumFacing var24 = (EnumFacing)var18.getValue(FACING);
            if (var24 == EnumFacing.NORTH && !isSameStair(var1, var2.north(), var4)) {
               var12 = 0.0F;
               var13 = 0.5F;
               var14 = true;
            } else if (var24 == EnumFacing.SOUTH && !isSameStair(var1, var2.south(), var4)) {
               var12 = 0.5F;
               var13 = 1.0F;
               var14 = true;
            }
         }
      } else if (var5 == EnumFacing.SOUTH) {
         IBlockState var19 = var1.getBlockState(var2.north());
         Block var22 = var19.getBlock();
         if (isBlockStairs(var22) && var6 == var19.getValue(HALF)) {
            var12 = 0.0F;
            var13 = 0.5F;
            EnumFacing var25 = (EnumFacing)var19.getValue(FACING);
            if (var25 == EnumFacing.WEST && !isSameStair(var1, var2.west(), var4)) {
               var14 = true;
            } else if (var25 == EnumFacing.EAST && !isSameStair(var1, var2.east(), var4)) {
               var10 = 0.5F;
               var11 = 1.0F;
               var14 = true;
            }
         }
      } else if (var5 == EnumFacing.NORTH) {
         IBlockState var20 = var1.getBlockState(var2.south());
         Block var23 = var20.getBlock();
         if (isBlockStairs(var23) && var6 == var20.getValue(HALF)) {
            EnumFacing var26 = (EnumFacing)var20.getValue(FACING);
            if (var26 == EnumFacing.WEST && !isSameStair(var1, var2.west(), var4)) {
               var14 = true;
            } else if (var26 == EnumFacing.EAST && !isSameStair(var1, var2.east(), var4)) {
               var10 = 0.5F;
               var11 = 1.0F;
               var14 = true;
            }
         }
      }

      if (var14) {
         this.setBlockBounds(var10, var8, var12, var11, var9, var13);
      }

      return var14;
   }

   @Override
   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      this.setBaseCollisionBounds(var1, var2);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      boolean var7 = this.D(var1, var2);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      if (var7 && this.A(var1, var2)) {
         super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      }

      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      this.modelBlock.randomDisplayTick(var1, var2, var3, var4);
   }

   @Override
   public void onBlockClicked(World var1, BlockPos var2, EntityPlayer var3) {
      this.modelBlock.onBlockClicked(var1, var2, var3);
   }

   @Override
   public void onBlockDestroyedByPlayer(World var1, BlockPos var2, IBlockState var3) {
      this.modelBlock.onBlockDestroyedByPlayer(var1, var2, var3);
   }

   @Override
   public int getMixedBrightnessForBlock(IBlockAccess var1, BlockPos var2) {
      return this.modelBlock.getMixedBrightnessForBlock(var1, var2);
   }

   @Override
   public float getExplosionResistance(Entity var1) {
      return this.modelBlock.getExplosionResistance(var1);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return this.modelBlock.getBlockLayer();
   }

   @Override
   public int tickRate(World var1) {
      return this.modelBlock.tickRate(var1);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World var1, BlockPos var2) {
      return this.modelBlock.getSelectedBoundingBox(var1, var2);
   }

   @Override
   public Vec3 modifyAcceleration(World var1, BlockPos var2, Entity var3, Vec3 var4) {
      return this.modelBlock.modifyAcceleration(var1, var2, var3, var4);
   }

   @Override
   public boolean isCollidable() {
      return this.modelBlock.isCollidable();
   }

   @Override
   public boolean canCollideCheck(IBlockState var1, boolean var2) {
      return this.modelBlock.canCollideCheck(var1, var2);
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return this.modelBlock.canPlaceBlockAt(var1, var2);
   }

   @Override
   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.onNeighborBlockChange(var1, var2, this.modelState, Blocks.air);
      this.modelBlock.onBlockAdded(var1, var2, this.modelState);
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      this.modelBlock.breakBlock(var1, var2, this.modelState);
   }

   @Override
   public void onEntityCollidedWithBlock(World var1, BlockPos var2, Entity var3) {
      this.modelBlock.onEntityCollidedWithBlock(var1, var2, var3);
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      this.modelBlock.updateTick(var1, var2, var3, var4);
   }

   @Override
   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      return this.modelBlock.onBlockActivated(var1, var2, this.modelState, var4, EnumFacing.DOWN, 0.0F, 0.0F, 0.0F);
   }

   @Override
   public void onBlockDestroyedByExplosion(World var1, BlockPos var2, Explosion var3) {
      this.modelBlock.onBlockDestroyedByExplosion(var1, var2, var3);
   }

   @Override
   public MapColor getMapColor(IBlockState var1) {
      return this.modelBlock.getMapColor(this.modelState);
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      IBlockState var9 = super.onBlockPlaced(var1, var2, var3, var4, var5, var6, var7, var8);
      var9 = var9.withProperty(FACING, var8.getHorizontalFacing()).withProperty(SHAPE, BlockStairs$EnumShape.STRAIGHT);
      return var3 == EnumFacing.DOWN || var3 != EnumFacing.UP && !(var5 <= 0.5)
         ? var9.withProperty(HALF, BlockStairs$EnumHalf.TOP)
         : var9.withProperty(HALF, BlockStairs$EnumHalf.BOTTOM);
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World var1, BlockPos var2, Vec3 var3, Vec3 var4) {
      MovingObjectPosition[] var6 = new MovingObjectPosition[8];
      IBlockState var7 = var1.getBlockState(var2);
      int var8 = ((EnumFacing)var7.getValue(FACING)).getHorizontalIndex();
      boolean var9 = var7.getValue(HALF) == BlockStairs$EnumHalf.TOP;
      int[] var10 = A[var8 + (var9 ? 4 : 0)];
      this.hasRaytraced = true;

      for (int var11 = 0; var11 < 8; var11++) {
         this.rayTracePass = var11;
         if (Arrays.binarySearch(var10, var11) < 0) {
            var6[var11] = super.collisionRayTrace(var1, var2, var3, var4);
         }
      }

      for (int var14 : var10) {
         var6[var14] = null;
      }

      MovingObjectPosition var21 = null;
      double var22 = 0.0;

      for (MovingObjectPosition var17 : var6) {
         if (var17 != null) {
            double var18 = var17.hitVec.b(var4);
            if (var18 > var22) {
               var21 = var17;
               var22 = var18;
            }
         }
      }

      return var21;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      IBlockState var2 = this.getDefaultState().withProperty(HALF, (var1 & 4) > 0 ? BlockStairs$EnumHalf.TOP : BlockStairs$EnumHalf.BOTTOM);
      return var2.withProperty(FACING, EnumFacing.a(5 - (var1 & 3)));
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      byte var2 = 0;
      if (var1.getValue(HALF) == BlockStairs$EnumHalf.TOP) {
         var2 |= 4;
      }

      return var2 | 5 - ((EnumFacing)var1.getValue(FACING)).getIndex();
   }

   @Override
   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      if (this.D(var2, var3)) {
         switch (this.h(var2, var3)) {
            case 0:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.STRAIGHT);
               break;
            case 1:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.INNER_RIGHT);
               break;
            case 2:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.INNER_LEFT);
         }
      } else {
         switch (this.z(var2, var3)) {
            case 0:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.STRAIGHT);
               break;
            case 1:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.OUTER_RIGHT);
               break;
            case 2:
               var1 = var1.withProperty(SHAPE, BlockStairs$EnumShape.OUTER_LEFT);
         }
      }

      return var1;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, HALF, SHAPE});
   }
}
