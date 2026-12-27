package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFlowerPot extends BlockContainer {
   public static final PropertyInteger LEGACY_DATA = PropertyInteger.create("legacy_data", 0, 15);
   public static final PropertyEnum CONTENTS = PropertyEnum.create("contents", BlockFlowerPot$EnumFlowerType.class);
   public static final long b = 2151036363359649791L;

   public BlockFlowerPot() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(CONTENTS, BlockFlowerPot$EnumFlowerType.EMPTY).withProperty(LEGACY_DATA, 0));
      this.setBlockBoundsForItemRender();
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.flowerPot.name");
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.375F;
      float var2 = var1 / 2.0F;
      this.setBlockBounds(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      TileEntity var4 = var1.getTileEntity(var2);
      if (var4 instanceof TileEntityFlowerPot) {
         Item var5 = ((TileEntityFlowerPot)var4).getFlowerPotItem();
         if (var5 instanceof ItemBlock) {
            return Block.getBlockFromItem(var5).colorMultiplier(var1, var2, var3);
         }
      }

      return (int)b;
   }

   @Override
   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      ItemStack var9 = var4.inventory.getCurrentItem();
      if (var9 != null && var9.getItem() instanceof ItemBlock) {
         TileEntityFlowerPot var10 = this.getTileEntity(var1, var2);
         if (var10 == null) {
            return false;
         }

         if (var10.getFlowerPotItem() != null) {
            return false;
         }

         Block var11 = Block.getBlockFromItem(var9.getItem());
         if (!this.canNotContain(var11, var9.getMetadata())) {
            return false;
         }

         var10.setFlowerPotData(var9.getItem(), var9.getMetadata());
         var10.markDirty();
         var1.markBlockForUpdate(var2);
         var4.triggerAchievement(StatList.f);
         if (!var4.capabilities.isCreativeMode && --var9.stackSize <= 0) {
            var4.inventory.setInventorySlotContents(var4.inventory.currentItem, (ItemStack)null);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean canNotContain(Block var1, int var2) {
      return var1 != Blocks.yellow_flower
            && var1 != Blocks.red_flower
            && var1 != Blocks.cactus
            && var1 != Blocks.brown_mushroom
            && var1 != Blocks.red_mushroom
            && var1 != Blocks.sapling
            && var1 != Blocks.deadbush
         ? var1 == Blocks.tallgrass && var2 == BlockTallGrass$EnumType.FERN.getMeta()
         : true;
   }

   @Override
   public Item getItem(World var1, BlockPos var2) {
      TileEntityFlowerPot var3 = this.getTileEntity(var1, var2);
      return var3 != null && var3.getFlowerPotItem() != null ? var3.getFlowerPotItem() : Items.flower_pot;
   }

   @Override
   public int getDamageValue(World var1, BlockPos var2) {
      TileEntityFlowerPot var3 = this.getTileEntity(var1, var2);
      return var3 != null && var3.getFlowerPotItem() != null ? var3.getFlowerPotData() : 0;
   }

   @Override
   public boolean isFlowerPot() {
      return true;
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return super.canPlaceBlockAt(var1, var2) && World.P(var1, var2.down());
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!World.P(var1, var2.down())) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      TileEntityFlowerPot var4 = this.getTileEntity(var1, var2);
      if (var4 != null && var4.getFlowerPotItem() != null) {
         spawnAsEntity(var1, var2, new ItemStack(var4.getFlowerPotItem(), 1, var4.getFlowerPotData()));
      }

      super.breakBlock(var1, var2, var3);
   }

   @Override
   public void onBlockHarvested(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4) {
      super.onBlockHarvested(var1, var2, var3, var4);
      if (var4.capabilities.isCreativeMode) {
         TileEntityFlowerPot var5 = this.getTileEntity(var1, var2);
         if (var5 != null) {
            var5.setFlowerPotData((Item)null, 0);
         }
      }
   }

   @Override
   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.flower_pot;
   }

   public TileEntityFlowerPot getTileEntity(World var1, BlockPos var2) {
      TileEntity var3 = var1.getTileEntity(var2);
      return var3 instanceof TileEntityFlowerPot ? (TileEntityFlowerPot)var3 : null;
   }

   @Override
   public TileEntity createNewTileEntity(World var1, int var2) {
      Block var3 = null;
      int var4 = 0;
      switch (var2) {
         case 1:
            var3 = Blocks.red_flower;
            var4 = BlockFlower$EnumFlowerType.POPPY.getMeta();
            break;
         case 2:
            var3 = Blocks.yellow_flower;
            break;
         case 3:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.OAK.getMetadata();
            break;
         case 4:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.SPRUCE.getMetadata();
            break;
         case 5:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.BIRCH.getMetadata();
            break;
         case 6:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.JUNGLE.getMetadata();
            break;
         case 7:
            var3 = Blocks.red_mushroom;
            break;
         case 8:
            var3 = Blocks.brown_mushroom;
            break;
         case 9:
            var3 = Blocks.cactus;
            break;
         case 10:
            var3 = Blocks.deadbush;
            break;
         case 11:
            var3 = Blocks.tallgrass;
            var4 = BlockTallGrass$EnumType.FERN.getMeta();
            break;
         case 12:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.ACACIA.getMetadata();
            break;
         case 13:
            var3 = Blocks.sapling;
            var4 = BlockPlanks$EnumType.DARK_OAK.getMetadata();
      }

      return new TileEntityFlowerPot(Item.getItemFromBlock(var3), var4);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{CONTENTS, LEGACY_DATA});
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(LEGACY_DATA);
   }

   @Override
   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      BlockFlowerPot$EnumFlowerType var5 = BlockFlowerPot$EnumFlowerType.EMPTY;
      if (var2.getTileEntity(var3) instanceof TileEntityFlowerPot var7) {
         Item var8 = var7.getFlowerPotItem();
         if (var8 instanceof ItemBlock) {
            int var9 = var7.getFlowerPotData();
            Block var10 = Block.getBlockFromItem(var8);
            if (var10 == Blocks.sapling) {
               switch (BlockFlowerPot$1.$SwitchMap$net$minecraft$block$BlockPlanks$EnumType[BlockPlanks$EnumType.byMetadata(var9).ordinal()]) {
                  case 1:
                     var5 = BlockFlowerPot$EnumFlowerType.OAK_SAPLING;
                     break;
                  case 2:
                     var5 = BlockFlowerPot$EnumFlowerType.SPRUCE_SAPLING;
                     break;
                  case 3:
                     var5 = BlockFlowerPot$EnumFlowerType.BIRCH_SAPLING;
                     break;
                  case 4:
                     var5 = BlockFlowerPot$EnumFlowerType.JUNGLE_SAPLING;
                     break;
                  case 5:
                     var5 = BlockFlowerPot$EnumFlowerType.ACACIA_SAPLING;
                     break;
                  case 6:
                     var5 = BlockFlowerPot$EnumFlowerType.DARK_OAK_SAPLING;
                     break;
                  default:
                     var5 = BlockFlowerPot$EnumFlowerType.EMPTY;
               }
            } else if (var10 == Blocks.tallgrass) {
               switch (var9) {
                  case 0:
                     var5 = BlockFlowerPot$EnumFlowerType.DEAD_BUSH;
                     break;
                  case 2:
                     var5 = BlockFlowerPot$EnumFlowerType.FERN;
                     break;
                  default:
                     var5 = BlockFlowerPot$EnumFlowerType.EMPTY;
               }
            } else if (var10 == Blocks.yellow_flower) {
               var5 = BlockFlowerPot$EnumFlowerType.DANDELION;
            } else if (var10 == Blocks.red_flower) {
               switch (BlockFlowerPot$1.$SwitchMap$net$minecraft$block$BlockFlower$EnumFlowerType[BlockFlower$EnumFlowerType.getType(
                     BlockFlower$EnumFlowerColor.RED, var9
                  )
                  .ordinal()]) {
                  case 1:
                     var5 = BlockFlowerPot$EnumFlowerType.POPPY;
                     break;
                  case 2:
                     var5 = BlockFlowerPot$EnumFlowerType.BLUE_ORCHID;
                     break;
                  case 3:
                     var5 = BlockFlowerPot$EnumFlowerType.ALLIUM;
                     break;
                  case 4:
                     var5 = BlockFlowerPot$EnumFlowerType.HOUSTONIA;
                     break;
                  case 5:
                     var5 = BlockFlowerPot$EnumFlowerType.RED_TULIP;
                     break;
                  case 6:
                     var5 = BlockFlowerPot$EnumFlowerType.ORANGE_TULIP;
                     break;
                  case 7:
                     var5 = BlockFlowerPot$EnumFlowerType.WHITE_TULIP;
                     break;
                  case 8:
                     var5 = BlockFlowerPot$EnumFlowerType.PINK_TULIP;
                     break;
                  case 9:
                     var5 = BlockFlowerPot$EnumFlowerType.OXEYE_DAISY;
                     break;
                  default:
                     var5 = BlockFlowerPot$EnumFlowerType.EMPTY;
               }
            } else if (var10 == Blocks.red_mushroom) {
               var5 = BlockFlowerPot$EnumFlowerType.MUSHROOM_RED;
            } else if (var10 == Blocks.brown_mushroom) {
               var5 = BlockFlowerPot$EnumFlowerType.MUSHROOM_BROWN;
            } else if (var10 == Blocks.deadbush) {
               var5 = BlockFlowerPot$EnumFlowerType.DEAD_BUSH;
            } else if (var10 == Blocks.cactus) {
               var5 = BlockFlowerPot$EnumFlowerType.CACTUS;
            }
         }
      }

      return var1.withProperty(CONTENTS, var5);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }
}
