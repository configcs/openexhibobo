package net.minecraft.client.renderer;

import client.minecraft.BlockRenderContext;
import client.minecraft.RenderBitsets;
import client.minecraft.SVertexBuilder;
import client.minecraft.optifine.CustomTextureManager;
import client.module.Module;
import client.util.ColorUtil;
import exhibition.Client;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.render.Xray;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.BitSet;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;

public class WorldRenderer {
   public ByteBuffer byteBuffer;
   public IntBuffer rawIntBuffer;
   public ShortBuffer rawShortBuffer;
   public FloatBuffer rawFloatBuffer;
   public int vertexCount;
   public VertexFormatElement vertexFormatElement;
   public int vertexFormatIndex;
   public boolean noColor;
   public int drawMode;
   public double xOffset;
   public double yOffset;
   public double zOffset;
   public VertexFormat vertexFormat;
   public boolean isDrawing;
   public EnumWorldBlockLayer c = null;
   public boolean[] A = new boolean[256];
   public TextureAtlasSprite[] a = null;
   public TextureAtlasSprite[] t = null;
   public TextureAtlasSprite M = null;
   public SVertexBuilder o;
   public BlockRenderContext G = null;
   public BitSet J = null;
   public BitSet P = new BitSet();
   public boolean e = false;
   public ByteBuffer z;
   public boolean N;

   public WorldRenderer(int var1) {
      this.byteBuffer = GLAllocation.createDirectByteBuffer(var1 * 4);
      this.rawIntBuffer = this.byteBuffer.asIntBuffer();
      this.rawShortBuffer = this.byteBuffer.asShortBuffer();
      this.rawFloatBuffer = this.byteBuffer.asFloatBuffer();
      SVertexBuilder.processWorldRenderer(this);
   }

   public void growBuffer(int var1) {
      if (var1 > this.rawIntBuffer.remaining()) {
         int var2 = this.byteBuffer.capacity();
         int var3 = var2 % 2097152;
         int var4 = var3 + (((this.rawIntBuffer.position() + var1) * 4 - var3) / 2097152 + 1) * 2097152;
         LogManager.getLogger().warn("Needed to grow BufferBuilder buffer: Old size " + var2 + " bytes, new size " + var4 + " bytes.");
         int var5 = this.rawIntBuffer.position();
         ByteBuffer var6 = GLAllocation.createDirectByteBuffer(var4);
         this.byteBuffer.position(0);
         var6.put(this.byteBuffer);
         var6.rewind();
         this.byteBuffer = var6;
         this.rawFloatBuffer = this.byteBuffer.asFloatBuffer();
         this.rawIntBuffer = this.byteBuffer.asIntBuffer();
         this.rawIntBuffer.position(var5);
         this.rawShortBuffer = this.byteBuffer.asShortBuffer();
         this.rawShortBuffer.position(var5 << 1);
         if (this.a != null) {
            TextureAtlasSprite[] var7 = this.a;
            int var8 = this.I2();
            this.a = new TextureAtlasSprite[var8];
            System.arraycopy(var7, 0, this.a, 0, Math.min(var7.length, this.a.length));
            this.t = null;
         }
      }
   }

