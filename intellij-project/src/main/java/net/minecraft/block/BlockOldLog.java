package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockOldLog extends BlockLog {
   public static final PropertyEnum VARIANT;

   public BlockOldLog() {
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockPlanks$EnumType.OAK).withProperty(LOG_AXIS, BlockLog$EnumAxis.Y));
   }

   @Override
   public MapColor getMapColor(IBlockState var1) {
      BlockPlanks$EnumType var2 = (BlockPlanks$EnumType)var1.getValue(VARIANT);
      switch (BlockOldLog$2.d[((BlockLog$EnumAxis)var1.getValue(LOG_AXIS)).ordinal()]) {
         case 1:
         case 2:
         case 3:
         default:
            switch (BlockOldLog$2.n[var2.ordinal()]) {
               case 1:
               default:
                  return BlockPlanks$EnumType.SPRUCE.getMapColor();
               case 2:
                  return BlockPlanks$EnumType.DARK_OAK.getMapColor();
               case 3:
                  return MapColor.quartzColor;
               case 4:
                  return BlockPlanks$EnumType.SPRUCE.getMapColor();
            }
         case 4:
            return var2.getMapColor();
      }
   }

   @Override
   public void getSubBlocks(Item var1, CreativeTabs var2, List var3) {
      var3.add(new ItemStack(var1, 1, BlockPlanks$EnumType.OAK.getMetadata()));
      var3.add(new ItemStack(var1, 1, BlockPlanks$EnumType.SPRUCE.getMetadata()));
      var3.add(new ItemStack(var1, 1, BlockPlanks$EnumType.BIRCH.getMetadata()));
      var3.add(new ItemStack(var1, 1, BlockPlanks$EnumType.JUNGLE.getMetadata()));
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      IBlockState var3 = this.getDefaultState().withProperty(VARIANT, BlockPlanks$EnumType.byMetadata((var1 & 3) % 4));

      return switch (var1 & 12) {
         case 0 -> var3.withProperty(LOG_AXIS, BlockLog$EnumAxis.Y);
         case 4 -> var3.withProperty(LOG_AXIS, BlockLog$EnumAxis.X);
         case 8 -> var3.withProperty(LOG_AXIS, BlockLog$EnumAxis.Z);
         default -> var3.withProperty(LOG_AXIS, BlockLog$EnumAxis.NONE);
      };
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var3 = 0;
      var3 |= ((BlockPlanks$EnumType)var1.getValue(VARIANT)).getMetadata();
      switch (BlockOldLog$2.d[((BlockLog$EnumAxis)var1.getValue(LOG_AXIS)).ordinal()]) {
         case 1:
            var3 |= 4;
            break;
         case 2:
            var3 |= 8;
            break;
         case 3:
            var3 |= 12;
      }

      return var3;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{VARIANT, LOG_AXIS});
   }

   @Override
   public ItemStack createStackedBlock(IBlockState var1) {
      return new ItemStack(Item.getItemFromBlock(this), 1, ((BlockPlanks$EnumType)var1.getValue(VARIANT)).getMetadata());
   }

   @Override
   public int damageDropped(IBlockState var1) {
      return ((BlockPlanks$EnumType)var1.getValue(VARIANT)).getMetadata();
   }

   static {
      String var0 = "variant";
      VARIANT = PropertyEnum.create(var0, BlockPlanks$EnumType.class, new BlockOldLog$1());
   }
}
