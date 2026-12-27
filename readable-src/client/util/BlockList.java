package client.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;

public class BlockList {
   public List blocks;

   public BlockList(List var1) {
      this.blocks = var1;
   }

   public boolean isBlock(Block var1) {
      return this.blocks.contains(var1);
   }

   public void setFromIds(int[] var1) {
      this.blocks = new ArrayList();
      int var4 = var1.length;
      int var5 = 0;
      if (var5 < var4) {
         int var6 = var1[var5];
         this.addBlockById(var6);
         ++var5;
      }

   }

   public Integer[] getIntValArray() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = this.blocks.iterator();
      if (var3.hasNext()) {
         Block var4 = (Block)var3.next();
         var2.add(Block.getIdFromBlock(var4));
      }

      return (Integer[])var2.toArray(new Integer[this.blocks.size()]);
   }

   public Block computeBlock(String var1) {
      try {
         int var3 = Integer.parseInt(var1);
         Block var5 = Block.getBlockById(var3);
         this.blocks.add(var5);
         return var5;
      } catch (Exception var4) {
         Block var2 = Block.getBlockFromName(var1);
         if (var2 != null) {
            this.blocks.add(var2);
            return var2;
         } else {
            return null;
         }
      }
   }

   public boolean removeBlock(String var1) {
      try {
         int var3 = Integer.parseInt(var1);
         Block var2 = Block.getBlockById(var3);
      } catch (Exception var4) {
      }

      Block var5 = Block.getBlockFromName(var1);
      return var5 != null && this.blocks.remove(var5);
   }

   public void addBlockById(int var1) {
      Block var2 = Block.getBlockById(var1);
      if (var2 != null) {
         this.blocks.add(var2);
      }

   }

   public String toString() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = this.blocks.iterator();
      if (var3.hasNext()) {
         Block var4 = (Block)var3.next();
         var2.add(Block.getIdFromBlock(var4));
      }

      return Arrays.toString(var2.toArray());
   }
}
