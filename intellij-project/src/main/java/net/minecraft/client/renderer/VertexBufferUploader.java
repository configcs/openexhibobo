package net.minecraft.client.renderer;

import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.src.Config;

public class VertexBufferUploader extends WorldVertexBufferUploader {
   public VertexBuffer vertexBuffer = null;

   public void draw(WorldRenderer var1) {
      if (var1.getDrawMode() == 7 && Config.isShadersGeometryWorkaround()) {
         var1.a();
         this.vertexBuffer.v(var1.getDrawMode());
      }

      this.vertexBuffer.bufferData(var1.h());
      var1.reset();
   }

   public void setVertexBuffer(VertexBuffer var1) {
      this.vertexBuffer = var1;
   }
}
