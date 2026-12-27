package net.minecraft.client.renderer.chunk;

public enum ChunkCompileTaskGenerator$Status {
   PENDING,
   COMPILING,
   UPLOADING,
   DONE;

   public static final ChunkCompileTaskGenerator$Status[] $VALUES = A();

   public static ChunkCompileTaskGenerator$Status[] A() {
      return new ChunkCompileTaskGenerator$Status[]{PENDING, COMPILING, UPLOADING, DONE};
   }
}
