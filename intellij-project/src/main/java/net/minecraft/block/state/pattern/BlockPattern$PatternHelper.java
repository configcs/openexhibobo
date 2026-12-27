package net.minecraft.block.state.pattern;

import com.google.common.base.Objects;
import com.google.common.cache.LoadingCache;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class BlockPattern$PatternHelper {
   public final BlockPos pos;
   public final EnumFacing j;
   public final EnumFacing D;
   public final LoadingCache lcache;
   public final int T;
   public final int L;
   public final int f;

   public BlockPattern$PatternHelper(BlockPos var1, EnumFacing var2, EnumFacing var3, LoadingCache var4, int var5, int var6, int var7) {
      this.pos = var1;
      this.j = var2;
      this.D = var3;
      this.lcache = var4;
      this.T = var5;
      this.L = var6;
      this.f = var7;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public EnumFacing e() {
      return this.j;
   }

   public EnumFacing N() {
      return this.D;
   }

   public int i() {
      return this.T;
   }

   public int Q() {
      return this.L;
   }

   public BlockWorldState translateOffset(int var1, int var2, int var3) {
      return (BlockWorldState)this.lcache.getUnchecked(BlockPattern.translateOffset(this.pos, this.e(), this.N(), var1, var2, var3));
   }

   public String toString() {
      return Objects.toStringHelper(this).add("up", this.D).add("forwards", this.j).add("frontTopLeft", this.pos).toString();
   }
}
