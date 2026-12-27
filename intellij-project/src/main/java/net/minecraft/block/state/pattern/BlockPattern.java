package net.minecraft.block.state.pattern;

import com.google.common.base.Predicate;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class BlockPattern {
   public final Predicate[][][] blockMatches;
   public final int fingerLength;
   public final int thumbLength;
   public final int palmLength;
   public static final String b = "Invalid forwards & up combination";

   public BlockPattern(Predicate[][][] var1) {
      this.blockMatches = var1;
      this.fingerLength = var1.length;
      if (this.fingerLength > 0) {
         this.thumbLength = var1[0].length;
         if (this.thumbLength > 0) {
            this.palmLength = var1[0][0].length;
         } else {
            this.palmLength = 0;
         }
      } else {
         this.thumbLength = 0;
         this.palmLength = 0;
      }

   }

   public int getThumbLength() {
      return this.thumbLength;
   }

   public int getPalmLength() {
      return this.palmLength;
   }

   public BlockPattern$PatternHelper checkPatternAt(BlockPos var1, EnumFacing var2, EnumFacing var3, LoadingCache var4) {
      for(int var6 = 0; var6 < this.palmLength; ++var6) {
         for(int var7 = 0; var7 < this.thumbLength; ++var7) {
            for(int var8 = 0; var8 < this.fingerLength; ++var8) {
               if (!this.blockMatches[var8][var7][var6].apply((BlockWorldState)var4.getUnchecked(translateOffset(var1, var2, var3, var6, var7, var8)))) {
                  return null;
               }
            }
         }
      }

      return new BlockPattern$PatternHelper(var1, var2, var3, var4, this.palmLength, this.thumbLength, this.fingerLength);
   }

   public BlockPattern$PatternHelper match(World var1, BlockPos var2) {
      LoadingCache var4 = l(var1, false);
      int var5 = Math.max(Math.max(this.palmLength, this.thumbLength), this.fingerLength);

      for(BlockPos var7 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBox(var2, var2.add(var5 - 1, var5 - 1, var5 - 1)))) {
         for(EnumFacing var11 : EnumFacing.values()) {
            for(EnumFacing var15 : EnumFacing.values()) {
               if (var15 != var11 && var15 != var11.getOpposite()) {
                  BlockPattern$PatternHelper var16 = this.checkPatternAt(var7, var11, var15, var4);
                  if (var16 != null) {
                     return var16;
                  }
               }
            }
         }
      }

      return null;
   }

   public static LoadingCache l(World var0, boolean var1) {
      return CacheBuilder.newBuilder().build(new BlockPattern$CacheLoader(var0, var1));
   }

   public static BlockPos translateOffset(BlockPos var0, EnumFacing var1, EnumFacing var2, int var3, int var4, int var5) {
      if (var1 != var2 && var1 != var2.getOpposite()) {
         Vec3i var7 = new Vec3i(var1.G(), var1.W(), var1.m());
         Vec3i var8 = new Vec3i(var2.G(), var2.W(), var2.m());
         Vec3i var9 = var7.crossProduct(var8);
         return var0.add(var8.getX() * -var4 + var9.getX() * var3 + var7.getX() * var5, var8.getY() * -var4 + var9.getY() * var3 + var7.getY() * var5, var8.getZ() * -var4 + var9.getZ() * var3 + var7.getZ() * var5);
      } else {
         throw new IllegalArgumentException("Invalid forwards & up combination");
      }
   }
}
