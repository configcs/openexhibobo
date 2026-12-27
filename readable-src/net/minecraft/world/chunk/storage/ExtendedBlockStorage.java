package net.minecraft.world.chunk.storage;

import client.minecraft.Reflector;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.NibbleArray;

public class ExtendedBlockStorage {
   public int yBase;
   public int blockRefCount;
   public int tickRefCount;
   public char[] data;
   public NibbleArray x;
   public NibbleArray Z;

   public ExtendedBlockStorage(int var1, boolean var2) {
      this.yBase = var1;
      this.data = new char[4096];
      this.x = new NibbleArray();
      if (var2) {
         this.Z = new NibbleArray();
      }

   }

   public IBlockState get(int var1, int var2, int var3) {
      IBlockState var4 = (IBlockState)Block.BLOCK_STATE_IDS.getByValue(this.data[var2 << 8 | var3 << 4 | var1]);
      return var4 != null ? var4 : Blocks.air.getDefaultState();
   }

   public void set(int var1, int var2, int var3, IBlockState var4) {
      if (Reflector.reflectorClass_32.isInstance(var4)) {
         var4 = (IBlockState)Reflector.invokeObject(var4, Reflector.reflectorMethod_93, new Object[0]);
      }

      IBlockState var5 = this.get(var1, var2, var3);
      Block var6 = var5.getBlock();
      Block var7 = var4.getBlock();
      if (var6 != Blocks.air) {
         --this.blockRefCount;
         if (var6.getTickRandomly()) {
            --this.tickRefCount;
         }
      }

      if (var7 != Blocks.air) {
         ++this.blockRefCount;
         if (var7.getTickRandomly()) {
            ++this.tickRefCount;
         }
      }

      this.data[var2 << 8 | var3 << 4 | var1] = (char)Block.BLOCK_STATE_IDS.get(var4);
   }

   public Block getBlockByExtId(int var1, int var2, int var3) {
      return this.get(var1, var2, var3).getBlock();
   }

   public int getExtBlockMetadata(int var1, int var2, int var3) {
      IBlockState var4 = this.get(var1, var2, var3);
      return var4.getBlock().getMetaFromState(var4);
   }

   public boolean isEmpty() {
      return this.blockRefCount == 0;
   }

   public boolean getNeedsRandomTick() {
      return this.tickRefCount > 0;
   }

   public int getYLocation() {
      return this.yBase;
   }

   public void n(int var1, int var2, int var3, int var4) {
      this.Z.set(var1, var2, var3, var4);
   }

   public int y(int var1, int var2, int var3) {
      return this.Z.get(var1, var2, var3);
   }

   public void y(int var1, int var2, int var3, int var4) {
      this.x.set(var1, var2, var3, var4);
   }

   public int M(int var1, int var2, int var3) {
      return this.x.get(var1, var2, var3);
   }

   public void removeInvalidBlocks() {
      IBlockState var2 = Blocks.air.getDefaultState();
      int var3 = 0;
      int var4 = 0;

      for(int var5 = 0; var5 < 16; ++var5) {
         for(int var6 = 0; var6 < 16; ++var6) {
            for(int var7 = 0; var7 < 16; ++var7) {
               Block var8 = this.getBlockByExtId(var7, var5, var6);
               if (var8 != Blocks.air) {
                  ++var3;
                  if (var8.getTickRandomly()) {
                     ++var4;
                  }
               }
            }
         }
      }

      this.blockRefCount = var3;
      this.tickRefCount = var4;
   }

   public char[] getData() {
      return this.data;
   }

   public void setData(char[] var1) {
      this.data = var1;
   }

   public NibbleArray p() {
      return this.x;
   }

   public NibbleArray a() {
      return this.Z;
   }

   public void A(NibbleArray var1) {
      this.x = var1;
   }

   public void H(NibbleArray var1) {
      this.Z = var1;
   }

   public int x() {
      return this.blockRefCount;
   }
}