   public void sortVertexData(float var1, float var2, float var3) {
      int var5 = this.vertexCount / 4;
      float[] var6 = new float[var5];

      for (int var7 = 0; var7 < var5; var7++) {
         var6[var7] = getDistanceSq(
            this.rawFloatBuffer,
            (float)(var1 + this.xOffset),
            (float)(var2 + this.yOffset),
            (float)(var3 + this.zOffset),
            this.vertexFormat.getIntegerSize(),
            var7 * this.vertexFormat.getNextOffset()
         );
      }

      Integer[] var16 = new Integer[var5];

      for (int var8 = 0; var8 < var16.length; var8++) {
         var16[var8] = var8;
      }

      Arrays.sort(var16, new WorldRenderer$1(this, var6));
      BitSet var17 = new BitSet();
      int var9 = this.vertexFormat.getNextOffset();
      int[] var10 = new int[var9];

      for (int var18 = 0; (var18 = var17.nextClearBit(var18)) < var16.length; var18++) {
         int var12 = var16[var18];
         if (var12 != var18) {
            this.rawIntBuffer.limit(var12 * var9 + var9);
            this.rawIntBuffer.position(var12 * var9);
            this.rawIntBuffer.get(var10);
            int var13 = var12;

            for (int var14 = var16[var12]; var13 != var18; var14 = var16[var14]) {
               this.rawIntBuffer.limit(var14 * var9 + var9);
               this.rawIntBuffer.position(var14 * var9);
               IntBuffer var15 = this.rawIntBuffer.slice();
               this.rawIntBuffer.limit(var13 * var9 + var9);
               this.rawIntBuffer.position(var13 * var9);
               this.rawIntBuffer.put(var15);
               var17.set(var13);
               var13 = var14;
            }

            this.rawIntBuffer.limit(var18 * var9 + var9);
            this.rawIntBuffer.position(var18 * var9);
            this.rawIntBuffer.put(var10);
         }

         var17.set(var18);
      }

      this.rawIntBuffer.limit(this.rawIntBuffer.capacity());
      this.rawIntBuffer.position(this.getBufferSize());
      if (this.a != null) {
         TextureAtlasSprite[] var19 = new TextureAtlasSprite[this.vertexCount / 4];
         int var20 = this.vertexFormat.getNextOffset() / 4 * 4;

         for (int var21 = 0; var21 < var16.length; var21++) {
            int var22 = var16[var21];
            var19[var21] = this.a[var22];
         }

         System.arraycopy(var19, 0, this.a, 0, var19.length);
      }
   }

   public WorldRenderer$State getVertexState() {
      this.rawIntBuffer.rewind();
      int var1 = this.getBufferSize();
      this.rawIntBuffer.limit(var1);
      int[] var2 = new int[var1];
      this.rawIntBuffer.get(var2);
      this.rawIntBuffer.limit(this.rawIntBuffer.capacity());
      this.rawIntBuffer.position(var1);
      TextureAtlasSprite[] var3 = null;
      if (this.a != null) {
         int var4 = this.vertexCount / 4;
         var3 = new TextureAtlasSprite[var4];
         System.arraycopy(this.a, 0, var3, 0, var4);
      }

      return new WorldRenderer$State(this, var2, new VertexFormat(this.vertexFormat), var3);
   }

   public int getBufferSize() {
      return this.vertexCount * this.vertexFormat.getIntegerSize();
   }

   public static float getDistanceSq(FloatBuffer var0, float var1, float var2, float var3, int var4, int var5) {
      float var6 = var0.get(var5 + var4 * 0 + 0);
      float var7 = var0.get(var5 + var4 * 0 + 1);
      float var8 = var0.get(var5 + var4 * 0 + 2);
      float var9 = var0.get(var5 + var4 * 1 + 0);
      float var10 = var0.get(var5 + var4 * 1 + 1);
      float var11 = var0.get(var5 + var4 * 1 + 2);
      float var12 = var0.get(var5 + var4 * 2 + 0);
      float var13 = var0.get(var5 + var4 * 2 + 1);
      float var14 = var0.get(var5 + var4 * 2 + 2);
      float var15 = var0.get(var5 + var4 * 3 + 0);
      float var16 = var0.get(var5 + var4 * 3 + 1);
      float var17 = var0.get(var5 + var4 * 3 + 2);
      float var18 = (var6 + var9 + var12 + var15) * 0.25F - var1;
      float var19 = (var7 + var10 + var13 + var16) * 0.25F - var2;
      float var20 = (var8 + var11 + var14 + var17) * 0.25F - var3;
      return var18 * var18 + var19 * var19 + var20 * var20;
   }

   public void setVertexState(WorldRenderer$State var1) {
      this.rawIntBuffer.clear();
      this.growBuffer(var1.getRawBuffer().length);
      this.rawIntBuffer.put(var1.getRawBuffer());
      this.vertexCount = var1.getVertexCount();
      this.vertexFormat = new VertexFormat(var1.getVertexFormat());
      if (var1.u != null) {
         if (this.a == null) {
            this.a = this.t;
         }

         if (this.a == null || this.a.length < this.I2()) {
            this.a = new TextureAtlasSprite[this.I2()];
         }

         TextureAtlasSprite[] var3 = var1.u;
         System.arraycopy(var3, 0, this.a, 0, var3.length);
      } else {
         if (this.a != null) {
            this.t = this.a;
         }

         this.a = null;
      }
   }

