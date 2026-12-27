package net.minecraft.client.renderer;

import client.minecraft.VboBuffer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public class ViewFrustum {
   public final RenderGlobal renderGlobal;
   public final World world;
   public int countChunksY;
   public int countChunksX;
   public int countChunksZ;
   public RenderChunk[] renderChunks;
   public Map r = new HashMap();
   public static final long a = -882979580237840368L;

   public ViewFrustum(World var1, int var2, RenderGlobal var3, IRenderChunkFactory var4) {
      this.renderGlobal = var3;
      this.world = var1;
      this.setCountChunksXYZ(var2);
      this.createRenderChunks(var4);
   }

   public void createRenderChunks(IRenderChunkFactory var1) {
      int var3 = this.countChunksX * this.countChunksY * this.countChunksZ;
      this.renderChunks = new RenderChunk[var3];
      int var4 = 0;

      for(int var5 = 0; var5 < this.countChunksX; ++var5) {
         for(int var6 = 0; var6 < this.countChunksY; ++var6) {
            for(int var7 = 0; var7 < this.countChunksZ; ++var7) {
               int var8 = (var7 * this.countChunksY + var6) * this.countChunksX + var5;
               BlockPos var9 = new BlockPos(var5 * 16, var6 * 16, var7 * 16);
               this.renderChunks[var8] = var1.makeRenderChunk(this.world, this.renderGlobal, var9, var4++);
               if (Config.isVboEnabled() && Config.isRenderRegions()) {
                  this.C(this.renderChunks[var8]);
               }
            }
         }
      }

      for(int var11 = 0; var11 < this.renderChunks.length; ++var11) {
         RenderChunk var12 = this.renderChunks[var11];

         for(int var13 = 0; var13 < EnumFacing.VALUES.length; ++var13) {
            EnumFacing var14 = EnumFacing.VALUES[var13];
            BlockPos var15 = var12.getBlockPosOffset16(var14);
            RenderChunk var10 = this.getRenderChunk(var15);
            var12.z(var14, var10);
         }
      }

   }

   public void deleteGlResources() {
      for(RenderChunk var5 : this.renderChunks) {
         var5.deleteGlResources();
      }

      this.a();
   }

   public void setCountChunksXYZ(int var1) {
      int var2 = var1 * 2 + 1;
      this.countChunksX = var2;
      this.countChunksY = (int)a;
      this.countChunksZ = var2;
   }

   public void updateChunkPositions(double var1, double var3) {
      int var6 = MathHelper.floorDouble(var1) - 8;
      int var7 = MathHelper.floorDouble(var3) - 8;
      int var8 = this.countChunksX * 16;

      for(int var9 = 0; var9 < this.countChunksX; ++var9) {
         int var10 = this.b(var6, var8, var9);

         for(int var11 = 0; var11 < this.countChunksZ; ++var11) {
            int var12 = this.b(var7, var8, var11);

            for(int var13 = 0; var13 < this.countChunksY; ++var13) {
               int var14 = var13 * 16;
               RenderChunk var15 = this.renderChunks[(var11 * this.countChunksY + var13) * this.countChunksX + var9];
               BlockPos var16 = var15.getPosition();
               if (var16.getX() != var10 || var16.getY() != var14 || var16.getZ() != var12) {
                  BlockPos var17 = new BlockPos(var10, var14, var12);
                  if (!var17.equals(var15.getPosition())) {
                     var15.setPosition(var17);
                  }
               }
            }
         }
      }

   }

   public int b(int var1, int var2, int var3) {
      int var4 = var3 * 16;
      int var5 = var4 - var1 + var2 / 2;
      if (var5 < 0) {
         var5 -= var2 - 1;
      }

      return var4 - var5 / var2 * var2;
   }

   public void markBlocksForUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
      int var8 = MathHelper.bucketInt(var1, 16);
      int var9 = MathHelper.bucketInt(var2, 16);
      int var10 = MathHelper.bucketInt(var3, 16);
      int var11 = MathHelper.bucketInt(var4, 16);
      int var12 = MathHelper.bucketInt(var5, 16);
      int var13 = MathHelper.bucketInt(var6, 16);

      for(int var14 = var8; var14 <= var11; ++var14) {
         int var15 = var14 % this.countChunksX;
         if (var15 < 0) {
            var15 += this.countChunksX;
         }

         for(int var16 = var9; var16 <= var12; ++var16) {
            int var17 = var16 % this.countChunksY;
            if (var17 < 0) {
               var17 += this.countChunksY;
            }

            for(int var18 = var10; var18 <= var13; ++var18) {
               int var19 = var18 % this.countChunksZ;
               if (var19 < 0) {
                  var19 += this.countChunksZ;
               }

               int var20 = (var19 * this.countChunksY + var17) * this.countChunksX + var15;
               RenderChunk var21 = this.renderChunks[var20];
               var21.s(true);
            }
         }
      }

   }

   public RenderChunk getRenderChunk(BlockPos var1) {
      int var2 = var1.getX() >> 4;
      int var3 = var1.getY() >> 4;
      int var4 = var1.getZ() >> 4;
      if (var3 >= 0 && var3 < this.countChunksY) {
         var2 %= this.countChunksX;
         if (var2 < 0) {
            var2 += this.countChunksX;
         }

         var4 %= this.countChunksZ;
         if (var4 < 0) {
            var4 += this.countChunksZ;
         }

         int var5 = (var4 * this.countChunksY + var3) * this.countChunksX + var2;
         return this.renderChunks[var5];
      } else {
         return null;
      }
   }

   public void C(RenderChunk var1) {
      BlockPos var3 = var1.getPosition();
      int var4 = var3.getX() >> 8 << 8;
      int var5 = var3.getZ() >> 8 << 8;
      ChunkCoordIntPair var6 = new ChunkCoordIntPair(var4, var5);
      EnumWorldBlockLayer[] var7 = RenderChunk.u;
      VboBuffer[] var8 = (VboBuffer[])this.r.get(var6);
      if (var8 == null) {
         var8 = new VboBuffer[var7.length];

         for(int var9 = 0; var9 < var7.length; ++var9) {
            var8[var9] = new VboBuffer(var7[var9]);
         }

         this.r.put(var6, var8);
      }

      for(int var11 = 0; var11 < var7.length; ++var11) {
         VboBuffer var10 = var8[var11];
         if (var10 != null) {
            var1.getVertexBufferByLayer(var11).o(var10);
         }
      }

   }

   public void a() {
      for(ChunkCoordIntPair var3 : client.util.DecompilerRuntime.<ChunkCoordIntPair>asIterable(this.r.keySet())) {
         VboBuffer[] var4 = (VboBuffer[])this.r.get(var3);

         for(int var5 = 0; var5 < var4.length; ++var5) {
            VboBuffer var6 = var4[var5];
            if (var6 != null) {
               var6.deleteBuffer();
            }

            var4[var5] = null;
         }
      }

      this.r.clear();
   }
}
