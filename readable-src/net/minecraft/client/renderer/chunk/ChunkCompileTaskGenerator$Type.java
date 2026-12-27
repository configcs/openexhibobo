package net.minecraft.client.renderer.chunk;

public enum ChunkCompileTaskGenerator$Type {
   REBUILD_CHUNK,
   RESORT_TRANSPARENCY;

   public static final ChunkCompileTaskGenerator$Type[] $VALUES = U();

   public static ChunkCompileTaskGenerator$Type[] U() {
      return new ChunkCompileTaskGenerator$Type[]{REBUILD_CHUNK, RESORT_TRANSPARENCY};
   }
}
