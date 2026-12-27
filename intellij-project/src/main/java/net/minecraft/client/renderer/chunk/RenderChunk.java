package net.minecraft.client.renderer.chunk;

import client.minecraft.BlockRenderContext;
import client.minecraft.CachedBlockPos;
import client.minecraft.CullingBox;
import client.minecraft.CustomBlockLayers;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import client.minecraft.SVertexBuilder;
import client.module.Module;
import client.util.BlockRegionCache;
import com.google.common.collect.Sets;
import exhibition.Client;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.render.Xray;
import java.nio.FloatBuffer;
import java.util.BitSet;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RegionRenderCache;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderGlobal$ContainerLocalRenderInformation;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class RenderChunk {
   public final World world;
   public final RenderGlobal renderGlobal;
   public static int renderChunksUpdated;
   public BlockPos position;
   public CompiledChunk compiledChunk;
   public final ReentrantLock lockCompileTask;
   public final ReentrantLock lockCompiledChunk;
   public ChunkCompileTaskGenerator compileTask;
   public final Set setTileEntities;
   public final int F;
   public final FloatBuffer modelviewMatrix;
   public final VertexBuffer[] vertexBuffers;
   public AxisAlignedBB boundingBox;
   public int frameIndex;
   public boolean needsUpdate;
   public EnumMap mapEnumFacing;
   public BlockPos[] P;
   public static final EnumWorldBlockLayer[] u = EnumWorldBlockLayer.values();
   public final EnumWorldBlockLayer[] R;
   public final boolean q;
   public final boolean H;
   public boolean p;
   public int a;
   public int s;
   public final RenderChunk[] G;
   public boolean J;
   public Chunk N;
   public RenderChunk[] v;
   public RenderChunk[] S;
   public boolean t;
   public RenderGlobal$ContainerLocalRenderInformation n;
   public CullingBox T;

   public RenderChunk(World var1, RenderGlobal var2, BlockPos var3, int var4) {
      this.compiledChunk = CompiledChunk.DUMMY;
      this.lockCompileTask = new ReentrantLock();
      this.lockCompiledChunk = new ReentrantLock();
      this.compileTask = null;
      this.setTileEntities = Sets.newHashSet();
      this.modelviewMatrix = GLAllocation.createDirectFloatBuffer(16);
      this.vertexBuffers = new VertexBuffer[EnumWorldBlockLayer.values().length];
      this.frameIndex = -1;
      this.needsUpdate = true;
      this.mapEnumFacing = null;
      this.P = new BlockPos[EnumFacing.VALUES.length];
      this.R = new EnumWorldBlockLayer[1];
      this.q = Config.hasMipmaps();
      this.H = !Reflector.reflectorClass.exists();
      this.p = false;
      this.G = new RenderChunk[6];
      this.J = false;
      this.v = new RenderChunk[EnumFacing.VALUES.length];
      this.S = new RenderChunk[EnumFacing.VALUES.length];
      this.t = false;
      this.n = new RenderGlobal$ContainerLocalRenderInformation(this, (EnumFacing)null, 0);
      this.world = var1;
      this.renderGlobal = var2;
      this.F = var4;
      if (!var3.equals(this.getPosition())) {
         this.setPosition(var3);
      }

      if (OpenGlHelper.useVbo()) {
         for(int var6 = 0; var6 < EnumWorldBlockLayer.values().length; ++var6) {
            this.vertexBuffers[var6] = new VertexBuffer(DefaultVertexFormats.BLOCK);
         }
      }

   }

   public boolean setFrameIndex(int var1) {
      if (this.frameIndex == var1) {
         return false;
      } else {
         this.frameIndex = var1;
         return true;
      }
   }

   public VertexBuffer getVertexBufferByLayer(int var1) {
      return this.vertexBuffers[var1];
   }

   public void setPosition(BlockPos var1) {
      this.stopCompileTask();
      this.position = var1;
      byte var3 = 8;
      this.a = var1.getX() >> var3 << var3;
      this.s = var1.getZ() >> var3 << var3;
      this.boundingBox = new AxisAlignedBB(var1, var1.add(16, 16, 16));
      this.initModelviewMatrix();

      for(int var4 = 0; var4 < this.P.length; ++var4) {
         this.P[var4] = null;
      }

      this.J = false;
      this.t = false;

      for(int var6 = 0; var6 < this.v.length; ++var6) {
         RenderChunk var5 = this.v[var6];
         if (var5 != null) {
            var5.t = false;
         }
      }

      this.N = null;
      this.T = null;
   }

   public void resortTransparency(float var1, float var2, float var3, ChunkCompileTaskGenerator var4) {
      CompiledChunk var5 = var4.getCompiledChunk();
      if (var5.getState() != null && !var5.isLayerEmpty(EnumWorldBlockLayer.TRANSLUCENT)) {
         WorldRenderer var6 = var4.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT);
         this.I(var6, this.position);
         var6.setVertexState(var5.getState());
         this.postRenderBlocks(EnumWorldBlockLayer.TRANSLUCENT, var1, var2, var3, var6, var5);
      }

   }

   public void rebuildChunk(float var1, float var2, float var3, ChunkCompileTaskGenerator var4) {
      CompiledChunk var6 = new CompiledChunk();
      boolean var7 = true;
      BlockPos var8 = new BlockPos(this.position);
      BlockPos var9 = var8.add(15, 15, 15);
      var4.getLock().lock();

      try {
         if (var4.getStatus() != ChunkCompileTaskGenerator$Status.COMPILING) {
            return;
         }

         var4.setCompiledChunk(var6);
      } finally {
         var4.getLock().unlock();
      }

      VisGraph var10 = new VisGraph();
      HashSet var11 = Sets.newHashSet();
      if (!this.Z(var8)) {
         ++renderChunksUpdated;
         BlockRegionCache var12 = this.S(var8);
         var12.resetCache();
         boolean[] var13 = new boolean[u.length];
         BlockRendererDispatcher var14 = Minecraft.getMinecraft().getBlockRendererDispatcher();
         boolean var15 = Reflector.reflectorMethod_22.exists();
         boolean var16 = Reflector.reflectorMethod_72.exists();
         Iterator var17 = CachedBlockPos.computeIterable(var8, var9).iterator();
         if (var17.hasNext()) {
            Object var18 = var17.next();
            CachedBlockPos var19 = (CachedBlockPos)var18;
            IBlockState var20 = var12.getBlockState(var19);
            Block var21 = var20.getBlock();
            if (var21.isOpaqueCube()) {
               var10.z(var19);
            }

            if (ReflectorForge.isIBlockState(var20)) {
               TileEntity var22 = var12.getTileEntity(new BlockPos(var19));
               TileEntitySpecialRenderer var23 = TileEntityRendererDispatcher.instance.getSpecialRenderer(var22);
               if (var22 != null && var23 != null) {
                  var6.addTileEntity(var22);
                  if (var23.forceTileEntityRender()) {
                     var11.add(var22);
                  }
               }
            }

            if (var15) {
               EnumWorldBlockLayer[] var45 = u;
            }

            EnumWorldBlockLayer[] var46 = this.R;
            var46[0] = var21.getBlockLayer();
            Module var47 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
            if (var47 != null && var47.isEnabled()) {
               Aimbot var24 = (Aimbot)var47;
               if (var24.isAutoWallEnabled() && var24.isShowWallsEnabled()) {
                  Block[] var25 = new Block[]{Blocks.wooden_slab, Blocks.acacia_stairs, Blocks.oak_stairs, Blocks.planks, Blocks.double_wooden_slab, Blocks.birch_stairs, Blocks.dark_oak_stairs, Blocks.spruce_stairs, Blocks.jungle_stairs, Blocks.log, Blocks.log2};
                  int var27 = var25.length;
                  int var28 = 0;
                  if (var28 < var27) {
                     Block var29 = var25[var28];
                     if (var21 == var29) {
                        var46[0] = EnumWorldBlockLayer.TRANSLUCENT;
                     }

                     ++var28;
                  }
               }
            }

            Xray var50 = (Xray)Client.getModuleManager().getObjectForClass(Xray.class);
            if (var50.isEnabled()) {
               var46[0] = var50.matches(Block.getIdFromBlock(var21)) ? EnumWorldBlockLayer.SOLID : EnumWorldBlockLayer.TRANSLUCENT;
            }

            int var48 = 0;
            if (var48 < var46.length) {
               EnumWorldBlockLayer var51 = var46[var48];
               if (var15) {
                  boolean var53 = Reflector.invokeBoolean(var21, Reflector.reflectorMethod_22, new Object[]{var51});
                  if (!var53) {
                  }
               }

               if (var16) {
                  Reflector.invokeStatic(Reflector.reflectorMethod_72, new Object[]{var51});
               }

               var51 = this.b(var20, var51);
               int var54 = var51.ordinal();
               if (var21.getRenderType() != -1) {
                  WorldRenderer var26 = var4.getRegionRenderCacheBuilder().getWorldRendererByLayerId(var54);
                  var26.t(var51);
                  BlockRenderContext var55 = var26.M(var20, var19);
                  var55.setRegionRenderCacheBuilder(var4.getRegionRenderCacheBuilder());
                  if (!var6.isLayerStarted(var51)) {
                     var6.setLayerStarted(var51);
                     this.I(var26, var8);
                  }

                  var13[var54] |= var14.renderBlock(var20, var19, var12, var26);
                  if (var55.hasExtraLayerQuads()) {
                     this.r(var4.getRegionRenderCacheBuilder(), var6, var13);
                     var55.setHasExtraLayerQuads(false);
                  }
               }

               ++var48;
            }

            if (var16) {
               Reflector.invokeStatic(Reflector.reflectorMethod_72, new Object[]{null});
            }
         }

         EnumWorldBlockLayer[] var39 = u;
         int var40 = var39.length;
         int var41 = 0;
         if (var41 < var40) {
            EnumWorldBlockLayer var43 = var39[var41];
            if (var13[var43.ordinal()]) {
               var6.setLayerUsed(var43);
            }

            if (var6.isLayerStarted(var43)) {
               if (Config.isShaders()) {
                  SVertexBuilder.processWorldRenderer_7(var4.getRegionRenderCacheBuilder().getWorldRendererByLayer(var43));
               }

               WorldRenderer var44 = var4.getRegionRenderCacheBuilder().getWorldRendererByLayer(var43);
               this.postRenderBlocks(var43, var1, var2, var3, var44, var6);
               if (var44.J != null) {
                  var6.X(var43, (BitSet)var44.J.clone());
               }
            }

            var6.X(var43, (BitSet)null);
            ++var41;
         }

         var12.releaseCache();
      }

      var6.setVisibility(var10.computeVisibility());
      this.lockCompileTask.lock();

      try {
         HashSet var37 = Sets.newHashSet(var11);
         HashSet var38 = Sets.newHashSet(this.setTileEntities);
         var37.removeAll(this.setTileEntities);
         var38.removeAll(var11);
         this.setTileEntities.clear();
         this.setTileEntities.addAll(var11);
         this.renderGlobal.updateTileEntities(var38, var37);
      } finally {
         this.lockCompileTask.unlock();
      }

   }

   public void finishCompileTask() {
      this.lockCompileTask.lock();

      try {
         if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator$Status.DONE) {
            this.compileTask.finish();
            this.compileTask = null;
         }
      } finally {
         this.lockCompileTask.unlock();
      }

   }

   public ReentrantLock getLockCompileTask() {
      return this.lockCompileTask;
   }

   public ChunkCompileTaskGenerator makeCompileTaskChunk() {
      this.lockCompileTask.lock();

      ChunkCompileTaskGenerator var1;
      try {
         this.finishCompileTask();
         this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator$Type.REBUILD_CHUNK);
         var1 = this.compileTask;
      } finally {
         this.lockCompileTask.unlock();
      }

      return var1;
   }

   public ChunkCompileTaskGenerator makeCompileTaskTransparency() {
      this.lockCompileTask.lock();

      Object var3;
      try {
         if (this.compileTask == null || this.compileTask.getStatus() != ChunkCompileTaskGenerator$Status.PENDING) {
            if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator$Status.DONE) {
               this.compileTask.finish();
               this.compileTask = null;
            }

            this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator$Type.RESORT_TRANSPARENCY);
            this.compileTask.setCompiledChunk(this.compiledChunk);
            ChunkCompileTaskGenerator var7 = this.compileTask;
            ChunkCompileTaskGenerator var1 = var7;
            return var1;
         }

         ChunkCompileTaskGenerator var2 = null;
         var3 = var2;
      } finally {
         this.lockCompileTask.unlock();
      }

      return (ChunkCompileTaskGenerator)var3;
   }

   public void I(WorldRenderer var1, BlockPos var2) {
      var1.begin(7, DefaultVertexFormats.BLOCK);
      if (Config.isRenderRegions()) {
         byte var4 = 8;
         int var5 = var2.getX() >> var4 << var4;
         int var6 = var2.getY() >> var4 << var4;
         int var7 = var2.getZ() >> var4 << var4;
         var5 = this.a;
         var7 = this.s;
         var1.setTranslation((double)(-var5), (double)(-var6), (double)(-var7));
      } else {
         var1.setTranslation((double)(-var2.getX()), (double)(-var2.getY()), (double)(-var2.getZ()));
      }

   }

   public void postRenderBlocks(EnumWorldBlockLayer var1, float var2, float var3, float var4, WorldRenderer var5, CompiledChunk var6) {
      if (var1 == EnumWorldBlockLayer.TRANSLUCENT && !var6.isLayerEmpty(var1)) {
         var5.sortVertexData(var2, var3, var4);
         var6.setState(var5.getVertexState());
      }

      var5.finishDrawing();
   }

   public void initModelviewMatrix() {
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      float var1 = 1.000001F;
      GlStateManager.translate(-8.0F, -8.0F, -8.0F);
      GlStateManager.scale(var1, var1, var1);
      GlStateManager.translate(8.0F, 8.0F, 8.0F);
      GlStateManager.getFloat(2982, this.modelviewMatrix);
      GlStateManager.popMatrix();
   }

   public void multModelviewMatrix() {
      GlStateManager.multMatrix(this.modelviewMatrix);
   }

   public CompiledChunk getCompiledChunk() {
      return this.compiledChunk;
   }

   public void setCompiledChunk(CompiledChunk var1) {
      this.lockCompiledChunk.lock();

      try {
         this.compiledChunk = var1;
      } finally {
         this.lockCompiledChunk.unlock();
      }

   }

   public void stopCompileTask() {
      this.finishCompileTask();
      this.compiledChunk = CompiledChunk.DUMMY;
   }

   public void deleteGlResources() {
      this.stopCompileTask();

      for(int var2 = 0; var2 < EnumWorldBlockLayer.values().length; ++var2) {
         if (this.vertexBuffers[var2] != null) {
            this.vertexBuffers[var2].deleteGlBuffers();
         }
      }

   }

   public BlockPos getPosition() {
      return this.position;
   }

   public void s(boolean var1) {
      this.needsUpdate = var1;
      if (var1) {
         if (!this.d()) {
            return;
         }

         this.p = true;
      }

      this.p = false;
   }

   public boolean isNeedsUpdate() {
      return this.needsUpdate;
   }

   public BlockPos getBlockPosOffset16(EnumFacing var1) {
      return this.D(var1);
   }

   public BlockPos D(EnumFacing var1) {
      int var2 = var1.getIndex();
      BlockPos var3 = this.P[var2];
      if (var3 == null) {
         var3 = this.getPosition().offset(var1, 16);
         this.P[var2] = var3;
      }

      return var3;
   }

   public boolean d() {
      if (this.world instanceof WorldClient) {
         WorldClient var1 = (WorldClient)this.world;
         return var1.y();
      } else {
         return false;
      }
   }

   public boolean Y() {
      return this.p;
   }

   public RegionRenderCache createRegionRenderCache(World var1, BlockPos var2, BlockPos var3, int var4) {
      return new RegionRenderCache(var1, var2, var3, var4);
   }

   public EnumWorldBlockLayer b(IBlockState var1, EnumWorldBlockLayer var2) {
      if (CustomBlockLayers.hasCustomLayers()) {
         EnumWorldBlockLayer var3 = CustomBlockLayers.getEnumWorldBlockLayerForIBlockState(var1);
         if (var3 != null) {
            return var3;
         }
      }

      if (!this.H) {
         return var2;
      } else {
         if (this.q) {
            if (var2 == EnumWorldBlockLayer.CUTOUT) {
               Block var4 = var1.getBlock();
               if (var4 instanceof BlockRedstoneWire) {
                  return var2;
               }

               if (var4 instanceof BlockCactus) {
                  return var2;
               }

               return EnumWorldBlockLayer.CUTOUT_MIPPED;
            }
         } else if (var2 == EnumWorldBlockLayer.CUTOUT_MIPPED) {
            return EnumWorldBlockLayer.CUTOUT;
         }

         return var2;
      }
   }

   public void r(RegionRenderCacheBuilder var1, CompiledChunk var2, boolean[] var3) {
      this.V(EnumWorldBlockLayer.CUTOUT, var1, var2, var3);
      this.V(EnumWorldBlockLayer.CUTOUT_MIPPED, var1, var2, var3);
      this.V(EnumWorldBlockLayer.TRANSLUCENT, var1, var2, var3);
   }

   public void V(EnumWorldBlockLayer var1, RegionRenderCacheBuilder var2, CompiledChunk var3, boolean[] var4) {
      WorldRenderer var5 = var2.getWorldRendererByLayer(var1);
      if (var5.isColorDisabled()) {
         var3.setLayerStarted(var1);
         var4[var1.ordinal()] = true;
      }

   }

   public BlockRegionCache S(BlockPos var1) {
      BlockPos var2 = var1.add(-1, -1, -1);
      BlockPos var3 = var1.add(16, 16, 16);
      RegionRenderCache var4 = this.createRegionRenderCache(this.world, var2, var3, 1);
      if (Reflector.reflectorMethod_101.exists()) {
         Reflector.invokeStaticObject(Reflector.reflectorMethod_101, new Object[]{this.world, var1, var4});
      }

      BlockRegionCache var5 = new BlockRegionCache(var4, var2, var3, 1);
      return var5;
   }

   public RenderChunk d(ViewFrustum var1, EnumFacing var2) {
      if (!this.J) {
         int var4 = 0;
         if (var4 < EnumFacing.VALUES.length) {
            EnumFacing var5 = EnumFacing.VALUES[var4];
            BlockPos var6 = this.getBlockPosOffset16(var5);
            this.G[var4] = var1.getRenderChunk(var6);
            ++var4;
         }

         this.J = true;
      }

      return this.G[var2.ordinal()];
   }

   public Chunk F() {
      return this.y(this.position);
   }

   public Chunk y(BlockPos var1) {
      Chunk var2 = this.N;
      if (var2 != null && var2.isLoaded()) {
         return var2;
      } else {
         var2 = this.world.getChunkFromBlockCoords(var1);
         this.N = var2;
         return var2;
      }
   }

   public boolean j() {
      return this.Z(this.position);
   }

   public boolean Z(BlockPos var1) {
      int var2 = var1.getY();
      int var3 = var2 + 15;
      return this.y(var1).getAreLevelsEmpty(var2, var3);
   }

   public void z(EnumFacing var1, RenderChunk var2) {
      this.v[var1.ordinal()] = var2;
      this.S[var1.ordinal()] = var2;
   }

   public RenderChunk X(EnumFacing var1) {
      if (!this.t) {
         this.I();
      }

      return this.S[var1.ordinal()];
   }

   public RenderGlobal$ContainerLocalRenderInformation D() {
      return this.n;
   }

   public void I() {
      int var1 = this.getPosition().getX();
      int var2 = this.getPosition().getZ();
      int var3 = EnumFacing.NORTH.ordinal();
      int var4 = EnumFacing.SOUTH.ordinal();
      int var5 = EnumFacing.WEST.ordinal();
      int var6 = EnumFacing.EAST.ordinal();
      this.S[var3] = this.v[var3].getPosition().getZ() == var2 - 16 ? this.v[var3] : null;
      this.S[var4] = this.v[var4].getPosition().getZ() == var2 + 16 ? this.v[var4] : null;
      this.S[var5] = this.v[var5].getPosition().getX() == var1 - 16 ? this.v[var5] : null;
      this.S[var6] = this.v[var6].getPosition().getX() == var1 + 16 ? this.v[var6] : null;
      this.t = true;
   }

   public boolean s(ICamera var1, int var2) {
      return this.H().isICamera(var1, var2) ? true : var1.isBoundingBoxInFrustum(this.boundingBox);
   }

   public CullingBox H() {
      if (this.T == null) {
         BlockPos var1 = this.getPosition();
         int var2 = var1.getX();
         int var3 = var1.getY();
         int var4 = var1.getZ();
         byte var5 = 5;
         int var6 = var2 >> var5 << var5;
         int var7 = var3 >> var5 << var5;
         int var8 = var4 >> var5 << var5;
         if (var6 != var2 || var7 != var3 || var8 != var4) {
            CullingBox var9 = this.renderGlobal.getRenderChunk(new BlockPos(var6, var7, var8)).H();
            if (var9 != null && var9.minX == (double)var6 && var9.minY == (double)var7 && var9.minZ == (double)var8) {
               this.T = var9;
            }
         }

         if (this.T == null) {
            int var10 = 1 << var5;
            this.T = new CullingBox((double)var6, (double)var7, (double)var8, (double)(var6 + var10), (double)(var7 + var10), (double)(var8 + var10));
         }
      }

      return this.T;
   }

   public String toString() {
      return "pos: " + String.valueOf(this.getPosition()) + ", frameIndex: " + this.frameIndex;
   }
}
