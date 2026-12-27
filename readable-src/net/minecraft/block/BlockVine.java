package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockVine extends Block {
   public static final PropertyBool UP = PropertyBool.create("up");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyBool[] ALL_FACES = new PropertyBool[]{UP, NORTH, SOUTH, WEST, EAST};

   public BlockVine() {
      super(Material.vine);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(UP, false)
            .withProperty(NORTH, false)
            .withProperty(EAST, false)
            .withProperty(SOUTH, false)
            .withProperty(WEST, false)
      );
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1.withProperty(UP, var2.getBlockState(var3.up()).getBlock().h());
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean isReplaceable(World var1, BlockPos var2) {
      return true;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      float var3 = 0.0625F;
      float var4 = 1.0F;
      float var5 = 1.0F;
      float var6 = 1.0F;
      float var7 = 0.0F;
      float var8 = 0.0F;
      float var9 = 0.0F;
      boolean var10 = false;
      if ((Boolean)var1.getBlockState(var2).getValue(WEST)) {
         var7 = Math.max(var7, 0.0625F);
         var4 = 0.0F;
         var5 = 0.0F;
         var8 = 1.0F;
         var6 = 0.0F;
         var9 = 1.0F;
         var10 = true;
      }

      if ((Boolean)var1.getBlockState(var2).getValue(EAST)) {
         var4 = Math.min(var4, 0.9375F);
         var7 = 1.0F;
         var5 = 0.0F;
         var8 = 1.0F;
         var6 = 0.0F;
         var9 = 1.0F;
         var10 = true;
      }

      if ((Boolean)var1.getBlockState(var2).getValue(NORTH)) {
         var9 = Math.max(var9, 0.0625F);
         var6 = 0.0F;
         var4 = 0.0F;
         var7 = 1.0F;
         var5 = 0.0F;
         var8 = 1.0F;
         var10 = true;
      }

      if ((Boolean)var1.getBlockState(var2).getValue(SOUTH)) {
         var6 = Math.min(var6, 0.9375F);
         var9 = 1.0F;
         var4 = 0.0F;
         var7 = 1.0F;
         var5 = 0.0F;
         var8 = 1.0F;
         var10 = true;
      }

      if (!var10 && this.canPlaceOn(var1.getBlockState(var2.up()).getBlock())) {
         var5 = Math.min(var5, 0.9375F);
         var8 = 1.0F;
         var4 = 0.0F;
         var7 = 1.0F;
         var6 = 0.0F;
         var9 = 1.0F;
      }

      this.setBlockBounds(var4, var5, var6, var7, var8, var9);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   @Override
   public boolean canPlaceBlockOnSide(World var1, BlockPos var2, EnumFacing var3) {
      switch (BlockVine$1.$SwitchMap$net$minecraft$util$EnumFacing[var3.ordinal()]) {
         case 1:
            return this.canPlaceOn(var1.getBlockState(var2.up()).getBlock());
         case 2:
         case 3:
         case 4:
         case 5:
            return this.canPlaceOn(var1.getBlockState(var2.offset(var3.getOpposite())).getBlock());
         default:
            return false;
      }
   }

   public boolean canPlaceOn(Block var1) {
      return var1.isFullCube() && var1.blockMaterial.blocksMovement();
   }

   public boolean recheckGrownSides(World var1, BlockPos var2, IBlockState var3) {
      IBlockState var5 = var3;

      for (EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         PropertyBool var8 = getPropertyFor(var7);
         if ((Boolean)var3.getValue(var8) && !this.canPlaceOn(var1.getBlockState(var2.offset(var7)).getBlock())) {
            IBlockState var9 = var1.getBlockState(var2.up());
            if (var9.getBlock() != this || !(Boolean)var9.getValue(var8)) {
               var3 = var3.withProperty(var8, false);
            }
         }
      }

      if (getNumGrownFaces(var3) == 0) {
         return false;
      }

      if (var5 != var3) {
         var1.setBlockState(var2, var3, 2);
      }

      return true;
   }

   @Override
   public int getBlockColor() {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   @Override
   public int getRenderColor(IBlockState var1) {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   @Override
   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return var1.getBiomeGenForCoords(var2).getFoliageColorAtPos(var2);
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!var1.isRemote && !this.recheckGrownSides(var1, var2, var3)) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote && var1.rand.nextInt(4) == 0) {
         byte var6 = 4;
         int var7 = 5;
         boolean var8 = false;

         label175:
         for (int var9 = -var6; var9 <= var6; var9++) {
            for (int var10 = -var6; var10 <= var6; var10++) {
               for (int var11 = -1; var11 <= 1; var11++) {
                  if (var1.getBlockState(var2.add(var9, var11, var10)).getBlock() == this) {
                     if (--var7 <= 0) {
                        var8 = true;
                        break label175;
                     }
                  }
               }
            }
         }

         EnumFacing var19 = EnumFacing.random(var4);
         BlockPos var20 = var2.up();
         if (var19 == EnumFacing.UP && var2.getY() < 255 && var1.isAirBlock(var20)) {
            if (!var8) {
               IBlockState var23 = var3;

               for (EnumFacing var27 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                  if (var4.nextBoolean() || !this.canPlaceOn(var1.getBlockState(var20.offset(var27)).getBlock())) {
                     var23 = var23.withProperty(getPropertyFor(var27), false);
                  }
               }

               if ((Boolean)var23.getValue(NORTH) || (Boolean)var23.getValue(EAST) || (Boolean)var23.getValue(SOUTH) || (Boolean)var23.getValue(WEST)) {
                  var1.setBlockState(var20, var23, 2);
               }
            }
         } else if (!var19.getAxis().h() || (Boolean)var3.getValue(getPropertyFor(var19))) {
            if (var2.getY() > 1) {
               BlockPos var22 = var2.down();
               IBlockState var24 = var1.getBlockState(var22);
               Block var26 = var24.getBlock();
               if (var26.blockMaterial == Material.air) {
                  IBlockState var28 = var3;

                  for (EnumFacing var32 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                     if (var4.nextBoolean()) {
                        var28 = var28.withProperty(getPropertyFor(var32), false);
                     }
                  }

                  if ((Boolean)var28.getValue(NORTH) || (Boolean)var28.getValue(EAST) || (Boolean)var28.getValue(SOUTH) || (Boolean)var28.getValue(WEST)) {
                     var1.setBlockState(var22, var28, 2);
                  }
               } else if (var26 == this) {
                  IBlockState var29 = var24;

                  for (EnumFacing var33 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                     PropertyBool var34 = getPropertyFor(var33);
                     if (var4.nextBoolean() && (Boolean)var3.getValue(var34)) {
                        var29 = var29.withProperty(var34, true);
                     }
                  }

                  if ((Boolean)var29.getValue(NORTH) || (Boolean)var29.getValue(EAST) || (Boolean)var29.getValue(SOUTH) || (Boolean)var29.getValue(WEST)) {
                     var1.setBlockState(var22, var29, 2);
                  }
               }
            }
         } else if (!var8) {
            BlockPos var21 = var2.offset(var19);
            Block var12 = var1.getBlockState(var21).getBlock();
            if (var12.blockMaterial == Material.air) {
               EnumFacing var13 = var19.rotateY();
               EnumFacing var14 = var19.rotateYCCW();
               boolean var15 = (Boolean)var3.getValue(getPropertyFor(var13));
               boolean var16 = (Boolean)var3.getValue(getPropertyFor(var14));
               BlockPos var17 = var21.offset(var13);
               BlockPos var18 = var21.offset(var14);
               if (var15 && this.canPlaceOn(var1.getBlockState(var17).getBlock())) {
                  var1.setBlockState(var21, this.getDefaultState().withProperty(getPropertyFor(var13), true), 2);
               } else if (var16 && this.canPlaceOn(var1.getBlockState(var18).getBlock())) {
                  var1.setBlockState(var21, this.getDefaultState().withProperty(getPropertyFor(var14), true), 2);
               } else if (var15 && var1.isAirBlock(var17) && this.canPlaceOn(var1.getBlockState(var2.offset(var13)).getBlock())) {
                  var1.setBlockState(var17, this.getDefaultState().withProperty(getPropertyFor(var19.getOpposite()), true), 2);
               } else if (var16 && var1.isAirBlock(var18) && this.canPlaceOn(var1.getBlockState(var2.offset(var14)).getBlock())) {
                  var1.setBlockState(var18, this.getDefaultState().withProperty(getPropertyFor(var19.getOpposite()), true), 2);
               } else if (this.canPlaceOn(var1.getBlockState(var21.up()).getBlock())) {
                  var1.setBlockState(var21, this.getDefaultState(), 2);
               }
            } else if (var12.blockMaterial.isOpaque() && var12.isFullCube()) {
               var1.setBlockState(var2, var3.withProperty(getPropertyFor(var19), true), 2);
            }
         }
      }
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      IBlockState var9 = this.getDefaultState()
         .withProperty(UP, false)
         .withProperty(NORTH, false)
         .withProperty(EAST, false)
         .withProperty(SOUTH, false)
         .withProperty(WEST, false);
      return var3.getAxis().h() ? var9.withProperty(getPropertyFor(var3.getOpposite()), true) : var9;
   }

   @Override
   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return null;
   }

   @Override
   public int quantityDropped(Random var1) {
      return 0;
   }

   @Override
   public void harvestBlock(World var1, EntityPlayer var2, BlockPos var3, IBlockState var4, TileEntity var5) {
      if (!var1.isRemote && var2.getCurrentEquippedItem() != null && var2.getCurrentEquippedItem().getItem() == Items.shears) {
         var2.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
         spawnAsEntity(var1, var3, new ItemStack(Blocks.vine, 1, 0));
      } else {
         super.harvestBlock(var1, var2, var3, var4, var5);
      }
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState()
         .withProperty(SOUTH, (var1 & 1) > 0)
         .withProperty(WEST, (var1 & 2) > 0)
         .withProperty(NORTH, (var1 & 4) > 0)
         .withProperty(EAST, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      byte var2 = 0;
      if ((Boolean)var1.getValue(SOUTH)) {
         var2 |= 1;
      }

      if ((Boolean)var1.getValue(WEST)) {
         var2 |= 2;
      }

      if ((Boolean)var1.getValue(NORTH)) {
         var2 |= 4;
      }

      if ((Boolean)var1.getValue(EAST)) {
         var2 |= 8;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{UP, NORTH, EAST, SOUTH, WEST});
   }

   public static PropertyBool getPropertyFor(EnumFacing var0) {
      switch (BlockVine$1.$SwitchMap$net$minecraft$util$EnumFacing[var0.ordinal()]) {
         case 1:
            return UP;
         case 2:
            return NORTH;
         case 3:
            return SOUTH;
         case 4:
            return EAST;
         case 5:
            return WEST;
         default:
            throw new IllegalArgumentException(var0 + " is an invalid choice");
      }
   }

   public static int getNumGrownFaces(IBlockState var0) {
      int var2 = 0;

      for (PropertyBool var6 : ALL_FACES) {
         if ((Boolean)var0.getValue(var6)) {
            var2++;
         }
      }

      return var2;
   }
}
