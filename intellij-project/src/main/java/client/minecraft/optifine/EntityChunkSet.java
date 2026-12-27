package client.minecraft.optifine;

import com.google.common.collect.Iterators;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.NextTickListEntry;

public class EntityChunkSet extends TreeSet {
   public final LongHashMap longHashMap = new LongHashMap();
   public int minX = Integer.MIN_VALUE;
   public int minZ = Integer.MIN_VALUE;
   public int maxX = Integer.MIN_VALUE;
   public int maxZ = Integer.MIN_VALUE;
   public static final int UNSET = Integer.MIN_VALUE;
   public static final Integer[] intValArray = new Integer[]{null, null, Integer.MIN_VALUE};

   public EntityChunkSet(Set var1) {
      for(Object var4 : var1) {
         this.add(var4);
      }

   }

   public boolean contains(Object var1) {
      if (!(var1 instanceof NextTickListEntry var2)) {
         return false;
      } else {
         Set var3 = this.getEntriesFor(var2, false);
         return var3 != null && var3.contains(var2);
      }
   }

   public boolean add(Object var1) {
      if (!(var1 instanceof NextTickListEntry var2)) {
         return false;
      } else if (var2 == null) {
         return false;
      } else {
         Set var3 = this.getEntriesFor(var2, true);
         boolean var4 = var3.add(var2);
         boolean var5 = super.add(var1);
         if (var4 != var5) {
            throw new IllegalStateException("Added: " + var4 + ", addedParent: " + var5);
         } else {
            return var5;
         }
      }
   }

   public boolean remove(Object var1) {
      if (!(var1 instanceof NextTickListEntry var2)) {
         return false;
      } else {
         Set var3 = this.getEntriesFor(var2, false);
         if (var3 == null) {
            return false;
         } else {
            boolean var4 = var3.remove(var2);
            boolean var5 = super.remove(var2);
            if (var4 != var5) {
               throw new IllegalStateException("Added: " + var4 + ", addedParent: " + var5);
            } else {
               return var5;
            }
         }
      }
   }

   public Set getEntriesFor(NextTickListEntry var1, boolean var2) {
      if (var1 == null) {
         return null;
      } else {
         BlockPos var3 = var1.position;
         int var4 = var3.getX() >> 4;
         int var5 = var3.getZ() >> 4;
         return this.getChunkEntries(var4, var5, var2);
      }
   }

   public Set getChunkEntries(int var1, int var2, boolean var3) {
      long var4 = ChunkCoordIntPair.chunkXZ2Int(var1, var2);
      HashSet var6 = (HashSet)this.longHashMap.getValueByKey(var4);
      if (var6 == null && var3) {
         var6 = new HashSet();
         this.longHashMap.add(var4, var6);
      }

      return var6;
   }

   public Iterator iterator() {
      if (this.minX == Integer.MIN_VALUE) {
         return super.iterator();
      } else if (this.size() <= 0) {
         return Iterators.emptyIterator();
      } else {
         int var2 = this.minX >> 4;
         int var3 = this.minZ >> 4;
         int var4 = this.maxX >> 4;
         int var5 = this.maxZ >> 4;
         ArrayList var6 = new ArrayList();
         if (var2 <= var4) {
            if (var3 <= var5) {
               Set var9 = this.getChunkEntries(var2, var3, false);
               if (var9 != null) {
                  var6.add(var9.iterator());
               }

               int var8 = var3 + 1;
            }

            int var7 = var2 + 1;
         }

         if (var6.size() <= 0) {
            return Iterators.emptyIterator();
         } else {
            return var6.size() == 1 ? (Iterator)var6.get(0) : Iterators.concat(var6.iterator());
         }
      }
   }

   public void setBounds(int var1, int var2, int var3, int var4) {
      this.minX = Math.min(var1, var3);
      this.minZ = Math.min(var2, var4);
      this.maxX = Math.max(var1, var3);
      this.maxZ = Math.max(var2, var4);
   }

   public void resetBounds() {
      this.minX = Integer.MIN_VALUE;
      this.minZ = Integer.MIN_VALUE;
      this.maxX = Integer.MIN_VALUE;
      this.maxZ = Integer.MIN_VALUE;
   }
}
