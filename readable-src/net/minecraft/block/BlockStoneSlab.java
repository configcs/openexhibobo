package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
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
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class BlockStoneSlab extends BlockSlab {
   public static final PropertyBool SEAMLESS = PropertyBool.create("seamless");
   public static final PropertyEnum VARIANT = PropertyEnum.create("variant", BlockStoneSlab$EnumType.class);

   public BlockStoneSlab() {
      super(Material.rock);
      IBlockState var2 = this.blockState.getBaseState();
      if (this.isDouble()) {
         var2 = var2.withProperty(SEAMLESS, false);
      } else {
         var2 = var2.withProperty(HALF, BlockSlab$EnumBlockHalf.BOTTOM);
      }

      this.setDefaultState(var2.withProperty(VARIANT, BlockStoneSlab$EnumType.STONE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.stone_slab);
   }

   public Item getItem(World var1, BlockPos var2) {
      return Item.getItemFromBlock(Blocks.stone_slab);
   }

   public String getUnlocalizedName(int var1) {
      String var10000 = super.getUnlocalizedName();
      return var10000 + "." + BlockStoneSlab$EnumType.byMetadata(var1).Z();
   }

   public IProperty getVariantProperty() {
      return VARIANT;
   }

   public Object getVariant(ItemStack var1) {
      return BlockStoneSlab$EnumType.byMetadata(var1.getMetadata() & 7);
   }

   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      if (var1 != Item.getItemFromBlock(Blocks.double_stone_slab)) {
         for(BlockStoneSlab$EnumType var8 : BlockStoneSlab$EnumType.values()) {
            if (var8 != BlockStoneSlab$EnumType.WOOD) {
               var3.add(new ItemStack(var1, 1, var8.getMetadata()));
            }
         }
      }

   }

   public IBlockState getStateFromMeta(int var1) {
      IBlockState var3 = this.getDefaultState().withProperty(VARIANT, BlockStoneSlab$EnumType.byMetadata(var1 & 7));
      if (this.isDouble()) {
         var3 = var3.withProperty(SEAMLESS, (var1 & 8) != 0);
      } else {
         var3 = var3.withProperty(HALF, (var1 & 8) == 0 ? BlockSlab$EnumBlockHalf.BOTTOM : BlockSlab$EnumBlockHalf.TOP);
      }

      return var3;
   }

   public int getMetaFromState(IBlockState var1) {
      int var3 = 0;
      var3 |= ((BlockStoneSlab$EnumType)var1.getValue(VARIANT)).getMetadata();
      if (this.isDouble()) {
         if ((Boolean)var1.getValue(SEAMLESS)) {
            var3 |= 8;
         }
      } else if (var1.getValue(HALF) == BlockSlab$EnumBlockHalf.TOP) {
         var3 |= 8;
      }

      return var3;
   }

   public BlockState createBlockState() {
      return this.isDouble() ? new BlockState(this, new IProperty[]{SEAMLESS, VARIANT}) : new BlockState(this, new IProperty[]{HALF, VARIANT});
   }

   public int damageDropped(IBlockState var1) {
      return ((BlockStoneSlab$EnumType)var1.getValue(VARIANT)).getMetadata();
   }

   public MapColor getMapColor(IBlockState var1) {
      return ((BlockStoneSlab$EnumType)var1.getValue(VARIANT)).M();
   }
}