   public void reset() {
      this.vertexCount = 0;
      this.vertexFormatElement = null;
      this.vertexFormatIndex = 0;
      this.M = null;
      if (RenderBitsets.isEnabled()) {
         if (this.J == null) {
            this.J = this.P;
         }

         this.J.clear();
      } else if (this.J != null) {
         this.J = null;
      }

      this.e = false;
   }

   public void begin(int var1, VertexFormat var2) {
      if (this.isDrawing) {
         throw new IllegalStateException("Already building!");
      }

      this.isDrawing = true;
      this.reset();
      this.drawMode = var1;
      this.vertexFormat = var2;
      this.vertexFormatElement = var2.getElement(this.vertexFormatIndex);
      this.noColor = false;
      this.byteBuffer.limit(this.byteBuffer.capacity());
      if (Config.isShaders()) {
         SVertexBuilder.processWorldRenderer_3(this);
      }

      if (Config.isTextureFilteringEnhanced()) {
         if (this.c != null) {
            if (this.a == null) {
               this.a = this.t;
            }

            if (this.a == null || this.a.length < this.I2()) {
               this.a = new TextureAtlasSprite[this.I2()];
            }
         }
      } else {
         if (this.a != null) {
            this.t = this.a;
         }

         this.a = null;
      }
   }

