package net.minecraft.client.renderer;

import client.gui.GuiShaderOptions;
import client.gui.component.FrameTimeGraph;
import client.minecraft.BlockRenderContext;
import client.minecraft.CustomColors;
import client.minecraft.CustomSky;
import client.minecraft.DynamicLights;
import client.minecraft.RandomEntities;
import client.minecraft.Reflector;
import client.minecraft.RenderBitsets;
import client.minecraft.Shaders;
import client.minecraft.ShadersRender;
import client.minecraft.optifine.ChunkBrightness;
import client.minecraft.optifine.RenderChunkIterator;
import client.util.ChunkUtil;
import client.util.DisplayListCache;
import client.util.EntityLightCalculator;
import client.util.EntityVisibilityUtil;
import client.util.ModelLoader;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import exhibition.Client;
import exhibition.module.impl.render.Chams;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Block$EnumOffsetType;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.ListChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.VboChunkFactory;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumType;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemRecord;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Matrix4f;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.Vector3d;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class RenderGlobal implements IWorldAccess, IResourceManagerReloadListener {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
   public static final ResourceLocation locationSunPng = new ResourceLocation("textures/environment/sun.png");
   public static final ResourceLocation locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
   public static final ResourceLocation locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
   public static final ResourceLocation locationForcefieldPng = new ResourceLocation("textures/misc/forcefield.png");
   public final Minecraft mc;
   public final TextureManager renderEngine;
   public final RenderManager renderManager;
   public WorldClient theWorld;
   public Set chunksToUpdate = Sets.newLinkedHashSet();
   public List renderInfos = Lists.newArrayListWithCapacity(69696);
   public final Set setTileEntities = Sets.newHashSet();
   public ViewFrustum viewFrustum;
   public int starGLCallList = -1;
   public int glSkyList = -1;
   public int glSkyList2 = -1;
   public VertexFormat vertexBufferFormat;
   public VertexBuffer starVBO;
   public VertexBuffer skyVBO;
   public VertexBuffer sky2VBO;
   public int cloudTickCounter;
   public final Map damagedBlocks = Maps.newHashMap();
   public final Map mapSoundPositions = Maps.newHashMap();
   public final TextureAtlasSprite[] destroyBlockIcons = new TextureAtlasSprite[10];
   public Framebuffer entityOutlineFramebuffer;
   public ShaderGroup entityOutlineShader;
   public double frustumUpdatePosX = Double.MIN_VALUE;
   public double frustumUpdatePosY = Double.MIN_VALUE;
   public double frustumUpdatePosZ = Double.MIN_VALUE;
   public int lastEntityChunkX = Integer.MIN_VALUE;
   public int lastEntityChunkY = Integer.MIN_VALUE;
   public int b = Integer.MIN_VALUE;
   public double lastViewEntityX = Double.MIN_VALUE;
   public double lastViewEntityY = Double.MIN_VALUE;
   public double lastViewEntityZ = Double.MIN_VALUE;
   public double lastViewEntityPitch = Double.MIN_VALUE;
   public double lastViewEntityYaw = Double.MIN_VALUE;
   public final ChunkRenderDispatcher renderDispatcher = new ChunkRenderDispatcher();
   public ChunkRenderContainer renderContainer;
   public int renderDistanceChunks = -1;
   public int entityRenderDelay = 2;
   public int countEntitiesTotal;
   public int countEntitiesRendered;
   public int countEntitiesHidden;
   public boolean needsFrustumUpdate = false;
   public ClippingHelper debugFixedClippingHelper;
   public final Vector4f[] debugTerrainMatrix = new Vector4f[8];
   public final Vector3d debugTerrainFrustumPosition = new Vector3d();
   public boolean vboEnabled = false;
   IRenderChunkFactory renderChunkFactory;
   public double prevRenderSortX;
   public double prevRenderSortY;
   public double prevRenderSortZ;
   public boolean displayListEntitiesDirty = true;
   public DisplayListCache x;
   public Entity renderedEntity;
   public Set chunksToUpdateTransparency = new LinkedHashSet();
   public Set chunksToUpdateLate = new LinkedHashSet();
   public Deque renderQueue = new ArrayDeque();
   public List renderInfosEntities = new ArrayList(1024);
   public List renderInfosTileEntities = new ArrayList(1024);
   public List renderInfosNormal = new ArrayList(1024);
   public List renderInfosEntitiesNormal = new ArrayList(1024);
   public List renderInfosTileEntitiesNormal = new ArrayList(1024);
   public List renderInfosShaders = new ArrayList(1024);
   public List renderInfosEntitiesShaders = new ArrayList(1024);
   public List renderInfosTileEntitiesShaders = new ArrayList(1024);
   public int renderDistanceBlocks = 0;
   public int renderDistanceBlocksSq = 0;
   public static final Set n3 = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(EnumFacing.VALUES)));
   public int countTileEntitiesRendered;
   public IChunkProvider chunkProvider = null;
   public LongHashMap chunkProviderMap = null;
   public int lastLoadedChunkCount = 0;
   public BlockRenderContext blockRenderContext = new BlockRenderContext(Blocks.air.getDefaultState(), new BlockPos(0, 0, 0));
   public boolean renderingBlockDamage = false;
   public boolean n4 = false;
   public boolean reloadRenderersPending = false;
   public static int renderEntitiesDepth = 0;

   public RenderGlobal(Minecraft var1) {
      this.x = new DisplayListCache(var1);
      this.mc = var1;
      this.renderManager = var1.getRenderManager();
      this.renderEngine = var1.getTextureManager();
      this.renderEngine.bindTexture(locationForcefieldPng);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GlStateManager.bindTexture(0);
      this.updateDestroyBlockIcons();
      this.vboEnabled = OpenGlHelper.useVbo();
      if (this.vboEnabled) {
         this.renderContainer = new VboRenderList();
         this.renderChunkFactory = new VboChunkFactory();
      } else {
         this.renderContainer = new RenderList();
         this.renderChunkFactory = new ListChunkFactory();
      }

      this.vertexBufferFormat = new VertexFormat();
      this.vertexBufferFormat.addElement(new VertexFormatElement(0, VertexFormatElement$EnumType.FLOAT, VertexFormatElement$EnumUsage.POSITION, 3));
      this.generateStars();
      this.generateSky();
      this.generateSky2();
   }

   @Override
   public void onResourceManagerReload(IResourceManager var1) {
      this.updateDestroyBlockIcons();
   }

   public void updateDestroyBlockIcons() {
      TextureMap var2 = this.mc.getTextureMapBlocks();

      for (int var3 = 0; var3 < this.destroyBlockIcons.length; var3++) {
         this.destroyBlockIcons[var3] = var2.getAtlasSprite("minecraft:blocks/destroy_stage_" + var3);
      }
   }

   public void makeEntityOutlineShader() {
      if (OpenGlHelper.shadersSupported) {
         if (ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
            ShaderLinkHelper.setNewStaticShaderLinkHelper();
         }

         ResourceLocation var2 = new ResourceLocation("shaders/post/entity_outline.json");

         try {
            this.entityOutlineShader = new ShaderGroup(this.mc.getTextureManager(), this.mc.getResourceManager(), this.mc.getFramebuffer(), var2);
            this.entityOutlineShader.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
            this.entityOutlineFramebuffer = this.entityOutlineShader.getFramebufferRaw("final");
         } catch (IOException var4) {
            logger.warn("Failed to load shader: " + var2, var4);
            this.entityOutlineShader = null;
            this.entityOutlineFramebuffer = null;
         } catch (JsonSyntaxException var5) {
            logger.warn("Failed to load shader: " + var2, var5);
            this.entityOutlineShader = null;
            this.entityOutlineFramebuffer = null;
         }
      } else {
         this.entityOutlineShader = null;
         this.entityOutlineFramebuffer = null;
      }
   }

   public void renderEntityOutlineFramebuffer() {
      if (this.isRenderEntityOutlines()) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         this.entityOutlineFramebuffer.framebufferRenderExt(this.mc.displayWidth, this.mc.displayHeight, false);
         GlStateManager.disableBlend();
      }
   }

   public boolean isRenderEntityOutlines() {
      return !Config.isFastRender() && !Config.isShaders() && !Config.hasFsaa()
         ? this.entityOutlineFramebuffer != null
            && this.entityOutlineShader != null
            && this.mc.thePlayer != null
            && (
               this.mc.thePlayer.isSpectator() && this.mc.gameSettings.keyBindSpectatorOutlines.isKeyDown()
                  || ((Chams)Client.getModuleManager().getObjectForClass(Chams.class)).isOutlineEnabled()
            )
         : false;
   }

   public void generateSky2() {
      Tessellator var2 = Tessellator.getInstance();
      WorldRenderer var3 = var2.getWorldRenderer();
      if (this.sky2VBO != null) {
         this.sky2VBO.deleteGlBuffers();
      }

      if (this.glSkyList2 >= 0) {
         GLAllocation.deleteDisplayLists(this.glSkyList2);
         this.glSkyList2 = -1;
      }

      if (this.vboEnabled) {
         this.sky2VBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderSky(var3, -16.0F, true);
         var3.finishDrawing();
         var3.reset();
         this.sky2VBO.bufferData(var3.h());
      } else {
         this.glSkyList2 = GLAllocation.generateDisplayLists(1);
         GL11.glNewList(this.glSkyList2, 4864);
         this.renderSky(var3, -16.0F, true);
         var2.draw();
         GL11.glEndList();
      }
   }

   public void generateSky() {
      Tessellator var2 = Tessellator.getInstance();
      WorldRenderer var3 = var2.getWorldRenderer();
      if (this.skyVBO != null) {
         this.skyVBO.deleteGlBuffers();
      }

      if (this.glSkyList >= 0) {
         GLAllocation.deleteDisplayLists(this.glSkyList);
         this.glSkyList = -1;
      }

      if (this.vboEnabled) {
         this.skyVBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderSky(var3, 16.0F, false);
         var3.finishDrawing();
         var3.reset();
         this.skyVBO.bufferData(var3.h());
      } else {
         this.glSkyList = GLAllocation.generateDisplayLists(1);
         GL11.glNewList(this.glSkyList, 4864);
         this.renderSky(var3, 16.0F, false);
         var2.draw();
         GL11.glEndList();
      }
   }

   public void renderSky(WorldRenderer var1, float var2, boolean var3) {
      byte var5 = 64;
      byte var6 = 6;
      var1.begin(7, DefaultVertexFormats.POSITION);
      int var7 = (this.renderDistanceBlocks / 64 + 1) * 64 + 64;

      for (int var8 = -var7; var8 <= var7; var8 += 64) {
         for (int var9 = -var7; var9 <= var7; var9 += 64) {
            float var10 = var8;
            float var11 = var8 + 64;
            if (var3) {
               var11 = var8;
               var10 = var8 + 64;
            }

            var1.pos(var10, var2, var9).w();
            var1.pos(var11, var2, var9).w();
            var1.pos(var11, var2, var9 + 64).w();
            var1.pos(var10, var2, var9 + 64).w();
         }
      }
   }

   public void generateStars() {
      Tessellator var2 = Tessellator.getInstance();
      WorldRenderer var3 = var2.getWorldRenderer();
      if (this.starVBO != null) {
         this.starVBO.deleteGlBuffers();
      }

      if (this.starGLCallList >= 0) {
         GLAllocation.deleteDisplayLists(this.starGLCallList);
         this.starGLCallList = -1;
      }

      if (this.vboEnabled) {
         this.starVBO = new VertexBuffer(this.vertexBufferFormat);
         this.renderStars(var3);
         var3.finishDrawing();
         var3.reset();
         this.starVBO.bufferData(var3.h());
      } else {
         this.starGLCallList = GLAllocation.generateDisplayLists(1);
         GlStateManager.pushMatrix();
         GL11.glNewList(this.starGLCallList, 4864);
         this.renderStars(var3);
         var2.draw();
         GL11.glEndList();
         GlStateManager.popMatrix();
      }
   }

   public void renderStars(WorldRenderer var1) {
      Random var3 = new Random(10842L);
      var1.begin(7, DefaultVertexFormats.POSITION);

      for (int var4 = 0; var4 < 1500; var4++) {
         double var5 = var3.nextFloat() * 2.0F - 1.0F;
         double var7 = var3.nextFloat() * 2.0F - 1.0F;
         double var9 = var3.nextFloat() * 2.0F - 1.0F;
         double var11 = 0.15F + var3.nextFloat() * 0.1F;
         double var13 = var5 * var5 + var7 * var7 + var9 * var9;
         if (var13 < 1.0 && var13 > 0.01) {
            var13 = 1.0 / Math.sqrt(var13);
            var5 *= var13;
            var7 *= var13;
            var9 *= var13;
            double var15 = var5 * 100.0;
            double var17 = var7 * 100.0;
            double var19 = var9 * 100.0;
            double var21 = Math.atan2(var5, var9);
            double var23 = Math.sin(var21);
            double var25 = Math.cos(var21);
            double var27 = Math.atan2(Math.sqrt(var5 * var5 + var9 * var9), var7);
            double var29 = Math.sin(var27);
            double var31 = Math.cos(var27);
            double var33 = var3.nextDouble() * Math.PI * 2.0;
            double var35 = Math.sin(var33);
            double var37 = Math.cos(var33);

            for (int var39 = 0; var39 < 4; var39++) {
               double var40 = 0.0;
               double var42 = ((var39 & 2) - 1) * var11;
               double var44 = ((var39 + 1 & 2) - 1) * var11;
               double var46 = 0.0;
               double var48 = var42 * var37 - var44 * var35;
               double var50 = var44 * var37 + var42 * var35;
               double var52 = var48 * var29 + 0.0 * var31;
               double var54 = 0.0 * var29 - var48 * var31;
               double var56 = var54 * var23 - var50 * var25;
               double var58 = var50 * var23 + var54 * var25;
               var1.pos(var15 + var56, var17 + var52, var19 + var58).w();
            }
         }
      }
   }

   public void setWorldAndLoadRenderers(WorldClient var1) {
      if (this.theWorld != null) {
         this.theWorld.removeWorldAccess(this);
      }

      this.frustumUpdatePosX = Double.MIN_VALUE;
      this.frustumUpdatePosY = Double.MIN_VALUE;
      this.frustumUpdatePosZ = Double.MIN_VALUE;
      this.lastEntityChunkX = Integer.MIN_VALUE;
      this.lastEntityChunkY = Integer.MIN_VALUE;
      this.b = Integer.MIN_VALUE;
      this.renderManager.set(var1);
      this.theWorld = var1;
      if (Config.isDynamicLights()) {
         DynamicLights.clearLightMap();
      }

      EntityLightCalculator.reset();
      this.chunkProvider = null;
      this.chunkProviderMap = null;
      this.blockRenderContext.reset((IBlockState)null, (BlockPos)null);
      Shaders.processWorld(this.theWorld);
      if (var1 != null) {
         var1.addWorldAccess(this);
         this.loadRenderers();
      } else {
         this.chunksToUpdate.clear();
         this.clearRenderInfos();
         if (this.viewFrustum != null) {
            this.viewFrustum.deleteGlResources();
         }

         this.viewFrustum = null;
      }
   }

   public void loadRenderers() {
      if (this.theWorld != null) {
         this.displayListEntitiesDirty = true;
         Blocks.leaves.setGraphicsLevel(Config.isTreesFancy());
         Blocks.leaves2.setGraphicsLevel(Config.isTreesFancy());
         BlockModelRenderer.Y();
         if (Config.isDynamicLights()) {
            DynamicLights.clearLightMap();
         }

         RenderBitsets.updateEnabled();
         this.renderDistanceChunks = this.mc.gameSettings.renderDistanceChunks;
         this.renderDistanceBlocks = this.renderDistanceChunks * 16;
         this.renderDistanceBlocksSq = this.renderDistanceBlocks * this.renderDistanceBlocks;
         boolean var2 = this.vboEnabled;
         this.vboEnabled = OpenGlHelper.useVbo();
         if (var2 && !this.vboEnabled) {
            this.renderContainer = new RenderList();
            this.renderChunkFactory = new ListChunkFactory();
         } else if (!var2 && this.vboEnabled) {
            this.renderContainer = new VboRenderList();
            this.renderChunkFactory = new VboChunkFactory();
         }

         this.generateStars();
         this.generateSky();
         this.generateSky2();
         if (this.viewFrustum != null) {
            this.viewFrustum.deleteGlResources();
         }

         this.stopChunkUpdates();
         synchronized (this.setTileEntities) {
            this.setTileEntities.clear();
         }

         this.viewFrustum = new ViewFrustum(this.theWorld, this.mc.gameSettings.renderDistanceChunks, this, this.renderChunkFactory);
         if (this.theWorld != null) {
            Entity var6 = this.mc.getRenderViewEntity();
            if (var6 != null) {
               this.viewFrustum.updateChunkPositions(var6.posX, var6.posZ);
            }
         }

         this.entityRenderDelay = 2;
      }

      if (this.mc.thePlayer == null) {
         this.reloadRenderersPending = true;
      }
   }

   public void stopChunkUpdates() {
      this.chunksToUpdate.clear();
      this.renderDispatcher.stopChunkUpdates();
   }

   public void createBindEntityOutlineFbs(int var1, int var2) {
      if (OpenGlHelper.shadersSupported && this.entityOutlineShader != null) {
         this.entityOutlineShader.createBindFramebuffers(var1, var2);
      }
   }

   public void renderEntities(Entity var1, ICamera var2, float var3) {
      int var5 = 0;
      if (Reflector.reflectorMethod_100.exists()) {
         var5 = Reflector.invokeStaticInt(Reflector.reflectorMethod_100, new Object[0]);
      }

      if (this.entityRenderDelay > 0) {
         if (var5 > 0) {
            return;
         }

         this.entityRenderDelay--;
      } else {
         double var6 = var1.prevPosX + (var1.posX - var1.prevPosX) * var3;
         double var8 = var1.prevPosY + (var1.posY - var1.prevPosY) * var3;
         double var10 = var1.prevPosZ + (var1.posZ - var1.prevPosZ) * var3;
         this.theWorld.theProfiler.startSection("prepare");
         TileEntityRendererDispatcher.instance
            .cacheActiveRenderInfo(this.theWorld, this.mc.getTextureManager(), this.mc.fontRendererObj, this.mc.getRenderViewEntity(), var3);
         this.renderManager
            .cacheActiveRenderInfo(this.theWorld, this.mc.fontRendererObj, this.mc.getRenderViewEntity(), this.mc.pointedEntity, this.mc.gameSettings, var3);
         renderEntitiesDepth++;
         if (var5 == 0) {
            this.countEntitiesTotal = 0;
            this.countEntitiesRendered = 0;
            this.countEntitiesHidden = 0;
            this.countTileEntitiesRendered = 0;
         }

         Entity var12 = this.mc.getRenderViewEntity();
         double var13 = var12.lastTickPosX + (var12.posX - var12.lastTickPosX) * var3;
         double var15 = var12.lastTickPosY + (var12.posY - var12.lastTickPosY) * var3;
         double var17 = var12.lastTickPosZ + (var12.posZ - var12.lastTickPosZ) * var3;
         TileEntityRendererDispatcher.staticPlayerX = var13;
         TileEntityRendererDispatcher.staticPlayerY = var15;
         TileEntityRendererDispatcher.staticPlayerZ = var17;
         this.renderManager.setRenderPosition(var13, var15, var17);
         this.mc.entityRenderer.enableLightmap();
         this.theWorld.theProfiler.endStartSection("global");
         List var19 = this.theWorld.getLoadedEntityList();
         if (var5 == 0) {
            this.countEntitiesTotal = var19.size();
         }

         if (Config.S1() && this.mc.entityRenderer.isStandardFog) {
            GlStateManager.disableFog();
         }

         boolean var20 = Reflector.reflectorMethod_35.exists();
         boolean var21 = Reflector.reflectorMethod_84.exists();

         for (int var22 = 0; var22 < this.theWorld.weatherEffects.size(); var22++) {
            Entity var23 = (Entity)this.theWorld.weatherEffects.get(var22);
            if (!var20 || Reflector.invokeBoolean(var23, Reflector.reflectorMethod_35, new Object[]{var5})) {
               this.countEntitiesRendered++;
               if (var23.isInRangeToRender3d(var6, var8, var10)) {
                  this.renderManager.renderEntitySimple(var23, var3);
               }
            }
         }

         if (this.isRenderEntityOutlines()) {
            GlStateManager.depthFunc(519);
            GlStateManager.disableFog();
            this.entityOutlineFramebuffer.framebufferClear();
            this.entityOutlineFramebuffer.bindFramebuffer(false);
            this.theWorld.theProfiler.endStartSection("entityOutlines");
            RenderHelper.disableStandardItemLighting();
            this.renderManager.setRenderOutlines(true);

            for (int var38 = 0; var38 < var19.size(); var38++) {
               Entity var40 = (Entity)var19.get(var38);
               boolean var24 = this.mc.getRenderViewEntity() instanceof EntityLivingBase
                  && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
               boolean var25 = var40.isInRangeToRender3d(var6, var8, var10)
                  && (var40.ignoreFrustumCheck || var2.isBoundingBoxInFrustum(var40.getEntityBoundingBox()) || var40.riddenByEntity == this.mc.thePlayer)
                  && var40 instanceof EntityPlayer;
               if ((var40 != this.mc.getRenderViewEntity() || this.mc.gameSettings.thirdPersonView != 0 || var24) && var25) {
                  this.renderManager.renderEntitySimple(var40, var3);
               }
            }

            this.renderManager.setRenderOutlines(false);
            RenderHelper.enableStandardItemLighting();
            GlStateManager.depthMask(false);
            this.entityOutlineShader.loadShaderGroup(var3);
            GlStateManager.enableLighting();
            GlStateManager.depthMask(true);
            this.mc.getFramebuffer().bindFramebuffer(false);
            GlStateManager.enableFog();
            GlStateManager.enableBlend();
            GlStateManager.enableColorMaterial();
            GlStateManager.depthFunc(515);
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
         }

         this.theWorld.theProfiler.endStartSection("entities");
         boolean var39 = Config.isShaders();
         if (var39) {
            Shaders.beginEntities();
         }

         RenderItemFrame.j();
         boolean var41 = this.mc.gameSettings.fancyGraphics;
         this.mc.gameSettings.fancyGraphics = Config.isDroppedItemsFancy();
         boolean var42 = Shaders.isShadowPass && !this.mc.thePlayer.isSpectator();

         for (Object var26 : this.renderInfosEntities) {
            RenderGlobal$ContainerLocalRenderInformation var27 = (RenderGlobal$ContainerLocalRenderInformation)var26;
            Chunk var28 = var27.renderChunk.F();
            ClassInheritanceMultiMap var29 = var28.getEntityLists()[var27.renderChunk.getPosition().getY() / 16];
            if (!var29.isEmpty()) {
               for (Entity var31 : client.util.DecompilerRuntime.<Entity>asIterable(var29)) {
                  if (!var20 || Reflector.invokeBoolean(var31, Reflector.reflectorMethod_35, new Object[]{var5})) {
                     boolean var32 = this.renderManager.shouldRender(var31, var2, var6, var8, var10) || var31.riddenByEntity == this.mc.thePlayer;
                     if (var32) {
                        var32 = EntityVisibilityUtil.isEntity(var31, var2, var6, var8, var10);
                     }

                     if (var32) {
                        boolean var33 = this.mc.getRenderViewEntity() instanceof EntityLivingBase
                           ? ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping()
                           : false;
                        if (var31 == this.mc.getRenderViewEntity() && !var42 && this.mc.gameSettings.thirdPersonView == 0 && !var33
                           || !(var31.posY < 0.0) && !(var31.posY >= 256.0) && !this.theWorld.isBlockLoaded(new BlockPos(var31))) {
                           continue;
                        }

                        this.countEntitiesRendered++;
                        this.renderedEntity = var31;
                        if (var39) {
                           Shaders.processEntity_3(var31);
                        }

                        this.renderManager.renderEntitySimple(var31, var3);
                        this.renderedEntity = null;
                     }

                     if (!var32
                        && var31 instanceof EntityWitherSkull
                        && (!var20 || Reflector.invokeBoolean(var31, Reflector.reflectorMethod_35, new Object[]{var5}))) {
                        this.renderedEntity = var31;
                        if (var39) {
                           Shaders.processEntity_3(var31);
                        }

                        this.mc.getRenderManager().renderWitherSkull(var31, var3);
                        this.renderedEntity = null;
                     }
                  }
               }
            }
         }

         this.mc.gameSettings.fancyGraphics = var41;
         FontRenderer var44 = TileEntityRendererDispatcher.instance.getFontRenderer();
         if (var39) {
            Shaders.endEntities();
            Shaders.beginBlockEntities();
         }

         this.theWorld.theProfiler.endStartSection("blockentities");
         RenderHelper.enableStandardItemLighting();
         if (Reflector.reflectorMethod_83.exists()) {
            TileEntityRendererDispatcher.instance.preDrawBatch();
         }

         TileEntitySignRenderer.l();

         for (Object var48 : this.renderInfosTileEntities) {
            RenderGlobal$ContainerLocalRenderInformation var51 = (RenderGlobal$ContainerLocalRenderInformation)var48;
            List var54 = var51.renderChunk.getCompiledChunk().getTileEntities();
            if (!var54.isEmpty()) {
               for (TileEntity var62 : client.util.DecompilerRuntime.<TileEntity>asIterable(var54)) {
                  if (var21) {
                     if (!Reflector.invokeBoolean(var62, Reflector.reflectorMethod_84, new Object[]{var5})) {
                        continue;
                     }

                     AxisAlignedBB var65 = (AxisAlignedBB)Reflector.invokeObject(var62, Reflector.reflectorMethod_82, new Object[0]);
                     if (var65 != null && !var2.isBoundingBoxInFrustum(var65)) {
                        continue;
                     }
                  }

                  Class var66 = var62.getClass();
                  if (var66 == TileEntitySign.class && !Config.zoomActive) {
                     EntityPlayerSP var68 = this.mc.thePlayer;
                     double var34 = var62.getDistanceSq(var68.posX, var68.posY, var68.posZ);
                     if (var34 > 256.0) {
                        var44.enabled = false;
                     }
                  }

                  if (var39) {
                     Shaders.processTileEntity(var62);
                  }

                  TileEntityRendererDispatcher.instance.renderTileEntity(var62, var3, -1);
                  this.countTileEntitiesRendered++;
                  var44.enabled = true;
               }
            }
         }

         synchronized (this.setTileEntities) {
            for (Object var52 : this.setTileEntities) {
               if (var21) {
                  if (!Reflector.invokeBoolean(var52, Reflector.reflectorMethod_84, new Object[]{var5})) {
                     continue;
                  }

                  AxisAlignedBB var55 = (AxisAlignedBB)Reflector.invokeObject(var52, Reflector.reflectorMethod_82, new Object[0]);
                  if (var55 != null && !var2.isBoundingBoxInFrustum(var55)) {
                     continue;
                  }
               }

               Class var56 = var52.getClass();
               if (var56 == TileEntitySign.class && !Config.zoomActive) {
                  EntityPlayerSP var59 = this.mc.thePlayer;
                  double var63 = ((TileEntity)var52).getDistanceSq(var59.posX, var59.posY, var59.posZ);
                  if (var63 > 256.0) {
                     var44.enabled = false;
                  }
               }

               if (var41) {
                  Shaders.processTileEntity((TileEntity)var52);
               }

               TileEntityRendererDispatcher.instance.renderTileEntity((TileEntity)var52, var3, -1);
               var44.enabled = true;
            }
         }

         if (Reflector.reflectorMethod_83.exists()) {
            TileEntityRendererDispatcher.instance.drawBatch(var5);
         }

         this.renderingBlockDamage = true;
         this.preRenderDamagedBlocks();

         for (DestroyBlockProgress var50 : client.util.DecompilerRuntime.<DestroyBlockProgress>asIterable(this.damagedBlocks.values())) {
            BlockPos var53 = var50.getPosition();
            TileEntity var57 = this.theWorld.getTileEntity(var53);
            if (var57 instanceof TileEntityChest var60) {
               if (var60.adjacentChestXNeg != null) {
                  var53 = var53.offset(EnumFacing.WEST);
                  var57 = this.theWorld.getTileEntity(var53);
               } else if (var60.adjacentChestZNeg != null) {
                  var53 = var53.offset(EnumFacing.NORTH);
                  var57 = this.theWorld.getTileEntity(var53);
               }
            }

            Block var61 = this.theWorld.getBlockState(var53).getBlock();
            boolean var64;
            if (var21) {
               var64 = false;
               if (var57 != null
                  && Reflector.invokeBoolean(var57, Reflector.reflectorMethod_84, new Object[]{var5})
                  && Reflector.invokeBoolean(var57, Reflector.reflectorMethod_81, new Object[0])) {
                  AxisAlignedBB var67 = (AxisAlignedBB)Reflector.invokeObject(var57, Reflector.reflectorMethod_82, new Object[0]);
                  if (var67 != null) {
                     var64 = var2.isBoundingBoxInFrustum(var67);
                  }
               }
            } else {
               var64 = var57 != null
                  && (var61 instanceof BlockChest || var61 instanceof BlockEnderChest || var61 instanceof BlockSign || var61 instanceof BlockSkull);
            }

            if (var64) {
               if (var39) {
                  Shaders.processTileEntity(var57);
               }

               TileEntityRendererDispatcher.instance.renderTileEntity(var57, var3, var50.getPartialBlockDamage());
            }
         }

         this.postRenderDamagedBlocks();
         this.renderingBlockDamage = false;
         if (var39) {
            Shaders.endBlockEntities();
         }

         renderEntitiesDepth--;
         this.mc.entityRenderer.disableLightmap();
         this.mc.mcProfiler.endSection();
      }
   }

   public String getDebugInfoRenders() {
      int var2 = this.viewFrustum.renderChunks.length;
      int var3 = 0;

      for (RenderGlobal$ContainerLocalRenderInformation var5 : client.util.DecompilerRuntime.<RenderGlobal$ContainerLocalRenderInformation>asIterable(this.renderInfos)) {
         CompiledChunk var6 = var5.renderChunk.compiledChunk;
         if (var6 != CompiledChunk.DUMMY && !var6.isEmpty()) {
            var3++;
         }
      }

      return String.format(
         "C: %d/%d %sD: %d, %s", var3, var2, this.mc.renderChunksMany ? "(s) " : "", this.renderDistanceChunks, this.renderDispatcher.getDebugInfo()
      );
   }

   public String getDebugInfoEntities() {
      int var10000 = this.countEntitiesRendered;
      int var10001 = this.countEntitiesTotal;
      int var10002 = this.countEntitiesHidden;
      int var10003 = this.countEntitiesTotal - this.countEntitiesHidden - this.countEntitiesRendered;
      String var1 = Config.getVersionInfo();
      int var2 = var10003;
      int var3 = var10002;
      int var4 = var10001;
      int var5 = var10000;
      return "E: " + var5 + "/" + var4 + ", B: " + var3 + ", I: " + var2 + ", " + var1;
   }

   public void setupTerrain(Entity var1, double var2, ICamera var4, int var5, boolean var6) {
      if (this.mc.gameSettings.renderDistanceChunks != this.renderDistanceChunks) {
         this.loadRenderers();
      }

      this.theWorld.theProfiler.startSection("camera");
      double var8 = var1.posX - this.frustumUpdatePosX;
      double var10 = var1.posY - this.frustumUpdatePosY;
      double var12 = var1.posZ - this.frustumUpdatePosZ;
      if (this.lastEntityChunkX != var1.chunkCoordX
         || this.lastEntityChunkY != var1.chunkCoordY
         || this.b != var1.chunkCoordZ
         || var8 * var8 + var10 * var10 + var12 * var12 > 16.0) {
         this.frustumUpdatePosX = var1.posX;
         this.frustumUpdatePosY = var1.posY;
         this.frustumUpdatePosZ = var1.posZ;
         this.lastEntityChunkX = var1.chunkCoordX;
         this.lastEntityChunkY = var1.chunkCoordY;
         this.b = var1.chunkCoordZ;
         this.viewFrustum.updateChunkPositions(var1.posX, var1.posZ);
      }

      if (Config.isDynamicLights()) {
         DynamicLights.processRenderGlobal(this);
      }

      this.theWorld.theProfiler.endStartSection("renderlistcamera");
      double var14 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var2;
      double var16 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var2;
      double var18 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var2;
      this.renderContainer.initialize(var14, var16, var18);
      this.theWorld.theProfiler.endStartSection("cull");
      if (this.debugFixedClippingHelper != null) {
         Frustum var20 = new Frustum(this.debugFixedClippingHelper);
         var20.setPosition(this.debugTerrainFrustumPosition.x, this.debugTerrainFrustumPosition.y, this.debugTerrainFrustumPosition.z);
         var4 = var20;
      }

      this.mc.mcProfiler.endStartSection("culling");
      BlockPos var40 = new BlockPos(var14, var16 + var1.getEyeHeight(), var18);
      RenderChunk var21 = this.viewFrustum.getRenderChunk(var40);
      new BlockPos(MathHelper.floorDouble(var14 / 16.0) * 16, MathHelper.floorDouble(var16 / 16.0) * 16, MathHelper.floorDouble(var18 / 16.0) * 16);
      this.displayListEntitiesDirty = this.displayListEntitiesDirty
         || !this.chunksToUpdate.isEmpty()
         || var1.posX != this.lastViewEntityX
         || var1.posY != this.lastViewEntityY
         || var1.posZ != this.lastViewEntityZ
         || var1.rotationPitch != this.lastViewEntityPitch
         || var1.rotationYaw != this.lastViewEntityYaw;
      this.lastViewEntityX = var1.posX;
      this.lastViewEntityY = var1.posY;
      this.lastViewEntityZ = var1.posZ;
      this.lastViewEntityPitch = var1.rotationPitch;
      this.lastViewEntityYaw = var1.rotationYaw;
      boolean var22 = this.debugFixedClippingHelper != null;
      this.mc.mcProfiler.endStartSection("update");
      FrameTimeGraph.profilerTimer_5.start();
      int var23 = this.getLoadedChunkCount();
      if (var23 != this.lastLoadedChunkCount) {
         this.lastLoadedChunkCount = var23;
         this.displayListEntitiesDirty = true;
      }

      int var24 = 256;
      if (!EntityLightCalculator.isCycleStart()) {
         this.displayListEntitiesDirty = true;
      }

      if (!var22 && this.displayListEntitiesDirty && Config.isSingleplayer()) {
         var24 = EntityLightCalculator.getMaxOccupiedHeight(this.theWorld, var1, this.renderDistanceChunks);
      }

      RenderChunk var25 = this.viewFrustum.getRenderChunk(new BlockPos(var1.posX, var1.posY, var1.posZ));
      if (Shaders.isShadowPass) {
         this.renderInfos = this.renderInfosShaders;
         this.renderInfosEntities = this.renderInfosEntitiesShaders;
         this.renderInfosTileEntities = this.renderInfosTileEntitiesShaders;
         if (!var22 && this.displayListEntitiesDirty) {
            this.clearRenderInfos();
            if (var25 != null && var25.getPosition().getY() > var24) {
               this.renderInfosEntities.add(var25.D());
            }

            Iterator var26 = RenderChunkIterator.computeIterator(this.theWorld, var2, var1, this.renderDistanceChunks, this.viewFrustum);

            while (var26.hasNext()) {
               RenderChunk var27 = (RenderChunk)var26.next();
               if (var27 != null && var27.getPosition().getY() <= var24) {
                  RenderGlobal$ContainerLocalRenderInformation var28 = var27.D();
                  if (!var27.compiledChunk.isEmpty() || var27.isNeedsUpdate()) {
                     this.renderInfos.add(var28);
                  }

                  if (ChunkUtil.isChunk(var27.F())) {
                     this.renderInfosEntities.add(var28);
                  }

                  if (var27.getCompiledChunk().getTileEntities().size() > 0) {
                     this.renderInfosTileEntities.add(var28);
                  }
               }
            }
         }
      } else {
         this.renderInfos = this.renderInfosNormal;
         this.renderInfosEntities = this.renderInfosEntitiesNormal;
         this.renderInfosTileEntities = this.renderInfosTileEntitiesNormal;
      }

      if (!var22 && this.displayListEntitiesDirty && !Shaders.isShadowPass) {
         this.displayListEntitiesDirty = false;
         this.clearRenderInfos();
         this.renderQueue.clear();
         Deque var41 = this.renderQueue;
         boolean var43 = this.mc.renderChunksMany;
         if (var21 != null && var21.getPosition().getY() <= var24) {
            boolean var46 = false;
            RenderGlobal$ContainerLocalRenderInformation var49 = new RenderGlobal$ContainerLocalRenderInformation(var21, (EnumFacing)null, 0);
            Set var52 = n3;
            if (var52.size() == 1) {
               Vector3f var55 = this.getViewVector(var1, var2);
               EnumFacing var58 = EnumFacing.getFacingFromVector(var55.x, var55.y, var55.z).getOpposite();
               var52.remove(var58);
            }

            if (var52.isEmpty()) {
               var46 = true;
            }

            if (var46 && !var6) {
               this.renderInfos.add(var49);
            } else {
               if (var6 && this.theWorld.getBlockState(var40).getBlock().isOpaqueCube()) {
                  var43 = false;
               }

               var21.setFrameIndex(var5);
               var41.add(var49);
            }
         } else {
            int var45 = var40.getY() > 0 ? Math.min(var24, 248) : 8;
            if (var25 != null) {
               this.renderInfosEntities.add(var25.D());
            }

            for (int var29 = -this.renderDistanceChunks; var29 <= this.renderDistanceChunks; var29++) {
               for (int var30 = -this.renderDistanceChunks; var30 <= this.renderDistanceChunks; var30++) {
                  RenderChunk var31 = this.viewFrustum.getRenderChunk(new BlockPos((var29 << 4) + 8, var45, (var30 << 4) + 8));
                  if (var31 != null && var31.s(var4, var5)) {
                     var31.setFrameIndex(var5);
                     RenderGlobal$ContainerLocalRenderInformation var32 = var31.D();
                     var32.p((EnumFacing)null, 0);
                     var41.add(var32);
                  }
               }
            }
         }

         this.mc.mcProfiler.startSection("iteration");
         boolean var47 = Config.isFogEnabled();

         while (!var41.isEmpty()) {
            RenderGlobal$ContainerLocalRenderInformation var50 = (RenderGlobal$ContainerLocalRenderInformation)var41.poll();
            RenderChunk var53 = var50.renderChunk;
            EnumFacing var56 = var50.facing;
            CompiledChunk var59 = var53.compiledChunk;
            if (!var59.isEmpty() || var53.isNeedsUpdate()) {
               this.renderInfos.add(var50);
            }

            if (ChunkUtil.isChunk(var53.F())) {
               this.renderInfosEntities.add(var50);
            }

            if (var59.getTileEntities().size() > 0) {
               this.renderInfosTileEntities.add(var50);
            }

            for (EnumFacing var36 : var43 ? EntityLightCalculator.computeFacingArray(var50.counter) : EnumFacing.VALUES) {
               if (!var43 || var56 == null || var59.isVisible(var56.getOpposite(), var36)) {
                  RenderChunk var37 = this.getNeighborRenderChunk(var40, var53, var36, var47, var24);
                  if (var37 != null && var37.setFrameIndex(var5) && var37.s(var4, var5)) {
                     int var38 = var50.counter | 1 << var36.ordinal();
                     RenderGlobal$ContainerLocalRenderInformation var39 = var37.D();
                     var39.p(var36, var38);
                     var41.add(var39);
                  }
               }
            }
         }

         this.mc.mcProfiler.endSection();
      }

      this.mc.mcProfiler.endStartSection("captureFrustum");
      if (this.needsFrustumUpdate) {
         this.fixTerrainFrustum(var14, var16, var18);
         this.needsFrustumUpdate = false;
      }

      FrameTimeGraph.profilerTimer_5.stop();
      if (Shaders.isShadowPass) {
         Shaders.mcProfilerEndSection();
      } else {
         this.mc.mcProfiler.endStartSection("rebuildNear");
         this.renderDispatcher.clearChunkUpdates();
         Set var42 = this.chunksToUpdate;
         this.chunksToUpdate = Sets.newLinkedHashSet();
         FrameTimeGraph.profilerTimer_4.start();

         for (RenderGlobal$ContainerLocalRenderInformation var48 : client.util.DecompilerRuntime.<RenderGlobal$ContainerLocalRenderInformation>asIterable(this.renderInfos)) {
            RenderChunk var51 = var48.renderChunk;
            if (var51.isNeedsUpdate() || var42.contains(var51)) {
               this.displayListEntitiesDirty = true;
               BlockPos var54 = var51.getPosition();
               boolean var57 = var40.X(var54.getX() + 8, var54.getY() + 8, var54.getZ() + 8) < 768.0;
               if (!var57) {
                  this.chunksToUpdate.add(var51);
               } else if (!var51.Y()) {
                  this.chunksToUpdateLate.add(var51);
               } else {
                  this.mc.mcProfiler.startSection("build near");
                  this.renderDispatcher.updateChunkNow(var51);
                  var51.s(false);
                  this.mc.mcProfiler.endSection();
               }
            }
         }

         FrameTimeGraph.profilerTimer_4.stop();
         this.chunksToUpdate.addAll(var42);
         this.mc.mcProfiler.endSection();
      }
   }

   public boolean isPositionInRenderChunk(BlockPos var1, RenderChunk var2) {
      BlockPos var3 = var2.getPosition();
      return MathHelper.abs_int(var1.getX() - var3.getX()) > 16
         ? false
         : (MathHelper.abs_int(var1.getY() - var3.getY()) > 16 ? false : MathHelper.abs_int(var1.getZ() - var3.getZ()) <= 16);
   }

   public Set getVisibleFacings(BlockPos var1) {
      VisGraph var3 = new VisGraph();
      BlockPos var4 = new BlockPos(var1.getX() >> 4 << 4, var1.getY() >> 4 << 4, var1.getZ() >> 4 << 4);
      Chunk var5 = this.theWorld.getChunkFromBlockCoords(var4);

      for (BlockPos$MutableBlockPos var7 : client.util.DecompilerRuntime.<BlockPos$MutableBlockPos>asIterable(BlockPos.getAllInBoxMutable(var4, var4.add(15, 15, 15)))) {
         if (var5.getBlock(var7).isOpaqueCube()) {
            var3.z(var7);
         }
      }

      return var3.G(var1);
   }

   public RenderChunk getNeighborRenderChunk(BlockPos var1, RenderChunk var2, EnumFacing var3, boolean var4, int var5) {
      RenderChunk var6 = var2.X(var3);
      if (var6 == null) {
         return null;
      }

      if (var6.getPosition().getY() > var5) {
         return null;
      }

      if (var4) {
         BlockPos var7 = var6.getPosition();
         int var8 = var1.getX() - var7.getX();
         int var9 = var1.getZ() - var7.getZ();
         int var10 = var8 * var8 + var9 * var9;
         if (var10 > this.renderDistanceBlocksSq) {
            return null;
         }
      }

      return var6;
   }

   public void fixTerrainFrustum(double var1, double var3, double var5) {
      this.debugFixedClippingHelper = new ClippingHelperImpl();
      ((ClippingHelperImpl)this.debugFixedClippingHelper).init();
      Matrix4f var8 = new Matrix4f(this.debugFixedClippingHelper.modelviewMatrix);
      var8.transpose();
      Matrix4f var9 = new Matrix4f(this.debugFixedClippingHelper.projectionMatrix);
      var9.transpose();
      Matrix4f var10 = new Matrix4f();
      Matrix4f.mul(var9, var8, var10);
      var10.invert();
      this.debugTerrainFrustumPosition.x = var1;
      this.debugTerrainFrustumPosition.y = var3;
      this.debugTerrainFrustumPosition.z = var5;
      this.debugTerrainMatrix[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
      this.debugTerrainMatrix[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.debugTerrainMatrix[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

      for (int var11 = 0; var11 < 8; var11++) {
         Matrix4f.transform(var10, this.debugTerrainMatrix[var11], this.debugTerrainMatrix[var11]);
         this.debugTerrainMatrix[var11].x = this.debugTerrainMatrix[var11].x / this.debugTerrainMatrix[var11].w;
         this.debugTerrainMatrix[var11].y = this.debugTerrainMatrix[var11].y / this.debugTerrainMatrix[var11].w;
         this.debugTerrainMatrix[var11].z = this.debugTerrainMatrix[var11].z / this.debugTerrainMatrix[var11].w;
         this.debugTerrainMatrix[var11].w = 1.0F;
      }
   }

   public Vector3f getViewVector(Entity var1, double var2) {
      float var4 = (float)(var1.prevRotationPitch + (var1.rotationPitch - var1.prevRotationPitch) * var2);
      float var5 = (float)(var1.prevRotationYaw + (var1.rotationYaw - var1.prevRotationYaw) * var2);
      if (Minecraft.getMinecraft().gameSettings.thirdPersonView == 2) {
         var4 += 180.0F;
      }

      float var6 = MathHelper.cos(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float var7 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float var8 = -MathHelper.cos(-var4 * (float) (Math.PI / 180.0));
      float var9 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0));
      return new Vector3f(var7 * var8, var9, var6 * var8);
   }

   public int renderBlockLayer(EnumWorldBlockLayer var1, double var2, int var4, Entity var5) {
      RenderHelper.disableStandardItemLighting();
      if (var1 == EnumWorldBlockLayer.TRANSLUCENT && !Shaders.isShadowPass) {
         this.mc.mcProfiler.startSection("translucent_sort");
         double var7 = var5.posX - this.prevRenderSortX;
         double var9 = var5.posY - this.prevRenderSortY;
         double var11 = var5.posZ - this.prevRenderSortZ;
         if (var7 * var7 + var9 * var9 + var11 * var11 > 1.0) {
            this.prevRenderSortX = var5.posX;
            this.prevRenderSortY = var5.posY;
            this.prevRenderSortZ = var5.posZ;
            int var13 = 0;
            this.chunksToUpdateTransparency.clear();

            for (RenderGlobal$ContainerLocalRenderInformation var15 : client.util.DecompilerRuntime.<RenderGlobal$ContainerLocalRenderInformation>asIterable(this.renderInfos)) {
               if (var15.renderChunk.compiledChunk.isLayerStarted(var1) && var13++ < 15) {
                  this.chunksToUpdateTransparency.add(var15.renderChunk);
               }
            }
         }

         this.mc.mcProfiler.endSection();
      }

      this.mc.mcProfiler.startSection("filterempty");
      int var16 = 0;
      boolean var8 = var1 == EnumWorldBlockLayer.TRANSLUCENT;
      int var17 = var8 ? this.renderInfos.size() - 1 : 0;
      int var10 = var8 ? -1 : this.renderInfos.size();
      int var18 = var8 ? -1 : 1;

      for (int var12 = var17; var12 != var10; var12 += var18) {
         RenderChunk var19 = ((RenderGlobal$ContainerLocalRenderInformation)this.renderInfos.get(var12)).renderChunk;
         if (!var19.getCompiledChunk().isLayerEmpty(var1)) {
            var16++;
            this.renderContainer.c(var19, var1);
         }
      }

      if (var16 == 0) {
         this.mc.mcProfiler.endSection();
         return var16;
      }

      if (Config.S1() && this.mc.entityRenderer.isStandardFog) {
         GlStateManager.disableFog();
      }

      this.mc.mcProfiler.endStartSection("render_" + var1);
      this.renderBlockLayer(var1);
      this.mc.mcProfiler.endSection();
      return var16;
   }

   public void renderBlockLayer(EnumWorldBlockLayer var1) {
      this.mc.entityRenderer.enableLightmap();
      if (OpenGlHelper.useVbo()) {
         GL11.glEnableClientState(32884);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         GL11.glEnableClientState(32888);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glEnableClientState(32888);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         GL11.glEnableClientState(32886);
      }

      if (Config.isShaders()) {
         ShadersRender.preRenderChunkLayer(var1);
      }

      this.renderContainer.renderChunkLayer(var1);
      if (Config.isShaders()) {
         ShadersRender.postRenderChunkLayer(var1);
      }

      if (OpenGlHelper.useVbo()) {
         for (VertexFormatElement var4 : client.util.DecompilerRuntime.<VertexFormatElement>asIterable(DefaultVertexFormats.BLOCK.getElements())) {
            VertexFormatElement$EnumUsage var5 = var4.getUsage();
            int var6 = var4.t();
            switch (RenderGlobal$2.$SwitchMap$net$minecraft$client$renderer$vertex$VertexFormatElement$EnumUsage[var5.ordinal()]) {
               case 1:
                  GL11.glDisableClientState(32884);
                  break;
               case 2:
                  OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + var6);
                  GL11.glDisableClientState(32888);
                  OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                  break;
               case 3:
                  GL11.glDisableClientState(32886);
                  GlStateManager.resetColor();
            }
         }
      }

      this.mc.entityRenderer.disableLightmap();
   }

   public void cleanupDamagedBlocks(Iterator var1) {
      while (var1.hasNext()) {
         DestroyBlockProgress var3 = (DestroyBlockProgress)var1.next();
         int var4 = var3.getCreationCloudUpdateTick();
         if (this.cloudTickCounter - var4 > 400) {
            var1.remove();
         }
      }
   }

   public void updateClouds() {
      if (Config.isShaders()) {
         if (Keyboard.isKeyDown(61) && Keyboard.isKeyDown(24)) {
            GuiShaderOptions var1 = new GuiShaderOptions((GuiScreen)null, Config.getGameSettings());
            Config.getMinecraft().displayGuiScreen(var1);
         }

         if (Keyboard.isKeyDown(61) && Keyboard.isKeyDown(19)) {
            Shaders.uninit();
            Shaders.processFile_2();
         }
      }

      this.cloudTickCounter++;
      if (this.cloudTickCounter % 20 == 0) {
         this.cleanupDamagedBlocks(this.damagedBlocks.values().iterator());
      }
   }

   public void renderSkyEnd() {
      if (Config.isSky()) {
         GlStateManager.disableFog();
         GlStateManager.disableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         RenderHelper.disableStandardItemLighting();
         GlStateManager.depthMask(false);
         this.renderEngine.bindTexture(locationEndSkyPng);
         Tessellator var2 = Tessellator.getInstance();
         WorldRenderer var3 = var2.getWorldRenderer();

         for (int var4 = 0; var4 < 6; var4++) {
            GlStateManager.pushMatrix();
            if (var4 == 1) {
               GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var4 == 2) {
               GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var4 == 3) {
               GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var4 == 4) {
               GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var4 == 5) {
               GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            var3.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            int var5 = 40;
            int var6 = 40;
            int var7 = 40;
            if (Config.isCustomColors()) {
               Vec3 var8 = new Vec3(var5 / 255.0, var6 / 255.0, var7 / 255.0);
               var8 = CustomColors.computeVec3_2(var8, this.theWorld, this.mc.getRenderViewEntity(), 0.0F);
               var5 = (int)(var8.xCoord * 255.0);
               var6 = (int)(var8.yCoord * 255.0);
               var7 = (int)(var8.zCoord * 255.0);
            }

            var3.pos(-100.0, -100.0, -100.0).tex(0.0, 0.0).color(var5, var6, var7, 255).w();
            var3.pos(-100.0, -100.0, 100.0).tex(0.0, 16.0).color(var5, var6, var7, 255).w();
            var3.pos(100.0, -100.0, 100.0).tex(16.0, 16.0).color(var5, var6, var7, 255).w();
            var3.pos(100.0, -100.0, -100.0).tex(16.0, 0.0).color(var5, var6, var7, 255).w();
            var2.draw();
            GlStateManager.popMatrix();
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }
   }

   public void renderSky(float var1, int var2) {
      if (Reflector.reflectorMethod_90.exists()) {
         WorldProvider var4 = this.mc.theWorld.provider;
         Object var5 = Reflector.invokeObject(var4, Reflector.reflectorMethod_90, new Object[0]);
         if (var5 != null) {
            Reflector.invoke(var5, Reflector.reflectorMethod_95, new Object[]{var1, this.theWorld, this.mc});
            return;
         }
      }

      if (this.mc.theWorld.provider.getDimensionId() == 1) {
         this.renderSkyEnd();
      } else if (this.mc.theWorld.provider.a()) {
         GlStateManager.disableTexture2D();
         boolean var21 = Config.isShaders();
         if (var21) {
            Shaders.disableTexture2D();
         }

         Vec3 var22 = this.theWorld.getSkyColorBody(this.mc.getRenderViewEntity(), var1);
         var22 = CustomColors.computeVec3(
            var22, this.mc.theWorld, this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY + 1.0, this.mc.getRenderViewEntity().posZ
         );
         if (var21) {
            Shaders.processVec3(var22);
         }

         float var6 = (float)var22.xCoord;
         float var7 = (float)var22.yCoord;
         float var8 = (float)var22.zCoord;
         if (var2 != 2) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
         }

         GlStateManager.color(var6, var7, var8);
         Tessellator var24 = Tessellator.getInstance();
         WorldRenderer var25 = var24.getWorldRenderer();
         GlStateManager.depthMask(false);
         GlStateManager.enableFog();
         if (var21) {
            Shaders.enableFog();
         }

         GlStateManager.color(var6, var7, var8);
         if (var21) {
            Shaders.preSkyList();
         }

         if (Config.isSky()) {
            if (this.vboEnabled) {
               this.skyVBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.skyVBO.drawArrays(7);
               this.skyVBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GlStateManager.callList(this.glSkyList);
            }
         }

         GlStateManager.disableFog();
         if (var21) {
            Shaders.disableFog();
         }

         GlStateManager.disableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         RenderHelper.disableStandardItemLighting();
         float[] var26 = this.theWorld.provider.calcSunriseSunsetColors(this.theWorld.getCelestialAngle(var1), var1);
         if (var26 != null && Config.isSunMoon()) {
            GlStateManager.disableTexture2D();
            if (var21) {
               Shaders.disableTexture2D();
            }

            GlStateManager.shadeModel(7425);
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(MathHelper.sin(this.theWorld.getCelestialAngleRadians(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            float var12 = var26[0];
            float var13 = var26[1];
            float var14 = var26[2];
            if (var2 != 2) {
               float var15 = (var12 * 30.0F + var13 * 59.0F + var14 * 11.0F) / 100.0F;
               float var16 = (var12 * 30.0F + var13 * 70.0F) / 100.0F;
               float var17 = (var12 * 30.0F + var14 * 70.0F) / 100.0F;
               var12 = var15;
               var13 = var16;
               var14 = var17;
            }

            var25.begin(6, DefaultVertexFormats.POSITION_COLOR);
            var25.pos(0.0, 100.0, 0.0).color(var12, var13, var14, var26[3]).w();
            byte var32 = 16;

            for (int var35 = 0; var35 <= 16; var35++) {
               float var37 = var35 * (float) Math.PI * 2.0F / 16.0F;
               float var18 = MathHelper.sin(var37);
               float var19 = MathHelper.cos(var37);
               var25.pos(var18 * 120.0F, var19 * 120.0F, -var19 * 40.0F * var26[3]).color(var26[0], var26[1], var26[2], 0.0F).w();
            }

            var24.draw();
            GlStateManager.popMatrix();
            GlStateManager.shadeModel(7424);
         }

         GlStateManager.enableTexture2D();
         if (var21) {
            Shaders.enableTexture2D();
         }

         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         GlStateManager.pushMatrix();
         float var27 = 1.0F - this.theWorld.getRainStrength(var1);
         GlStateManager.color(1.0F, 1.0F, 1.0F, var27);
         GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
         CustomSky.renderSky(this.theWorld, this.renderEngine, var1);
         if (var21) {
            Shaders.preCelestialRotate();
         }

         GlStateManager.rotate(this.theWorld.getCelestialAngle(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
         if (var21) {
            Shaders.postCelestialRotate();
         }

         float var28 = 30.0F;
         if (Config.isSunEnabled()) {
            this.renderEngine.bindTexture(locationSunPng);
            var25.begin(7, DefaultVertexFormats.POSITION_TEX);
            var25.pos(-var28, 100.0, -var28).tex(0.0, 0.0).w();
            var25.pos(var28, 100.0, -var28).tex(1.0, 0.0).w();
            var25.pos(var28, 100.0, var28).tex(1.0, 1.0).w();
            var25.pos(-var28, 100.0, var28).tex(0.0, 1.0).w();
            var24.draw();
         }

         var28 = 20.0F;
         if (Config.isMoonEnabled()) {
            this.renderEngine.bindTexture(locationMoonPhasesPng);
            int var30 = this.theWorld.getMoonPhase();
            int var33 = var30 % 4;
            int var36 = var30 / 4 % 2;
            float var38 = (var33 + 0) / 4.0F;
            float var40 = (var36 + 0) / 2.0F;
            float var42 = (var33 + 1) / 4.0F;
            float var20 = (var36 + 1) / 2.0F;
            var25.begin(7, DefaultVertexFormats.POSITION_TEX);
            var25.pos(-var28, -100.0, var28).tex(var42, var20).w();
            var25.pos(var28, -100.0, var28).tex(var38, var20).w();
            var25.pos(var28, -100.0, -var28).tex(var38, var40).w();
            var25.pos(-var28, -100.0, -var28).tex(var42, var40).w();
            var24.draw();
         }

         GlStateManager.disableTexture2D();
         if (var21) {
            Shaders.disableTexture2D();
         }

         float var31 = this.theWorld.getStarBrightnessBody(var1) * var27;
         if (var31 > 0.0F && Config.isStars() && !CustomSky.isWorld(this.theWorld)) {
            GlStateManager.color(var31, var31, var31, var31);
            if (this.vboEnabled) {
               this.starVBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.starVBO.drawArrays(7);
               this.starVBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GlStateManager.callList(this.starGLCallList);
            }
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.enableAlpha();
         GlStateManager.enableFog();
         if (var21) {
            Shaders.enableFog();
         }

         GlStateManager.popMatrix();
         GlStateManager.disableTexture2D();
         if (var21) {
            Shaders.disableTexture2D();
         }

         GlStateManager.color(0.0F, 0.0F, 0.0F);
         double var34 = this.mc.thePlayer.getPositionEyes(var1).yCoord - this.theWorld.getHorizon();
         if (var34 < 0.0) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 12.0F, 0.0F);
            if (this.vboEnabled) {
               this.sky2VBO.bindBuffer();
               GL11.glEnableClientState(32884);
               GL11.glVertexPointer(3, 5126, 12, 0L);
               this.sky2VBO.drawArrays(7);
               this.sky2VBO.unbindBuffer();
               GL11.glDisableClientState(32884);
            } else {
               GlStateManager.callList(this.glSkyList2);
            }

            GlStateManager.popMatrix();
            float var39 = 1.0F;
            float var41 = -((float)(var34 + 65.0));
            float var43 = -1.0F;
            var25.begin(7, DefaultVertexFormats.POSITION_COLOR);
            var25.pos(-1.0, var41, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, var41, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, var41, -1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, var41, -1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, var41, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, var41, -1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, var41, -1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, var41, 1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var25.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).w();
            var25.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).w();
            var24.draw();
         }

         if (this.theWorld.provider.I()) {
            GlStateManager.color(var6 * 0.2F + 0.04F, var7 * 0.2F + 0.04F, var8 * 0.6F + 0.1F);
         } else {
            GlStateManager.color(var6, var7, var8);
         }

         if (this.mc.gameSettings.renderDistanceChunks <= 4) {
            GlStateManager.color(this.mc.entityRenderer.fogColorRed, this.mc.entityRenderer.fogColorGreen, this.mc.entityRenderer.fogColorBlue);
         }

         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, -((float)(var34 - 16.0)), 0.0F);
         if (Config.isSky()) {
            if (this.vboEnabled) {
               this.sky2VBO.bindBuffer();
               GlStateManager.enableClientState(32884);
               GlStateManager.vertexPointer(3, 5126, 12, 0);
               this.sky2VBO.drawArrays(7);
               this.sky2VBO.unbindBuffer();
               GlStateManager.disableClientState(32884);
            } else {
               GlStateManager.callList(this.glSkyList2);
            }
         }

         GlStateManager.popMatrix();
         GlStateManager.enableTexture2D();
         if (var21) {
            Shaders.enableTexture2D();
         }

         GlStateManager.depthMask(true);
      }
   }

   public void renderClouds(float var1, int var2) {
      if (!Config.isCloudsOff()) {
         if (Reflector.reflectorMethod_89.exists()) {
            WorldProvider var4 = this.mc.theWorld.provider;
            Object var5 = Reflector.invokeObject(var4, Reflector.reflectorMethod_89, new Object[0]);
            if (var5 != null) {
               Reflector.invoke(var5, Reflector.reflectorMethod_95, new Object[]{var1, this.theWorld, this.mc});
               return;
            }
         }

         if (this.mc.theWorld.provider.a()) {
            if (Config.isShaders()) {
               Shaders.beginClouds();
            }

            if (Config.isCloudsFancy()) {
               this.renderCloudsFancy(var1, var2);
            } else {
               float var29 = var1;
               var1 = 0.0F;
               GlStateManager.disableCull();
               float var30 = (float)(
                  this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * var1
               );
               byte var6 = 32;
               byte var7 = 8;
               Tessellator var8 = Tessellator.getInstance();
               WorldRenderer var9 = var8.getWorldRenderer();
               this.renderEngine.bindTexture(locationCloudsPng);
               GlStateManager.enableBlend();
               GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
               Vec3 var10 = this.theWorld.drawCloudsBody(var1);
               float var11 = (float)var10.xCoord;
               float var12 = (float)var10.yCoord;
               float var13 = (float)var10.zCoord;
               this.x.setState(false, this.cloudTickCounter, var29, var10);
               if (this.x.needsRebuild()) {
                  this.x.beginCompile();
                  if (var2 != 2) {
                     float var14 = (var11 * 30.0F + var12 * 59.0F + var13 * 11.0F) / 100.0F;
                     float var15 = (var11 * 30.0F + var12 * 70.0F) / 100.0F;
                     float var16 = (var11 * 30.0F + var13 * 70.0F) / 100.0F;
                     var11 = var14;
                     var12 = var15;
                     var13 = var16;
                  }

                  float var31 = 4.8828125E-4F;
                  double var32 = this.cloudTickCounter + var1;
                  double var17 = this.mc.getRenderViewEntity().prevPosX
                     + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * var1
                     + var32 * 0.03F;
                  double var19 = this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * var1;
                  int var21 = MathHelper.floorDouble(var17 / 2048.0);
                  int var22 = MathHelper.floorDouble(var19 / 2048.0);
                  var17 -= var21 * 2048;
                  var19 -= var22 * 2048;
                  float var23 = this.theWorld.provider.getCloudHeight() - var30 + 0.33F;
                  var23 += this.mc.gameSettings.d5 * 128.0F;
                  float var24 = (float)(var17 * 4.8828125E-4);
                  float var25 = (float)(var19 * 4.8828125E-4);
                  var9.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

                  for (short var26 = -256; var26 < 256; var26 += 32) {
                     for (short var27 = -256; var27 < 256; var27 += 32) {
                        var9.pos(var26 + 0, var23, var27 + 32)
                           .tex((var26 + 0) * 4.8828125E-4F + var24, (var27 + 32) * 4.8828125E-4F + var25)
                           .color(var11, var12, var13, 0.8F)
                           .w();
                        var9.pos(var26 + 32, var23, var27 + 32)
                           .tex((var26 + 32) * 4.8828125E-4F + var24, (var27 + 32) * 4.8828125E-4F + var25)
                           .color(var11, var12, var13, 0.8F)
                           .w();
                        var9.pos(var26 + 32, var23, var27 + 0)
                           .tex((var26 + 32) * 4.8828125E-4F + var24, (var27 + 0) * 4.8828125E-4F + var25)
                           .color(var11, var12, var13, 0.8F)
                           .w();
                        var9.pos(var26 + 0, var23, var27 + 0)
                           .tex((var26 + 0) * 4.8828125E-4F + var24, (var27 + 0) * 4.8828125E-4F + var25)
                           .color(var11, var12, var13, 0.8F)
                           .w();
                     }
                  }

                  var8.draw();
                  this.x.endCompile();
               }

               this.x.draw();
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.disableBlend();
               GlStateManager.enableCull();
            }

            if (Config.isShaders()) {
               Shaders.endClouds();
            }
         }
      }
   }

   public boolean hasCloudFog(double var1, double var3, double var5, float var7) {
      return false;
   }

   public void renderCloudsFancy(float var1, int var2) {
      var1 = 0.0F;
      GlStateManager.disableCull();
      float var4 = (float)(
         this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * var1
      );
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      float var7 = 12.0F;
      float var8 = 4.0F;
      double var9 = this.cloudTickCounter + var1;
      double var11 = (
            this.mc.getRenderViewEntity().prevPosX + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * var1 + var9 * 0.03F
         )
         / 12.0;
      double var13 = (this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * var1) / 12.0
         + 0.33F;
      float var15 = this.theWorld.provider.getCloudHeight() - var4 + 0.33F;
      var15 += this.mc.gameSettings.d5 * 128.0F;
      int var16 = MathHelper.floorDouble(var11 / 2048.0);
      int var17 = MathHelper.floorDouble(var13 / 2048.0);
      var11 -= var16 * 2048;
      var13 -= var17 * 2048;
      this.renderEngine.bindTexture(locationCloudsPng);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      Vec3 var18 = this.theWorld.drawCloudsBody(var1);
      float var19 = (float)var18.xCoord;
      float var20 = (float)var18.yCoord;
      float var21 = (float)var18.zCoord;
      this.x.setState(true, this.cloudTickCounter, var1, var18);
      if (var2 != 2) {
         float var22 = (var19 * 30.0F + var20 * 59.0F + var21 * 11.0F) / 100.0F;
         float var23 = (var19 * 30.0F + var20 * 70.0F) / 100.0F;
         float var24 = (var19 * 30.0F + var21 * 70.0F) / 100.0F;
         var19 = var22;
         var20 = var23;
         var21 = var24;
      }

      float var50 = var19 * 0.9F;
      float var51 = var20 * 0.9F;
      float var52 = var21 * 0.9F;
      float var25 = var19 * 0.7F;
      float var26 = var20 * 0.7F;
      float var27 = var21 * 0.7F;
      float var28 = var19 * 0.8F;
      float var29 = var20 * 0.8F;
      float var30 = var21 * 0.8F;
      float var31 = 0.00390625F;
      float var32 = MathHelper.floorDouble(var11) * 0.00390625F;
      float var33 = MathHelper.floorDouble(var13) * 0.00390625F;
      float var34 = (float)(var11 - MathHelper.floorDouble(var11));
      float var35 = (float)(var13 - MathHelper.floorDouble(var13));
      byte var36 = 8;
      byte var37 = 4;
      float var38 = 9.765625E-4F;
      GlStateManager.scale(12.0F, 1.0F, 12.0F);

      for (int var39 = 0; var39 < 2; var39++) {
         if (var39 == 0) {
            GlStateManager.colorMask(false, false, false, false);
         } else {
            switch (var2) {
               case 0:
                  GlStateManager.colorMask(false, true, true, true);
                  break;
               case 1:
                  GlStateManager.colorMask(true, false, false, true);
                  break;
               case 2:
                  GlStateManager.colorMask(true, true, true, true);
            }
         }

         this.x.draw();
      }

      if (this.x.needsRebuild()) {
         this.x.beginCompile();

         for (int var53 = -3; var53 <= 4; var53++) {
            for (int var40 = -3; var40 <= 4; var40++) {
               var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
               float var41 = var53 * 8;
               float var42 = var40 * 8;
               float var43 = var41 - var34;
               float var44 = var42 - var35;
               if (var15 > -5.0F) {
                  var6.pos(var43 + 0.0F, var15 + 0.0F, var44 + 8.0F)
                     .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                     .color(var25, var26, var27, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 8.0F, var15 + 0.0F, var44 + 8.0F)
                     .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                     .color(var25, var26, var27, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 8.0F, var15 + 0.0F, var44 + 0.0F)
                     .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                     .color(var25, var26, var27, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 0.0F, var15 + 0.0F, var44 + 0.0F)
                     .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                     .color(var25, var26, var27, 0.8F)
                     .normal(0.0F, -1.0F, 0.0F)
                     .w();
               }

               if (var15 <= 5.0F) {
                  var6.pos(var43 + 0.0F, var15 + 4.0F - 9.765625E-4F, var44 + 8.0F)
                     .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                     .color(var19, var20, var21, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 8.0F, var15 + 4.0F - 9.765625E-4F, var44 + 8.0F)
                     .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                     .color(var19, var20, var21, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 8.0F, var15 + 4.0F - 9.765625E-4F, var44 + 0.0F)
                     .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                     .color(var19, var20, var21, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .w();
                  var6.pos(var43 + 0.0F, var15 + 4.0F - 9.765625E-4F, var44 + 0.0F)
                     .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                     .color(var19, var20, var21, 0.8F)
                     .normal(0.0F, 1.0F, 0.0F)
                     .w();
               }

               if (var53 > -1) {
                  for (int var45 = 0; var45 < 8; var45++) {
                     var6.pos(var43 + var45 + 0.0F, var15 + 0.0F, var44 + 8.0F)
                        .tex((var41 + var45 + 0.5F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var45 + 0.0F, var15 + 4.0F, var44 + 8.0F)
                        .tex((var41 + var45 + 0.5F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var45 + 0.0F, var15 + 4.0F, var44 + 0.0F)
                        .tex((var41 + var45 + 0.5F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var45 + 0.0F, var15 + 0.0F, var44 + 0.0F)
                        .tex((var41 + var45 + 0.5F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(-1.0F, 0.0F, 0.0F)
                        .w();
                  }
               }

               if (var53 <= 1) {
                  for (int var54 = 0; var54 < 8; var54++) {
                     var6.pos(var43 + var54 + 1.0F - 9.765625E-4F, var15 + 0.0F, var44 + 8.0F)
                        .tex((var41 + var54 + 0.5F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var54 + 1.0F - 9.765625E-4F, var15 + 4.0F, var44 + 8.0F)
                        .tex((var41 + var54 + 0.5F) * 0.00390625F + var32, (var42 + 8.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var54 + 1.0F - 9.765625E-4F, var15 + 4.0F, var44 + 0.0F)
                        .tex((var41 + var54 + 0.5F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .w();
                     var6.pos(var43 + var54 + 1.0F - 9.765625E-4F, var15 + 0.0F, var44 + 0.0F)
                        .tex((var41 + var54 + 0.5F) * 0.00390625F + var32, (var42 + 0.0F) * 0.00390625F + var33)
                        .color(var50, var51, var52, 0.8F)
                        .normal(1.0F, 0.0F, 0.0F)
                        .w();
                  }
               }

               if (var40 > -1) {
                  for (int var55 = 0; var55 < 8; var55++) {
                     var6.pos(var43 + 0.0F, var15 + 4.0F, var44 + var55 + 0.0F)
                        .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + var55 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .w();
                     var6.pos(var43 + 8.0F, var15 + 4.0F, var44 + var55 + 0.0F)
                        .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + var55 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .w();
                     var6.pos(var43 + 8.0F, var15 + 0.0F, var44 + var55 + 0.0F)
                        .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + var55 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .w();
                     var6.pos(var43 + 0.0F, var15 + 0.0F, var44 + var55 + 0.0F)
                        .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + var55 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, -1.0F)
                        .w();
                  }
               }

               if (var40 <= 1) {
                  for (int var56 = 0; var56 < 8; var56++) {
                     var6.pos(var43 + 0.0F, var15 + 4.0F, var44 + var56 + 1.0F - 9.765625E-4F)
                        .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + var56 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .w();
                     var6.pos(var43 + 8.0F, var15 + 4.0F, var44 + var56 + 1.0F - 9.765625E-4F)
                        .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + var56 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .w();
                     var6.pos(var43 + 8.0F, var15 + 0.0F, var44 + var56 + 1.0F - 9.765625E-4F)
                        .tex((var41 + 8.0F) * 0.00390625F + var32, (var42 + var56 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .w();
                     var6.pos(var43 + 0.0F, var15 + 0.0F, var44 + var56 + 1.0F - 9.765625E-4F)
                        .tex((var41 + 0.0F) * 0.00390625F + var32, (var42 + var56 + 0.5F) * 0.00390625F + var33)
                        .color(var28, var29, var30, 0.8F)
                        .normal(0.0F, 0.0F, 1.0F)
                        .w();
                  }
               }

               var5.draw();
            }
         }

         this.x.endCompile();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.enableCull();
   }

   public void updateChunks(long var1) {
      var1 = (long)(var1 + 1.0E8);
      this.displayListEntitiesDirty = this.displayListEntitiesDirty | this.renderDispatcher.runChunkUploads(var1);
      if (this.chunksToUpdateLate.size() > 0) {
         Iterator var4 = this.chunksToUpdateLate.iterator();

         while (var4.hasNext()) {
            RenderChunk var5 = (RenderChunk)var4.next();
            if (!this.renderDispatcher.updateChunkLater(var5)) {
               break;
            }

            var5.s(false);
            var4.remove();
            this.chunksToUpdate.remove(var5);
            this.chunksToUpdateTransparency.remove(var5);
         }
      }

      if (this.chunksToUpdateTransparency.size() > 0) {
         Iterator var14 = this.chunksToUpdateTransparency.iterator();
         if (var14.hasNext()) {
            RenderChunk var16 = (RenderChunk)var14.next();
            if (this.renderDispatcher.updateTransparencyLater(var16)) {
               var14.remove();
            }
         }
      }

      double var15 = 0.0;
      int var6 = Config.getChunkUpdates();
      if (!this.chunksToUpdate.isEmpty()) {
         Iterator var7 = this.chunksToUpdate.iterator();

         while (var7.hasNext()) {
            RenderChunk var8 = (RenderChunk)var7.next();
            boolean var9 = var8.j();
            boolean var10;
            if (var9) {
               var10 = this.renderDispatcher.updateChunkNow(var8);
            } else {
               var10 = this.renderDispatcher.updateChunkLater(var8);
            }

            if (!var10) {
               break;
            }

            var8.s(false);
            var7.remove();
            if (!var9) {
               double var11 = 2.0 * ChunkBrightness.getDoubleForRenderChunk(var8);
               var15 += var11;
               if (var15 > var6) {
                  break;
               }
            }
         }
      }
   }

   public void renderWorldBorder(Entity var1, float var2) {
      Tessellator var4 = Tessellator.getInstance();
      WorldRenderer var5 = var4.getWorldRenderer();
      WorldBorder var6 = this.theWorld.getWorldBorder();
      double var7 = this.mc.gameSettings.renderDistanceChunks * 16;
      if (var1.posX >= var6.T() - var7 || var1.posX <= var6.v() + var7 || var1.posZ >= var6.U() - var7 || var1.posZ <= var6.y() + var7) {
         if (Config.isShaders()) {
            Shaders.pushProgram();
            Shaders.processShaderProgram_2(Shaders.shaderProgram_7);
         }

         double var9 = 1.0 - var6.getClosestDistance(var1) / var7;
         var9 = Math.pow(var9, 4.0);
         double var11 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var2;
         double var13 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var2;
         double var15 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var2;
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         this.renderEngine.bindTexture(locationForcefieldPng);
         GlStateManager.depthMask(false);
         GlStateManager.pushMatrix();
         int var17 = var6.getStatus().getID();
         float var18 = (var17 >> 16 & 0xFF) / 255.0F;
         float var19 = (var17 >> 8 & 0xFF) / 255.0F;
         float var20 = (var17 & 0xFF) / 255.0F;
         GlStateManager.color(var18, var19, var20, (float)var9);
         GlStateManager.doPolygonOffset(-3.0F, -3.0F);
         GlStateManager.enablePolygonOffset();
         GlStateManager.alphaFunc(516, 0.1F);
         GlStateManager.enableAlpha();
         GlStateManager.disableCull();
         float var21 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F;
         float var22 = 0.0F;
         float var23 = 0.0F;
         float var24 = 128.0F;
         var5.begin(7, DefaultVertexFormats.POSITION_TEX);
         var5.setTranslation(-var11, -var13, -var15);
         double var25 = Math.max(MathHelper.floorDouble(var15 - var7), var6.y());
         double var27 = Math.min(MathHelper.ceilDouble(var15 + var7), var6.U());
         if (var11 > var6.T() - var7) {
            float var29 = 0.0F;

            for (double var30 = var25; var30 < var27; var29 += 0.5F) {
               double var32 = Math.min(1.0, var27 - var30);
               float var34 = (float)var32 * 0.5F;
               var5.pos(var6.T(), 256.0, var30).tex(var21 + var29, var21 + 0.0F).w();
               var5.pos(var6.T(), 256.0, var30 + var32).tex(var21 + var34 + var29, var21 + 0.0F).w();
               var5.pos(var6.T(), 0.0, var30 + var32).tex(var21 + var34 + var29, var21 + 128.0F).w();
               var5.pos(var6.T(), 0.0, var30).tex(var21 + var29, var21 + 128.0F).w();
               var30++;
            }
         }

         if (var11 < var6.v() + var7) {
            float var38 = 0.0F;

            for (double var41 = var25; var41 < var27; var38 += 0.5F) {
               double var44 = Math.min(1.0, var27 - var41);
               float var47 = (float)var44 * 0.5F;
               var5.pos(var6.v(), 256.0, var41).tex(var21 + var38, var21 + 0.0F).w();
               var5.pos(var6.v(), 256.0, var41 + var44).tex(var21 + var47 + var38, var21 + 0.0F).w();
               var5.pos(var6.v(), 0.0, var41 + var44).tex(var21 + var47 + var38, var21 + 128.0F).w();
               var5.pos(var6.v(), 0.0, var41).tex(var21 + var38, var21 + 128.0F).w();
               var41++;
            }
         }

         var25 = Math.max(MathHelper.floorDouble(var11 - var7), var6.v());
         var27 = Math.min(MathHelper.ceilDouble(var11 + var7), var6.T());
         if (var15 > var6.U() - var7) {
            float var39 = 0.0F;

            for (double var42 = var25; var42 < var27; var39 += 0.5F) {
               double var45 = Math.min(1.0, var27 - var42);
               float var48 = (float)var45 * 0.5F;
               var5.pos(var42, 256.0, var6.U()).tex(var21 + var39, var21 + 0.0F).w();
               var5.pos(var42 + var45, 256.0, var6.U()).tex(var21 + var48 + var39, var21 + 0.0F).w();
               var5.pos(var42 + var45, 0.0, var6.U()).tex(var21 + var48 + var39, var21 + 128.0F).w();
               var5.pos(var42, 0.0, var6.U()).tex(var21 + var39, var21 + 128.0F).w();
               var42++;
            }
         }

         if (var15 < var6.y() + var7) {
            float var40 = 0.0F;

            for (double var43 = var25; var43 < var27; var40 += 0.5F) {
               double var46 = Math.min(1.0, var27 - var43);
               float var49 = (float)var46 * 0.5F;
               var5.pos(var43, 256.0, var6.y()).tex(var21 + var40, var21 + 0.0F).w();
               var5.pos(var43 + var46, 256.0, var6.y()).tex(var21 + var49 + var40, var21 + 0.0F).w();
               var5.pos(var43 + var46, 0.0, var6.y()).tex(var21 + var49 + var40, var21 + 128.0F).w();
               var5.pos(var43, 0.0, var6.y()).tex(var21 + var40, var21 + 128.0F).w();
               var43++;
            }
         }

         var4.draw();
         var5.setTranslation(0.0, 0.0, 0.0);
         GlStateManager.enableCull();
         GlStateManager.disableAlpha();
         GlStateManager.doPolygonOffset(0.0F, 0.0F);
         GlStateManager.disablePolygonOffset();
         GlStateManager.enableAlpha();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
         GlStateManager.depthMask(true);
         if (Config.isShaders()) {
            Shaders.popProgram();
         }
      }
   }

   public void preRenderDamagedBlocks() {
      GlStateManager.tryBlendFuncSeparate(774, 768, 1, 0);
      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
      GlStateManager.doPolygonOffset(-1.0F, -10.0F);
      GlStateManager.enablePolygonOffset();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.enableAlpha();
      GlStateManager.pushMatrix();
      if (Config.isShaders()) {
         ShadersRender.preRenderDamagedBlocks();
      }
   }

   public void postRenderDamagedBlocks() {
      GlStateManager.disableAlpha();
      GlStateManager.doPolygonOffset(0.0F, 0.0F);
      GlStateManager.disablePolygonOffset();
      GlStateManager.enableAlpha();
      GlStateManager.depthMask(true);
      GlStateManager.popMatrix();
      if (Config.isShaders()) {
         ShadersRender.postRenderDamagedBlocks();
      }
   }

   public void drawBlockDamageTexture(Tessellator var1, WorldRenderer var2, Entity var3, float var4) {
      double var6 = var3.lastTickPosX + (var3.posX - var3.lastTickPosX) * var4;
      double var8 = var3.lastTickPosY + (var3.posY - var3.lastTickPosY) * var4;
      double var10 = var3.lastTickPosZ + (var3.posZ - var3.lastTickPosZ) * var4;
      if (!this.damagedBlocks.isEmpty()) {
         this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         this.preRenderDamagedBlocks();
         var2.begin(7, DefaultVertexFormats.BLOCK);
         var2.setTranslation(-var6, -var8, -var10);
         var2.noColor();
         Iterator var12 = this.damagedBlocks.values().iterator();

         while (var12.hasNext()) {
            DestroyBlockProgress var13 = (DestroyBlockProgress)var12.next();
            BlockPos var14 = var13.getPosition();
            double var15 = var14.getX() - var6;
            double var17 = var14.getY() - var8;
            double var19 = var14.getZ() - var10;
            Block var21 = this.theWorld.getBlockState(var14).getBlock();
            boolean var22;
            if (Reflector.reflectorMethod_81.exists()) {
               boolean var23 = var21 instanceof BlockChest || var21 instanceof BlockEnderChest || var21 instanceof BlockSign || var21 instanceof BlockSkull;
               if (!var23) {
                  TileEntity var24 = this.theWorld.getTileEntity(var14);
                  if (var24 != null) {
                     var23 = Reflector.invokeBoolean(var24, Reflector.reflectorMethod_81, new Object[0]);
                  }
               }

               var22 = !var23;
            } else {
               var22 = !(var21 instanceof BlockChest) && !(var21 instanceof BlockEnderChest) && !(var21 instanceof BlockSign) && !(var21 instanceof BlockSkull);
            }

            if (var22) {
               if (var15 * var15 + var17 * var17 + var19 * var19 > 1024.0) {
                  var12.remove();
               } else {
                  IBlockState var27 = this.theWorld.getBlockState(var14);
                  if (var27.getBlock().getMaterial() != Material.air) {
                     int var28 = var13.getPartialBlockDamage();
                     TextureAtlasSprite var25 = this.destroyBlockIcons[var28];
                     BlockRendererDispatcher var26 = this.mc.getBlockRendererDispatcher();
                     var26.renderBlockDamage(var27, var14, var25, this.theWorld);
                  }
               }
            }
         }

         var1.draw();
         var2.setTranslation(0.0, 0.0, 0.0);
         this.postRenderDamagedBlocks();
      }
   }

   public void drawSelectionBox(EntityPlayer var1, MovingObjectPosition var2, int var3, float var4) {
      if (var3 == 0 && var2.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color(0.0F, 0.0F, 0.0F, 0.4F);
         GL11.glLineWidth(2.0F);
         GlStateManager.disableTexture2D();
         if (Config.isShaders()) {
            Shaders.disableTexture2D();
         }

         GlStateManager.depthMask(false);
         float var5 = 0.002F;
         BlockPos var6 = var2.getBlockPos();
         Block var7 = this.theWorld.getBlockState(var6).getBlock();
         if (var7.getMaterial() != Material.air && this.theWorld.getWorldBorder().contains(var6)) {
            var7.setBlockBoundsBasedOnState(this.theWorld, var6);
            double var8 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var4;
            double var10 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var4;
            double var12 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var4;
            AxisAlignedBB var14 = var7.getSelectedBoundingBox(this.theWorld, var6);
            Block$EnumOffsetType var15 = var7.getOffsetType();
            if (var15 != Block$EnumOffsetType.NONE) {
               var14 = ModelLoader.computeAxisAlignedBB(var14, var15, var6);
            }

            drawSelectionBoundingBox(var14.p(0.002F, 0.002F, 0.002F).offset(-var8, -var10, -var12));
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         if (Config.isShaders()) {
            Shaders.enableTexture2D();
         }

         GlStateManager.disableBlend();
      }
   }

   public static void drawSelectionBoundingBox(AxisAlignedBB var0) {
      Tessellator var1 = Tessellator.getInstance();
      WorldRenderer var2 = var1.getWorldRenderer();
      var2.begin(3, DefaultVertexFormats.POSITION);
      var2.pos(var0.minX, var0.minY, var0.minZ).w();
      var2.pos(var0.maxX, var0.minY, var0.minZ).w();
      var2.pos(var0.maxX, var0.minY, var0.maxZ).w();
      var2.pos(var0.minX, var0.minY, var0.maxZ).w();
      var2.pos(var0.minX, var0.minY, var0.minZ).w();
      var1.draw();
      var2.begin(3, DefaultVertexFormats.POSITION);
      var2.pos(var0.minX, var0.maxY, var0.minZ).w();
      var2.pos(var0.maxX, var0.maxY, var0.minZ).w();
      var2.pos(var0.maxX, var0.maxY, var0.maxZ).w();
      var2.pos(var0.minX, var0.maxY, var0.maxZ).w();
      var2.pos(var0.minX, var0.maxY, var0.minZ).w();
      var1.draw();
      var2.begin(1, DefaultVertexFormats.POSITION);
      var2.pos(var0.minX, var0.minY, var0.minZ).w();
      var2.pos(var0.minX, var0.maxY, var0.minZ).w();
      var2.pos(var0.maxX, var0.minY, var0.minZ).w();
      var2.pos(var0.maxX, var0.maxY, var0.minZ).w();
      var2.pos(var0.maxX, var0.minY, var0.maxZ).w();
      var2.pos(var0.maxX, var0.maxY, var0.maxZ).w();
      var2.pos(var0.minX, var0.minY, var0.maxZ).w();
      var2.pos(var0.minX, var0.maxY, var0.maxZ).w();
      var1.draw();
   }

   public static void drawOutlinedBoundingBox(AxisAlignedBB var0, int var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      var6.begin(3, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var5.draw();
      var6.begin(3, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var5.draw();
      var6.begin(1, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).w();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).w();
      var5.draw();
   }

   public void markBlocksForUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.viewFrustum.markBlocksForUpdate(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public void markBlockForUpdate(BlockPos var1) {
      int var2 = var1.getX();
      int var3 = var1.getY();
      int var4 = var1.getZ();
      this.markBlocksForUpdate(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
   }

   @Override
   public void notifyLightSet(BlockPos var1) {
      int var2 = var1.getX();
      int var3 = var1.getY();
      int var4 = var1.getZ();
      this.markBlocksForUpdate(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
   }

   @Override
   public void markBlockRangeForRenderUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.markBlocksForUpdate(var1 - 1, var2 - 1, var3 - 1, var4 + 1, var5 + 1, var6 + 1);
   }

   @Override
   public void playRecord(String var1, BlockPos var2) {
      ISound var3 = (ISound)this.mapSoundPositions.get(var2);
      if (var3 != null) {
         this.mc.getSoundHandler().stopSound(var3);
         this.mapSoundPositions.remove(var2);
      }

      if (var1 != null) {
         ItemRecord var4 = ItemRecord.getRecord(var1);
         if (var4 != null) {
            this.mc.ingameGUI.setRecordPlayingMessage(var4.getRecordNameLocal());
         }

         PositionedSoundRecord var5 = PositionedSoundRecord.create(new ResourceLocation(var1), var2.getX(), var2.getY(), var2.getZ());
         this.mapSoundPositions.put(var2, var5);
         this.mc.getSoundHandler().playSound(var5);
      }
   }

   @Override
   public void playSound(String var1, double var2, double var4, double var6, float var8, float var9) {
   }

   @Override
   public void playSoundToNearExcept(EntityPlayer var1, String var2, double var3, double var5, double var7, float var9, float var10) {
   }

   @Override
   public void spawnParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      try {
         this.doSpawnParticle(var1, var2, var3, var5, var7, var9, var11, var13, var15);
      } catch (Throwable var19) {
         CrashReport var17 = CrashReport.makeCrashReport(var19, "Exception while adding particle");
         CrashReportCategory var18 = var17.makeCategory("Particle being added");
         var18.addCrashSection("ID", var1);
         if (var15 != null) {
            var18.addCrashSection("Parameters", var15);
         }

         var18.addCrashSectionCallable("Position", new RenderGlobal$1(this, var3, var5, var7));
         throw new ReportedException(var17);
      }
   }

   public void spawnParticle(EnumParticleTypes var1, double var2, double var4, double var6, double var8, double var10, double var12, int[] var14) {
      this.spawnParticle(var1.U(), var1.getShouldIgnoreRange(), var2, var4, var6, var8, var10, var12, var14);
   }

   public EntityFX doSpawnParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      if (this.mc != null && this.mc.getRenderViewEntity() != null && this.mc.effectRenderer != null) {
         int var16 = this.mc.gameSettings.particleSetting;
         if (var16 == 1 && this.theWorld.rand.nextInt(3) == 0) {
            var16 = 2;
         }

         double var17 = this.mc.getRenderViewEntity().posX - var3;
         double var19 = this.mc.getRenderViewEntity().posY - var5;
         double var21 = this.mc.getRenderViewEntity().posZ - var7;
         if (var1 == EnumParticleTypes.EXPLOSION_HUGE.U() && !Config.isAnimatedExplosion()) {
            return null;
         }

         if (var1 == EnumParticleTypes.EXPLOSION_LARGE.U() && !Config.isAnimatedExplosion()) {
            return null;
         }

         if (var1 == EnumParticleTypes.EXPLOSION_NORMAL.U() && !Config.isAnimatedExplosion()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SUSPENDED.U() && !Config.isWaterParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SUSPENDED_DEPTH.U() && !Config.isVoidParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SMOKE_NORMAL.U() && !Config.isAnimatedSmoke()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SMOKE_LARGE.U() && !Config.isAnimatedSmoke()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SPELL_MOB.U() && !Config.isPotionParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SPELL_MOB_AMBIENT.U() && !Config.isPotionParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SPELL.U() && !Config.isPotionParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SPELL_INSTANT.U() && !Config.isPotionParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.SPELL_WITCH.U() && !Config.isPotionParticles()) {
            return null;
         }

         if (var1 == EnumParticleTypes.PORTAL.U() && !Config.S3()) {
            return null;
         }

         if (var1 == EnumParticleTypes.FLAME.U() && !Config.S0()) {
            return null;
         }

         if (var1 == EnumParticleTypes.REDSTONE.U() && !Config.isAnimatedRedstone()) {
            return null;
         }

         if (var1 == EnumParticleTypes.DRIP_WATER.U() && !Config.isDrippingWaterLava()) {
            return null;
         }

         if (var1 == EnumParticleTypes.DRIP_LAVA.U() && !Config.isDrippingWaterLava()) {
            return null;
         }

         if (var1 == EnumParticleTypes.FIREWORKS_SPARK.U() && !Config.isFireworkParticles()) {
            return null;
         }

         if (!var2) {
            double var23 = 256.0;
            if (var1 == EnumParticleTypes.CRIT.U()) {
               var23 = 38416.0;
            }

            if (var17 * var17 + var19 * var19 + var21 * var21 > var23) {
               return null;
            }

            if (var16 > 1) {
               return null;
            }
         }

         EntityFX var25 = this.mc.effectRenderer.spawnEffectParticle(var1, var3, var5, var7, var9, var11, var13, var15);
         if (var1 == EnumParticleTypes.WATER_BUBBLE.U()) {
            CustomColors.updateWaterParticleColor(var25, this.theWorld, var3, var5, var7, this.blockRenderContext);
         }

         if (var1 == EnumParticleTypes.WATER_SPLASH.U()) {
            CustomColors.updateWaterParticleColor(var25, this.theWorld, var3, var5, var7, this.blockRenderContext);
         }

         if (var1 == EnumParticleTypes.WATER_DROP.U()) {
            CustomColors.updateWaterParticleColor(var25, this.theWorld, var3, var5, var7, this.blockRenderContext);
         }

         if (var1 == EnumParticleTypes.TOWN_AURA.U()) {
            CustomColors.processEntityFX_2(var25);
         }

         if (var1 == EnumParticleTypes.PORTAL.U()) {
            CustomColors.processEntityFX(var25);
         }

         if (var1 == EnumParticleTypes.REDSTONE.U()) {
            CustomColors.updateRedstoneParticleColor(var25, this.theWorld, var3, var5, var7);
         }

         return var25;
      } else {
         return null;
      }
   }

   @Override
   public void onEntityAdded(Entity var1) {
      RandomEntities.updateEntity(var1, this.theWorld);
      if (Config.isDynamicLights()) {
         DynamicLights.onEntityAdded(var1, this);
      }
   }

   @Override
   public void onEntityRemoved(Entity var1) {
      RandomEntities.onEntityRemoved(var1, this.theWorld);
      if (Config.isDynamicLights()) {
         DynamicLights.onEntityRemoved(var1, this);
      }
   }

   public void deleteAllDisplayLists() {
   }

   @Override
   public void broadcastSound(int var1, BlockPos var2, int var3) {
      switch (var1) {
         case 1013:
         case 1018:
            if (this.mc.getRenderViewEntity() != null) {
               double var5 = var2.getX() - this.mc.getRenderViewEntity().posX;
               double var7 = var2.getY() - this.mc.getRenderViewEntity().posY;
               double var9 = var2.getZ() - this.mc.getRenderViewEntity().posZ;
               double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
               double var13 = this.mc.getRenderViewEntity().posX;
               double var15 = this.mc.getRenderViewEntity().posY;
               double var17 = this.mc.getRenderViewEntity().posZ;
               if (var11 > 0.0) {
                  var13 += var5 / var11 * 2.0;
                  var15 += var7 / var11 * 2.0;
                  var17 += var9 / var11 * 2.0;
               }

               if (var1 == 1013) {
                  this.theWorld.playSound(var13, var15, var17, "mob.wither.spawn", 1.0F, 1.0F, false);
               } else {
                  this.theWorld.playSound(var13, var15, var17, "mob.enderdragon.end", 5.0F, 1.0F, false);
               }
            }
      }
   }

   @Override
   public void playAuxSFX(EntityPlayer var1, int var2, BlockPos var3, int var4) {
      Random var6 = this.theWorld.rand;
      switch (var2) {
         case 1000:
            this.theWorld.playSoundAtPos(var3, "random.click", 1.0F, 1.0F, false);
            break;
         case 1001:
            this.theWorld.playSoundAtPos(var3, "random.click", 1.0F, 1.2F, false);
            break;
         case 1002:
            this.theWorld.playSoundAtPos(var3, "random.bow", 1.0F, 1.2F, false);
            break;
         case 1003:
            this.theWorld.playSoundAtPos(var3, "random.door_open", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1004:
            this.theWorld.playSoundAtPos(var3, "random.fizz", 0.5F, 2.6F + (var6.nextFloat() - var6.nextFloat()) * 0.8F, false);
            break;
         case 1005:
            if (Item.getItemById(var4) instanceof ItemRecord) {
               this.theWorld.playRecord(var3, "records." + ((ItemRecord)Item.getItemById(var4)).recordName);
            } else {
               this.theWorld.playRecord(var3, (String)null);
            }
            break;
         case 1006:
            this.theWorld.playSoundAtPos(var3, "random.door_close", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1007:
            this.theWorld.playSoundAtPos(var3, "mob.ghast.charge", 10.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1008:
            this.theWorld.playSoundAtPos(var3, "mob.ghast.fireball", 10.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1009:
            this.theWorld.playSoundAtPos(var3, "mob.ghast.fireball", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1010:
            this.theWorld.playSoundAtPos(var3, "mob.zombie.wood", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1011:
            this.theWorld.playSoundAtPos(var3, "mob.zombie.metal", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1012:
            this.theWorld.playSoundAtPos(var3, "mob.zombie.woodbreak", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1014:
            this.theWorld.playSoundAtPos(var3, "mob.wither.shoot", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1015:
            this.theWorld.playSoundAtPos(var3, "mob.bat.takeoff", 0.05F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1016:
            this.theWorld.playSoundAtPos(var3, "mob.zombie.infect", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1017:
            this.theWorld.playSoundAtPos(var3, "mob.zombie.unfect", 2.0F, (var6.nextFloat() - var6.nextFloat()) * 0.2F + 1.0F, false);
            break;
         case 1020:
            this.theWorld.playSoundAtPos(var3, "random.anvil_break", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1021:
            this.theWorld.playSoundAtPos(var3, "random.anvil_use", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 1022:
            this.theWorld.playSoundAtPos(var3, "random.anvil_land", 0.3F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2000:
            int var7 = var4 % 3 - 1;
            int var8 = var4 / 3 % 3 - 1;
            double var9 = var3.getX() + var7 * 0.6 + 0.5;
            double var11 = var3.getY() + 0.5;
            double var13 = var3.getZ() + var8 * 0.6 + 0.5;

            for (int var40 = 0; var40 < 10; var40++) {
               double var41 = var6.nextDouble() * 0.2 + 0.01;
               double var42 = var9 + var7 * 0.01 + (var6.nextDouble() - 0.5) * var8 * 0.5;
               double var43 = var11 + (var6.nextDouble() - 0.5) * 0.5;
               double var45 = var13 + var8 * 0.01 + (var6.nextDouble() - 0.5) * var7 * 0.5;
               double var46 = var7 * var41 + var6.nextGaussian() * 0.01;
               double var47 = -0.03 + var6.nextGaussian() * 0.01;
               double var49 = var8 * var41 + var6.nextGaussian() * 0.01;
               this.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var42, var43, var45, var46, var47, var49, new int[0]);
            }

            return;
         case 2001:
            Block var15 = Block.getBlockById(var4 & 4095);
            if (var15.getMaterial() != Material.air) {
               this.mc
                  .getSoundHandler()
                  .playSound(
                     new PositionedSoundRecord(
                        new ResourceLocation(var15.stepSound.getBreakSound()),
                        (var15.stepSound.v() + 1.0F) / 2.0F,
                        var15.stepSound.M() * 0.8F,
                        var3.getX() + 0.5F,
                        var3.getY() + 0.5F,
                        var3.getZ() + 0.5F
                     )
                  );
            }

            this.mc.effectRenderer.addBlockDestroyEffects(var3, var15.getStateFromMeta(var4 >> 12 & 0xFF));
            break;
         case 2002:
            double var16 = var3.getX();
            double var18 = var3.getY();
            double var20 = var3.getZ();

            for (int var22 = 0; var22 < 8; var22++) {
               this.spawnParticle(
                  EnumParticleTypes.ITEM_CRACK,
                  var16,
                  var18,
                  var20,
                  var6.nextGaussian() * 0.15,
                  var6.nextDouble() * 0.2,
                  var6.nextGaussian() * 0.15,
                  new int[]{Item.getIdFromItem(Items.potionitem), var4}
               );
            }

            int var44 = Items.potionitem.getColorFromDamage(var4);
            float var23 = (var44 >> 16 & 0xFF) / 255.0F;
            float var24 = (var44 >> 8 & 0xFF) / 255.0F;
            float var25 = (var44 >> 0 & 0xFF) / 255.0F;
            EnumParticleTypes var26 = EnumParticleTypes.SPELL;
            if (Items.potionitem.isEffectInstant(var4)) {
               var26 = EnumParticleTypes.SPELL_INSTANT;
            }

            for (int var48 = 0; var48 < 100; var48++) {
               double var28 = var6.nextDouble() * 4.0;
               double var30 = var6.nextDouble() * Math.PI * 2.0;
               double var32 = Math.cos(var30) * var28;
               double var52 = 0.01 + var6.nextDouble() * 0.5;
               double var53 = Math.sin(var30) * var28;
               EntityFX var54 = this.doSpawnParticle(
                  var26.U(), var26.getShouldIgnoreRange(), var16 + var32 * 0.1, var18 + 0.3, var20 + var53 * 0.1, var32, var52, var53, new int[0]
               );
               if (var54 != null) {
                  float var39 = 0.75F + var6.nextFloat() * 0.25F;
                  var54.setRBGColorF(var23 * var39, var24 * var39, var25 * var39);
                  var54.multiplyVelocity((float)var28);
               }
            }

            this.theWorld.playSoundAtPos(var3, "game.potion.smash", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false);
            break;
         case 2003:
            double var27 = var3.getX() + 0.5;
            double var29 = var3.getY();
            double var31 = var3.getZ() + 0.5;

            for (int var50 = 0; var50 < 8; var50++) {
               this.spawnParticle(
                  EnumParticleTypes.ITEM_CRACK,
                  var27,
                  var29,
                  var31,
                  var6.nextGaussian() * 0.15,
                  var6.nextDouble() * 0.2,
                  var6.nextGaussian() * 0.15,
                  new int[]{Item.getIdFromItem(Items.ender_eye)}
               );
            }

            for (double var51 = 0.0; var51 < Math.PI * 2; var51 += Math.PI / 20) {
               this.spawnParticle(
                  EnumParticleTypes.PORTAL,
                  var27 + Math.cos(var51) * 5.0,
                  var29 - 0.4,
                  var31 + Math.sin(var51) * 5.0,
                  Math.cos(var51) * -5.0,
                  0.0,
                  Math.sin(var51) * -5.0,
                  new int[0]
               );
               this.spawnParticle(
                  EnumParticleTypes.PORTAL,
                  var27 + Math.cos(var51) * 5.0,
                  var29 - 0.4,
                  var31 + Math.sin(var51) * 5.0,
                  Math.cos(var51) * -7.0,
                  0.0,
                  Math.sin(var51) * -7.0,
                  new int[0]
               );
            }

            return;
         case 2004:
            for (int var33 = 0; var33 < 20; var33++) {
               double var34 = var3.getX() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               double var36 = var3.getY() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               double var38 = var3.getZ() + 0.5 + (this.theWorld.rand.nextFloat() - 0.5) * 2.0;
               this.theWorld.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var34, var36, var38, 0.0, 0.0, 0.0, new int[0]);
               this.theWorld.spawnParticle(EnumParticleTypes.FLAME, var34, var36, var38, 0.0, 0.0, 0.0, new int[0]);
            }

            return;
         case 2005:
            ItemDye.spawnBonemealParticles(this.theWorld, var3, var4);
      }
   }

   @Override
   public void sendBlockBreakProgress(int var1, BlockPos var2, int var3) {
      if (var3 >= 0 && var3 < 10) {
         DestroyBlockProgress var5 = (DestroyBlockProgress)this.damagedBlocks.get(var1);
         if (var5 == null || var5.getPosition().getX() != var2.getX() || var5.getPosition().getY() != var2.getY() || var5.getPosition().getZ() != var2.getZ()) {
            var5 = new DestroyBlockProgress(var1, var2);
            this.damagedBlocks.put(var1, var5);
         }

         var5.setPartialBlockDamage(var3);
         var5.setCloudUpdateTick(this.cloudTickCounter);
      } else {
         this.damagedBlocks.remove(var1);
      }
   }

   public void setDisplayListEntitiesDirty() {
      this.displayListEntitiesDirty = true;
   }

   public boolean isChunkUpdateComplete() {
      return this.chunksToUpdate.isEmpty() && this.renderDispatcher.U();
   }

   public void resetCloudDisplayList() {
      this.x.invalidate();
   }

   public int getTotalChunkCount() {
      return this.viewFrustum.renderChunks.length;
   }

   public int getRenderedChunkCount() {
      return this.renderInfos.size();
   }

   public int getRenderedEntityCount() {
      return this.countEntitiesRendered;
   }

   public int getRenderedTileEntityCount() {
      return this.countTileEntitiesRendered;
   }

   public int getLoadedChunkCount() {
      if (this.theWorld == null) {
         return 0;
      }

      IChunkProvider var1 = this.theWorld.getChunkProvider();
      if (var1 == null) {
         return 0;
      }

      if (var1 != this.chunkProvider) {
         this.chunkProvider = var1;
         this.chunkProviderMap = (LongHashMap)Reflector.getFieldValue(var1, Reflector.reflectorField_22);
      }

      return this.chunkProviderMap == null ? 0 : this.chunkProviderMap.getNumHashElements();
   }

   public int getPendingChunkUpdateCount() {
      return this.chunksToUpdate.size();
   }

   public RenderChunk getRenderChunk(BlockPos var1) {
      return this.viewFrustum.getRenderChunk(var1);
   }

   public WorldClient getWorldClient() {
      return this.theWorld;
   }

   public void clearRenderInfos() {
      if (renderEntitiesDepth > 0) {
         this.renderInfos = new ArrayList(this.renderInfos.size() + 16);
         this.renderInfosEntities = new ArrayList(this.renderInfosEntities.size() + 16);
         this.renderInfosTileEntities = new ArrayList(this.renderInfosTileEntities.size() + 16);
      } else {
         this.renderInfos.clear();
         this.renderInfosEntities.clear();
         this.renderInfosTileEntities.clear();
      }
   }

   public void applyPendingReload() {
      if (this.reloadRenderersPending) {
         this.loadRenderers();
         this.reloadRenderersPending = false;
      }
   }

   public void runChunkUploads() {
      if (this.renderDispatcher != null) {
         this.renderDispatcher.X();
      }
   }

   public void freeRenderBuilders() {
      if (this.renderDispatcher != null) {
         this.renderDispatcher.p();
      }
   }

   public void updateTileEntities(Collection var1, Collection var2) {
      synchronized (this.setTileEntities) {
         this.setTileEntities.removeAll(var1);
         this.setTileEntities.addAll(var2);
      }
   }
}
