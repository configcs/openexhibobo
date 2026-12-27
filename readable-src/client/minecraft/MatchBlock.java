package client.minecraft;

import net.minecraft.block.state.BlockStateBase;
import net.minecraft.src.Config;

public class MatchBlock {
   public int blockId = -1;
   public int[] valueArray = null;

   public MatchBlock(int var1) {
      this.blockId = var1;
   }

   public MatchBlock(int var1, int var2) {
      this.blockId = var1;
      if (var2 >= 0 && var2 <= 15) {
         this.valueArray = new int[]{var2};
      }

   }

   public MatchBlock(int var1, int[] var2) {
      this.blockId = var1;
      this.valueArray = var2;
   }

   public int getBlockId() {
      return this.blockId;
   }

   public int[] getValueArray() {
      return this.valueArray;
   }

   public boolean isBlockStateBase(BlockStateBase var1) {
      return var1.k() == this.blockId && MatchUtils.matches(var1.e(), this.valueArray);
   }

   public boolean matches(int var1, int var2) {
      return var1 == this.blockId && MatchUtils.matches(var2, this.valueArray);
   }

   public void addMetadata(int var1) {
      if (this.valueArray != null && var1 >= 0 && var1 <= 15) {
         for(int var3 = 0; var3 < this.valueArray.length; ++var3) {
            if (this.valueArray[var3] == var1) {
               return;
            }
         }

         this.valueArray = Config.append(this.valueArray, var1);
      }

   }

   public String toString() {
      int var10000 = this.blockId;
      return var10000 + ":" + Config.join(this.valueArray);
   }
}
