package client.minecraft;

import client.util.NodeList;
import client.util.StartEndRange;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.VboRenderList;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;

public class VboBuffer {
   public EnumWorldBlockLayer enumWorldBlockLayer = null;
   public int vboId = OpenGlHelper.glGenBuffers();
   public int capacity = 4096;
   public int allocatedSize = 0;
   public int usedSize;
   public final NodeList nodeList = new NodeList();
   public StartEndRange startEndRange = null;
   public IntBuffer intBuffer;
   public IntBuffer intBuffer_2;
   public int drawMode;
   public final int vertexSize;

   public VboBuffer(EnumWorldBlockLayer var1) {
      this.intBuffer = Config.createIntBuffer(this.capacity);
      this.intBuffer_2 = Config.createIntBuffer(this.capacity);
      this.drawMode = 7;
      this.vertexSize = DefaultVertexFormats.BLOCK.getNextOffset();
      this.enumWorldBlockLayer = var1;
      this.bindBuffer();
      long var2 = this.getByteOffset(this.capacity);
      OpenGlHelper.glBufferData(OpenGlHelper.GL_ARRAY_BUFFER, var2, OpenGlHelper.GL_STATIC_DRAW);
      this.unbindBuffer();
   }

   public void upload(ByteBuffer var1, StartEndRange var2) {
      int var4 = var2.getStart();
      int var5 = var2.getLength();
      int var6 = this.getVertexCount((long)var1.limit());
      if (var6 <= 0) {
         if (var4 < 0) {
            return;
         }

         var2.setStart(-1);
         var2.setLength(0);
         this.nodeList.getListNodeForListNode(var2.getListNode());
         this.usedSize -= var5;
      }

      if (var6 > var5) {
         var2.setStart(this.allocatedSize);
         var2.setLength(var6);
         this.allocatedSize += var6;
         if (var4 >= 0) {
            this.nodeList.getListNodeForListNode(var2.getListNode());
         }

         this.nodeList.processListNode_2(var2.getListNode());
      }

      var2.setLength(var6);
      this.usedSize += var6 - var5;
      this.ensureCapacity(var2.getEnd());
      long var7 = this.getByteOffset(var2.getStart());
      this.bindBuffer();
      OpenGlHelper.glBufferSubData(OpenGlHelper.GL_ARRAY_BUFFER, var7, var1);
      this.unbindBuffer();
      if (this.allocatedSize > this.usedSize * 11 / 10) {
         this.compact(1);
      }

   }

   public void compact(int var1) {
      if (!this.nodeList.isEmpty()) {
         StartEndRange var3 = this.startEndRange;
         if (var3 == null || !this.nodeList.isListNode(var3.getListNode())) {
            var3 = (StartEndRange)this.nodeList.getListNode().getValue();
         }

         int var4 = var3.getStart();
         StartEndRange var5 = var3.getStartEndRange_2();
         if (var5 == null) {
            var4 = 0;
         }

         var4 = var5.getEnd();
         int var6 = 0;
         if (var3 != null && var6 < var1) {
            ++var6;
            if (var3.getStart() == var4) {
               var4 += var3.getLength();
               var3 = var3.getStartEndRange();
            }

            int var7 = var3.getStart() - var4;
            if (var3.getLength() <= var7) {
               this.copyBufferRange(var3.getStart(), var4, var3.getLength());
               var3.setStart(var4);
               int var10000 = var4 + var3.getLength();
               var3 = var3.getStartEndRange();
            }

            this.ensureCapacity(this.allocatedSize + var3.getLength());
            this.copyBufferRange(var3.getStart(), this.allocatedSize, var3.getLength());
            var3.setStart(this.allocatedSize);
            this.allocatedSize += var3.getLength();
            StartEndRange var8 = var3.getStartEndRange();
            this.nodeList.getListNodeForListNode(var3.getListNode());
            this.nodeList.processListNode_2(var3.getListNode());
            var3 = var8;
         }

         if (var3 == null) {
            this.allocatedSize = ((StartEndRange)this.nodeList.getListNode_2().getValue()).getEnd();
         }

         this.startEndRange = var3;
      }

   }

