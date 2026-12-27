package client.minecraft;

import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.src.Config;

public class BlockAlias {
   public final int blockId;
   public final MatchBlock[] matchBlockArray;
   public static final String BLOCK_PREFIX = "block.";

   public BlockAlias(int var1, MatchBlock[] var2) {
      this.blockId = var1;
      this.matchBlockArray = var2;
   }

   public int getBlockId() {
      return this.blockId;
   }

   public boolean matches(int var1, int var2) {
      for(int var4 = 0; var4 < this.matchBlockArray.length; ++var4) {
         MatchBlock var5 = this.matchBlockArray[var4];
         if (var5.matches(var1, var2)) {
            return true;
         }
      }

      return false;
   }

   public int[] getValueArray() {
      HashSet var2 = new HashSet();

      for(int var3 = 0; var3 < this.matchBlockArray.length; ++var3) {
         MatchBlock var4 = this.matchBlockArray[var3];
         int var5 = var4.getBlockId();
         var2.add(var5);
      }

      Integer[] var6 = (Integer[])var2.toArray(new Integer[var2.size()]);
      int[] var7 = Config.toIntArray(var6);
      return var7;
   }

   public MatchBlock[] computeMatchBlockArray(int var1) {
      ArrayList var3 = new ArrayList();

      for(int var4 = 0; var4 < this.matchBlockArray.length; ++var4) {
         MatchBlock var5 = this.matchBlockArray[var4];
         if (var5.getBlockId() == var1) {
            var3.add(var5);
         }
      }

      MatchBlock[] var6 = (MatchBlock[])var3.toArray(new MatchBlock[var3.size()]);
      return var6;
   }

   public String toString() {
      return "block." + this.blockId + "=" + Config.join((Object[])this.matchBlockArray);
   }
}
