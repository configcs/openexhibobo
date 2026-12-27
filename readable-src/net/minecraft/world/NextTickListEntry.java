package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;

public class NextTickListEntry implements Comparable {
   public static long nextTickEntryID = 0L;
   public final Block block;
   public final BlockPos position;
   public long scheduledTime;
   public int priority;
   public long tickEntryID;

   public NextTickListEntry(BlockPos var1, Block var2) {
      this.tickEntryID = (long)(nextTickEntryID++);
      this.position = var1;
      this.block = var2;
   }

   public boolean equals(Object var1) {
      if (!(var1 instanceof NextTickListEntry var2)) {
         return false;
      } else {
         return this.position.equals(var2.position) && Block.isEqualTo(this.block, var2.block);
      }
   }

   public int hashCode() {
      return this.position.hashCode();
   }

   public NextTickListEntry setScheduledTime(long var1) {
      this.scheduledTime = var1;
      return this;
   }

   public void setPriority(int var1) {
      this.priority = var1;
   }

   public int compareTo(NextTickListEntry var1) {
      return this.scheduledTime < var1.scheduledTime ? -1 : (this.scheduledTime > var1.scheduledTime ? 1 : (this.priority != var1.priority ? this.priority - var1.priority : (this.tickEntryID < var1.tickEntryID ? -1 : (this.tickEntryID > var1.tickEntryID ? 1 : 0))));
   }

   public String toString() {
      int var10000 = Block.getIdFromBlock(this.block);
      String var10001 = String.valueOf(this.position);
      long var1 = this.tickEntryID;
      int var3 = this.priority;
      long var4 = this.scheduledTime;
      String var6 = var10001;
      return var10000 + ": " + var6 + ", " + var4 + ", " + var3 + ", " + var1;
   }

   public Block getBlock() {
      return this.block;
   }

   public int compareTo(Object var1) {
      return this.compareTo((NextTickListEntry)var1);
   }
}
