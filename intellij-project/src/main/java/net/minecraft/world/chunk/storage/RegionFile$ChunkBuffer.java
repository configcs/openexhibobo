package net.minecraft.world.chunk.storage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class RegionFile$ChunkBuffer extends ByteArrayOutputStream {
   public int m;
   public int H;
   final RegionFile this$0;

   public RegionFile$ChunkBuffer(final RegionFile var1, int var2, int var3) {
      super(8096);
      this.this$0 = var1;
      this.m = var2;
      this.H = var3;
   }

   public void close() throws IOException {
      this.this$0.write(this.m, this.H, this.buf, this.count);
   }
}
