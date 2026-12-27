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
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public abstract class BlockStoneSlabNew extends BlockSlab {
   public static final PropertyBool SEAMLESS = PropertyBool.create("seamless");
   public static final PropertyEnum VARIANT = PropertyEnum.create("variant", BlockStoneSlabNew$EnumType.class);

   public BlockStoneSlabNew() {
      super(Material.rock);
      IBlockState var2 = this.blockState.getBaseState();
      if (this.isDouble()) {
         var2 = var2.withProperty(SEAMLESS, false);
      } else {
         var2 = var2.withProperty(HALF, BlockSlab$EnumBlockHalf.BOTTOM);
      }

      this.setDefaultState(var2.withProperty(VARIANT, BlockStoneSlabNew$EnumType.RED_SANDSTONE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public String getLocalizedName() {
      String var10000 = this.getUnlocalizedName();
      return StatCollector.translateToLocal(var10000 + ".red_sandstone.name");
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.stone_slab2);
   }

   public Item getItem(World var1, BlockPos var2) {
      return Item.getItemFromBlock(Blocks.stone_slab2);
   }

   public String getUnlocalizedName(int var1) {
      String var10000 = super.getUnlocalizedName();
      return var10000 + "." + BlockStoneSlabNew$EnumType.byMetadata(var1).L();
   }

   public IProperty getVariantProperty() {
      return VARIANT;
   }

   public Object getVariant(ItemStack var1) {
      return BlockStoneSlabNew$EnumType.byMetadata(var1.getMetadata() & 7);
   }

   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      if (var1 != Item.getItemFromBlock(Blocks.double_stone_slab2)) {
         for(BlockStoneSlabNew$EnumType var8 : BlockStoneSlabNew$EnumType.values()) {
            var3.add(new ItemStack(var1, 1, var8.getMetadata()));
         }
      }

   }

   public IBlockState getStateFromMeta(int var1) {
      IBlockState var3 = this.getDefaultState().withProperty(VARIANT, BlockStoneSlabNew$EnumType.byMetadata(var1 & 7));
      if (this.isDouble()) {
         var3 = var3.withProperty(SEAMLESS, (var1 & 8) != 0);
      } else {
         var3 = var3.withProperty(HALF, (var1 & 8) == 0 ? BlockSlab$EnumBlockHalf.BOTTOM : BlockSlab$EnumBlockHalf.TOP);
      }

      return var3;
   }

   public int getMetaFromState(IBlockState var1) {
      int var3 = 0;
      var3 |= ((BlockStoneSlabNew$EnumType)var1.getValue(VARIANT)).getMetadata();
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

   public MapColor getMapColor(IBlockState var1) {
      return ((BlockStoneSlabNew$EnumType)var1.getValue(VARIANT)).Q();
   }

   public int damageDropped(IBlockState var1) {
      return ((BlockStoneSlabNew$EnumType)var1.getValue(VARIANT)).getMetadata();
   }
}
