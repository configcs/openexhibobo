package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockButton extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing");
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public final boolean wooden;

   public BlockButton(boolean var1) {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.wooden = var1;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   @Override
   public int tickRate(World var1) {
      return this.wooden ? 30 : 20;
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
      return N(var1, var2, var3.getOpposite());
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      for (EnumFacing var7 : EnumFacing.values()) {
         if (N(var1, var2, var7)) {
            return true;
         }
      }

      return false;
   }

   public static boolean N(World var0, BlockPos var1, EnumFacing var2) {
      BlockPos var3 = var1.offset(var2);
      return var2 == EnumFacing.DOWN ? World.P(var0, var3) : var0.getBlockState(var3).getBlock().isNormalCube();
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return N(var1, var2, var3.getOpposite())
         ? this.getDefaultState().withProperty(FACING, var3).withProperty(POWERED, false)
         : this.getDefaultState().withProperty(FACING, EnumFacing.DOWN).withProperty(POWERED, false);
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (this.checkForDrop(var1, var2, var3) && !N(var1, var2, ((EnumFacing)var3.getValue(FACING)).getOpposite())) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }
   }

   public boolean checkForDrop(World var1, BlockPos var2, IBlockState var3) {
      if (this.canPlaceBlockAt(var1, var2)) {
         return true;
      }

      this.dropBlockAsItem(var1, var2, var3, 0);
      var1.setBlockToAir(var2);
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      this.updateBlockBounds(var1.getBlockState(var2));
   }

   public void updateBlockBounds(IBlockState var1) {
      EnumFacing var3 = (EnumFacing)var1.getValue(FACING);
      boolean var4 = (Boolean)var1.getValue(POWERED);
      float var5 = 0.25F;
      float var6 = 0.375F;
      float var7 = (var4 ? 1 : 2) / 16.0F;
      float var8 = 0.125F;
      float var9 = 0.1875F;
      switch (BlockButton$1.$SwitchMap$net$minecraft$util$EnumFacing[var3.ordinal()]) {
         case 1:
            this.setBlockBounds(0.0F, 0.375F, 0.3125F, var7, 0.625F, 0.6875F);
            break;
         case 2:
            this.setBlockBounds(1.0F - var7, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
            break;
         case 3:
            this.setBlockBounds(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, var7);
            break;
         case 4:
            this.setBlockBounds(0.3125F, 0.375F, 1.0F - var7, 0.6875F, 0.625F, 1.0F);
            break;
         case 5:
            this.setBlockBounds(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + var7, 0.625F);
            break;
         case 6:
            this.setBlockBounds(0.3125F, 1.0F - var7, 0.375F, 0.6875F, 1.0F, 0.625F);
      }
   }

   @Override
   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if ((Boolean)var3.getValue(POWERED)) {
         return true;
      }

      var1.setBlockState(var2, var3.withProperty(POWERED, true), 3);
      var1.markBlockRangeForRenderUpdate(var2, var2);
      var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
      this.notifyNeighbors(var1, var2, (EnumFacing)var3.getValue(FACING));
      var1.scheduleUpdate(var2, this, this.tickRate(var1));
      return true;
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      if ((Boolean)var3.getValue(POWERED)) {
         this.notifyNeighbors(var1, var2, (EnumFacing)var3.getValue(FACING));
      }

      super.breakBlock(var1, var2, var3);
   }

   @Override
   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return ((Boolean)var3.getValue(POWERED)) ? 15 : 0;
   }

   @Override
   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return !((Boolean)var3.getValue(POWERED)) ? 0 : (var3.getValue(FACING) == var4 ? 15 : 0);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void randomTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote && (Boolean)var3.getValue(POWERED)) {
         if (this.wooden) {
            this.checkForArrows(var1, var2, var3);
         } else {
            var1.setBlockState(var2, var3.withProperty(POWERED, false));
            this.notifyNeighbors(var1, var2, (EnumFacing)var3.getValue(FACING));
            var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
            var1.markBlockRangeForRenderUpdate(var2, var2);
         }
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.1875F;
      float var2 = 0.125F;
      float var3 = 0.125F;
      this.setBlockBounds(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
   }

   @Override
   public void onEntityCollidedWithBlock(World var1, BlockPos var2, IBlockState var3, Entity var4) {
      if (!var1.isRemote && this.wooden && !(Boolean)var3.getValue(POWERED)) {
         this.checkForArrows(var1, var2, var3);
      }
   }

   public void checkForArrows(World var1, BlockPos var2, IBlockState var3) {
      this.updateBlockBounds(var3);
      List var4 = var1.getEntitiesWithinAABB(
         EntityArrow.class,
         new AxisAlignedBB(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
         )
      );
      boolean var5 = !var4.isEmpty();
      boolean var6 = (Boolean)var3.getValue(POWERED);
      if (var5 && !var6) {
         var1.setBlockState(var2, var3.withProperty(POWERED, true));
         this.notifyNeighbors(var1, var2, (EnumFacing)var3.getValue(FACING));
         var1.markBlockRangeForRenderUpdate(var2, var2);
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
      }

      if (!var5 && var6) {
         var1.setBlockState(var2, var3.withProperty(POWERED, false));
         this.notifyNeighbors(var1, var2, (EnumFacing)var3.getValue(FACING));
         var1.markBlockRangeForRenderUpdate(var2, var2);
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
      }

      if (var5) {
         var1.scheduleUpdate(var2, this, this.tickRate(var1));
      }
   }

   public void notifyNeighbors(World var1, BlockPos var2, EnumFacing var3) {
      var1.notifyNeighborsOfStateChange(var2, this);
      var1.notifyNeighborsOfStateChange(var2.offset(var3.getOpposite()), this);
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, switch (var1 & 7) {
         case 0 -> EnumFacing.DOWN;
         case 1 -> EnumFacing.EAST;
         case 2 -> EnumFacing.WEST;
         case 3 -> EnumFacing.SOUTH;
         case 4 -> EnumFacing.NORTH;
         default -> EnumFacing.UP;
      }).withProperty(POWERED, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      byte var3 = switch (BlockButton$1.$SwitchMap$net$minecraft$util$EnumFacing[((EnumFacing)var1.getValue(FACING)).ordinal()]) {
         case 1 -> 1;
         case 2 -> 2;
         case 3 -> 3;
         case 4 -> 4;
         default -> 5;
         case 6 -> 0;
      };
      if ((Boolean)var1.getValue(POWERED)) {
         var3 |= 8;
      }

      return var3;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, POWERED});
   }
}