   public void validateRanges() {
      int var2 = 0;
      int var3 = 0;
      StartEndRange var4 = (StartEndRange)this.nodeList.getListNode().getValue();
      if (var4 != null) {
         ++var2;
         var3 += var4.getLength();
         if (var4.getStart() < 0 || var4.getLength() <= 0 || var4.getEnd() > this.allocatedSize) {
            throw new RuntimeException("Invalid range: " + String.valueOf(var4));
         }

         StartEndRange var5 = var4.getStartEndRange_2();
         if (var5 != null && var4.getStart() < var5.getEnd()) {
            throw new RuntimeException("Invalid range: " + String.valueOf(var4));
         }

         StartEndRange var6 = var4.getStartEndRange();
         if (var6 != null && var4.getEnd() > var6.getStart()) {
            throw new RuntimeException("Invalid range: " + String.valueOf(var4));
         }

         var4 = var4.getStartEndRange();
      }

      if (var2 != this.nodeList.size()) {
         throw new RuntimeException("Invalid count: " + var2 + " <> " + this.nodeList.size());
      } else if (var3 != this.usedSize) {
         throw new RuntimeException("Invalid size: " + var3 + " <> " + this.usedSize);
      }
   }

   public void ensureCapacity(int var1) {
      if (this.capacity < var1) {
         this.expandBuffer(var1);
      }

   }

   public void copyBufferRange(int var1, int var2, int var3) {
      long var4 = this.getByteOffset(var1);
      long var6 = this.getByteOffset(var2);
      long var8 = this.getByteOffset(var3);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_READ_BUFFER, this.vboId);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_WRITE_BUFFER, this.vboId);
      OpenGlHelper.glCopyBufferSubData(OpenGlHelper.GL_COPY_READ_BUFFER, OpenGlHelper.GL_COPY_WRITE_BUFFER, var4, var6, var8);
      Config.checkGlError("Copy VBO range");
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_READ_BUFFER, 0);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_WRITE_BUFFER, 0);
   }

   public void expandBuffer(int var1) {
      int var3 = this.capacity * 6 / 4;
      if (var3 < var1) {
         var3 = var3 * 6 / 4;
      }

      long var4 = this.getByteOffset(this.capacity);
      long var6 = this.getByteOffset(var3);
      int var8 = OpenGlHelper.glGenBuffers();
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, var8);
      OpenGlHelper.glBufferData(OpenGlHelper.GL_ARRAY_BUFFER, var6, OpenGlHelper.GL_STATIC_DRAW);
      Config.checkGlError("Expand VBO");
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, 0);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_READ_BUFFER, this.vboId);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_WRITE_BUFFER, var8);
      OpenGlHelper.glCopyBufferSubData(OpenGlHelper.GL_COPY_READ_BUFFER, OpenGlHelper.GL_COPY_WRITE_BUFFER, 0L, 0L, var4);
      Config.checkGlError("Copy VBO: " + var6);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_READ_BUFFER, 0);
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_COPY_WRITE_BUFFER, 0);
      OpenGlHelper.glDeleteBuffers(this.vboId);
      this.intBuffer = Config.createIntBuffer(var3);
      this.intBuffer_2 = Config.createIntBuffer(var3);
      this.vboId = var8;
      this.capacity = var3;
   }

   public void bindBuffer() {
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, this.vboId);
   }

   public void addRange(int var1, StartEndRange var2) {
      if (this.drawMode != var1) {
         if (this.intBuffer.position() > 0) {
            throw new IllegalArgumentException("Mixed region draw modes: " + this.drawMode + " != " + var1);
         }

         this.drawMode = var1;
      }

      this.intBuffer.put(var2.getStart());
      this.intBuffer_2.put(var2.getLength());
   }

   public void processVboRenderList(VboRenderList var1) {
      this.bindBuffer();
      var1.setupArrayPointers();
      this.intBuffer.flip();
      this.intBuffer_2.flip();
      GlStateManager.multiDrawArrays(this.drawMode, this.intBuffer, this.intBuffer_2);
      this.intBuffer.limit(this.intBuffer.capacity());
      this.intBuffer_2.limit(this.intBuffer_2.capacity());
      if (this.allocatedSize > this.usedSize * 11 / 10) {
         this.compact(1);
      }

   }

   public void unbindBuffer() {
      OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, 0);
   }

   public void deleteBuffer() {
      if (this.vboId >= 0) {
         OpenGlHelper.glDeleteBuffers(this.vboId);
         this.vboId = -1;
      }

   }

   public long getByteOffset(int var1) {
      return (long)var1 * (long)this.vertexSize;
   }

   public int getVertexCount(long var1) {
      return (int)(var1 / (long)this.vertexSize);
   }

   public int getAllocatedSize() {
      return this.allocatedSize;
   }
}
