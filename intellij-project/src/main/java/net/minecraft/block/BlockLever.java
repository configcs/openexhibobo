package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLever extends Block {
   public static final PropertyEnum FACING = PropertyEnum.create("facing", BlockLever$EnumOrientation.class);
   public static final PropertyBool POWERED = PropertyBool.create("powered");

   public BlockLever() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, BlockLever$EnumOrientation.NORTH).withProperty(POWERED, false));
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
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
   public boolean canPlaceBlockOnSide(World var1, BlockPos var2, EnumFacing var3) {
      return B(var1, var2, var3.getOpposite());
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      for (EnumFacing var7 : EnumFacing.values()) {
         if (B(var1, var2, var7)) {
            return true;
         }
      }

      return false;
   }

   public static boolean B(World var0, BlockPos var1, EnumFacing var2) {
      return BlockButton.N(var0, var1, var2);
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      IBlockState var10 = this.getDefaultState().withProperty(POWERED, false);
      if (B(var1, var2, var3.getOpposite())) {
         return var10.withProperty(FACING, BlockLever$EnumOrientation.forFacings(var3, var8.getHorizontalFacing()));
      }

      for (EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (var12 != var3 && B(var1, var2, var12.getOpposite())) {
            return var10.withProperty(FACING, BlockLever$EnumOrientation.forFacings(var12, var8.getHorizontalFacing()));
         }
      }

      return World.P(var1, var2.down()) ? var10.withProperty(FACING, BlockLever$EnumOrientation.forFacings(EnumFacing.UP, var8.getHorizontalFacing())) : var10;
   }

   public static int getMetadataForFacing(EnumFacing var0) {
      switch (BlockLever$1.$SwitchMap$net$minecraft$util$EnumFacing[var0.ordinal()]) {
         case 1:
            return 0;
         case 2:
            return 5;
         case 3:
            return 4;
         case 4:
            return 3;
         case 5:
            return 2;
         case 6:
            return 1;
         default:
            return -1;
      }
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (this.X(var1, var2, var3) && !B(var1, var2, ((BlockLever$EnumOrientation)var3.getValue(FACING)).getFacing().getOpposite())) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }
   }

   public boolean X(World var1, BlockPos var2, IBlockState var3) {
      if (this.canPlaceBlockAt(var1, var2)) {
         return true;
      }

      this.dropBlockAsItem(var1, var2, var3, 0);
      var1.setBlockToAir(var2);
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      float var4 = 0.1875F;
      switch ((BlockLever$EnumOrientation)var1.getBlockState(var2).getValue(FACING)) {
         case DOWN_X:
         case DOWN_Z:
            var4 = 0.25F;
            this.setBlockBounds(0.5F - var4, 0.4F, 0.5F - var4, 0.5F + var4, 1.0F, 0.5F + var4);
            break;
         case EAST:
            this.setBlockBounds(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
            break;
         case WEST:
            this.setBlockBounds(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
            break;
         case SOUTH:
            this.setBlockBounds(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
            break;
         case NORTH:
            this.setBlockBounds(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
            break;
         case UP_Z:
         case UP_X:
            var4 = 0.25F;
            this.setBlockBounds(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, 0.6F, 0.5F + var4);
      }
   }

   @Override
   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      }

      var3 = var3.cycleProperty(POWERED);
      var1.setBlockState(var2, var3, 3);
      var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, ((Boolean)var3.getValue(POWERED)) ? 0.6F : 0.5F);
      var1.notifyNeighborsOfStateChange(var2, this);
      EnumFacing var9 = ((BlockLever$EnumOrientation)var3.getValue(FACING)).getFacing();
      var1.notifyNeighborsOfStateChange(var2.offset(var9.getOpposite()), this);
      return true;
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      if ((Boolean)var3.getValue(POWERED)) {
         var1.notifyNeighborsOfStateChange(var2, this);
         EnumFacing var4 = ((BlockLever$EnumOrientation)var3.getValue(FACING)).getFacing();
         var1.notifyNeighborsOfStateChange(var2.offset(var4.getOpposite()), this);
      }

      super.breakBlock(var1, var2, var3);
   }

   @Override
   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return ((Boolean)var3.getValue(POWERED)) ? 15 : 0;
   }

   @Override
   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return !((Boolean)var3.getValue(POWERED)) ? 0 : (((BlockLever$EnumOrientation)var3.getValue(FACING)).getFacing() == var4 ? 15 : 0);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, BlockLever$EnumOrientation.byMetadata(var1 & 7)).withProperty(POWERED, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((BlockLever$EnumOrientation)var1.getValue(FACING)).getMetadata();
      if ((Boolean)var1.getValue(POWERED)) {
         var2 |= 8;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, POWERED});
   }
}
