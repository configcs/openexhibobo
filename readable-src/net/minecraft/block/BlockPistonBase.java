package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockPistonStructureHelper;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonBase extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing");
   public static final PropertyBool EXTENDED = PropertyBool.create("extended");
   public final boolean isSticky;

   public BlockPistonBase(boolean var1) {
      super(Material.piston);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(EXTENDED, false));
      this.isSticky = var1;
      this.setStepSound(u);
      this.setHardness(0.5F);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      var1.setBlockState(var2, var3.withProperty(FACING, getFacingFromEntity(var1, var2, var4)), 2);
      if (!var1.isRemote) {
         this.checkForMove(var1, var2, var3);
      }
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!var1.isRemote) {
         this.checkForMove(var1, var2, var3);
      }
   }

   @Override
   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isRemote && var1.getTileEntity(var2) == null) {
         this.checkForMove(var1, var2, var3);
      }
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, getFacingFromEntity(var1, var2, var8)).withProperty(EXTENDED, false);
   }

   public void checkForMove(World var1, BlockPos var2, IBlockState var3) {
      EnumFacing var5 = (EnumFacing)var3.getValue(FACING);
      boolean var6 = this.shouldBeExtended(var1, var2, var5);
      if (var6 && !(Boolean)var3.getValue(EXTENDED)) {
         if (new BlockPistonStructureHelper(var1, var2, var5, true).canMove()) {
            var1.addBlockEvent(var2, this, 0, var5.getIndex());
         }
      } else if (!var6 && (Boolean)var3.getValue(EXTENDED)) {
         var1.setBlockState(var2, var3.withProperty(EXTENDED, false), 2);
         var1.addBlockEvent(var2, this, 1, var5.getIndex());
      }
   }

   public boolean shouldBeExtended(World var1, BlockPos var2, EnumFacing var3) {
      for (EnumFacing var8 : EnumFacing.values()) {
         if (var8 != var3 && var1.isSidePowered(var2.offset(var8), var8)) {
            return true;
         }
      }

      if (var1.isSidePowered(var2, EnumFacing.DOWN)) {
         return true;
      }

      BlockPos var10 = var2.up();

      for (EnumFacing var9 : EnumFacing.values()) {
         if (var9 != EnumFacing.DOWN && var1.isSidePowered(var10.offset(var9), var9)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean onBlockEventReceived(World var1, BlockPos var2, IBlockState var3, int var4, int var5) {
      EnumFacing var7 = (EnumFacing)var3.getValue(FACING);
      if (!var1.isRemote) {
         boolean var8 = this.shouldBeExtended(var1, var2, var7);
         if (var8 && var4 == 1) {
            var1.setBlockState(var2, var3.withProperty(EXTENDED, true), 2);
            return false;
         }

         if (!var8 && var4 == 0) {
            return false;
         }
      }

      if (var4 == 0) {
         if (!this.doMove(var1, var2, var7, true)) {
            return false;
         }

         var1.setBlockState(var2, var3.withProperty(EXTENDED, true), 2);
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.out", 0.5F, var1.rand.nextFloat() * 0.25F + 0.6F);
      } else if (var4 == 1) {
         TileEntity var14 = var1.getTileEntity(var2.offset(var7));
         if (var14 instanceof TileEntityPiston) {
            ((TileEntityPiston)var14).e();
         }

         var1.setBlockState(
            var2,
            Blocks.piston_extension
               .getDefaultState()
               .withProperty(BlockPistonMoving.FACING, var7)
               .withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension$EnumPistonType.STICKY : BlockPistonExtension$EnumPistonType.DEFAULT),
            3
         );
         var1.setTileEntity(var2, BlockPistonMoving.newTileEntity(this.getStateFromMeta(var5), var7, false, true));
         if (this.isSticky) {
            BlockPos var9 = var2.add(var7.G() * 2, var7.W() * 2, var7.m() * 2);
            Block var10 = var1.getBlockState(var9).getBlock();
            boolean var11 = false;
            if (var10 == Blocks.piston_extension
               && var1.getTileEntity(var9) instanceof TileEntityPiston var13
               && var13.getFacing() == var7
               && var13.isExtending()) {
               var13.e();
               var11 = true;
            }

            if (!var11
               && var10.getMaterial() != Material.air
               && canPush(var10, var1, var9, var7.getOpposite(), false)
               && (var10.getMobilityFlag() == 0 || var10 == Blocks.piston || var10 == Blocks.sticky_piston)) {
               this.doMove(var1, var2, var7, false);
            }
         } else {
            var1.setBlockToAir(var2.offset(var7));
         }

         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.in", 0.5F, var1.rand.nextFloat() * 0.15F + 0.6F);
      }

      return true;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      if (var4.getBlock() == this && (Boolean)var4.getValue(EXTENDED)) {
         float var5 = 0.25F;
         EnumFacing var6 = (EnumFacing)var4.getValue(FACING);
         if (var6 != null) {
            switch (BlockPistonBase$1.$SwitchMap$net$minecraft$util$EnumFacing[var6.ordinal()]) {
               case 1:
                  this.setBlockBounds(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case 2:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                  break;
               case 3:
                  this.setBlockBounds(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                  break;
               case 4:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                  break;
               case 5:
                  this.setBlockBounds(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case 6:
                  this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
            }
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      this.setBlockBoundsBasedOnState(var1, var2);
      return super.getCollisionBoundingBox(var1, var2, var3);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public static EnumFacing getFacing(int var0) {
      int var1 = var0 & 7;
      return var1 > 5 ? null : EnumFacing.a(var1);
   }

   public static EnumFacing getFacingFromEntity(World var0, BlockPos var1, EntityLivingBase var2) {
      if (MathHelper.abs((float)var2.posX - var1.getX()) < 2.0F && MathHelper.abs((float)var2.posZ - var1.getZ()) < 2.0F) {
         double var3 = var2.posY + var2.getEyeHeight();
         if (var3 - var1.getY() > 2.0) {
            return EnumFacing.UP;
         }

         if (var1.getY() - var3 > 0.0) {
            return EnumFacing.DOWN;
         }
      }

      return var2.getHorizontalFacing().getOpposite();
   }

   public static boolean canPush(Block var0, World var1, BlockPos var2, EnumFacing var3, boolean var4) {
      if (var0 == Blocks.obsidian) {
         return false;
      }

      if (!var1.getWorldBorder().contains(var2)) {
         return false;
      }

      if (var2.getY() >= 0 && (var3 != EnumFacing.DOWN || var2.getY() != 0)) {
         if (var2.getY() <= var1.K() - 1 && (var3 != EnumFacing.UP || var2.getY() != var1.K() - 1)) {
            if (var0 != Blocks.piston && var0 != Blocks.sticky_piston) {
               if (var0.getBlockHardness(var1, var2) == -1.0F) {
                  return false;
               }

               if (var0.getMobilityFlag() == 2) {
                  return false;
               }

               if (var0.getMobilityFlag() == 1) {
                  if (!var4) {
                     return false;
                  }

                  return true;
               }
            } else if ((Boolean)var1.getBlockState(var2).getValue(EXTENDED)) {
               return false;
            }

            return !(var0 instanceof ITileEntityProvider);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean doMove(World var1, BlockPos var2, EnumFacing var3, boolean var4) {
      if (!var4) {
         var1.setBlockToAir(var2.offset(var3));
      }

      BlockPistonStructureHelper var6 = new BlockPistonStructureHelper(var1, var2, var3, var4);
      List var7 = var6.getBlocksToMove();
      List var8 = var6.getBlocksToDestroy();
      if (!var6.canMove()) {
         return false;
      }

      int var9 = var7.size() + var8.size();
      Block[] var10 = new Block[var9];
      EnumFacing var11 = var4 ? var3 : var3.getOpposite();

      for (int var12 = var8.size() - 1; var12 >= 0; var12--) {
         BlockPos var13 = (BlockPos)var8.get(var12);
         Block var14 = var1.getBlockState(var13).getBlock();
         var14.dropBlockAsItem(var1, var13, var1.getBlockState(var13), 0);
         var1.setBlockToAir(var13);
         var10[--var9] = var14;
      }

      for (int var16 = var7.size() - 1; var16 >= 0; var16--) {
         BlockPos var18 = (BlockPos)var7.get(var16);
         IBlockState var23 = var1.getBlockState(var18);
         Block var15 = var23.getBlock();
         var15.getMetaFromState(var23);
         var1.setBlockToAir(var18);
         var18 = var18.offset(var11);
         var1.setBlockState(var18, Blocks.piston_extension.getDefaultState().withProperty(FACING, var3), 4);
         var1.setTileEntity(var18, BlockPistonMoving.newTileEntity(var23, var3, var4, false));
         var10[--var9] = var15;
      }

      BlockPos var17 = var2.offset(var3);
      if (var4) {
         BlockPistonExtension$EnumPistonType var20 = this.isSticky ? BlockPistonExtension$EnumPistonType.STICKY : BlockPistonExtension$EnumPistonType.DEFAULT;
         IBlockState var24 = Blocks.piston_head
            .getDefaultState()
            .withProperty(BlockPistonExtension.FACING, var3)
            .withProperty(BlockPistonExtension.TYPE, var20);
         IBlockState var25 = Blocks.piston_extension
            .getDefaultState()
            .withProperty(BlockPistonMoving.FACING, var3)
            .withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension$EnumPistonType.STICKY : BlockPistonExtension$EnumPistonType.DEFAULT);
         var1.setBlockState(var17, var25, 4);
         var1.setTileEntity(var17, BlockPistonMoving.newTileEntity(var24, var3, true, false));
      }

      for (int var21 = var8.size() - 1; var21 >= 0; var21--) {
         var1.notifyNeighborsOfStateChange((BlockPos)var8.get(var21), var10[var9++]);
      }

      for (int var22 = var7.size() - 1; var22 >= 0; var22--) {
         var1.notifyNeighborsOfStateChange((BlockPos)var7.get(var22), var10[var9++]);
      }

      if (var4) {
         var1.notifyNeighborsOfStateChange(var17, Blocks.piston_head);
         var1.notifyNeighborsOfStateChange(var2, this);
      }

      return true;
   }

   @Override
   public IBlockState getStateForEntityRender(IBlockState var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.UP);
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, getFacing(var1)).withProperty(EXTENDED, (var1 & 8) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getIndex();
      if ((Boolean)var1.getValue(EXTENDED)) {
         var2 |= 8;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, EXTENDED});
   }
}
