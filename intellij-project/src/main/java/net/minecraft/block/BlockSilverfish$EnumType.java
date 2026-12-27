package net.minecraft.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.IStringSerializable;
import net.minecraft.init.Blocks;

public enum BlockSilverfish$EnumType implements IStringSerializable {
   STONE(0, "stone") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone$EnumType.STONE);
      }
   },
   COBBLESTONE(1, "cobblestone", "cobble") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.cobblestone.getDefaultState();
      }
   },
   STONEBRICK(2, "stone_brick", "brick") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.stonebrick.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick$EnumType.DEFAULT);
      }
   },
   MOSSY_STONEBRICK(3, "mossy_brick", "mossybrick") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.stonebrick.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick$EnumType.MOSSY);
      }
   },
   CRACKED_STONEBRICK(4, "cracked_brick", "crackedbrick") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.stonebrick.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick$EnumType.CRACKED);
      }
   },
   CHISELED_STONEBRICK(5, "chiseled_brick", "chiseledbrick") {
      @Override
      public IBlockState getModelBlock() {
         return Blocks.stonebrick.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick$EnumType.CHISELED);
      }
   };

   public static final BlockSilverfish$EnumType[] META_LOOKUP = new BlockSilverfish$EnumType[values().length];
   public final int meta;
   public final String name;
   public final String M;
   public static final BlockSilverfish$EnumType[] d = s();

   BlockSilverfish$EnumType(int arg2, String arg3) {
      this(arg2, arg3, arg3);
   }

   BlockSilverfish$EnumType(int arg2, String arg3, String arg4) {
      this.meta = arg2;
      this.name = arg3;
      this.M = arg4;
   }

   public int getMetadata() {
      return this.meta;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public static BlockSilverfish$EnumType byMetadata(int var0) {
      if (var0 < 0 || var0 >= META_LOOKUP.length) {
         var0 = 0;
      }

      return META_LOOKUP[var0];
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String Z() {
      return this.M;
   }

   public abstract IBlockState getModelBlock();

   public static BlockSilverfish$EnumType forModelBlock(IBlockState var0) {
      for (BlockSilverfish$EnumType var5 : values()) {
         if (var0 == var5.getModelBlock()) {
            return var5;
         }
      }

      return STONE;
   }

   public static BlockSilverfish$EnumType[] s() {
      return new BlockSilverfish$EnumType[]{STONE, COBBLESTONE, STONEBRICK, MOSSY_STONEBRICK, CRACKED_STONEBRICK, CHISELED_STONEBRICK};
   }

   static {
      for (BlockSilverfish$EnumType var9 : values()) {
         META_LOOKUP[var9.getMetadata()] = var9;
      }
   }
}
