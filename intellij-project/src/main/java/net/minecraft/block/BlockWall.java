package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockWall extends Block {
   public static final PropertyBool UP = PropertyBool.create("up");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyEnum VARIANT = PropertyEnum.create("variant", BlockWall$EnumType.class);

   public BlockWall(Block var1) {
      super(var1.blockMaterial);
      this.setDefaultState(this.blockState.getBaseState().withProperty(UP, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false).withProperty(VARIANT, BlockWall$EnumType.NORMAL));
      this.setHardness(var1.blockHardness);
      this.setResistance(var1.blockResistance / 3.0F);
      this.setStepSound(var1.stepSound);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public String getLocalizedName() {
      String var10000 = this.getUnlocalizedName();
      return StatCollector.translateToLocal(var10000 + "." + BlockWall$EnumType.NORMAL.C() + ".name");
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean isPassable(IBlockAccess var1, BlockPos var2) {
      return false;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      boolean var4 = this.canConnectTo(var1, var2.north());
      boolean var5 = this.canConnectTo(var1, var2.south());
      boolean var6 = this.canConnectTo(var1, var2.west());
      boolean var7 = this.canConnectTo(var1, var2.east());
      float var8 = 0.25F;
      float var9 = 0.75F;
      float var10 = 0.25F;
      float var11 = 0.75F;
      float var12 = 1.0F;
      if (var4) {
         var10 = 0.0F;
      }

      if (var5) {
         var11 = 1.0F;
      }

      if (var6) {
         var8 = 0.0F;
      }

      if (var7) {
         var9 = 1.0F;
      }

      if (var4 && var5 && !var6 && !var7) {
         var12 = 0.8125F;
         var8 = 0.3125F;
         var9 = 0.6875F;
      } else if (!var4 && !var5 && var6 && var7) {
         var12 = 0.8125F;
         var10 = 0.3125F;
         var11 = 0.6875F;
      }

      this.setBlockBounds(var8, 0.0F, var10, var9, var12, var11);
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      this.setBlockBoundsBasedOnState(var1, var2);
      this.maxY = (double)1.5F;
      return super.getCollisionBoundingBox(var1, var2, var3);
   }

   public boolean canConnectTo(IBlockAccess var1, BlockPos var2) {
      Block var3 = var1.getBlockState(var2).getBlock();
      return var3 == Blocks.barrier ? false : (var3 != this && !(var3 instanceof BlockFenceGate) ? (var3.blockMaterial.isOpaque() && var3.isFullCube() ? var3.blockMaterial != Material.gourd : false) : true);
   }

   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      for(BlockWall$EnumType var8 : BlockWall$EnumType.values()) {
         var3.add(new ItemStack(var1, 1, var8.getMetadata()));
      }

   }

   public int damageDropped(IBlockState var1) {
      return ((BlockWall$EnumType)var1.getValue(VARIANT)).getMetadata();
   }

   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      return var3 == EnumFacing.DOWN ? super.shouldSideBeRendered(var1, var2, var3) : true;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(VARIANT, BlockWall$EnumType.byMetadata(var1));
   }

   public int getMetaFromState(IBlockState var1) {
      return ((BlockWall$EnumType)var1.getValue(VARIANT)).getMetadata();
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1.withProperty(UP, !var2.isAirBlock(var3.up())).withProperty(NORTH, this.canConnectTo(var2, var3.north())).withProperty(EAST, this.canConnectTo(var2, var3.east())).withProperty(SOUTH, this.canConnectTo(var2, var3.south())).withProperty(WEST, this.canConnectTo(var2, var3.west()));
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{UP, NORTH, EAST, WEST, SOUTH, VARIANT});
   }
}
