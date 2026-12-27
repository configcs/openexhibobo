package net.minecraft.block;

import client.minecraft.ViaLoadingBase;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPane extends Block {
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final AxisAlignedBB[] A = new AxisAlignedBB[]{new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.4375F, (double)0.5625F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.4375F, (double)0.5625F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.4375F, (double)0.5625F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.4375F, (double)0.5625F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.0F, (double)0.5625F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.0F, (double)0.5625F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)0.5625F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)0.5625F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.4375F, (double)1.0F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.4375F, (double)1.0F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.4375F, (double)1.0F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.4375F, (double)1.0F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.4375F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)0.5625F), new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F)};
   public final boolean canDrop;

   public BlockPane(Material var1, boolean var2) {
      super(var1);
      this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
      this.canDrop = var2;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1.withProperty(NORTH, this.canPaneConnectToBlock(var2.getBlockState(var3.north()).getBlock())).withProperty(SOUTH, this.canPaneConnectToBlock(var2.getBlockState(var3.south()).getBlock())).withProperty(WEST, this.canPaneConnectToBlock(var2.getBlockState(var3.west()).getBlock())).withProperty(EAST, this.canPaneConnectToBlock(var2.getBlockState(var3.east()).getBlock()));
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return !this.canDrop ? null : super.getItemDropped(var1, var2, var3);
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      return var1.getBlockState(var2).getBlock() == this ? false : super.shouldSideBeRendered(var1, var2, var3);
   }

   public static int V(EnumFacing var0) {
      return 1 << var0.getHorizontalIndex();
   }

   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() <= 47) {
         boolean var8 = this.canPaneConnectToBlock(var1.getBlockState(var2.north()).getBlock());
         boolean var9 = this.canPaneConnectToBlock(var1.getBlockState(var2.south()).getBlock());
         boolean var10 = this.canPaneConnectToBlock(var1.getBlockState(var2.west()).getBlock());
         boolean var11 = this.canPaneConnectToBlock(var1.getBlockState(var2.east()).getBlock());
         if ((!var10 || !var11) && (var10 || var11 || var8 || var9)) {
            if (var10) {
               this.setBlockBounds(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
               super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
            } else if (var11) {
               this.setBlockBounds(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
               super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
            }
         } else {
            this.setBlockBounds(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
         }

         if ((!var8 || !var9) && (var10 || var11 || var8 || var9)) {
            if (var8) {
               this.setBlockBounds(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
               super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
            } else if (var9) {
               this.setBlockBounds(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
               super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
            }
         } else {
            this.setBlockBounds(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
         }
      } else {
         var3 = this.getActualState(var3, var1, var2);
         G(var2, var4, var5, A[0]);
         if ((Boolean)var3.getValue(NORTH)) {
            G(var2, var4, var5, A[V(EnumFacing.NORTH)]);
         }

         if ((Boolean)var3.getValue(SOUTH)) {
            G(var2, var4, var5, A[V(EnumFacing.SOUTH)]);
         }

         if ((Boolean)var3.getValue(EAST)) {
            G(var2, var4, var5, A[V(EnumFacing.EAST)]);
         }

         if ((Boolean)var3.getValue(WEST)) {
            G(var2, var4, var5, A[V(EnumFacing.WEST)]);
         }
      }

   }

   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      float var4 = 0.4375F;
      float var5 = 0.5625F;
      float var6 = 0.4375F;
      float var7 = 0.5625F;
      boolean var8 = this.canPaneConnectToBlock(var1.getBlockState(var2.north()).getBlock());
      boolean var9 = this.canPaneConnectToBlock(var1.getBlockState(var2.south()).getBlock());
      boolean var10 = this.canPaneConnectToBlock(var1.getBlockState(var2.west()).getBlock());
      boolean var11 = this.canPaneConnectToBlock(var1.getBlockState(var2.east()).getBlock());
      if ((!var10 || !var11) && (var10 || var11 || var8 || var9)) {
         if (var10) {
            var4 = 0.0F;
         } else if (var11) {
            var5 = 1.0F;
         }
      } else {
         var4 = 0.0F;
         var5 = 1.0F;
      }

      if ((!var8 || !var9) && (var10 || var11 || var8 || var9)) {
         if (var8) {
            var6 = 0.0F;
         } else if (var9) {
            var7 = 1.0F;
         }
      } else {
         var6 = 0.0F;
         var7 = 1.0F;
      }

      this.setBlockBounds(var4, 0.0F, var6, var5, 1.0F, var7);
   }

   public final boolean canPaneConnectToBlock(Block var1) {
      return var1.a() || var1 == this || var1 == Blocks.glass || var1 == Blocks.stained_glass || var1 == Blocks.stained_glass_pane || var1 instanceof BlockPane;
   }

   public boolean canSilkHarvest() {
      return true;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   public int getMetaFromState(IBlockState var1) {
      return 0;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{NORTH, EAST, WEST, SOUTH});
   }
}
