package net.minecraft.client.renderer.vertex;

import client.minecraft.VboBuffer;
import client.util.StartEndRange;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

public class VertexBuffer {
   public int glBufferId;
   public final VertexFormat vertexFormat;
   public int count;
   public VboBuffer L;
   public StartEndRange e;
   public int z;
   public static final long a = 5008609565730703588L;

   public VertexBuffer(VertexFormat var1) {
      this.vertexFormat = var1;
      this.glBufferId = OpenGlHelper.glGenBuffers();
   }

   public void bindBuffer() {
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, this.glBufferId);
   }

   public void bufferData(ByteBuffer var1) {
      if (this.L != null) {
         this.L.upload(var1, this.e);
      }

      this.bindBuffer();
      OpenGlHelper.glBufferData(OpenGlHelper.GL_ARRAY_BUFFER, var1, (int)a);
      this.unbindBuffer();
      this.count = var1.limit() / this.vertexFormat.getNextOffset();
   }

   public void drawArrays(int var1) {
      if (this.z > 0) {
         var1 = this.z;
      }

      if (this.L != null) {
         this.L.addRange(var1, this.e);
      }

      GL11.glDrawArrays(var1, 0, this.count);
   }

   public void unbindBuffer() {
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, 0);
   }

   public void deleteGlBuffers() {
      if (this.glBufferId >= 0) {
         OpenGlHelper.glDeleteBuffers(this.glBufferId);
         this.glBufferId = -1;
      }

   }

   public void o(VboBuffer var1) {
      if (var1 != null) {
         this.deleteGlBuffers();
         this.L = var1;
         this.e = new StartEndRange();
      }

   }

   public VboBuffer M() {
      return this.L;
   }

   public StartEndRange D() {
      return this.e;
   }

   public int R() {
      return this.z;
   }

   public void v(int var1) {
      this.z = var1;
   }
}
