package net.minecraft.client.renderer;

import client.event.DoubleValueEvent;
import client.event.EventBus;
import client.event.ReachEvent;
import client.event.Render2DLastEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiOverlayEvent;
import client.gui.component.FrameTimeGraph;
import client.minecraft.CustomColors;
import client.minecraft.EyeHeightAnimator;
import client.minecraft.GuiChatOF;
import client.minecraft.OpenGlErrorSuppressor;
import client.minecraft.RandomEntities;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import client.minecraft.Shaders;
import client.minecraft.ShadersRender;
import client.minecraft.optifine.CustomTextureManager;
import client.misc.ObjectWrapper;
import client.module.Module;
import client.module.combat.AutoBlockIn;
import client.module.combat.KillAura;
import client.module.combat.LagBlock;
import client.module.misc.DisabledModule;
import client.module.misc.EmptyModule;
import client.module.misc.OldAnimations;
import client.module.movement.Scaffold;
import client.module.render.ThirdPerson;
import client.util.MemoryMonitor;
import client.util.RateLimiter;
import client.util.ReflectionCleanupManager;
import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.movement.LongJump;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseFilter;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

public class EntityRenderer implements IResourceManagerReloadListener {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation locationRainPng = new ResourceLocation("textures/environment/rain.png");
   public static final ResourceLocation locationSnowPng = new ResourceLocation("textures/environment/snow.png");
   public static boolean anaglyphEnable;
   public static int anaglyphField;
   public Minecraft mc;
   public final IResourceManager resourceManager;
   public Random random = new Random();
   public float renderDistance;
   public ItemRenderer itemRenderer;
   public final MapItemRenderer theMapItemRenderer;
   public int rendererUpdateCount;
   public Entity pointedEntity;
   public MouseFilter mouseFilterXAxis = new MouseFilter();
   public MouseFilter mouseFilterYAxis = new MouseFilter();
   public float thirdPersonDistance = 4.0F;
   public float thirdPersonDistanceTemp = 4.0F;
   public float smoothCamYaw;
   public float smoothCamPitch;
   public float smoothCamYawFiltered;
   public float x8;
   public float smoothCamPartialTicks;
   public float fovModifierHand;
   public float fovModifierHandPrev;
   public float bossColorModifier;
   public float bossColorModifierPrev;
   public boolean cloudFog;
   public boolean a = true;
   public boolean drawBlockOutline = true;
   public long prevFrameTime = Minecraft.getSystemTime();
   public long renderEndNanoTime;
   public final DynamicTexture lightmapTexture;
   public final int[] lightmapColors;
   public final ResourceLocation locationLightMap;
   public boolean lightmapUpdateNeeded;
   public float torchFlickerX;
   public float torchFlickerDX;
   public int rainSoundCounter;
   public float[] rainXCoords = new float[1024];
   public float[] rainYCoords = new float[1024];
   public FloatBuffer fogColorBuffer = GLAllocation.createDirectFloatBuffer(16);
   public float fogColorRed;
   public float fogColorGreen;
   public float fogColorBlue;
   public float prevLightBrightness;
   public float lightBrightness;
   public int debugViewDirection = 0;
   public boolean debugView = false;
   public double cameraZoom = (double)1.0F;
   public double cameraYaw;
   public double cameraPitch;
   public ShaderGroup theShaderGroup;
   public static final ResourceLocation[] shaderResourceLocations = new ResourceLocation[]{new ResourceLocation("shaders/post/notch.json"), new ResourceLocation("shaders/post/fxaa.json"), new ResourceLocation("shaders/post/art.json"), new ResourceLocation("shaders/post/bumpy.json"), new ResourceLocation("shaders/post/blobs2.json"), new ResourceLocation("shaders/post/pencil.json"), new ResourceLocation("shaders/post/color_convolve.json"), new ResourceLocation("shaders/post/deconverge.json"), new ResourceLocation("shaders/post/flip.json"), new ResourceLocation("shaders/post/invert.json"), new ResourceLocation("shaders/post/ntsc.json"), new ResourceLocation("shaders/post/outline.json"), new ResourceLocation("shaders/post/phosphor.json"), new ResourceLocation("shaders/post/scan_pincushion.json"), new ResourceLocation("shaders/post/sobel.json"), new ResourceLocation("shaders/post/bits.json"), new ResourceLocation("shaders/post/desaturate.json"), new ResourceLocation("shaders/post/green.json"), new ResourceLocation("shaders/post/blur.json"), new ResourceLocation("shaders/post/wobble.json"), new ResourceLocation("shaders/post/blobs.json"), new ResourceLocation("shaders/post/antialias.json"), new ResourceLocation("shaders/post/creeper.json"), new ResourceLocation("shaders/post/spider.json")};
   public static final int shaderCount;
   public int shaderIndex;
   public boolean useShader;
   public int frameCounter;
   public boolean initialized = false;
   public World lastWorld = null;
   public boolean x2 = false;
   public boolean isStandardFog = false;
   public float farPlaneDistance = 128.0F;
   public long lastLagSampleTime = 0L;
   public int lastServerTickCount = 0;
   public int serverLag = 0;
   public int displayedServerLag = 0;
   public float averageTickTime = 0.0F;
   public float averageTickRate = 0.0F;
   public ShaderGroup[] cachedShaderGroups = new ShaderGroup[10];
   public boolean loadVisibleChunksRequested = false;
   public int x0 = -1;
   public ObjectWrapper x9 = null;
   public ObjectWrapper savedItemInUseCount = null;

   public EntityRenderer(Minecraft var1, IResourceManager var2) {
      this.shaderIndex = shaderCount;
      this.useShader = false;
      this.frameCounter = 0;
      this.mc = var1;
      this.resourceManager = var2;
      this.itemRenderer = var1.getItemRenderer();
      this.theMapItemRenderer = new MapItemRenderer(var1.getTextureManager());
      this.lightmapTexture = new DynamicTexture(16, 16);
      this.locationLightMap = var1.getTextureManager().getDynamicTextureLocation("lightMap", this.lightmapTexture);
      this.lightmapColors = this.lightmapTexture.getTextureData();
      this.theShaderGroup = null;

      for(int var4 = 0; var4 < 32; ++var4) {
         for(int var5 = 0; var5 < 32; ++var5) {
            float var6 = (float)(var5 - 16);
            float var7 = (float)(var4 - 16);
            float var8 = MathHelper.sqrt_float(var6 * var6 + var7 * var7);
            this.rainXCoords[var4 << 5 | var5] = -var7 / var8;
            this.rainYCoords[var4 << 5 | var5] = var6 / var8;
         }
      }

   }

   public boolean isShaderActive() {
      return OpenGlHelper.shadersSupported && this.theShaderGroup != null;
   }

   public void stopUseShader() {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      this.shaderIndex = shaderCount;
   }

   public void switchUseShader() {
      this.useShader = !this.useShader;
   }

   public void loadEntityShader(Entity var1) {
      if (OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         this.theShaderGroup = null;
         if (var1 instanceof EntityCreeper) {
            this.loadShader(new ResourceLocation("shaders/post/creeper.json"));
         } else if (var1 instanceof EntitySpider) {
            this.loadShader(new ResourceLocation("shaders/post/spider.json"));
         } else if (var1 instanceof EntityEnderman) {
            this.loadShader(new ResourceLocation("shaders/post/invert.json"));
         } else if (Reflector.reflectorMethod_63.exists()) {
            Reflector.invokeStaticObject(Reflector.reflectorMethod_63, new Object[]{var1, this});
         }
      }

   }

   public void activateNextShader() {
      if (OpenGlHelper.shadersSupported && this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         this.shaderIndex = (this.shaderIndex + 1) % (shaderResourceLocations.length + 1);
         if (this.shaderIndex != shaderCount) {
            this.loadShader(shaderResourceLocations[this.shaderIndex]);
         } else {
            this.theShaderGroup = null;
         }
      }

   }

