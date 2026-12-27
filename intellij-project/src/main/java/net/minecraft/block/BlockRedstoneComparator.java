package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityComparator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneComparator extends BlockRedstoneDiode implements ITileEntityProvider {
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyEnum MODE = PropertyEnum.create("mode", BlockRedstoneComparator$Mode.class);

   public BlockRedstoneComparator(boolean var1) {
      super(var1);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false).withProperty(MODE, BlockRedstoneComparator$Mode.COMPARE));
      this.o = true;
   }

   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.comparator.name");
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.comparator;
   }

   public Item getItem(World var1, BlockPos var2) {
      return Items.comparator;
   }

   public int getDelay(IBlockState var1) {
      return 2;
   }

   public IBlockState getPoweredState(IBlockState var1) {
      Boolean var2 = (Boolean)var1.getValue(POWERED);
      BlockRedstoneComparator$Mode var3 = (BlockRedstoneComparator$Mode)var1.getValue(MODE);
      EnumFacing var4 = (EnumFacing)var1.getValue(FACING);
      return Blocks.powered_comparator.getDefaultState().withProperty(FACING, var4).withProperty(POWERED, var2).withProperty(MODE, var3);
   }

   public IBlockState getUnpoweredState(IBlockState var1) {
      Boolean var2 = (Boolean)var1.getValue(POWERED);
      BlockRedstoneComparator$Mode var3 = (BlockRedstoneComparator$Mode)var1.getValue(MODE);
      EnumFacing var4 = (EnumFacing)var1.getValue(FACING);
      return Blocks.unpowered_comparator.getDefaultState().withProperty(FACING, var4).withProperty(POWERED, var2).withProperty(MODE, var3);
   }

   public boolean isPowered(IBlockState var1) {
      return this.isRepeaterPowered || (Boolean)var1.getValue(POWERED);
   }

   public int getActiveSignal(IBlockAccess var1, BlockPos var2, IBlockState var3) {
      TileEntity var4 = var1.getTileEntity(var2);
      return var4 instanceof TileEntityComparator ? ((TileEntityComparator)var4).getOutputSignal() : 0;
   }

   public int calculateOutput(World var1, BlockPos var2, IBlockState var3) {
      return var3.getValue(MODE) == BlockRedstoneComparator$Mode.SUBTRACT ? Math.max(this.calculateInputStrength(var1, var2, var3) - this.getPowerOnSides(var1, var2, var3), 0) : this.calculateInputStrength(var1, var2, var3);
   }

   public boolean shouldBePowered(World var1, BlockPos var2, IBlockState var3) {
      int var4 = this.calculateInputStrength(var1, var2, var3);
      if (var4 >= 15) {
         return true;
      } else if (var4 == 0) {
         return false;
      } else {
         int var5 = this.getPowerOnSides(var1, var2, var3);
         return var5 == 0 ? true : var4 >= var5;
      }
   }

   public int calculateInputStrength(World var1, BlockPos var2, IBlockState var3) {
      int var5 = super.calculateInputStrength(var1, var2, var3);
      EnumFacing var6 = (EnumFacing)var3.getValue(FACING);
      BlockPos var7 = var2.offset(var6);
      Block var8 = var1.getBlockState(var7).getBlock();
      if (var8.hasComparatorInputOverride()) {
         var5 = var8.getComparatorInputOverride(var1, var7);
      } else if (var5 < 15 && var8.isNormalCube()) {
         var7 = var7.offset(var6);
         var8 = var1.getBlockState(var7).getBlock();
         if (var8.hasComparatorInputOverride()) {
            var5 = var8.getComparatorInputOverride(var1, var7);
         } else if (var8.getMaterial() == Material.air) {
            EntityItemFrame var9 = this.findItemFrame(var1, var6, var7);
            if (var9 != null) {
               var5 = var9.z();
            }
         }
      }

      return var5;
   }

   public EntityItemFrame findItemFrame(World var1, EnumFacing var2, BlockPos var3) {
      List var4 = var1.getEntitiesWithinAABB(EntityItemFrame.class, new AxisAlignedBB((double)var3.getX(), (double)var3.getY(), (double)var3.getZ(), (double)(var3.getX() + 1), (double)(var3.getY() + 1), (double)(var3.getZ() + 1)), new BlockRedstoneComparator$1(this, var2));
      return var4.size() == 1 ? (EntityItemFrame)var4.get(0) : null;
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (!var4.capabilities.allowEdit) {
         return false;
      } else {
         var3 = var3.cycleProperty(MODE);
         var1.playSoundEffect((double)var2.getX() + (double)0.5F, (double)var2.getY() + (double)0.5F, (double)var2.getZ() + (double)0.5F, "random.click", 0.3F, var3.getValue(MODE) == BlockRedstoneComparator$Mode.SUBTRACT ? 0.55F : 0.5F);
         var1.setBlockState(var2, var3, 2);
         this.onStateChange(var1, var2, var3);
         return true;
      }
   }

   public void updateState(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isBlockTickPending(var2, this)) {
         int var5 = this.calculateOutput(var1, var2, var3);
         TileEntity var6 = var1.getTileEntity(var2);
         int var7 = var6 instanceof TileEntityComparator ? ((TileEntityComparator)var6).getOutputSignal() : 0;
         if (var5 != var7 || this.isPowered(var3) != this.shouldBePowered(var1, var2, var3)) {
            if (this.isFacingTowardsRepeater(var1, var2, var3)) {
               var1.updateBlockTick(var2, this, 2, -1);
            } else {
               var1.updateBlockTick(var2, this, 2, 0);
            }
         }
      }

   }

   public void onStateChange(World var1, BlockPos var2, IBlockState var3) {
      int var5 = this.calculateOutput(var1, var2, var3);
      TileEntity var6 = var1.getTileEntity(var2);
      int var7 = 0;
      if (var6 instanceof TileEntityComparator var8) {
         var7 = var8.getOutputSignal();
         var8.setOutputSignal(var5);
      }

      if (var7 != var5 || var3.getValue(MODE) == BlockRedstoneComparator$Mode.COMPARE) {
         boolean var10 = this.shouldBePowered(var1, var2, var3);
         boolean var9 = this.isPowered(var3);
         if (var9 && !var10) {
            var1.setBlockState(var2, var3.withProperty(POWERED, false), 2);
         } else if (!var9 && var10) {
            var1.setBlockState(var2, var3.withProperty(POWERED, true), 2);
         }

         this.notifyNeighbors(var1, var2, var3);
      }

   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this.isRepeaterPowered) {
         var1.setBlockState(var2, this.getUnpoweredState(var3).withProperty(POWERED, true), 4);
      }

      this.onStateChange(var1, var2, var3);
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      super.onBlockAdded(var1, var2, var3);
      var1.setTileEntity(var2, this.createNewTileEntity(var1, 0));
   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      super.breakBlock(var1, var2, var3);
      var1.removeTileEntity(var2);
      this.notifyNeighbors(var1, var2, var3);
   }

   public boolean onBlockEventReceived(World var1, BlockPos var2, IBlockState var3, int var4, int var5) {
      super.onBlockEventReceived(var1, var2, var3, var4, var5);
      TileEntity var6 = var1.getTileEntity(var2);
      return var6 == null ? false : var6.receiveClientEvent(var4, var5);
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityComparator();
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(var1)).withProperty(POWERED, (var1 & 8) > 0).withProperty(MODE, (var1 & 4) > 0 ? BlockRedstoneComparator$Mode.SUBTRACT : BlockRedstoneComparator$Mode.COMPARE);
   }

   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getHorizontalIndex();
      if ((Boolean)var1.getValue(POWERED)) {
         var2 |= 8;
      }

      if (var1.getValue(MODE) == BlockRedstoneComparator$Mode.SUBTRACT) {
         var2 |= 4;
      }

      return var2;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, MODE, POWERED});
   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing().getOpposite()).withProperty(POWERED, false).withProperty(MODE, BlockRedstoneComparator$Mode.COMPARE);
   }
}