   public WorldRenderer tex(double var1, double var3) {
      if (this.M != null && this.a != null) {
         var1 = this.M.toLocalU((float)var1);
         var3 = this.M.toLocalV((float)var3);
         this.a[this.vertexCount / 4] = this.M;
      }

      int var6 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (WorldRenderer$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumType[this.vertexFormatElement.getType().ordinal()]) {
         case 1:
            this.byteBuffer.putFloat(var6, (float)var1);
            this.byteBuffer.putFloat(var6 + 4, (float)var3);
            break;
         case 2:
         case 3:
            this.byteBuffer.putInt(var6, (int)var1);
            this.byteBuffer.putInt(var6 + 4, (int)var3);
            break;
         case 4:
         case 5:
            this.byteBuffer.putShort(var6, (short)var3);
            this.byteBuffer.putShort(var6 + 2, (short)var1);
            break;
         case 6:
         case 7:
            this.byteBuffer.put(var6, (byte)var3);
            this.byteBuffer.put(var6 + 1, (byte)var1);
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public WorldRenderer lightmap(int var1, int var2) {
      int var4 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (WorldRenderer$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumType[this.vertexFormatElement.getType().ordinal()]) {
         case 1:
            this.byteBuffer.putFloat(var4, var1);
            this.byteBuffer.putFloat(var4 + 4, var2);
            break;
         case 2:
         case 3:
            this.byteBuffer.putInt(var4, var1);
            this.byteBuffer.putInt(var4 + 4, var2);
            break;
         case 4:
         case 5:
            this.byteBuffer.putShort(var4, (short)var2);
            this.byteBuffer.putShort(var4 + 2, (short)var1);
            break;
         case 6:
         case 7:
            this.byteBuffer.put(var4, (byte)var2);
            this.byteBuffer.put(var4 + 1, (byte)var1);
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public void putBrightness4(int var1, int var2, int var3, int var4) {
      int var5 = (this.vertexCount - 4) * this.vertexFormat.getIntegerSize() + this.vertexFormat.getUvOffsetById(1) / 4;
      int var6 = this.vertexFormat.getNextOffset() >> 2;
      this.rawIntBuffer.put(var5, var1);
      this.rawIntBuffer.put(var5 + var6, var2);
      this.rawIntBuffer.put(var5 + var6 * 2, var3);
      this.rawIntBuffer.put(var5 + var6 * 3, var4);
   }

   public void putPosition(double var1, double var3, double var5) {
      int var8 = this.vertexFormat.getIntegerSize();
      int var9 = (this.vertexCount - 4) * var8;

      for (int var10 = 0; var10 < 4; var10++) {
         int var11 = var9 + var10 * var8;
         int var12 = var11 + 1;
         int var13 = var12 + 1;
         this.rawIntBuffer.put(var11, Float.floatToRawIntBits((float)(var1 + this.xOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(var11))));
         this.rawIntBuffer.put(var12, Float.floatToRawIntBits((float)(var3 + this.yOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(var12))));
         this.rawIntBuffer.put(var13, Float.floatToRawIntBits((float)(var5 + this.zOffset) + Float.intBitsToFloat(this.rawIntBuffer.get(var13))));
      }
   }

   public int getColorIndex(int var1) {
      return ((this.vertexCount - var1) * this.vertexFormat.getNextOffset() + this.vertexFormat.getColorOffset()) / 4;
   }

   public void putColorMultiplier(float var1, float var2, float var3, int var4) {
      int var6 = this.getColorIndex(var4);
      int var7 = -1;
      if (!this.noColor) {
         var7 = this.rawIntBuffer.get(var6);
         if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            int var8 = (int)((var7 & 0xFF) * var1);
            int var9 = (int)((var7 >> 8 & 0xFF) * var2);
            int var10 = (int)((var7 >> 16 & 0xFF) * var3);
            var7 &= -16777216;
            var7 = var7 | var10 << 16 | var9 << 8 | var8;
         } else {
            int var14 = (int)((var7 >> 24 & 0xFF) * var1);
            int var16 = (int)((var7 >> 16 & 0xFF) * var2);
            int var18 = (int)((var7 >> 8 & 0xFF) * var3);
            var7 &= 255;
            var7 = var7 | var14 << 24 | var16 << 16 | var18 << 8;
         }
      }

      if (this.noColor) {
         var7 = -1;
      }

      Xray var15 = (Xray)Client.getModuleManager().getObjectForClass(Xray.class);
      if (var15.isEnabled()) {
         var7 = ColorUtil.withAlpha(var7, var15.getOpacity());
      }

      Module var17 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
      if (var17 != null && var17.isEnabled()) {
         Aimbot var19 = (Aimbot)var17;
         if (var19.isAutoWallEnabled() && var19.isShowWallsEnabled()) {
            var7 = ColorUtil.withAlpha(var7, 150);
         }
      }

      this.rawIntBuffer.put(var6, var7);
   }

   public void putColor(int var1, int var2) {
      int var3 = this.getColorIndex(var2);
      int var4 = var1 >> 16 & 0xFF;
      int var5 = var1 >> 8 & 0xFF;
      int var6 = var1 & 0xFF;
      int var7 = var1 >> 24 & 0xFF;
      this.putColorRGBA(var3, var4, var5, var6, var7);
   }

   public void putColorRGB_F(float var1, float var2, float var3, int var4) {
      int var5 = this.getColorIndex(var4);
      int var6 = MathHelper.clamp_int((int)(var1 * 255.0F), 0, 255);
      int var7 = MathHelper.clamp_int((int)(var2 * 255.0F), 0, 255);
      int var8 = MathHelper.clamp_int((int)(var3 * 255.0F), 0, 255);
      this.putColorRGBA(var5, var6, var7, var8, 255);
   }

   public void putColorRGBA(int var1, int var2, int var3, int var4, int var5) {
      if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
         this.rawIntBuffer.put(var1, var5 << 24 | var4 << 16 | var3 << 8 | var2);
      } else {
         this.rawIntBuffer.put(var1, var2 << 24 | var3 << 16 | var4 << 8 | var5);
      }
   }

   public void noColor() {
      this.noColor = true;
   }

   public WorldRenderer color(float var1, float var2, float var3, float var4) {
      return this.color((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
   }

   public WorldRenderer color(int var1, int var2, int var3, int var4) {
      if (this.noColor) {
         return this;
      }

      int var6 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (WorldRenderer$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumType[this.vertexFormatElement.getType().ordinal()]) {
         case 1:
            this.byteBuffer.putFloat(var6, var1 / 255.0F);
            this.byteBuffer.putFloat(var6 + 4, var2 / 255.0F);
            this.byteBuffer.putFloat(var6 + 8, var3 / 255.0F);
            this.byteBuffer.putFloat(var6 + 12, var4 / 255.0F);
            break;
         case 2:
         case 3:
            this.byteBuffer.putFloat(var6, var1);
            this.byteBuffer.putFloat(var6 + 4, var2);
            this.byteBuffer.putFloat(var6 + 8, var3);
            this.byteBuffer.putFloat(var6 + 12, var4);
            break;
         case 4:
         case 5:
            this.byteBuffer.putShort(var6, (short)var1);
            this.byteBuffer.putShort(var6 + 2, (short)var2);
            this.byteBuffer.putShort(var6 + 4, (short)var3);
            this.byteBuffer.putShort(var6 + 6, (short)var4);
            break;
         case 6:
         case 7:
            if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
               this.byteBuffer.put(var6, (byte)var1);
               this.byteBuffer.put(var6 + 1, (byte)var2);
               this.byteBuffer.put(var6 + 2, (byte)var3);
               this.byteBuffer.put(var6 + 3, (byte)var4);
            } else {
               this.byteBuffer.put(var6, (byte)var4);
               this.byteBuffer.put(var6 + 1, (byte)var3);
               this.byteBuffer.put(var6 + 2, (byte)var2);
               this.byteBuffer.put(var6 + 3, (byte)var1);
            }
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public void addVertexData(int[] var1) {
      if (Config.isShaders()) {
         SVertexBuilder.fillEntityDataArray(this, var1);
      }

      this.growBuffer(var1.length);
      this.rawIntBuffer.position(this.getBufferSize());
      this.rawIntBuffer.put(var1);
      this.vertexCount = this.vertexCount + var1.length / this.vertexFormat.getIntegerSize();
      if (Config.isShaders()) {
         SVertexBuilder.processWorldRenderer_6(this);
      }
   }

   public void w() {
      this.vertexCount++;
      this.growBuffer(this.vertexFormat.getIntegerSize());
      this.vertexFormatIndex = 0;
      this.vertexFormatElement = this.vertexFormat.getElement(this.vertexFormatIndex);
      if (Config.isShaders()) {
         SVertexBuilder.processWorldRenderer_5(this);
      }
   }

   public WorldRenderer pos(double var1, double var3, double var5) {
      if (Config.isShaders()) {
         SVertexBuilder.processWorldRenderer_4(this);
      }

      int var8 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (WorldRenderer$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumType[this.vertexFormatElement.getType().ordinal()]) {
         case 1:
            this.byteBuffer.putFloat(var8, (float)(var1 + this.xOffset));
            this.byteBuffer.putFloat(var8 + 4, (float)(var3 + this.yOffset));
            this.byteBuffer.putFloat(var8 + 8, (float)(var5 + this.zOffset));
            break;
         case 2:
         case 3:
            this.byteBuffer.putInt(var8, Float.floatToRawIntBits((float)(var1 + this.xOffset)));
            this.byteBuffer.putInt(var8 + 4, Float.floatToRawIntBits((float)(var3 + this.yOffset)));
            this.byteBuffer.putInt(var8 + 8, Float.floatToRawIntBits((float)(var5 + this.zOffset)));
            break;
         case 4:
         case 5:
            this.byteBuffer.putShort(var8, (short)(var1 + this.xOffset));
            this.byteBuffer.putShort(var8 + 2, (short)(var3 + this.yOffset));
            this.byteBuffer.putShort(var8 + 4, (short)(var5 + this.zOffset));
            break;
         case 6:
         case 7:
            this.byteBuffer.put(var8, (byte)(var1 + this.xOffset));
            this.byteBuffer.put(var8 + 1, (byte)(var3 + this.yOffset));
            this.byteBuffer.put(var8 + 2, (byte)(var5 + this.zOffset));
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public void putNormal(float var1, float var2, float var3) {
      int var4 = (byte)(var1 * 127.0F) & 255;
      int var5 = (byte)(var2 * 127.0F) & 255;
      int var6 = (byte)(var3 * 127.0F) & 255;
      int var7 = var4 | var5 << 8 | var6 << 16;
      int var8 = this.vertexFormat.getNextOffset() >> 2;
      int var9 = (this.vertexCount - 4) * var8 + this.vertexFormat.getNormalOffset() / 4;
      this.rawIntBuffer.put(var9, var7);
      this.rawIntBuffer.put(var9 + var8, var7);
      this.rawIntBuffer.put(var9 + var8 * 2, var7);
      this.rawIntBuffer.put(var9 + var8 * 3, var7);
   }

   public void nextVertexFormatIndex() {
      this.vertexFormatIndex++;
      this.vertexFormatIndex = this.vertexFormatIndex % this.vertexFormat.getElementCount();
      this.vertexFormatElement = this.vertexFormat.getElement(this.vertexFormatIndex);
      if (this.vertexFormatElement.getUsage() == VertexFormatElement$EnumUsage.PADDING) {
         this.nextVertexFormatIndex();
      }
   }

   public WorldRenderer normal(float var1, float var2, float var3) {
      int var5 = this.vertexCount * this.vertexFormat.getNextOffset() + this.vertexFormat.getOffset(this.vertexFormatIndex);
      switch (WorldRenderer$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumType[this.vertexFormatElement.getType().ordinal()]) {
         case 1:
            this.byteBuffer.putFloat(var5, var1);
            this.byteBuffer.putFloat(var5 + 4, var2);
            this.byteBuffer.putFloat(var5 + 8, var3);
            break;
         case 2:
         case 3:
            this.byteBuffer.putInt(var5, (int)var1);
            this.byteBuffer.putInt(var5 + 4, (int)var2);
            this.byteBuffer.putInt(var5 + 8, (int)var3);
            break;
         case 4:
         case 5:
            this.byteBuffer.putShort(var5, (short)((int)(var1 * 32767.0F) & 65535));
            this.byteBuffer.putShort(var5 + 2, (short)((int)(var2 * 32767.0F) & 65535));
            this.byteBuffer.putShort(var5 + 4, (short)((int)(var3 * 32767.0F) & 65535));
            break;
         case 6:
         case 7:
            this.byteBuffer.put(var5, (byte)((int)(var1 * 127.0F) & 0xFF));
            this.byteBuffer.put(var5 + 1, (byte)((int)(var2 * 127.0F) & 0xFF));
            this.byteBuffer.put(var5 + 2, (byte)((int)(var3 * 127.0F) & 0xFF));
      }

      this.nextVertexFormatIndex();
      return this;
   }

   public void setTranslation(double var1, double var3, double var5) {
      this.xOffset = var1;
      this.yOffset = var3;
      this.zOffset = var5;
   }

   public void finishDrawing() {
      if (!this.isDrawing) {
         throw new IllegalStateException("Not building!");
      }

      this.isDrawing = false;
      this.byteBuffer.position(0);
      this.byteBuffer.limit(this.getBufferSize() * 4);
   }

   public ByteBuffer h() {
      return this.e ? this.z : this.byteBuffer;
   }

   public VertexFormat getVertexFormat() {
      return this.vertexFormat;
   }

   public int g() {
      return this.e ? this.vertexCount / 4 * 6 : this.vertexCount;
   }

   public int getDrawMode() {
      return this.e ? 4 : this.drawMode;
   }

   public void putColor4(int var1) {
      for (int var3 = 0; var3 < 4; var3++) {
         this.putColor(var1, var3 + 1);
      }
   }

   public void putColorRGB_F4(float var1, float var2, float var3) {
      for (int var5 = 0; var5 < 4; var5++) {
         this.putColorRGB_F(var1, var2, var3, var5 + 1);
      }
   }

   public void R(TextureAtlasSprite var1) {
      if (this.J != null && var1 != null && var1.getAnimationIndex() >= 0) {
         this.J.set(var1.getAnimationIndex());
      }

      if (this.a != null) {
         int var2 = this.vertexCount / 4;
         this.a[var2 - 1] = var1;
      }
   }

   public void L(TextureAtlasSprite var1) {
      if (this.J != null && var1 != null && var1.getAnimationIndex() >= 0) {
         this.J.set(var1.getAnimationIndex());
      }

      if (this.a != null) {
         this.M = var1;
      }
   }

   public boolean I() {
      return this.a != null;
   }

   public void t() {
      if (this.a != null) {
         int var2 = Config.getMinecraft().getTextureMapBlocks().getSpriteIndexCount();
         if (this.A.length <= var2) {
            this.A = new boolean[var2 + 1];
         }

         Arrays.fill(this.A, false);
         int var3 = 0;
         int var4 = -1;
         int var5 = this.vertexCount / 4;

         for (int var6 = 0; var6 < var5; var6++) {
            TextureAtlasSprite var7 = this.a[var6];
            if (var7 != null) {
               int var8 = var7.getIndexInMap();
               if (!this.A[var8]) {
                  if (var7 == CustomTextureManager.textureAtlasSprite_3) {
                     if (var4 < 0) {
                        var4 = var6;
                     }
                  } else {
                     var6 = this.b(var7, var6) - 1;
                     var3++;
                     if (this.c != EnumWorldBlockLayer.TRANSLUCENT) {
                        this.A[var8] = true;
                     }
                  }
               }
            }
         }

         if (var4 >= 0) {
            this.b(CustomTextureManager.textureAtlasSprite_3, var4);
            var3++;
         }

         if (var3 > 0) {
         }
      }
   }

   public int b(TextureAtlasSprite var1, int var2) {
      GL11.glBindTexture(3553, var1.y);
      int var4 = -1;
      int var5 = -1;
      int var6 = this.vertexCount / 4;

      for (int var7 = var2; var7 < var6; var7++) {
         TextureAtlasSprite var8 = this.a[var7];
         if (var8 == var1) {
            if (var5 < 0) {
               var5 = var7;
            }
         } else if (var5 >= 0) {
            this.u(var5, var7);
            if (this.c == EnumWorldBlockLayer.TRANSLUCENT) {
               return var7;
            }

            var5 = -1;
            if (var4 < 0) {
               var4 = var7;
            }
         }
      }

      if (var5 >= 0) {
         this.u(var5, var6);
      }

      if (var4 < 0) {
         var4 = var6;
      }

      return var4;
   }

   public void u(int var1, int var2) {
      int var3 = var2 - var1;
      if (var3 > 0) {
         int var4 = var1 * 4;
         int var5 = var3 * 4;
         GL11.glDrawArrays(this.drawMode, var4, var5);
      }
   }

   public void t(EnumWorldBlockLayer var1) {
      this.c = var1;
      if (var1 == null) {
         if (this.a != null) {
            this.t = this.a;
         }

         this.a = null;
         this.M = null;
      }
   }

   public int I2() {
      return this.rawIntBuffer.capacity() * 4 / (this.vertexFormat.getIntegerSize() * 4);
   }

   public BlockRenderContext M(IBlockState var1, BlockPos var2) {
      if (this.G == null) {
         this.G = new BlockRenderContext(var1, var2);
         return this.G;
      } else {
         this.G.reset(var1, var2);
         return this.G;
      }
   }

   public boolean isColorDisabled() {
      return this.isDrawing;
   }

   public double D() {
      return this.xOffset;
   }

   public double V() {
      return this.yOffset;
   }

   public double p() {
      return this.zOffset;
   }

   public EnumWorldBlockLayer f() {
      return this.c;
   }

   public void j(float var1, float var2, float var3, float var4, int var5) {
      int var7 = this.getColorIndex(var5);
      int var8 = -1;
      if (!this.noColor) {
         var8 = this.rawIntBuffer.get(var7);
         if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            int var9 = (int)((var8 & 0xFF) * var1);
            int var10 = (int)((var8 >> 8 & 0xFF) * var2);
            int var11 = (int)((var8 >> 16 & 0xFF) * var3);
            int var12 = (int)((var8 >> 24 & 0xFF) * var4);
            var8 = var12 << 24 | var11 << 16 | var10 << 8 | var9;
         } else {
            int var14 = (int)((var8 >> 24 & 0xFF) * var1);
            int var15 = (int)((var8 >> 16 & 0xFF) * var2);
            int var16 = (int)((var8 >> 8 & 0xFF) * var3);
            int var17 = (int)((var8 & 0xFF) * var4);
            var8 = var14 << 24 | var15 << 16 | var16 << 8 | var17;
         }
      }

      this.rawIntBuffer.put(var7, var8);
   }

   public void a() {
      if (this.drawMode == 7) {
         if (this.z == null) {
            this.z = GLAllocation.createDirectByteBuffer(this.byteBuffer.capacity() * 2);
         }

         if (this.z.capacity() < this.byteBuffer.capacity() * 2) {
            this.z = GLAllocation.createDirectByteBuffer(this.byteBuffer.capacity() * 2);
         }

         int var2 = this.vertexFormat.getNextOffset();
         int var3 = this.byteBuffer.limit();
         this.byteBuffer.rewind();
         this.z.clear();

         for (byte var4 = 0; var4 < this.vertexCount; var4 += 4) {
            this.byteBuffer.limit((var4 + 3) * var2);
            this.byteBuffer.position(var4 * var2);
            this.z.put(this.byteBuffer);
            this.byteBuffer.limit((var4 + 1) * var2);
            this.byteBuffer.position(var4 * var2);
            this.z.put(this.byteBuffer);
            this.byteBuffer.limit((var4 + 2 + 2) * var2);
            this.byteBuffer.position((var4 + 2) * var2);
            this.z.put(this.byteBuffer);
         }

         this.byteBuffer.limit(var3);
         this.byteBuffer.rewind();
         this.z.flip();
         this.e = true;
      }
   }

   public boolean M() {
      return this.noColor;
   }
}