   public void loadShader(ResourceLocation var1) {
      if (OpenGlHelper.isFramebufferEnabled()) {
         try {
            this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), var1);
            this.theShaderGroup.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
            this.useShader = true;
         } catch (IOException var3) {
            logger.warn("Failed to load shader: " + String.valueOf(var1), var3);
            this.shaderIndex = shaderCount;
            this.useShader = false;
         } catch (JsonSyntaxException var4) {
            logger.warn("Failed to load shader: " + String.valueOf(var1), var4);
            this.shaderIndex = shaderCount;
            this.useShader = false;
         }
      }

   }

   public void onResourceManagerReload(IResourceManager var1) {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      if (this.shaderIndex != shaderCount) {
         this.loadShader(shaderResourceLocations[this.shaderIndex]);
      } else {
         this.loadEntityShader(this.mc.getRenderViewEntity());
      }

   }

   public void updateRenderer() {
      Scaffold var2 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
      if (var2.isEnabled() && (Boolean)var2.itemSpoof.getValue()) {
         int var3 = var2.getOriginalSlot();
         if (var3 >= 0) {
            this.x0 = this.mc.thePlayer.inventory.currentItem;
            this.mc.thePlayer.inventory.currentItem = var3;
         }
      }

      AutoBlockIn var14 = (AutoBlockIn)((AutoBlockIn)Client.getModuleManager().getObjectForClass(AutoBlockIn.class)).getModule();
      if (var14.isEnabled() && (Boolean)var14.spoof.getValue()) {
         int var4 = var14.getPreviousSlot();
         if (var4 >= 0) {
            this.x0 = this.mc.thePlayer.inventory.currentItem;
            this.mc.thePlayer.inventory.currentItem = var4;
         }
      }

      if (OpenGlHelper.shadersSupported && ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
         ShaderLinkHelper.setNewStaticShaderLinkHelper();
      }

      this.updateFovModifierHand();
      this.updateTorchFlicker();
      this.prevLightBrightness = this.lightBrightness;
      this.thirdPersonDistanceTemp = this.thirdPersonDistance;
      if (this.mc.gameSettings.smoothCamera) {
         float var15 = this.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
         float var5 = var15 * var15 * var15 * 8.0F;
         this.smoothCamYawFiltered = this.mouseFilterXAxis.smooth(this.smoothCamYaw, 0.05F * var5);
         this.x8 = this.mouseFilterYAxis.smooth(this.smoothCamPitch, 0.05F * var5);
         this.smoothCamPartialTicks = 0.0F;
         this.smoothCamYaw = 0.0F;
         this.smoothCamPitch = 0.0F;
      } else {
         this.smoothCamYawFiltered = 0.0F;
         this.x8 = 0.0F;
         this.mouseFilterXAxis.reset();
         this.mouseFilterYAxis.reset();
      }

      if (this.mc.getRenderViewEntity() == null) {
         this.mc.setRenderViewEntity(this.mc.thePlayer);
      }

      Entity var16 = this.mc.getRenderViewEntity();
      double var17 = var16.posX;
      double var7 = var16.posY + (double)var16.getEyeHeight();
      double var9 = var16.posZ;
      float var11 = this.mc.theWorld.getLightBrightness(new BlockPos(var17, var7, var9));
      float var12 = (float)this.mc.gameSettings.renderDistanceChunks / 16.0F;
      var12 = MathHelper.clamp_float(var12, 0.0F, 1.0F);
      float var13 = var11 * (1.0F - var12) + var12;
      this.lightBrightness += (var13 - this.lightBrightness) * 0.1F;
      ++this.rendererUpdateCount;
      this.itemRenderer.updateEquippedItem();
      this.addRainParticles();
      this.bossColorModifierPrev = this.bossColorModifier;
      if (BossStatus.hasColorModifier) {
         this.bossColorModifier += 0.05F;
         if (this.bossColorModifier > 1.0F) {
            this.bossColorModifier = 1.0F;
         }

         BossStatus.hasColorModifier = false;
      } else if (this.bossColorModifier > 0.0F) {
         this.bossColorModifier -= 0.0125F;
      }

      if (this.x0 != -1) {
         this.mc.thePlayer.inventory.currentItem = this.x0;
         this.x0 = -1;
      }

   }

   public ShaderGroup getShaderGroup() {
      return this.theShaderGroup;
   }

   public void updateShaderGroupSize(int var1, int var2) {
      if (OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.createBindFramebuffers(var1, var2);
         }

         this.mc.renderGlobal.createBindEntityOutlineFbs(var1, var2);
      }

   }

   public void getMouseOver(float var1) {
      Entity var3 = this.mc.getRenderViewEntity();
      if (var3 != null && this.mc.theWorld != null) {
         this.mc.mcProfiler.startSection("pick");
         this.mc.pointedEntity = null;
         ReachEvent var4 = new ReachEvent();
         var4.fire((double)this.mc.playerController.getBlockReachDistance());
         double var5 = var4.getVal();
         this.mc.objectMouseOver = var3.rayTrace(var5, var1);
         double var7 = var5;
         Vec3 var9 = var3.getPositionEyes(var1);
         boolean var10 = false;
         boolean var11 = true;
         DoubleValueEvent var12 = new DoubleValueEvent();
         var12.fire((double)3.0F);
         if (this.mc.playerController.isInCreativeMode()) {
            var5 = (double)6.0F;
            var7 = (double)6.0F;
         } else {
            if (var5 > var12.getVal()) {
               var7 = var12.getVal();
               var10 = true;
            }

            var5 = var7;
         }

         if (this.mc.objectMouseOver != null) {
            var7 = this.mc.objectMouseOver.hitVec.distanceTo(var9);
         }

         Vec3 var13 = var3.getLook(var1);
         Vec3 var14 = var9.addVector(var13.xCoord * var5, var13.yCoord * var5, var13.zCoord * var5);
         this.pointedEntity = null;
         Vec3 var15 = null;
         float var16 = 1.0F;
         List var17 = this.mc.theWorld.getEntitiesInAABBexcluding(var3, var3.getEntityBoundingBox().addCoord(var13.xCoord * var5, var13.yCoord * var5, var13.zCoord * var5).p((double)var16, (double)var16, (double)var16), Predicates.and(EntitySelectors.NOT_SPECTATING, new EntityRenderer$1(this)));
         double var18 = var7;

         for(int var20 = 0; var20 < var17.size(); ++var20) {
            Entity var21 = (Entity)var17.get(var20);
            float var22 = var21.getCollisionBorderSize();
            AxisAlignedBB var23 = var21.getEntityBoundingBox().p((double)var22, (double)var22, (double)var22);
            MovingObjectPosition var24 = var23.calculateIntercept(var9, var14);
            if (var23.g(var9)) {
               if (var18 >= (double)0.0F) {
                  this.pointedEntity = var21;
                  var15 = var24 == null ? var9 : var24.hitVec;
                  var18 = (double)0.0F;
               }
            } else if (var24 != null) {
               double var25 = var9.distanceTo(var24.hitVec);
               if (var25 < var18 || var18 == (double)0.0F) {
                  boolean var27 = false;
                  if (Reflector.reflectorMethod_34.exists()) {
                     var27 = Reflector.invokeBoolean(var21, Reflector.reflectorMethod_34, new Object[0]);
                  }

                  if (!var27 && var21 == var3.ridingEntity) {
                     if (var18 == (double)0.0F) {
                        this.pointedEntity = var21;
                        var15 = var24.hitVec;
                     }
                  } else {
                     this.pointedEntity = var21;
                     var15 = var24.hitVec;
                     var18 = var25;
                  }
               }
            }
         }

         if (this.pointedEntity != null && var10 && var9.distanceTo(var15) > var12.getVal()) {
            this.pointedEntity = null;
            this.mc.objectMouseOver = new MovingObjectPosition(MovingObjectPosition$MovingObjectType.MISS, var15, (EnumFacing)null, new BlockPos(var15));
         }

         if (this.pointedEntity != null && (var18 < var7 || this.mc.objectMouseOver == null)) {
            this.mc.objectMouseOver = new MovingObjectPosition(this.pointedEntity, var15);
            if (this.pointedEntity instanceof EntityLivingBase || this.pointedEntity instanceof EntityItemFrame) {
               this.mc.pointedEntity = this.pointedEntity;
            }
         }

         this.mc.mcProfiler.endSection();
      }

   }

   public void updateFovModifierHand() {
      float var1 = 1.0F;
      if (this.mc.getRenderViewEntity() instanceof AbstractClientPlayer) {
         AbstractClientPlayer var2 = (AbstractClientPlayer)this.mc.getRenderViewEntity();
         var1 = var2.getFovModifier();
      }

      this.fovModifierHandPrev = this.fovModifierHand;
      this.fovModifierHand += (var1 - this.fovModifierHand) * 0.5F;
      if (this.fovModifierHand > 1.5F) {
         this.fovModifierHand = 1.5F;
      }

      if (this.fovModifierHand < 0.1F) {
         this.fovModifierHand = 0.1F;
      }

   }

   public float getFOVModifier(float var1, boolean var2) {
      if (this.debugView) {
         return 90.0F;
      } else {
         Entity var4 = this.mc.getRenderViewEntity();
         float var5 = 70.0F;
         if (var2) {
            var5 = this.mc.gameSettings.fovSetting;
            if (Config.isDynamicFov()) {
               var5 *= this.fovModifierHandPrev + (this.fovModifierHand - this.fovModifierHandPrev) * var1;
            }
         }

         boolean var6 = false;
         if (this.mc.currentScreen == null) {
            GameSettings var7 = this.mc.gameSettings;
            var6 = GameSettings.isKeyDown(this.mc.gameSettings.O1);
         }

         if (var6) {
            if (!Config.zoomActive) {
               Config.zoomActive = true;
               Config.savedSmoothCamera = this.mc.gameSettings.smoothCamera;
               this.mc.gameSettings.smoothCamera = true;
               this.mc.renderGlobal.displayListEntitiesDirty = true;
            }

            if (Config.zoomActive) {
               var5 /= 4.0F;
            }
         } else if (Config.zoomActive) {
            Config.zoomActive = false;
            this.mc.gameSettings.smoothCamera = Config.savedSmoothCamera;
            this.mouseFilterXAxis = new MouseFilter();
            this.mouseFilterYAxis = new MouseFilter();
            this.mc.renderGlobal.displayListEntitiesDirty = true;
         }

         if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).getHealth() <= 0.0F) {
            float var8 = (float)((EntityLivingBase)var4).deathTime + var1;
            var5 /= (1.0F - 500.0F / (var8 + 500.0F)) * 2.0F + 1.0F;
         }

         Block var9 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var4, var1);
         if (var9.getMaterial() == Material.water) {
            var5 = var5 * 60.0F / 70.0F;
         }

         return Reflector.reflectorMethod_60.exists() ? Reflector.invokeStaticFloat(Reflector.reflectorMethod_60, new Object[]{this, var4, var9, var1, var5}) : var5;
      }
   }

   public void hurtCameraEffect(float var1) {
      if (!((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isActive() && !Client.getModuleManager().isClass(EmptyModule.class)) {
         if (this.mc.getRenderViewEntity() instanceof EntityLivingBase) {
            EntityLivingBase var2 = (EntityLivingBase)this.mc.getRenderViewEntity();
            float var3 = (float)var2.hurtTime - var1;
            if (var2.getHealth() <= 0.0F) {
               float var4 = (float)var2.deathTime + var1;
               GlStateManager.rotate(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
            }

            if (var3 < 0.0F) {
               return;
            }

            var3 /= (float)var2.maxHurtTime;
            var3 = MathHelper.sin(var3 * var3 * var3 * var3 * (float)Math.PI);
            float var7 = var2.attackedAtYaw;
            GlStateManager.rotate(-var7, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(var7, 0.0F, 1.0F, 0.0F);
         }

      }
   }

   public void setupViewBobbing(float var1) {
      if (this.mc.getRenderViewEntity() instanceof EntityPlayer) {
         EntityPlayer var2 = (EntityPlayer)this.mc.getRenderViewEntity();
         float var3 = var2.distanceWalkedModified - var2.prevDistanceWalkedModified;
         float var4 = -(var2.distanceWalkedModified + var3 * var1);
         float var5 = var2.prevCameraYaw + (var2.cameraYaw - var2.prevCameraYaw) * var1;
         float var6 = var2.qz + (var2.qk - var2.qz) * var1;
         GlStateManager.translate(MathHelper.sin(var4 * (float)Math.PI) * var5 * 0.5F, -Math.abs(MathHelper.cos(var4 * (float)Math.PI) * var5), 0.0F);
         GlStateManager.rotate(MathHelper.sin(var4 * (float)Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate(Math.abs(MathHelper.cos(var4 * (float)Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(var6, 1.0F, 0.0F, 0.0F);
      }

   }

   public float getEyeHeight(Entity var1, float var2) {
      return var1 == this.mc.thePlayer && OldAnimations.isOldSneaking() ? EyeHeightAnimator.getInterpolatedEyeHeight(var2) : var1.getEyeHeight();
   }

   public void orientCamera(float var1) {
      Entity var3 = this.mc.getRenderViewEntity();
      float var4 = this.getEyeHeight(var3, var1);
      double var5 = var3.prevPosX + (var3.posX - var3.prevPosX) * (double)var1;
      double var7 = var3.prevPosY + (var3.posY - var3.prevPosY) * (double)var1 + (double)var4;
      double var9 = var3.prevPosZ + (var3.posZ - var3.prevPosZ) * (double)var1;
      if (var3 instanceof EntityLivingBase && ((EntityLivingBase)var3).isPlayerSleeping()) {
         var4 = (float)((double)var4 + (double)1.0F);
         GlStateManager.translate(0.0F, 0.3F, 0.0F);
         if (!this.mc.gameSettings.debugCamera) {
            BlockPos var31 = new BlockPos(var3);
            IBlockState var12 = this.mc.theWorld.getBlockState(var31);
            Block var38 = var12.getBlock();
            if (Reflector.reflectorMethod_68.exists()) {
               Reflector.invokeStatic(Reflector.reflectorMethod_68, new Object[]{this.mc.theWorld, var31, var12, var3});
            } else if (var38 == Blocks.bed) {
               int var42 = ((EnumFacing)var12.getValue(BlockBed.FACING)).getHorizontalIndex();
               GlStateManager.rotate((float)(var42 * 90), 0.0F, 1.0F, 0.0F);
            }

            GlStateManager.rotate(var3.prevRotationYaw + (var3.rotationYaw - var3.prevRotationYaw) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
            GlStateManager.rotate(var3.prevRotationPitch + (var3.rotationPitch - var3.prevRotationPitch) * var1, -1.0F, 0.0F, 0.0F);
         }
      } else if (this.mc.gameSettings.thirdPersonView > 0) {
         double var11 = (double)(this.thirdPersonDistanceTemp + (this.thirdPersonDistance - this.thirdPersonDistanceTemp) * var1);
         if (this.mc.gameSettings.debugCamera) {
            GlStateManager.translate(0.0F, 0.0F, (float)(-var11));
         } else {
            float var13 = var3.rotationYaw;
            float var14 = var3.rotationPitch;
            if (this.mc.gameSettings.thirdPersonView == 2) {
               var14 += 180.0F;
            }

            double var15 = (double)(-MathHelper.sin(var13 / 180.0F * (float)Math.PI) * MathHelper.cos(var14 / 180.0F * (float)Math.PI)) * var11;
            double var17 = (double)(MathHelper.cos(var13 / 180.0F * (float)Math.PI) * MathHelper.cos(var14 / 180.0F * (float)Math.PI)) * var11;
            double var19 = (double)(-MathHelper.sin(var14 / 180.0F * (float)Math.PI)) * var11;

            for(int var21 = 0; var21 < 8; ++var21) {
               float var22 = (float)((var21 & 1) * 2 - 1);
               float var23 = (float)((var21 >> 1 & 1) * 2 - 1);
               float var24 = (float)((var21 >> 2 & 1) * 2 - 1);
               var22 *= 0.1F;
               var23 *= 0.1F;
               var24 *= 0.1F;
               MovingObjectPosition var25 = this.mc.theWorld.rayTraceBlocks(new Vec3(var5 + (double)var22, var7 + (double)var23, var9 + (double)var24), new Vec3(var5 - var15 + (double)var22 + (double)var24, var7 - var19 + (double)var23, var9 - var17 + (double)var24));
               if (var25 != null) {
                  double var26 = var25.hitVec.distanceTo(new Vec3(var5, var7, var9));
                  if (var26 < var11 && !((DisabledModule)Client.getModuleManager().getObjectForClass(DisabledModule.class)).isEnabled()) {
                     var11 = var26;
                  }
               }
            }

            if (this.mc.gameSettings.thirdPersonView == 2) {
               GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            }

            GlStateManager.rotate(var3.rotationPitch - var14, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var3.rotationYaw - var13, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, 0.0F, (float)(-var11));
            GlStateManager.rotate(var13 - var3.rotationYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(var14 - var3.rotationPitch, 1.0F, 0.0F, 0.0F);
         }
      } else {
         GlStateManager.translate(0.0F, 0.0F, -0.1F);
      }

      if (Reflector.reflectorConstructor_4.exists()) {
         if (!this.mc.gameSettings.debugCamera) {
            float var32 = var3.prevRotationYaw + (var3.rotationYaw - var3.prevRotationYaw) * var1 + 180.0F;
            float var35 = var3.prevRotationPitch + (var3.rotationPitch - var3.prevRotationPitch) * var1;
            float var39 = 0.0F;
            if (var3 instanceof EntityAnimal) {
               EntityAnimal var43 = (EntityAnimal)var3;
               var32 = var43.prevRotationYawHead + (var43.rotationYawHead - var43.prevRotationYawHead) * var1 + 180.0F;
            }

            Block var44 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var3, var1);
            Object var45 = Reflector.newInstance(Reflector.reflectorConstructor_4, new Object[]{this, var3, var44, var1, var32, var35, var39});
            Reflector.postForgeEvent(var45);
            var39 = Reflector.getFieldFloat(var45, Reflector.reflectorField_3, var39);
            var35 = Reflector.getFieldFloat(var45, Reflector.reflectorField_2, var35);
            var32 = Reflector.getFieldFloat(var45, Reflector.reflectorField, var32);
            GlStateManager.rotate(var39, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(var35, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var32, 0.0F, 1.0F, 0.0F);
         }
      } else if (!this.mc.gameSettings.debugCamera) {
         Module var34 = (Module)Client.getModuleManager().getObjectForClass(ThirdPerson.class);
         boolean var37 = var34 != null && var34.isEnabled();
         if (var37) {
            GlStateManager.rotate(var3.thirdPersonPitch, 1.0F, 0.0F, 0.0F);
         } else {
            GlStateManager.rotate(var3.prevRotationPitch + (var3.rotationPitch - var3.prevRotationPitch) * var1, 1.0F, 0.0F, 0.0F);
         }

         if (var3 instanceof EntityAnimal) {
            EntityAnimal var41 = (EntityAnimal)var3;
            GlStateManager.rotate(var41.prevRotationYawHead + (var41.rotationYawHead - var41.prevRotationYawHead) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
         } else if (var37) {
            GlStateManager.rotate(var3.thirdPersonYaw + 180.0F, 0.0F, 1.0F, 0.0F);
         } else {
            GlStateManager.rotate(var3.prevRotationYaw + (var3.rotationYaw - var3.prevRotationYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
         }
      }

      GlStateManager.translate(0.0F, -var4, 0.0F);
      var5 = var3.prevPosX + (var3.posX - var3.prevPosX) * (double)var1;
      var7 = var3.prevPosY + (var3.posY - var3.prevPosY) * (double)var1 + (double)var4;
      var9 = var3.prevPosZ + (var3.posZ - var3.prevPosZ) * (double)var1;
      this.cloudFog = this.mc.renderGlobal.hasCloudFog(var5, var7, var9, var1);
   }

   public void setupCameraTransform(float var1, int var2) {
      this.renderDistance = (float)(this.mc.gameSettings.renderDistanceChunks * 16);
      if (Config.isFancyFogEnabled()) {
         this.renderDistance *= 0.95F;
      }

      if (Config.S8()) {
         this.renderDistance *= 0.83F;
      }

      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      float var4 = 0.07F;
      if (this.mc.gameSettings.anaglyph) {
         GlStateManager.translate((float)(-(var2 * 2 - 1)) * var4, 0.0F, 0.0F);
      }

      this.farPlaneDistance = this.renderDistance * 2.0F;
      if (this.farPlaneDistance < 173.0F) {
         this.farPlaneDistance = 173.0F;
      }

      if (this.cameraZoom != (double)1.0F) {
         GlStateManager.translate((float)this.cameraYaw, (float)(-this.cameraPitch), 0.0F);
         GlStateManager.scale(this.cameraZoom, this.cameraZoom, (double)1.0F);
      }

      Project.gluPerspective(this.getFOVModifier(var1, true), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.farPlaneDistance);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      if (this.mc.gameSettings.anaglyph) {
         GlStateManager.translate((float)(var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
      }

      this.hurtCameraEffect(var1);
      if (this.mc.gameSettings.viewBobbing) {
         this.setupViewBobbing(var1);
      }

      float var5 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * var1;
      if (var5 > 0.0F) {
         byte var6 = 20;
         if (this.mc.thePlayer.isPotionActive(Potion.confusion)) {
            var6 = 7;
         }

         float var7 = 5.0F / (var5 * var5 + 5.0F) - var5 * 0.04F;
         var7 *= var7;
         GlStateManager.rotate(((float)this.rendererUpdateCount + var1) * (float)var6, 0.0F, 1.0F, 1.0F);
         GlStateManager.scale(1.0F / var7, 1.0F, 1.0F);
         GlStateManager.rotate(-((float)this.rendererUpdateCount + var1) * (float)var6, 0.0F, 1.0F, 1.0F);
      }

      this.orientCamera(var1);
      if (this.debugView) {
         switch (this.debugViewDirection) {
            case 0 -> GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            case 1 -> GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            case 2 -> GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            case 3 -> GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            case 4 -> GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
         }
      }

   }

   public void setupCameraTransformDefault(float var1, int var2) {
      this.setupCameraTransform(var1, var2, true, true, false);
   }

   public void setupCameraTransform(float var1, int var2, boolean var3, boolean var4, boolean var5) {
      if (!this.debugView) {
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         float var7 = 0.07F;
         if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(-(var2 * 2 - 1)) * var7, 0.0F, 0.0F);
         }

         if (Config.isShaders()) {
            Shaders.applyHandDepth();
         }

         Project.gluPerspective(this.getFOVModifier(var1, false), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.renderDistance * 2.0F);
         GlStateManager.matrixMode(5888);
         GlStateManager.loadIdentity();
         if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
         }

         boolean var8 = false;
         if (var3) {
            GlStateManager.pushMatrix();
            this.hurtCameraEffect(var1);
            if (this.mc.gameSettings.viewBobbing) {
               this.setupViewBobbing(var1);
            }

            var8 = this.mc.getRenderViewEntity() instanceof EntityLivingBase && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
            boolean var9 = !ReflectorForge.isRenderGlobal(this.mc.renderGlobal, var1, var2);
            if (var9 && this.mc.gameSettings.thirdPersonView == 0 && !var8 && !this.mc.gameSettings.hideGUI && !this.mc.playerController.isSpectator()) {
               this.enableLightmap();
               if (Config.isShaders()) {
                  ShadersRender.renderItemInFirstPerson(this.itemRenderer, var1, var5);
               } else {
                  this.itemRenderer.renderItemInFirstPerson(var1);
               }

               this.disableLightmap();
            }

            GlStateManager.popMatrix();
         }

         if (!var4) {
            return;
         }

         this.disableLightmap();
         if (this.mc.gameSettings.thirdPersonView == 0 && !var8) {
            this.itemRenderer.renderOverlays(var1);
            this.hurtCameraEffect(var1);
         }

         if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(var1);
         }
      }

   }

   public void disableLightmap() {
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      if (Config.isShaders()) {
         Shaders.disableLightmap();
      }

   }

   public void enableLightmap() {
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.matrixMode(5890);
      GlStateManager.loadIdentity();
      float var1 = 0.00390625F;
      GlStateManager.scale(var1, var1, var1);
      GlStateManager.translate(8.0F, 8.0F, 8.0F);
      GlStateManager.matrixMode(5888);
      this.mc.getTextureManager().bindTexture(this.locationLightMap);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      if (Config.isShaders()) {
         Shaders.enableLightmap();
      }

   }

   public void updateTorchFlicker() {
      this.torchFlickerDX = (float)((double)this.torchFlickerDX + (Math.random() - Math.random()) * Math.random() * Math.random());
      this.torchFlickerDX = (float)((double)this.torchFlickerDX * 0.9);
      this.torchFlickerX += (this.torchFlickerDX - this.torchFlickerX) * 1.0F;
      this.lightmapUpdateNeeded = true;
   }

   public void updateLightmap(float var1) {
      if (this.lightmapUpdateNeeded) {
         this.mc.mcProfiler.startSection("lightTex");
         WorldClient var3 = this.mc.theWorld;
         if (var3 != null) {
            if (Config.isCustomColors() && CustomColors.isWorld(var3, this.torchFlickerX, this.lightmapColors, this.mc.thePlayer.isPotionActive(Potion.nightVision), var1)) {
               this.lightmapTexture.updateDynamicTexture();
               this.lightmapUpdateNeeded = false;
               this.mc.mcProfiler.endSection();
               return;
            }

            float var4 = ((World)var3).getSunBrightnessBody(1.0F);
            float var5 = var4 * 0.95F + 0.05F;

            for(int var6 = 0; var6 < 256; ++var6) {
               float var7 = var3.provider.getLightBrightnessTable()[var6 / 16] * var5;
               float var8 = var3.provider.getLightBrightnessTable()[var6 % 16] * (this.torchFlickerX * 0.1F + 1.5F);
               if (((World)var3).getLastLightningBolt() > 0) {
                  var7 = var3.provider.getLightBrightnessTable()[var6 / 16];
               }

               float var9 = var7 * (var4 * 0.65F + 0.35F);
               float var10 = var7 * (var4 * 0.65F + 0.35F);
               float var11 = var8 * ((var8 * 0.6F + 0.4F) * 0.6F + 0.4F);
               float var12 = var8 * (var8 * var8 * 0.6F + 0.4F);
               float var13 = var9 + var8;
               float var14 = var10 + var11;
               float var15 = var7 + var12;
               var13 = var13 * 0.96F + 0.03F;
               var14 = var14 * 0.96F + 0.03F;
               var15 = var15 * 0.96F + 0.03F;
               if (this.bossColorModifier > 0.0F) {
                  float var16 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * var1;
                  var13 = var13 * (1.0F - var16) + var13 * 0.7F * var16;
                  var14 = var14 * (1.0F - var16) + var14 * 0.6F * var16;
                  var15 = var15 * (1.0F - var16) + var15 * 0.6F * var16;
               }

               if (var3.provider.getDimensionId() == 1) {
                  var13 = 0.22F + var8 * 0.75F;
                  var14 = 0.28F + var11 * 0.75F;
                  var15 = 0.25F + var12 * 0.75F;
               }

               if (this.mc.thePlayer.isPotionActive(Potion.nightVision)) {
                  float var33 = this.getNightVisionBrightness(this.mc.thePlayer, var1);
                  float var17 = 1.0F / var13;
                  if (var17 > 1.0F / var14) {
                     var17 = 1.0F / var14;
                  }

                  if (var17 > 1.0F / var15) {
                     var17 = 1.0F / var15;
                  }

                  var13 = var13 * (1.0F - var33) + var13 * var17 * var33;
                  var14 = var14 * (1.0F - var33) + var14 * var17 * var33;
                  var15 = var15 * (1.0F - var33) + var15 * var17 * var33;
               }

               if (var13 > 1.0F) {
                  var13 = 1.0F;
               }

               if (var14 > 1.0F) {
                  var14 = 1.0F;
               }

               if (var15 > 1.0F) {
                  var15 = 1.0F;
               }

               float var34 = this.mc.gameSettings.gammaSetting;
               float var35 = 1.0F - var13;
               float var18 = 1.0F - var14;
               float var19 = 1.0F - var15;
               var35 = 1.0F - var35 * var35 * var35 * var35;
               var18 = 1.0F - var18 * var18 * var18 * var18;
               var19 = 1.0F - var19 * var19 * var19 * var19;
               var13 = var13 * (1.0F - var34) + var35 * var34;
               var14 = var14 * (1.0F - var34) + var18 * var34;
               var15 = var15 * (1.0F - var34) + var19 * var34;
               var13 = var13 * 0.96F + 0.03F;
               var14 = var14 * 0.96F + 0.03F;
               var15 = var15 * 0.96F + 0.03F;
               if (var13 > 1.0F) {
                  var13 = 1.0F;
               }

               if (var14 > 1.0F) {
                  var14 = 1.0F;
               }

               if (var15 > 1.0F) {
                  var15 = 1.0F;
               }

               if (var13 < 0.0F) {
                  var13 = 0.0F;
               }

               if (var14 < 0.0F) {
                  var14 = 0.0F;
               }

               if (var15 < 0.0F) {
                  var15 = 0.0F;
               }

               short var20 = 255;
               int var21 = (int)(var13 * 255.0F);
               int var22 = (int)(var14 * 255.0F);
               int var23 = (int)(var15 * 255.0F);
               this.lightmapColors[var6] = var20 << 24 | var21 << 16 | var22 << 8 | var23;
            }

            this.lightmapTexture.updateDynamicTexture();
            this.lightmapUpdateNeeded = false;
            this.mc.mcProfiler.endSection();
         }
      }

   }

   public float getNightVisionBrightness(EntityLivingBase var1, float var2) {
      int var3 = var1.getActivePotionEffect(Potion.nightVision).getDuration();
      return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin(((float)var3 - var2) * (float)Math.PI * 0.2F) * 0.3F;
   }

   public void updateCameraAndRender(float var1, long var2) {
      if (this.mc.thePlayer != null) {
         Scaffold var5 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
         if (var5.isEnabled() && (Boolean)var5.itemSpoof.getValue()) {
            int var6 = var5.getOriginalSlot();
            if (var6 >= 0) {
               this.x0 = this.mc.thePlayer.inventory.currentItem;
               this.mc.thePlayer.inventory.currentItem = var6;
            }
         }

         KillAura var19 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
         LagBlock var7 = (LagBlock)((LagBlock)Client.getModuleManager().getObjectForClass(LagBlock.class)).getModule();
         if (var19.isEnabled() && var19.isBlockingActive() || var7.isEnabled() && var7.shouldShowBlockAnimation()) {
            this.x9 = new ObjectWrapper(this.mc.thePlayer.getItemInUse());
            this.mc.thePlayer.itemInUse = this.mc.thePlayer.inventory.getCurrentItem();
            this.savedItemInUseCount = new ObjectWrapper(this.mc.thePlayer.getItemInUseCount());
            this.mc.thePlayer.itemInUseCount = 69000;
         }
      }

      Config.partialTicks = var1;
      this.updateOptiFine();
      boolean var18 = Display.isActive();
      if (!var18 && this.mc.gameSettings.pauseOnLostFocus && (!this.mc.gameSettings.touchscreen || !Mouse.isButtonDown(1))) {
         if (Minecraft.getSystemTime() - this.prevFrameTime > 500L) {
            this.mc.displayInGameMenu();
         }
      } else {
         this.prevFrameTime = Minecraft.getSystemTime();
      }

      this.mc.mcProfiler.startSection("mouse");
      if (var18 && Minecraft.isRunningOnMac && this.mc.inGameHasFocus && !Mouse.isInsideWindow()) {
         Mouse.setGrabbed(false);
         Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
         Mouse.setGrabbed(true);
      }

      if (this.mc.inGameHasFocus && var18) {
         this.mc.mouseHelper.mouseXYChange();
         float var20 = this.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
         float var22 = var20 * var20 * var20 * 8.0F;
         float var8 = (float)this.mc.mouseHelper.deltaX * var22;
         float var9 = (float)this.mc.mouseHelper.deltaY * var22;
         byte var10 = 1;
         if (this.mc.gameSettings.invertMouse) {
            var10 = -1;
         }

         if (this.mc.gameSettings.smoothCamera) {
            this.smoothCamYaw += var8;
            this.smoothCamPitch += var9;
            float var11 = var1 - this.smoothCamPartialTicks;
            this.smoothCamPartialTicks = var1;
            var8 = this.smoothCamYawFiltered * var11;
            var9 = this.x8 * var11;
            this.mc.thePlayer.setAngles(var8, var9 * (float)var10);
         } else {
            this.smoothCamYaw = 0.0F;
            this.smoothCamPitch = 0.0F;
            this.mc.thePlayer.setAngles(var8, var9 * (float)var10);
         }
      }

      this.mc.mcProfiler.endSection();
      if (!this.mc.skipRenderWorld) {
         anaglyphEnable = this.mc.gameSettings.anaglyph;
         ScaledResolution var21 = new ScaledResolution(this.mc);
         int var23 = var21.getScaledWidth();
         int var25 = var21.getScaledHeight();
         int var27 = Mouse.getX() * var23 / this.mc.displayWidth;
         int var28 = var25 - Mouse.getY() * var25 / this.mc.displayHeight - 1;
         int var29 = this.mc.gameSettings.limitFramerate;
         if (this.mc.theWorld != null) {
            this.mc.mcProfiler.startSection("level");
            int var12 = Math.min(Minecraft.getDebugFPS(), var29);
            var12 = Math.max(var12, 60);
            long var13 = System.nanoTime() - var2;
            long var15 = Math.max((long)(1000000000 / var12 / 4) - var13, 0L);
            this.renderWorld(var1, System.nanoTime() + var15);
            if (OpenGlHelper.shadersSupported) {
               this.mc.renderGlobal.renderEntityOutlineFramebuffer();
               if (this.theShaderGroup != null && this.useShader) {
                  GlStateManager.matrixMode(5890);
                  GlStateManager.pushMatrix();
                  GlStateManager.loadIdentity();
                  this.theShaderGroup.loadShaderGroup(var1);
                  GlStateManager.popMatrix();
               }

               this.mc.getFramebuffer().bindFramebuffer(true);
            }

            this.renderEndNanoTime = System.nanoTime();
            this.mc.mcProfiler.endStartSection("gui");
            if (!this.mc.gameSettings.hideGUI || this.mc.currentScreen != null) {
               GlStateManager.alphaFunc(516, 0.1F);
               this.mc.ingameGUI.renderGameOverlay(var1);
               if (this.mc.gameSettings.showFps && !this.mc.gameSettings.showDebugInfo) {
                  Config.drawDebugInfo();
               }

               if (this.mc.gameSettings.showDebugInfo) {
                  FrameTimeGraph.render(var21);
               }
            }

            this.mc.mcProfiler.endSection();
         } else {
            GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            this.setupOverlayRendering();
            this.renderEndNanoTime = System.nanoTime();
            TileEntityRendererDispatcher.instance.renderEngine = this.mc.getTextureManager();
            TileEntityRendererDispatcher.instance.fontRenderer = this.mc.fontRendererObj;
         }

         this.mc.mcProfiler.startSection("EventRenderPreScreen");
         ((Render2DLastEvent)EventBus.getEventForClass(Render2DLastEvent.class)).processScaledResolution(var21);
         this.mc.mcProfiler.endSection();
         if (this.mc.currentScreen != null) {
            GlStateManager.clear(256);

            try {
               if (Reflector.reflectorMethod_54.exists()) {
                  Reflector.invokeStatic(Reflector.reflectorMethod_54, new Object[]{this.mc.currentScreen, var27, var28, var1});
               } else {
                  this.mc.currentScreen.drawScreen(var27, var28, var1);
               }
            } catch (Throwable var17) {
               CrashReport var31 = CrashReport.makeCrashReport(var17, "Rendering screen");
               CrashReportCategory var14 = var31.makeCategory("Screen render details");
               var14.addCrashSectionCallable("Screen name", new EntityRenderer$2(this));
               var14.addCrashSectionCallable("Mouse location", new EntityRenderer$3(this, var27, var28));
               var14.addCrashSectionCallable("Screen size", new EntityRenderer$4(this, var21));
               throw new ReportedException(var31);
            }
         }

         this.mc.mcProfiler.startSection("EventRenderGuiLast");
         ((RenderGuiOverlayEvent)EventBus.getEventForClass(RenderGuiOverlayEvent.class)).processScaledResolution(var21);
         this.mc.mcProfiler.endSection();
         this.mc.mcProfiler.startSection("ClickGui");
         if (Client.INSTANCE != null && Client.getClickGui() != null) {
            GlStateManager.translate(0.0F, 0.0F, 500.0F);
            Client.getClickGui().renderClickGui(var27, var28);
            GlStateManager.translate(0.0F, 0.0F, -500.0F);
         }

         this.mc.mcProfiler.endSection();
         this.mc.mcProfiler.startSection("Notifications");
         GlStateManager.translate(0.0F, 0.0F, 1000.0F);
         NotificationManager.getInstance().flush();
         GlStateManager.translate(0.0F, 0.0F, -1000.0F);
         this.mc.mcProfiler.endSection();
      }

      this.checkGlError();
      this.updateLagometer();
      MemoryMonitor.updateStats();
      FrameTimeGraph.update();
      if (this.mc.gameSettings.profiler) {
         this.mc.gameSettings.showDebugProfilerChart = true;
      }

      if (this.x0 != -1) {
         this.mc.thePlayer.inventory.currentItem = this.x0;
         this.x0 = -1;
      }

      if (this.x9 != null) {
         this.mc.thePlayer.itemInUse = (ItemStack)this.x9.wrapped;
         this.x9 = null;
      }

      if (this.savedItemInUseCount != null) {
         this.mc.thePlayer.itemInUseCount = (Integer)this.savedItemInUseCount.wrapped;
         this.savedItemInUseCount = null;
      }

   }

   public void renderStreamIndicator(float var1) {
      this.setupOverlayRendering();
      this.mc.ingameGUI.renderStreamIndicator(new ScaledResolution(this.mc));
   }

   public boolean isDrawBlockOutline() {
      if (!this.drawBlockOutline) {
         return false;
      } else {
         Entity var2 = this.mc.getRenderViewEntity();
         boolean var3 = var2 instanceof EntityPlayer && !this.mc.gameSettings.hideGUI;
         if (var3 && !((EntityPlayer)var2).capabilities.allowEdit) {
            ItemStack var4 = ((EntityPlayer)var2).getCurrentEquippedItem();
            if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
               BlockPos var5 = this.mc.objectMouseOver.getBlockPos();
               IBlockState var6 = this.mc.theWorld.getBlockState(var5);
               Block var7 = var6.getBlock();
               if (this.mc.playerController.getCurrentGameType() == WorldSettings$GameType.SPECTATOR) {
                  var3 = ReflectorForge.isIBlockState(var6) && this.mc.theWorld.getTileEntity(var5) instanceof IInventory;
               } else {
                  var3 = var4 != null && (var4.canDestroy(var7) || var4.canPlaceOn(var7));
               }
            }
         }

         return var3;
      }
   }

   public void renderWorldDirections(float var1) {
      if (this.mc.gameSettings.showDebugInfo && !this.mc.gameSettings.hideGUI && !this.mc.thePlayer.hasReducedDebug() && !this.mc.gameSettings.reducedDebugInfo) {
         Entity var2 = this.mc.getRenderViewEntity();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         GlStateManager.depthMask(false);
         GlStateManager.pushMatrix();
         GlStateManager.matrixMode(5888);
         GlStateManager.loadIdentity();
         this.orientCamera(var1);
         GlStateManager.translate(0.0F, this.getEyeHeight(var2, var1), 0.0F);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, 0.005, 1.0E-4, 1.0E-4), 255, 0, 0, 255);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, 1.0E-4, 1.0E-4, 0.005), 0, 0, 255, 255);
         RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, 1.0E-4, 0.0033, 1.0E-4), 0, 255, 0, 255);
         GlStateManager.popMatrix();
         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
      }

   }

   public void renderWorld(float var1, long var2) {
      this.updateLightmap(var1);
      if (this.mc.getRenderViewEntity() == null) {
         this.mc.setRenderViewEntity(this.mc.thePlayer);
      }

      this.getMouseOver(var1);
      if (Config.isShaders()) {
         Shaders.beginRender(this.mc, var1, var2);
      }

      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      this.mc.mcProfiler.startSection("center");
      if (this.mc.gameSettings.anaglyph) {
         anaglyphField = 0;
         GlStateManager.colorMask(false, true, true, false);
         this.renderWorldPass(0, var1, var2);
         anaglyphField = 1;
         GlStateManager.colorMask(true, false, false, false);
         this.renderWorldPass(1, var1, var2);
         GlStateManager.colorMask(true, true, true, false);
      } else {
         this.renderWorldPass(2, var1, var2);
      }

      this.mc.mcProfiler.endSection();
   }

   public void renderWorldPass(int var1, float var2, long var3) {
      boolean var6 = Config.isShaders();
      if (var6) {
         Shaders.beginRenderPass(var1, var2, var3);
      }

      RenderGlobal var7 = this.mc.renderGlobal;
      EffectRenderer var8 = this.mc.effectRenderer;
      boolean var9 = this.isDrawBlockOutline();
      GlStateManager.enableCull();
      this.mc.mcProfiler.endStartSection("clear");
      if (var6) {
         Shaders.setViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      } else {
         GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
      }

      this.updateFogColor(var2);
      GlStateManager.clear(16640);
      if (var6) {
         Shaders.clearRenderBuffer();
      }

      this.mc.mcProfiler.endStartSection("camera");
      this.setupCameraTransform(var2, var1);
      if (var6) {
         Shaders.setCamera(var2);
      }

      ActiveRenderInfo.updateRenderInfo(this.mc.thePlayer, this.mc.gameSettings.thirdPersonView == 2);
      this.mc.mcProfiler.endStartSection("frustum");
      ClippingHelper var10 = ClippingHelperImpl.getInstance();
      this.mc.mcProfiler.endStartSection("culling");
      var10.C = Config.isShaders() && !Shaders.isFrustumCulling();
      Frustum var11 = new Frustum(var10);
      Entity var12 = this.mc.getRenderViewEntity();
      double var13 = var12.lastTickPosX + (var12.posX - var12.lastTickPosX) * (double)var2;
      double var15 = var12.lastTickPosY + (var12.posY - var12.lastTickPosY) * (double)var2;
      double var17 = var12.lastTickPosZ + (var12.posZ - var12.lastTickPosZ) * (double)var2;
      if (var6) {
         ShadersRender.setCameraPosition(var11, var13, var15, var17);
      } else {
         var11.setPosition(var13, var15, var17);
      }

      if ((Config.isSky() || Config.isSunMoon() || Config.isStars()) && !Shaders.isShadowPass) {
         this.setupFog(-1, var2);
         this.mc.mcProfiler.endStartSection("sky");
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         Project.gluPerspective(this.getFOVModifier(var2, true), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.farPlaneDistance);
         GlStateManager.matrixMode(5888);
         if (var6) {
            Shaders.beginSky();
         }

         var7.renderSky(var2, var1);
         if (var6) {
            Shaders.endSky();
         }

         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         Project.gluPerspective(this.getFOVModifier(var2, true), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.farPlaneDistance);
         GlStateManager.matrixMode(5888);
      } else {
         GlStateManager.disableBlend();
      }

      this.setupFog(0, var2);
      GlStateManager.shadeModel(7425);
      if (var12.posY + (double)var12.getEyeHeight() < (double)128.0F + (double)(this.mc.gameSettings.d5 * 128.0F)) {
         this.renderCloudsCheck(var7, var2, var1);
      }

      this.mc.mcProfiler.endStartSection("prepareterrain");
      this.setupFog(0, var2);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      RenderHelper.disableStandardItemLighting();
      this.mc.mcProfiler.endStartSection("terrain_setup");
      this.handleLoadVisibleChunksKey(var12, var2, var11, this.mc.thePlayer.isSpectator());
      if (var6) {
         ShadersRender.setupTerrain(var7, var12, (double)var2, var11, this.frameCounter++, this.mc.thePlayer.isSpectator());
      } else {
         var7.setupTerrain(var12, (double)var2, var11, this.frameCounter++, this.mc.thePlayer.isSpectator());
      }

      if (var1 == 0 || var1 == 2) {
         this.mc.mcProfiler.endStartSection("updatechunks");
         FrameTimeGraph.profilerTimer_3.start();
         this.mc.renderGlobal.updateChunks(var3);
         FrameTimeGraph.profilerTimer_3.stop();
      }

      this.mc.mcProfiler.endStartSection("terrain");
      FrameTimeGraph.profilerTimer_6.start();
      if (this.mc.gameSettings.smoothFps && var1 > 0) {
         this.mc.mcProfiler.endStartSection("finish");
         GL11.glFinish();
         this.mc.mcProfiler.endStartSection("terrain");
      }

      GlStateManager.matrixMode(5888);
      GlStateManager.pushMatrix();
      GlStateManager.disableAlpha();
      if (var6) {
         ShadersRender.beginTerrainSolid();
      }

      var7.renderBlockLayer(EnumWorldBlockLayer.SOLID, (double)var2, var1, var12);
      GlStateManager.enableAlpha();
      if (var6) {
         ShadersRender.beginTerrainCutoutMipped();
      }

      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, this.mc.gameSettings.mipmapLevels > 0);
      var7.renderBlockLayer(EnumWorldBlockLayer.CUTOUT_MIPPED, (double)var2, var1, var12);
      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
      if (var6) {
         ShadersRender.beginTerrainCutout();
      }

      var7.renderBlockLayer(EnumWorldBlockLayer.CUTOUT, (double)var2, var1, var12);
      this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
      if (var6) {
         ShadersRender.endTerrain();
      }

      FrameTimeGraph.profilerTimer_6.stop();
      GlStateManager.shadeModel(7424);
      GlStateManager.alphaFunc(516, 0.1F);
      if (!this.debugView) {
         GlStateManager.matrixMode(5888);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         RenderHelper.enableStandardItemLighting();
         this.mc.mcProfiler.endStartSection("entities");
         if (Reflector.reflectorMethod_73.exists()) {
            Reflector.invokeStatic(Reflector.reflectorMethod_73, new Object[]{0});
         }

         var7.renderEntities(var12, var11, var2);
         if (Reflector.reflectorMethod_73.exists()) {
            Reflector.invokeStatic(Reflector.reflectorMethod_73, new Object[]{-1});
         }

         RenderHelper.disableStandardItemLighting();
         this.disableLightmap();
         GlStateManager.matrixMode(5888);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         if (this.mc.objectMouseOver != null && var12.isInsideOfMaterial(Material.water) && var9) {
            EntityPlayer var19 = (EntityPlayer)var12;
            GlStateManager.disableAlpha();
            this.mc.mcProfiler.endStartSection("outline");
            var7.drawSelectionBox(var19, this.mc.objectMouseOver, 0, var2);
            GlStateManager.enableAlpha();
         }
      }

      GlStateManager.matrixMode(5888);
      GlStateManager.popMatrix();
      if (var9 && this.mc.objectMouseOver != null && !var12.isInsideOfMaterial(Material.water)) {
         EntityPlayer var20 = (EntityPlayer)var12;
         GlStateManager.disableAlpha();
         this.mc.mcProfiler.endStartSection("outline");
         if ((!Reflector.reflectorMethod_64.exists() || !Reflector.isReflectorMethod(Reflector.reflectorMethod_64, new Object[]{var7, var20, this.mc.objectMouseOver, 0, var20.getHeldItem(), var2})) && !this.mc.gameSettings.hideGUI) {
            var7.drawSelectionBox(var20, this.mc.objectMouseOver, 0, var2);
         }

         GlStateManager.enableAlpha();
      }

      if (!var7.damagedBlocks.isEmpty()) {
         this.mc.mcProfiler.endStartSection("destroyProgress");
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
         var7.drawBlockDamageTexture(Tessellator.getInstance(), Tessellator.getInstance().getWorldRenderer(), var12, var2);
         this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
         GlStateManager.disableBlend();
      }

      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableBlend();
      if (!this.debugView) {
         this.enableLightmap();
         this.mc.mcProfiler.endStartSection("litParticles");
         if (var6) {
            Shaders.beginLitParticles();
         }

         var8.renderLitParticles(var12, var2);
         RenderHelper.disableStandardItemLighting();
         this.setupFog(0, var2);
         this.mc.mcProfiler.endStartSection("particles");
         if (var6) {
            Shaders.beginParticles();
         }

         var8.renderParticles(var12, var2);
         if (var6) {
            Shaders.endParticles();
         }

         this.disableLightmap();
      }

      GlStateManager.depthMask(false);
      if (Config.isShaders()) {
         GlStateManager.depthMask(Shaders.isRainDepth());
      }

      GlStateManager.enableCull();
      this.mc.mcProfiler.endStartSection("weather");
      if (var6) {
         Shaders.beginWeather();
      }

      this.renderRainSnow(var2);
      if (var6) {
         Shaders.endWeather();
      }

      GlStateManager.depthMask(true);
      var7.renderWorldBorder(var12, var2);
      if (var6) {
         ShadersRender.renderHandSolid(this, var2, var1);
         Shaders.preWater();
      }

      GlStateManager.disableBlend();
      GlStateManager.enableCull();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.alphaFunc(516, 0.1F);
      this.setupFog(0, var2);
      GlStateManager.enableBlend();
      GlStateManager.depthMask(false);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GlStateManager.shadeModel(7425);
      this.mc.mcProfiler.endStartSection("translucent");
      if (var6) {
         Shaders.beginWater();
      }

      var7.renderBlockLayer(EnumWorldBlockLayer.TRANSLUCENT, (double)var2, var1, var12);
      if (var6) {
         Shaders.endWater();
      }

      if (Reflector.reflectorMethod_73.exists() && !this.debugView) {
         RenderHelper.enableStandardItemLighting();
         this.mc.mcProfiler.endStartSection("entities");
         Reflector.invokeStatic(Reflector.reflectorMethod_73, new Object[]{1});
         this.mc.renderGlobal.renderEntities(var12, var11, var2);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         Reflector.invokeStatic(Reflector.reflectorMethod_73, new Object[]{-1});
         RenderHelper.disableStandardItemLighting();
      }

      GlStateManager.shadeModel(7424);
      GlStateManager.depthMask(true);
      GlStateManager.enableCull();
      GlStateManager.disableBlend();
      GlStateManager.disableFog();
      if (var12.posY + (double)var12.getEyeHeight() >= (double)128.0F + (double)(this.mc.gameSettings.d5 * 128.0F)) {
         this.mc.mcProfiler.endStartSection("aboveClouds");
         this.renderCloudsCheck(var7, var2, var1);
      }

      this.renderHand(var2, var1);
      if (Reflector.reflectorMethod_53.exists()) {
         this.mc.mcProfiler.endStartSection("forge_render_last");
         Reflector.invokeStatic(Reflector.reflectorMethod_53, new Object[]{var7, var2});
      }

      this.mc.mcProfiler.endStartSection("hand");
      if (this.a && !Shaders.isShadowPass) {
         if (var6) {
            ShadersRender.renderHandTranslucent(this, var2, var1);
            Shaders.renderCompositeFinal();
         }

         GlStateManager.clear(256);
         if (var6) {
            ShadersRender.renderHandOverlays(this, var2, var1);
         } else {
            this.setupCameraTransformDefault(var2, var1);
         }

         this.renderWorldDirections(var2);
      }

      if (var6) {
         Shaders.endRender();
      }

   }

   public void renderHand(float var1, int var2) {
      GlStateManager.pushMatrix();
      GlStateManager.disableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.disableTexture2D();
      this.mc.mcProfiler.endStartSection("eventRender3D");
      ((Render3DEvent)EventBus.getEventForClass(Render3DEvent.class)).dispatch(var1, 0, 0, 0);
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.cullFace(1029);
      GlStateManager.popMatrix();
   }

   public void renderCloudsCheck(RenderGlobal var1, float var2, int var3) {
      if (this.mc.gameSettings.renderDistanceChunks >= 4 && !Config.isCloudsOff() && Shaders.isGameSettings(this.mc.gameSettings)) {
         this.mc.mcProfiler.endStartSection("clouds");
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         Project.gluPerspective(this.getFOVModifier(var2, true), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.farPlaneDistance * 4.0F);
         GlStateManager.matrixMode(5888);
         GlStateManager.pushMatrix();
         this.setupFog(0, var2);
         var1.renderClouds(var2, var3);
         GlStateManager.disableFog();
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5889);
         GlStateManager.loadIdentity();
         Project.gluPerspective(this.getFOVModifier(var2, true), (float)this.mc.displayWidth / (float)this.mc.displayHeight, 0.05F, this.farPlaneDistance);
         GlStateManager.matrixMode(5888);
      }

   }

   public void addRainParticles() {
      float var2 = this.mc.theWorld.getRainStrength(1.0F);
      if (!Config.isRainFancy()) {
         var2 /= 2.0F;
      }

      if (var2 != 0.0F && Config.isRainSplash()) {
         this.random.setSeed((long)this.rendererUpdateCount * 312987231L);
         Entity var3 = this.mc.getRenderViewEntity();
         WorldClient var4 = this.mc.theWorld;
         BlockPos var5 = new BlockPos(var3);
         byte var6 = 10;
         double var7 = (double)0.0F;
         double var9 = (double)0.0F;
         double var11 = (double)0.0F;
         int var13 = 0;
         int var14 = (int)(100.0F * var2 * var2);
         if (this.mc.gameSettings.particleSetting == 1) {
            var14 >>= 1;
         } else if (this.mc.gameSettings.particleSetting == 2) {
            var14 = 0;
         }

         for(int var15 = 0; var15 < var14; ++var15) {
            BlockPos var16 = ((World)var4).getPrecipitationHeight(var5.add(this.random.nextInt(var6) - this.random.nextInt(var6), 0, this.random.nextInt(var6) - this.random.nextInt(var6)));
            BiomeGenBase var17 = ((World)var4).getBiomeGenForCoords(var16);
            BlockPos var18 = var16.down();
            Block var19 = ((World)var4).getBlockState(var18).getBlock();
            if (var16.getY() <= var5.getY() + var6 && var16.getY() >= var5.getY() - var6 && var17.canRain() && var17.getFloatTemperature(var16) >= 0.15F) {
               double var20 = this.random.nextDouble();
               double var22 = this.random.nextDouble();
               if (var19.getMaterial() == Material.lava) {
                  this.mc.theWorld.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, (double)var16.getX() + var20, (double)((float)var16.getY() + 0.1F) - var19.getBlockBoundsMinY(), (double)var16.getZ() + var22, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               } else if (var19.getMaterial() != Material.air) {
                  var19.setBlockBoundsBasedOnState(var4, var18);
                  ++var13;
                  if (this.random.nextInt(var13) == 0) {
                     var7 = (double)var18.getX() + var20;
                     var9 = (double)((float)var18.getY() + 0.1F) + var19.getBlockBoundsMaxY() - (double)1.0F;
                     var11 = (double)var18.getZ() + var22;
                  }

                  this.mc.theWorld.spawnParticle(EnumParticleTypes.WATER_DROP, (double)var18.getX() + var20, (double)((float)var18.getY() + 0.1F) + var19.getBlockBoundsMaxY(), (double)var18.getZ() + var22, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               }
            }
         }

         if (var13 > 0 && this.random.nextInt(3) < this.rainSoundCounter++) {
            this.rainSoundCounter = 0;
            if (var9 > (double)(var5.getY() + 1) && ((World)var4).getPrecipitationHeight(var5).getY() > MathHelper.floorFloat((float)var5.getY())) {
               this.mc.theWorld.playSound(var7, var9, var11, "ambient.weather.rain", 0.1F, 0.5F, false);
            } else {
               this.mc.theWorld.playSound(var7, var9, var11, "ambient.weather.rain", 0.2F, 1.0F, false);
            }
         }
      }

   }

   public void renderRainSnow(float var1) {
      if (Reflector.reflectorMethod_91.exists()) {
         WorldProvider var3 = this.mc.theWorld.provider;
         Object var4 = Reflector.invokeObject(var3, Reflector.reflectorMethod_91, new Object[0]);
         if (var4 != null) {
            Reflector.invoke(var4, Reflector.reflectorMethod_95, new Object[]{var1, this.mc.theWorld, this.mc});
            return;
         }
      }

      float var50 = this.mc.theWorld.getRainStrength(var1);
      if (var50 > 0.0F) {
         if (Config.isRainOff()) {
            return;
         }

         this.enableLightmap();
         Entity var51 = this.mc.getRenderViewEntity();
         WorldClient var5 = this.mc.theWorld;
         int var6 = MathHelper.floorDouble(var51.posX);
         int var7 = MathHelper.floorDouble(var51.posY);
         int var8 = MathHelper.floorDouble(var51.posZ);
         Tessellator var9 = Tessellator.getInstance();
         WorldRenderer var10 = var9.getWorldRenderer();
         GlStateManager.disableCull();
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.alphaFunc(516, 0.1F);
         double var11 = var51.lastTickPosX + (var51.posX - var51.lastTickPosX) * (double)var1;
         double var13 = var51.lastTickPosY + (var51.posY - var51.lastTickPosY) * (double)var1;
         double var15 = var51.lastTickPosZ + (var51.posZ - var51.lastTickPosZ) * (double)var1;
         int var17 = MathHelper.floorDouble(var13);
         byte var18 = 5;
         if (Config.isRainFancy()) {
            var18 = 10;
         }

         byte var19 = -1;
         float var20 = (float)this.rendererUpdateCount + var1;
         var10.setTranslation(-var11, -var13, -var15);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         BlockPos$MutableBlockPos var21 = new BlockPos$MutableBlockPos();

         for(int var22 = var8 - var18; var22 <= var8 + var18; ++var22) {
            for(int var23 = var6 - var18; var23 <= var6 + var18; ++var23) {
               int var24 = (var22 - var8 + 16) * 32 + var23 - var6 + 16;
               double var25 = (double)this.rainXCoords[var24] * (double)0.5F;
               double var27 = (double)this.rainYCoords[var24] * (double)0.5F;
               var21.set(var23, 0, var22);
               BiomeGenBase var29 = ((World)var5).getBiomeGenForCoords(var21);
               if (var29.canRain() || var29.getEnableSnow()) {
                  int var30 = ((World)var5).getPrecipitationHeight(var21).getY();
                  int var31 = var7 - var18;
                  int var32 = var7 + var18;
                  if (var31 < var30) {
                     var31 = var30;
                  }

                  if (var32 < var30) {
                     var32 = var30;
                  }

                  int var33 = var30;
                  if (var30 < var17) {
                     var33 = var17;
                  }

                  if (var31 != var32) {
                     this.random.setSeed((long)(var23 * var23 * 3121 + var23 * 45238971 ^ var22 * var22 * 418711 + var22 * 13761));
                     var21.set(var23, var31, var22);
                     float var34 = var29.getFloatTemperature(var21);
                     if (((World)var5).getWorldChunkManager().getTemperatureAtHeight(var34, var30) >= 0.15F) {
                        if (var19 != 0) {
                           if (var19 >= 0) {
                              var9.draw();
                           }

                           var19 = 0;
                           this.mc.getTextureManager().bindTexture(locationRainPng);
                           var10.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                        }

                        double var35 = ((double)(this.rendererUpdateCount + var23 * var23 * 3121 + var23 * 45238971 + var22 * var22 * 418711 + var22 * 13761 & 31) + (double)var1) / (double)32.0F * ((double)3.0F + this.random.nextDouble());
                        double var37 = (double)((float)var23 + 0.5F) - var51.posX;
                        double var39 = (double)((float)var22 + 0.5F) - var51.posZ;
                        float var41 = MathHelper.sqrt_double(var37 * var37 + var39 * var39) / (float)var18;
                        float var42 = ((1.0F - var41 * var41) * 0.5F + 0.5F) * var50;
                        var21.set(var23, var33, var22);
                        int var43 = ((World)var5).getCombinedLight(var21, 0);
                        int var44 = var43 >> 16 & '\uffff';
                        int var45 = var43 & '\uffff';
                        var10.pos((double)var23 - var25 + (double)0.5F, (double)var31, (double)var22 - var27 + (double)0.5F).tex((double)0.0F, (double)var31 * (double)0.25F + var35).color(1.0F, 1.0F, 1.0F, var42).lightmap(var44, var45).w();
                        var10.pos((double)var23 + var25 + (double)0.5F, (double)var31, (double)var22 + var27 + (double)0.5F).tex((double)1.0F, (double)var31 * (double)0.25F + var35).color(1.0F, 1.0F, 1.0F, var42).lightmap(var44, var45).w();
                        var10.pos((double)var23 + var25 + (double)0.5F, (double)var32, (double)var22 + var27 + (double)0.5F).tex((double)1.0F, (double)var32 * (double)0.25F + var35).color(1.0F, 1.0F, 1.0F, var42).lightmap(var44, var45).w();
                        var10.pos((double)var23 - var25 + (double)0.5F, (double)var32, (double)var22 - var27 + (double)0.5F).tex((double)0.0F, (double)var32 * (double)0.25F + var35).color(1.0F, 1.0F, 1.0F, var42).lightmap(var44, var45).w();
                     } else {
                        if (var19 != 1) {
                           if (var19 >= 0) {
                              var9.draw();
                           }

                           var19 = 1;
                           this.mc.getTextureManager().bindTexture(locationSnowPng);
                           var10.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                        }

                        double var52 = (double)(((float)(this.rendererUpdateCount & 511) + var1) / 512.0F);
                        double var53 = this.random.nextDouble() + (double)var20 * 0.01 * (double)((float)this.random.nextGaussian());
                        double var54 = this.random.nextDouble() + (double)(var20 * (float)this.random.nextGaussian()) * 0.001;
                        double var55 = (double)((float)var23 + 0.5F) - var51.posX;
                        double var56 = (double)((float)var22 + 0.5F) - var51.posZ;
                        float var57 = MathHelper.sqrt_double(var55 * var55 + var56 * var56) / (float)var18;
                        float var46 = ((1.0F - var57 * var57) * 0.3F + 0.5F) * var50;
                        var21.set(var23, var33, var22);
                        int var47 = (((World)var5).getCombinedLight(var21, 0) * 3 + 15728880) / 4;
                        int var48 = var47 >> 16 & '\uffff';
                        int var49 = var47 & '\uffff';
                        var10.pos((double)var23 - var25 + (double)0.5F, (double)var31, (double)var22 - var27 + (double)0.5F).tex((double)0.0F + var53, (double)var31 * (double)0.25F + var52 + var54).color(1.0F, 1.0F, 1.0F, var46).lightmap(var48, var49).w();
                        var10.pos((double)var23 + var25 + (double)0.5F, (double)var31, (double)var22 + var27 + (double)0.5F).tex((double)1.0F + var53, (double)var31 * (double)0.25F + var52 + var54).color(1.0F, 1.0F, 1.0F, var46).lightmap(var48, var49).w();
                        var10.pos((double)var23 + var25 + (double)0.5F, (double)var32, (double)var22 + var27 + (double)0.5F).tex((double)1.0F + var53, (double)var32 * (double)0.25F + var52 + var54).color(1.0F, 1.0F, 1.0F, var46).lightmap(var48, var49).w();
                        var10.pos((double)var23 - var25 + (double)0.5F, (double)var32, (double)var22 - var27 + (double)0.5F).tex((double)0.0F + var53, (double)var32 * (double)0.25F + var52 + var54).color(1.0F, 1.0F, 1.0F, var46).lightmap(var48, var49).w();
                     }
                  }
               }
            }
         }

         if (var19 >= 0) {
            var9.draw();
         }

         var10.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
         GlStateManager.enableCull();
         GlStateManager.disableBlend();
         GlStateManager.alphaFunc(516, 0.1F);
         this.disableLightmap();
      }

   }

   public void setupOverlayRendering() {
      ScaledResolution var1 = new ScaledResolution(this.mc);
      GlStateManager.clear(256);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.ortho((double)0.0F, var1.getScaledWidth_double(), var1.getScaledHeight_double(), (double)0.0F, (double)1000.0F, (double)3000.0F);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      GlStateManager.translate(0.0F, 0.0F, -2000.0F);
   }

   public void updateFogColor(float var1) {
      WorldClient var3 = this.mc.theWorld;
      Entity var4 = this.mc.getRenderViewEntity();
      float var5 = 0.25F + 0.75F * (float)this.mc.gameSettings.renderDistanceChunks / 32.0F;
      var5 = 1.0F - (float)Math.pow((double)var5, (double)0.25F);
      Vec3 var6 = ((World)var3).getSkyColorBody(this.mc.getRenderViewEntity(), var1);
      var6 = CustomColors.computeVec3_2(var6, var3, this.mc.getRenderViewEntity(), var1);
      float var7 = (float)var6.xCoord;
      float var8 = (float)var6.yCoord;
      float var9 = (float)var6.zCoord;
      Vec3 var10 = ((World)var3).getFogColor(var1);
      var10 = CustomColors.computeVec3(var10, var3, this.mc.getRenderViewEntity(), var1);
      this.fogColorRed = (float)var10.xCoord;
      this.fogColorGreen = (float)var10.yCoord;
      this.fogColorBlue = (float)var10.zCoord;
      if (this.mc.gameSettings.renderDistanceChunks >= 4) {
         double var11 = (double)-1.0F;
         Vec3 var13 = MathHelper.sin(((World)var3).getCelestialAngleRadians(var1)) > 0.0F ? new Vec3(var11, (double)0.0F, (double)0.0F) : new Vec3((double)1.0F, (double)0.0F, (double)0.0F);
         float var14 = (float)var4.getLook(var1).dotProduct(var13);
         if (var14 < 0.0F) {
            var14 = 0.0F;
         }

         if (var14 > 0.0F) {
            float[] var15 = var3.provider.calcSunriseSunsetColors(((World)var3).getCelestialAngle(var1), var1);
            if (var15 != null) {
               var14 *= var15[3];
               this.fogColorRed = this.fogColorRed * (1.0F - var14) + var15[0] * var14;
               this.fogColorGreen = this.fogColorGreen * (1.0F - var14) + var15[1] * var14;
               this.fogColorBlue = this.fogColorBlue * (1.0F - var14) + var15[2] * var14;
            }
         }
      }

      this.fogColorRed += (var7 - this.fogColorRed) * var5;
      this.fogColorGreen += (var8 - this.fogColorGreen) * var5;
      this.fogColorBlue += (var9 - this.fogColorBlue) * var5;
      float var23 = ((World)var3).getRainStrength(var1);
      if (var23 > 0.0F) {
         float var12 = 1.0F - var23 * 0.5F;
         float var25 = 1.0F - var23 * 0.4F;
         this.fogColorRed *= var12;
         this.fogColorGreen *= var12;
         this.fogColorBlue *= var25;
      }

      float var24 = ((World)var3).getThunderStrength(var1);
      if (var24 > 0.0F) {
         float var26 = 1.0F - var24 * 0.5F;
         this.fogColorRed *= var26;
         this.fogColorGreen *= var26;
         this.fogColorBlue *= var26;
      }

      Block var27 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var4, var1);
      if (this.cloudFog) {
         Vec3 var29 = ((World)var3).drawCloudsBody(var1);
         this.fogColorRed = (float)var29.xCoord;
         this.fogColorGreen = (float)var29.yCoord;
         this.fogColorBlue = (float)var29.zCoord;
      } else if (var27.getMaterial() == Material.water) {
         float var30 = (float)EnchantmentHelper.e(var4) * 0.2F;
         var30 = Config.clamp(var30, 0.0F, 0.6F);
         if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).isPotionActive(Potion.waterBreathing)) {
            var30 = var30 * 0.3F + 0.6F;
         }

         this.fogColorRed = 0.02F + var30;
         this.fogColorGreen = 0.02F + var30;
         this.fogColorBlue = 0.2F + var30;
         Vec3 var34 = CustomColors.computeVec3(this.mc.theWorld, this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY + (double)1.0F, this.mc.getRenderViewEntity().posZ);
         if (var34 != null) {
            this.fogColorRed = (float)var34.xCoord;
            this.fogColorGreen = (float)var34.yCoord;
            this.fogColorBlue = (float)var34.zCoord;
         }
      } else if (var27.getMaterial() == Material.lava) {
         this.fogColorRed = 0.6F;
         this.fogColorGreen = 0.1F;
         this.fogColorBlue = 0.0F;
         Vec3 var32 = CustomColors.computeVec3_2(this.mc.theWorld, this.mc.getRenderViewEntity().posX, this.mc.getRenderViewEntity().posY + (double)1.0F, this.mc.getRenderViewEntity().posZ);
         if (var32 != null) {
            this.fogColorRed = (float)var32.xCoord;
            this.fogColorGreen = (float)var32.yCoord;
            this.fogColorBlue = (float)var32.zCoord;
         }
      }

      float var33 = this.prevLightBrightness + (this.lightBrightness - this.prevLightBrightness) * var1;
      this.fogColorRed *= var33;
      this.fogColorGreen *= var33;
      this.fogColorBlue *= var33;
      double var35 = (var4.lastTickPosY + (var4.posY - var4.lastTickPosY) * (double)var1) * var3.provider.getVoidFogYFactor();
      if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).isPotionActive(Potion.blindness)) {
         int var17 = ((EntityLivingBase)var4).getActivePotionEffect(Potion.blindness).getDuration();
         if (var17 < 20) {
            var35 *= (double)(1.0F - (float)var17 / 20.0F);
         } else {
            var35 = (double)0.0F;
         }
      }

      if (var35 < (double)1.0F) {
         if (var35 < (double)0.0F) {
            var35 = (double)0.0F;
         }

         var35 *= var35;
         this.fogColorRed = (float)((double)this.fogColorRed * var35);
         this.fogColorGreen = (float)((double)this.fogColorGreen * var35);
         this.fogColorBlue = (float)((double)this.fogColorBlue * var35);
      }

      if (this.bossColorModifier > 0.0F) {
         float var37 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * var1;
         this.fogColorRed = this.fogColorRed * (1.0F - var37) + this.fogColorRed * 0.7F * var37;
         this.fogColorGreen = this.fogColorGreen * (1.0F - var37) + this.fogColorGreen * 0.6F * var37;
         this.fogColorBlue = this.fogColorBlue * (1.0F - var37) + this.fogColorBlue * 0.6F * var37;
      }

      if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).isPotionActive(Potion.nightVision)) {
         float var38 = this.getNightVisionBrightness((EntityLivingBase)var4, var1);
         float var18 = 1.0F / this.fogColorRed;
         if (var18 > 1.0F / this.fogColorGreen) {
            var18 = 1.0F / this.fogColorGreen;
         }

         if (var18 > 1.0F / this.fogColorBlue) {
            var18 = 1.0F / this.fogColorBlue;
         }

         if (Float.isInfinite(var18)) {
            var18 = Math.nextAfter(var18, (double)0.0F);
         }

         this.fogColorRed = this.fogColorRed * (1.0F - var38) + this.fogColorRed * var18 * var38;
         this.fogColorGreen = this.fogColorGreen * (1.0F - var38) + this.fogColorGreen * var18 * var38;
         this.fogColorBlue = this.fogColorBlue * (1.0F - var38) + this.fogColorBlue * var18 * var38;
      }

      if (this.mc.gameSettings.anaglyph) {
         float var39 = (this.fogColorRed * 30.0F + this.fogColorGreen * 59.0F + this.fogColorBlue * 11.0F) / 100.0F;
         float var41 = (this.fogColorRed * 30.0F + this.fogColorGreen * 70.0F) / 100.0F;
         float var19 = (this.fogColorRed * 30.0F + this.fogColorBlue * 70.0F) / 100.0F;
         this.fogColorRed = var39;
         this.fogColorGreen = var41;
         this.fogColorBlue = var19;
      }

      if (Reflector.reflectorConstructor_5.exists()) {
         Object var40 = Reflector.newInstance(Reflector.reflectorConstructor_5, new Object[]{this, var4, var27, var1, this.fogColorRed, this.fogColorGreen, this.fogColorBlue});
         Reflector.postForgeEvent(var40);
         this.fogColorRed = Reflector.getFieldFloat(var40, Reflector.reflectorField_4, this.fogColorRed);
         this.fogColorGreen = Reflector.getFieldFloat(var40, Reflector.reflectorField_5, this.fogColorGreen);
         this.fogColorBlue = Reflector.getFieldFloat(var40, Reflector.reflectorField_6, this.fogColorBlue);
      }

      Shaders.setClearColor(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 0.0F);
   }

   public void setupFog(int var1, float var2) {
      this.isStandardFog = false;
      Entity var4 = this.mc.getRenderViewEntity();
      boolean var5 = false;
      if (var4 instanceof EntityPlayer) {
         var5 = ((EntityPlayer)var4).capabilities.isCreativeMode;
      }

      GL11.glFog(2918, this.setFogColorBuffer(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 1.0F));
      GL11.glNormal3f(0.0F, -1.0F, 0.0F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Block var6 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var4, var2);
      float var7 = -1.0F;
      if (Reflector.reflectorMethod_59.exists()) {
         var7 = Reflector.invokeStaticFloat(Reflector.reflectorMethod_59, new Object[]{this, var4, var6, var2, 0.1F});
      }

      if (var7 >= 0.0F) {
         GlStateManager.setFogDensity(var7);
      } else if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).isPotionActive(Potion.blindness)) {
         float var12 = 5.0F;
         int var13 = ((EntityLivingBase)var4).getActivePotionEffect(Potion.blindness).getDuration();
         if (var13 < 20) {
            var12 = 5.0F + (this.renderDistance - 5.0F) * (1.0F - (float)var13 / 20.0F);
         }

         GlStateManager.setFog(9729);
         if (var1 == -1) {
            GlStateManager.setFogStart(0.0F);
            GlStateManager.setFogEnd(var12 * 0.8F);
         } else {
            GlStateManager.setFogStart(var12 * 0.25F);
            GlStateManager.setFogEnd(var12);
         }

         if (GLContext.getCapabilities().GL_NV_fog_distance && Config.isFancyFogEnabled()) {
            GL11.glFogi(34138, 34139);
         }
      } else if (this.cloudFog) {
         GlStateManager.setFog(2048);
         GlStateManager.setFogDensity(0.1F);
      } else if (var6.getMaterial() == Material.water) {
         GlStateManager.setFog(2048);
         float var8 = Config.isClearWater() ? 0.02F : 0.1F;
         if (var4 instanceof EntityLivingBase && ((EntityLivingBase)var4).isPotionActive(Potion.waterBreathing)) {
            GlStateManager.setFogDensity(0.01F);
         } else {
            float var9 = 0.1F - (float)EnchantmentHelper.e(var4) * 0.03F;
            GlStateManager.setFogDensity(Config.clamp(var9, 0.0F, var8));
         }
      } else if (var6.getMaterial() == Material.lava) {
         GlStateManager.setFog(2048);
         GlStateManager.setFogDensity(2.0F);
      } else {
         float var11 = this.renderDistance;
         this.isStandardFog = true;
         GlStateManager.setFog(9729);
         if (var1 == -1) {
            GlStateManager.setFogStart(0.0F);
            GlStateManager.setFogEnd(var11);
         } else {
            GlStateManager.setFogStart(var11 * Config.getFogStart());
            GlStateManager.setFogEnd(var11);
         }

         if (GLContext.getCapabilities().GL_NV_fog_distance) {
            if (Config.isFancyFogEnabled()) {
               GL11.glFogi(34138, 34139);
            }

            if (Config.S8()) {
               GL11.glFogi(34138, 34140);
            }
         }

         if (this.mc.theWorld.provider.doesXZShowFog((int)var4.posX, (int)var4.posZ)) {
            GlStateManager.setFogStart(var11 * 0.05F);
            GlStateManager.setFogEnd(var11);
         }

         if (Reflector.reflectorMethod_65.exists()) {
            Reflector.invokeStatic(Reflector.reflectorMethod_65, new Object[]{this, var4, var6, var2, var1, var11});
         }
      }

      GlStateManager.enableColorMaterial();
      GlStateManager.enableFog();
      GlStateManager.colorMaterial(1028, 4608);
   }

   public FloatBuffer setFogColorBuffer(float var1, float var2, float var3, float var4) {
      if (Config.isShaders()) {
         Shaders.setFogColor(var1, var2, var3);
      }

      this.fogColorBuffer.clear();
      this.fogColorBuffer.put(var1).put(var2).put(var3).put(var4);
      this.fogColorBuffer.flip();
      return this.fogColorBuffer;
   }

   public MapItemRenderer getMapItemRenderer() {
      return this.theMapItemRenderer;
   }

   public void updateLagometer() {
      this.displayedServerLag = 0;
      if (Config.S6() && Config.isSingleProcessor()) {
         if (this.mc.isIntegratedServerRunning()) {
            IntegratedServer var2 = this.mc.getIntegratedServer();
            if (var2 != null) {
               boolean var3 = this.mc.u();
               if (!var3 && !(this.mc.currentScreen instanceof GuiDownloadTerrain)) {
                  if (this.serverLag > 0) {
                     FrameTimeGraph.profilerTimer_7.start();
                     Config.sleep((long)this.serverLag);
                     FrameTimeGraph.profilerTimer_7.stop();
                     this.displayedServerLag = this.serverLag;
                  }

                  long var4 = System.nanoTime() / 1000000L;
                  if (this.lastLagSampleTime != 0L && this.lastServerTickCount != 0) {
                     long var6 = var4 - this.lastLagSampleTime;
                     if (var6 < 0L) {
                        this.lastLagSampleTime = var4;
                        var6 = 0L;
                     }

                     if (var6 >= 50L) {
                        this.lastLagSampleTime = var4;
                        int var8 = var2.getTickCounter();
                        int var9 = var8 - this.lastServerTickCount;
                        if (var9 < 0) {
                           this.lastServerTickCount = var8;
                           var9 = 0;
                        }

                        if (var9 < 1 && this.serverLag < 100) {
                           this.serverLag += 2;
                        }

                        if (var9 > 1 && this.serverLag > 0) {
                           --this.serverLag;
                        }

                        this.lastServerTickCount = var8;
                     }
                  } else {
                     this.lastLagSampleTime = var4;
                     this.lastServerTickCount = var2.getTickCounter();
                     this.averageTickRate = 1.0F;
                     this.averageTickTime = 50.0F;
                  }
               } else {
                  if (this.mc.currentScreen instanceof GuiDownloadTerrain) {
                     Config.sleep(20L);
                  }

                  this.lastLagSampleTime = 0L;
                  this.lastServerTickCount = 0;
               }
            }
         }
      } else {
         this.lastLagSampleTime = 0L;
         this.lastServerTickCount = 0;
      }

   }

   public void updateOptiFine() {
      OpenGlErrorSuppressor.updateSuppressionWindow();
      if (!this.initialized) {
         ReflectionCleanupManager.initializeAll();
         CustomTextureManager.register();
         if (Config.getOsBitness() == 64 && Config.getJavaBitness() == 32) {
            Config.setJava64BitWarning(true);
         }

         this.initialized = true;
      }

      Config.updateFullscreen();
      WorldClient var1 = this.mc.theWorld;
      if (var1 != null) {
         if (Config.getNewVersion() != null) {
            String var2 = "HD_U".replace("HD_U", "HD Ultra").replace("L", "Light");
            String var3 = var2 + " " + Config.getNewVersion();
            ChatComponentText var4 = new ChatComponentText(I18n.format("of.message.newVersion", new Object[]{"§n" + var3 + "§r"}));
            var4.setChatStyle((new ChatStyle()).setChatClickEvent(new ClickEvent(ClickEvent$Action.OPEN_URL, "https://optifine.net/downloads")));
            this.mc.ingameGUI.getChatGUI().printChatMessage(var4);
            Config.setNewVersion((String)null);
         }

         if (Config.isJava64BitWarning()) {
            Config.setJava64BitWarning(false);
            ChatComponentText var5 = new ChatComponentText(I18n.format("of.message.java64Bit", new Object[0]));
            this.mc.ingameGUI.getChatGUI().printChatMessage(var5);
         }
      }

      if (this.mc.currentScreen instanceof GuiMainMenu) {
         this.showBirthdayMessage((GuiMainMenu)this.mc.currentScreen);
      }

      if (this.lastWorld != var1) {
         RandomEntities.onWorldChanged(this.lastWorld, var1);
         Config.updateThreadPriorities();
         this.lastLagSampleTime = 0L;
         this.lastServerTickCount = 0;
         this.lastWorld = var1;
      }

      if (!this.updateFxaaShader(Shaders.configAntialiasingLevel)) {
         Shaders.configAntialiasingLevel = 0;
      }

      if (this.mc.currentScreen != null && this.mc.currentScreen.getClass() == GuiChat.class) {
         this.mc.displayGuiScreen(new GuiChatOF((GuiChat)this.mc.currentScreen));
      }

   }

   public void checkGlError() {
      if (this.mc.theWorld != null && Config.isShowGlErrors() && RateLimiter.tryAcquire("CheckGlErrorFrameFinish", 10000L)) {
         int var1 = GlStateManager.getError();
         if (var1 != 0 && OpenGlErrorSuppressor.matches(var1)) {
            String var2 = Config.getGlErrorString(var1);
            ChatComponentText var3 = new ChatComponentText(I18n.format("of.message.openglError", new Object[]{var1, var2}));
            this.mc.ingameGUI.getChatGUI().printChatMessage(var3);
         }
      }

   }

   public void showBirthdayMessage(GuiMainMenu var1) {
      try {
         String var2 = null;
         Calendar var3 = Calendar.getInstance();
         var3.setTime(new Date());
         int var4 = var3.get(5);
         int var5 = var3.get(2) + 1;
         if (var4 == 8 && var5 == 4) {
            var2 = "Happy birthday, OptiFine!";
         }

         if (var4 == 14 && var5 == 8) {
            var2 = "Happy birthday, sp614x!";
         }

         if (var2 == null) {
            return;
         }

         Reflector.setFieldValue(var1, Reflector.reflectorField_31, var2);
      } catch (Throwable var6) {
      }

   }

   public boolean updateFxaaShader(int var1) {
      if (!OpenGlHelper.isFramebufferEnabled()) {
         return false;
      } else if (this.theShaderGroup != null && this.theShaderGroup != this.cachedShaderGroups[2] && this.theShaderGroup != this.cachedShaderGroups[4]) {
         return true;
      } else if (var1 != 2 && var1 != 4) {
         if (this.theShaderGroup == null) {
            return true;
         } else {
            this.theShaderGroup.deleteShaderGroup();
            this.theShaderGroup = null;
            return true;
         }
      } else if (this.theShaderGroup != null && this.theShaderGroup == this.cachedShaderGroups[var1]) {
         return true;
      } else if (this.mc.theWorld == null) {
         return true;
      } else {
         this.loadShader(new ResourceLocation("shaders/post/fxaa_of_" + var1 + "x.json"));
         this.cachedShaderGroups[var1] = this.theShaderGroup;
         return this.useShader;
      }
   }

   public void handleLoadVisibleChunksKey(Entity var1, float var2, ICamera var3, boolean var4) {
      int var5 = 201435902;
      if (this.loadVisibleChunksRequested) {
         this.loadVisibleChunksRequested = false;
         this.loadVisibleChunks(var1, (double)var2, var3, var4);
         this.mc.ingameGUI.getChatGUI().deleteChatLine(var5);
      }

      if (Keyboard.isKeyDown(61) && Keyboard.isKeyDown(38)) {
         if (this.mc.currentScreen != null) {
            return;
         }

         this.loadVisibleChunksRequested = true;
         ChatComponentText var6 = new ChatComponentText(I18n.format("of.message.loadingVisibleChunks", new Object[0]));
         this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(var6, var5);
      }

   }

   public void loadVisibleChunks(Entity var1, double var2, ICamera var4, boolean var5) {
      int var7 = this.mc.gameSettings.chunkUpdates;
      boolean var8 = this.mc.gameSettings.lazyChunkLoading;

      try {
         this.mc.gameSettings.chunkUpdates = 1000;
         this.mc.gameSettings.lazyChunkLoading = false;
         RenderGlobal var9 = Config.getRenderGlobal();
         int var10 = var9.getLoadedChunkCount();
         long var11 = System.currentTimeMillis();
         Config.info("Loading visible chunks");
         long var13 = System.currentTimeMillis() + 5000L;
         int var15 = 0;
         boolean var16 = false;

         do {
            var16 = false;

            for(int var17 = 0; var17 < 100; ++var17) {
               var9.displayListEntitiesDirty = true;
               var9.setupTerrain(var1, var2, var4, this.frameCounter++, var5);
               if (!var9.isChunkUpdateComplete()) {
                  var16 = true;
               }

               var15 += var9.getPendingChunkUpdateCount();

               while(!var9.isChunkUpdateComplete()) {
                  var9.updateChunks(System.nanoTime() + 1000000000L);
               }

               var15 -= var9.getPendingChunkUpdateCount();
               if (!var16) {
                  break;
               }
            }

            if (var9.getLoadedChunkCount() != var10) {
               var16 = true;
               var10 = var9.getLoadedChunkCount();
            }

            if (System.currentTimeMillis() > var13) {
               Config.logInfo("Chunks loaded: " + var15);
               var13 = System.currentTimeMillis() + 5000L;
            }
         } while(var16);

         Config.logInfo("Chunks loaded: " + var15);
         Config.logInfo("Finished loading visible chunks");
         RenderChunk.renderChunksUpdated = 0;
      } finally {
         this.mc.gameSettings.chunkUpdates = var7;
         this.mc.gameSettings.lazyChunkLoading = var8;
      }

   }

   static {
      shaderCount = shaderResourceLocations.length;
   }
}
