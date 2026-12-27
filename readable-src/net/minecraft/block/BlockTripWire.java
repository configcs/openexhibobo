package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWire extends Block {
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyBool SUSPENDED = PropertyBool.create("suspended");
   public static final PropertyBool ATTACHED = PropertyBool.create("attached");
   public static final PropertyBool DISARMED = PropertyBool.create("disarmed");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");

   public BlockTripWire() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(POWERED, false).withProperty(SUSPENDED, false).withProperty(ATTACHED, false).withProperty(DISARMED, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
      this.setTickRandomly(true);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1.withProperty(NORTH, isConnectedTo(var2, var3, var1, EnumFacing.NORTH)).withProperty(EAST, isConnectedTo(var2, var3, var1, EnumFacing.EAST)).withProperty(SOUTH, isConnectedTo(var2, var3, var1, EnumFacing.SOUTH)).withProperty(WEST, isConnectedTo(var2, var3, var1, EnumFacing.WEST));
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

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.TRANSLUCENT;
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.string;
   }

   public Item getItem(World var1, BlockPos var2) {
      return Items.string;
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      boolean var5 = (Boolean)var3.getValue(SUSPENDED);
      boolean var6 = !World.P(var1, var2.down());
      if (var5 != var6) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }

   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      boolean var5 = (Boolean)var4.getValue(ATTACHED);
      boolean var6 = (Boolean)var4.getValue(SUSPENDED);
      if (!var6) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
      } else if (!var5) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
      }

   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      var3 = var3.withProperty(SUSPENDED, !World.P(var1, var2.down()));
      var1.setBlockState(var2, var3, 3);
      this.notifyHook(var1, var2, var3);
   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      this.notifyHook(var1, var2, var3.withProperty(POWERED, true));
   }

   public void onBlockHarvested(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4) {
      if (!var1.isRemote && var4.getCurrentEquippedItem() != null && var4.getCurrentEquippedItem().getItem() == Items.shears) {
         var1.setBlockState(var2, var3.withProperty(DISARMED, true), 4);
      }

   }

   public void notifyHook(World var1, BlockPos var2, IBlockState var3) {
      for(EnumFacing var8 : new EnumFacing[]{EnumFacing.SOUTH, EnumFacing.WEST}) {
         for(int var9 = 1; var9 < 42; ++var9) {
            BlockPos var10 = var2.offset(var8, var9);
            IBlockState var11 = var1.getBlockState(var10);
            if (var11.getBlock() == Blocks.tripwire_hook) {
               if (var11.getValue(BlockTripWireHook.FACING) == var8.getOpposite()) {
                  Blocks.tripwire_hook.w(var1, var10, var11, false, true, var9, var3);
               }
               break;
            }

            if (var11.getBlock() != Blocks.tripwire) {
               break;
            }
         }
      }

   }

   public void onEntityCollidedWithBlock(World var1, BlockPos var2, IBlockState var3, Entity var4) {
      if (!var1.isRemote && !(Boolean)var3.getValue(POWERED)) {
         this.updateState(var1, var2);
      }

   }

   public void randomTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote && (Boolean)var1.getBlockState(var2).getValue(POWERED)) {
         this.updateState(var1, var2);
      }

   }

   public void updateState(World var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      boolean var5 = (Boolean)var4.getValue(POWERED);
      boolean var6 = false;
      List var7 = var1.getEntitiesWithinAABBExcludingEntity((Entity)null, new AxisAlignedBB((double)var2.getX() + this.minX, (double)var2.getY() + this.minY, (double)var2.getZ() + this.minZ, (double)var2.getX() + this.maxX, (double)var2.getY() + this.maxY, (double)var2.getZ() + this.maxZ));
      if (!var7.isEmpty()) {
         for(Entity var9 : client.util.DecompilerRuntime.<Entity>asIterable(var7)) {
            if (!var9.doesEntityNotTriggerPressurePlate()) {
               var6 = true;
               break;
            }
         }
      }

      if (var6 != var5) {
         var4 = var4.withProperty(POWERED, var6);
         var1.setBlockState(var2, var4, 3);
         this.notifyHook(var1, var2, var4);
      }

      if (var6) {
         var1.scheduleUpdate(var2, this, this.tickRate(var1));
      }

   }

   public static boolean isConnectedTo(IBlockAccess var0, BlockPos var1, IBlockState var2, EnumFacing var3) {
      BlockPos var4 = var1.offset(var3);
      IBlockState var5 = var0.getBlockState(var4);
      Block var6 = var5.getBlock();
      if (var6 == Blocks.tripwire_hook) {
         EnumFacing var9 = var3.getOpposite();
         return var5.getValue(BlockTripWireHook.FACING) == var9;
      } else if (var6 == Blocks.tripwire) {
         boolean var7 = (Boolean)var2.getValue(SUSPENDED);
         boolean var8 = (Boolean)var5.getValue(SUSPENDED);
         return var7 == var8;
      } else {
         return false;
      }
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(POWERED, (var1 & 1) > 0).withProperty(SUSPENDED, (var1 & 2) > 0).withProperty(ATTACHED, (var1 & 4) > 0).withProperty(DISARMED, (var1 & 8) > 0);
   }

   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      if ((Boolean)var1.getValue(POWERED)) {
         var2 |= 1;
      }

      if ((Boolean)var1.getValue(SUSPENDED)) {
         var2 |= 2;
      }

      if ((Boolean)var1.getValue(ATTACHED)) {
         var2 |= 4;
      }

      if ((Boolean)var1.getValue(DISARMED)) {
         var2 |= 8;
      }

      return var2;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{POWERED, SUSPENDED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH});
   }
}
