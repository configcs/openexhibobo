package net.minecraft.client;

import client.event.BlockAnimationEvent;
import client.event.BlockPlaceEvent;
import client.event.EventBus;
import client.event.GameTickEvent;
import client.event.KeyPressEvent;
import client.event.MouseButtonEvent;
import client.event.MouseEvent;
import client.event.PostTickEvent;
import client.event.RenderWorldEvent;
import client.event.ScreenOpenEvent;
import client.event.UpdateEvent;
import client.gui.ClientMainMenu;
import client.gui.ImGuiScreen;
import client.gui.click.ClickGuiSettings;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.minecraft.RawInputMouseHelper;
import client.module.combat.Bypass;
import client.module.misc.OldAnimations;
import client.module.misc.Performance;
import client.module.player.NoHitDelay;
import client.util.RawInputManager;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import exhibition.Client;
import exhibition.gui.click.ClickGui;
import exhibition.gui.click.virtue.VirtueClickGui;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import exhibition.management.keybinding.KeyHandler;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.other.Spotify;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.MusicTicker$MusicType;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMemoryErrorScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.gui.stream.GuiStreamUnavailable;
import net.minecraft.client.main.GameConfiguration;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.resources.ResourceIndex;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.ResourcePackRepository$Entry;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.stream.IStream;
import net.minecraft.client.stream.NullStream;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer$EnumChatVisibility;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.profiler.Profiler$Result;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MinecraftError;
import net.minecraft.util.MouseHelper;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Session;
import net.minecraft.util.Timer;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

public class Minecraft implements IThreadListener, IPlayerUsage {
   public static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation locationMojangPng = new ResourceLocation("textures/logo.png");
   public static final boolean isRunningOnMac = Util.getOSType() == Util$EnumOS.OSX;
   public static byte[] memoryReserve = new byte[10485760];
   public static final List macDisplayModes = Lists.newArrayList(new DisplayMode[]{new DisplayMode(2560, 1600), new DisplayMode(2880, 1800)});
   public final File fileResourcepacks;
   public final PropertyMap twitchDetails;
   public final PropertyMap profileProperties;
   public ServerData currentServerData;
   public TextureManager renderEngine;
   public static Minecraft theMinecraft;
   public PlayerControllerMP playerController;
   public boolean fullscreen;
   public boolean enableGLErrorChecking = true;
   public boolean hasCrashed;
   public CrashReport crashReporter;
   public int displayWidth;
   public int displayHeight;
   public boolean connectedToRealms = false;
   public Timer timer = new Timer(20.0F);
   public PlayerUsageSnooper usageSnooper = new PlayerUsageSnooper("client", this, MinecraftServer.getCurrentTimeMillis());
   public WorldClient theWorld;
   public RenderGlobal renderGlobal;
   public RenderManager renderManager;
   public RenderItem renderItem;
   public ItemRenderer itemRenderer;
   public EntityPlayerSP thePlayer;
   public Entity renderViewEntity;
   public Entity pointedEntity;
   public EffectRenderer effectRenderer;
   public Session session;
   public boolean w;
   public FontRenderer fontRendererObj;
   public FontRenderer standardGalacticFontRenderer;
   public GuiScreen currentScreen;
   public LoadingScreenRenderer loadingScreen;
   public EntityRenderer entityRenderer;
   public int leftClickCounter;
   public int d;
   public int wO;
   public IntegratedServer theIntegratedServer;
   public GuiAchievement guiAchievement;
   public GuiIngame ingameGUI;
   public boolean skipRenderWorld;
   public MovingObjectPosition objectMouseOver;
   public GameSettings gameSettings;
   public MouseHelper mouseHelper;
   public final File mcDataDir;
   public final File fileAssets;
   public final String launchedVersion;
   public final Proxy proxy;
   public ISaveFormat saveLoader;
   public static int debugFPS;
   public int rightClickDelayTimer;
   public String serverName;
   public int serverPort;
   public boolean inGameHasFocus;
   long systemTime = getSystemTime();
   public int u;
   public final FrameTimer frameTimer = new FrameTimer();
   long startNanoTime = System.nanoTime();
   public int wn;
   public final boolean Y;
   public final boolean t;
   public NetworkManager myNetworkManager;
   public boolean integratedServerIsRunning;
   public final Profiler mcProfiler = new Profiler();
   public long debugCrashKeyPressTime = -1L;
   public IReloadableResourceManager mcResourceManager;
   public final IMetadataSerializer metadataSerializer_ = new IMetadataSerializer();
   public final List defaultResourcePacks = Lists.newArrayList();
   public final DefaultResourcePack mcDefaultResourcePack;
   public ResourcePackRepository mcResourcePackRepository;
   public LanguageManager mcLanguageManager;
   public IStream stream;
   public Framebuffer framebufferMc;
   public TextureMap textureMapBlocks;
   public SoundHandler mcSoundHandler;
   public MusicTicker mcMusicTicker;
   public ResourceLocation mojangLogo;
   public final MinecraftSessionService sessionService;
   public SkinManager skinManager;
   public final Queue scheduledTasks = Queues.newArrayDeque();
   public long F = 0L;
   public final Thread mcThread = Thread.currentThread();
   public ModelManager modelManager;
   public BlockRendererDispatcher blockRenderDispatcher;
   volatile boolean running = true;
   public String debug = "";
   public boolean Z = false;
   public boolean wD = false;
   public boolean m = false;
   public boolean renderChunksMany = true;
   long debugUpdateTime = getSystemTime();
   int fpsCounter;
   long prevFrameTime = -1L;
   public String debugProfilerName = "root";
   public boolean wp = false;

   public Minecraft(GameConfiguration var1) {
      theMinecraft = this;
      this.mcDataDir = var1.folderInfo.mcDataDir;
      this.fileAssets = var1.folderInfo.assetsDir;
      this.fileResourcepacks = var1.folderInfo.resourcePacksDir;
      this.launchedVersion = var1.gameInfo.version;
      this.twitchDetails = var1.userInfo.userProperties;
      this.profileProperties = var1.userInfo.profileProperties;
      this.mcDefaultResourcePack = new DefaultResourcePack(new ResourceIndex(var1.folderInfo.assetsDir, var1.folderInfo.assetIndex).getResourceMap());
      this.proxy = var1.userInfo.proxy == null ? Proxy.NO_PROXY : var1.userInfo.proxy;
      this.sessionService = new YggdrasilAuthenticationService(var1.userInfo.proxy, UUID.randomUUID().toString()).createMinecraftSessionService();
      this.session = var1.userInfo.session;
      logger.info("Setting user: " + this.session.N());
      logger.info("(Session ID is " + this.session.getSessionID() + ")");
      this.t = var1.gameInfo.isDemo;
      this.displayWidth = var1.displayInfo.width > 0 ? var1.displayInfo.width : 1;
      this.displayHeight = var1.displayInfo.height > 0 ? var1.displayInfo.height : 1;
      this.d = var1.displayInfo.width;
      this.wO = var1.displayInfo.height;
      this.fullscreen = var1.displayInfo.fullscreen;
      this.Y = isJvm64bit();
      this.theIntegratedServer = new IntegratedServer(this);
      if (var1.serverInfo.serverName != null) {
         this.serverName = var1.serverInfo.serverName;
         this.serverPort = var1.serverInfo.serverPort;
      }

      ImageIO.setUseCache(false);
      Bootstrap.register();
   }

   public void run() {
      this.running = true;

      try {
         this.startGame();
      } catch (Throwable var12) {
         CrashReport var3 = CrashReport.makeCrashReport(var12, "Initializing game");
         var3.makeCategory("Initialization");
         this.displayCrashReport(this.addGraphicsAndWorldToCrashReport(var3));
         return;
      }

      try {
         while (this.running) {
            if (this.hasCrashed && this.crashReporter != null) {
               this.displayCrashReport(this.crashReporter);
            } else {
               try {
                  this.runGameLoop();
               } catch (OutOfMemoryError var11) {
                  this.freeMemory();
                  this.displayGuiScreen(new GuiMemoryErrorScreen());
                  System.gc();
               }
            }
         }

         return;
      } catch (MinecraftError var13) {
      } catch (ReportedException var14) {
         this.addGraphicsAndWorldToCrashReport(var14.getCrashReport());
         this.freeMemory();
         logger.fatal("Reported exception thrown!", var14);
         this.displayCrashReport(var14.getCrashReport());
      } catch (Throwable var15) {
         CrashReport var17 = this.addGraphicsAndWorldToCrashReport(new CrashReport("Unexpected error", var15));
         this.freeMemory();
         logger.fatal("Unreported exception thrown!", var15);
         this.displayCrashReport(var17);
      } finally {
         this.shutdownMinecraftApplet();
      }
   }

   public void startGame() throws LWJGLException, IOException {
      this.gameSettings = new GameSettings(this, this.mcDataDir);
      this.defaultResourcePacks.add(this.mcDefaultResourcePack);
      this.startTimerHackThread();
      if (this.gameSettings.overrideHeight > 0 && this.gameSettings.overrideWidth > 0) {
         this.displayWidth = this.gameSettings.overrideWidth;
         this.displayHeight = this.gameSettings.overrideHeight;
      }

      logger.info("LWJGL Version: " + Sys.getVersion());
      this.setWindowIcon();
      this.setInitialDisplayMode();
      this.createDisplay();
      OpenGlHelper.initializeTextures();
      this.framebufferMc = new Framebuffer(this.displayWidth, this.displayHeight, true);
      this.framebufferMc.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.registerMetadataSerializers();
      this.mcResourcePackRepository = new ResourcePackRepository(
         this.fileResourcepacks, new File(this.mcDataDir, "server-resource-packs"), this.mcDefaultResourcePack, this.metadataSerializer_, this.gameSettings
      );
      this.mcResourceManager = new SimpleReloadableResourceManager(this.metadataSerializer_);
      this.mcLanguageManager = new LanguageManager(this.metadataSerializer_, this.gameSettings.language);
      this.mcResourceManager.registerReloadListener(this.mcLanguageManager);
      this.refreshResources();
      this.renderEngine = new TextureManager(this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.renderEngine);
      this.drawSplashScreen(this.renderEngine);
      this.initStream();
      this.skinManager = new SkinManager(this.renderEngine, new File(this.fileAssets, "skins"), this.sessionService);
      this.saveLoader = new AnvilSaveConverter(new File(this.mcDataDir, "saves"));
      this.mcSoundHandler = new SoundHandler(this.mcResourceManager, this.gameSettings);
      this.mcResourceManager.registerReloadListener(this.mcSoundHandler);
      this.mcMusicTicker = new MusicTicker(this);
      this.fontRendererObj = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii.png"), this.renderEngine, false);
      if (this.gameSettings.language != null) {
         this.fontRendererObj.setUnicodeFlag(this.isUnicode());
         this.fontRendererObj.setBidiFlag(this.mcLanguageManager.isCurrentLanguageBidirectional());
      }

      this.standardGalacticFontRenderer = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii_sga.png"), this.renderEngine, false);
      this.mcResourceManager.registerReloadListener(this.fontRendererObj);
      this.mcResourceManager.registerReloadListener(this.standardGalacticFontRenderer);
      this.mcResourceManager.registerReloadListener(new GrassColorReloadListener());
      this.mcResourceManager.registerReloadListener(new FoliageColorReloadListener());
      AchievementList.openInventory.setStatStringFormatter(new Minecraft$1(this));
      this.mouseHelper = Client.isArmLinux() ? new MouseHelper() : new RawInputMouseHelper();
      this.checkGLError("Pre startup");
      GlStateManager.enableTexture2D();
      GlStateManager.shadeModel(7425);
      GlStateManager.clearDepth(1.0);
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.cullFace(1029);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.matrixMode(5888);
      this.checkGLError("Startup");
      this.textureMapBlocks = new TextureMap("textures");
      this.textureMapBlocks.setMipmapLevels(this.gameSettings.mipmapLevels);
      this.renderEngine.loadTickableTexture(TextureMap.locationBlocksTexture, this.textureMapBlocks);
      this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      this.textureMapBlocks.setBlurMipmapDirect(false, this.gameSettings.mipmapLevels > 0);
      this.modelManager = new ModelManager(this.textureMapBlocks);
      this.mcResourceManager.registerReloadListener(this.modelManager);
      this.renderItem = new RenderItem(this.renderEngine, this.modelManager);
      this.renderManager = new RenderManager(this.renderEngine, this.renderItem);
      this.itemRenderer = new ItemRenderer(this);
      this.mcResourceManager.registerReloadListener(this.renderItem);
      this.entityRenderer = new EntityRenderer(this, this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.entityRenderer);
      this.blockRenderDispatcher = new BlockRendererDispatcher(this.modelManager.getBlockModelShapes(), this.gameSettings);
      this.mcResourceManager.registerReloadListener(this.blockRenderDispatcher);
      this.renderGlobal = new RenderGlobal(this);
      this.mcResourceManager.registerReloadListener(this.renderGlobal);
      this.guiAchievement = new GuiAchievement(this);
      GlStateManager.viewport(0, 0, this.displayWidth, this.displayHeight);
      this.effectRenderer = new EffectRenderer(this.theWorld, this.renderEngine);
      this.checkGLError("Post startup");
      this.ingameGUI = new GuiIngame(this);
      if (this.serverName != null) {
         this.displayGuiScreen(new GuiConnecting(new GuiLoginMenu(false), this, this.serverName, this.serverPort));
      } else {
         this.displayGuiScreen(Client.getGuiScreen());
      }

      this.renderEngine.deleteTexture(this.mojangLogo);
      this.mojangLogo = null;
      this.loadingScreen = new LoadingScreenRenderer(this);
      if (this.gameSettings.fullScreen && !this.fullscreen) {
         this.toggleFullscreen();
      }

      try {
         Display.setVSyncEnabled(this.gameSettings.enableVsync);
      } catch (OpenGLException var3) {
         this.gameSettings.enableVsync = false;
         this.gameSettings.saveOptions();
      }

      this.renderGlobal.makeEntityOutlineShader();
      if (!Client.isArmLinux()) {
         RawInputManager var2 = new RawInputManager();
         var2.init();
      }
   }

   public void registerMetadataSerializers() {
      this.metadataSerializer_.registerMetadataSectionType(new TextureMetadataSectionSerializer(), TextureMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new FontMetadataSectionSerializer(), FontMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new AnimationMetadataSectionSerializer(), AnimationMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new LanguageMetadataSectionSerializer(), LanguageMetadataSection.class);
   }

   public void initStream() {
      try {
         this.stream = new TwitchStream(this, (Property)Iterables.getFirst(this.twitchDetails.get("twitch_access_token"), null));
      } catch (Throwable var2) {
         this.stream = new NullStream(var2);
         logger.error("Couldn't initialize twitch stream");
      }
   }

   public void createDisplay() throws LWJGLException {
      Display.setResizable(true);
      Display.setTitle("Exhibobo");

      try {
         Display.create(new PixelFormat().withDepthBits(24));
      } catch (LWJGLException var4) {
         logger.error("Couldn't set pixel format", var4);

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var3) {
         }

         if (this.fullscreen) {
            this.updateDisplayMode();
         }

         Display.create();
      }
   }

   public void setInitialDisplayMode() throws LWJGLException {
      if (this.fullscreen) {
         Display.setFullscreen(true);
         DisplayMode var2 = Display.getDisplayMode();
         this.displayWidth = Math.max(1, var2.getWidth());
         this.displayHeight = Math.max(1, var2.getHeight());
      } else {
         Display.setDisplayMode(new DisplayMode(this.displayWidth, this.displayHeight));
      }
   }

   public void setWindowIcon() {
      Util$EnumOS var1 = Util.getOSType();
      if (var1 != Util$EnumOS.OSX) {
         InputStream var2 = null;
         InputStream var3 = null;

         try {
            var2 = this.mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_16x16.png"));
            var3 = this.mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_32x32.png"));
            if (var2 != null && var3 != null) {
               Display.setIcon(new ByteBuffer[]{this.readImageToBuffer(var2), this.readImageToBuffer(var3)});
            }
         } catch (IOException var8) {
            logger.error("Couldn't set icon", var8);
         } finally {
            IOUtils.closeQuietly(var2);
            IOUtils.closeQuietly(var3);
         }
      }
   }

   public static boolean isJvm64bit() {
      String[] var1 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (String var5 : var1) {
         String var6 = System.getProperty(var5);
         if (var6 != null && var6.contains("64")) {
            return true;
         }
      }

      return false;
   }

   public Framebuffer getFramebuffer() {
      return this.framebufferMc;
   }

   public String getVersion() {
      return this.launchedVersion;
   }

   public void startTimerHackThread() {
      Minecraft$2 var1 = new Minecraft$2(this, "Timer hack thread");
      var1.setDaemon(true);
      var1.start();
   }

   public void crashed(CrashReport var1) {
      this.hasCrashed = true;
      this.crashReporter = var1;
   }

   public void displayCrashReport(CrashReport var1) {
      File var3 = new File(getMinecraft().mcDataDir, "crash-reports");
      File var4 = new File(var3, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
      Bootstrap.printToSYSOUT(var1.getCompleteReport());
      if (var1.getFile() != null) {
         Bootstrap.printToSYSOUT("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.getFile());
         System.exit(-1);
      } else if (var1.saveToFile(var4)) {
         Bootstrap.printToSYSOUT("#@!@# Game crashed! Crash report saved to: #@!@# " + var4.getAbsolutePath());
         System.exit(-1);
      } else {
         Bootstrap.printToSYSOUT("#@?@# Game crashed! Crash report could not be saved. #@?@#");
         System.exit(-2);
      }
   }

   public boolean isUnicode() {
      return this.mcLanguageManager.isCurrentLocaleUnicode() || this.gameSettings.forceUnicodeFont;
   }

   public void refreshResources() {
      ArrayList var2 = Lists.newArrayList(this.defaultResourcePacks);

      for (ResourcePackRepository$Entry var4 : client.util.DecompilerRuntime.<ResourcePackRepository$Entry>asIterable(this.mcResourcePackRepository.getRepositoryEntries())) {
         var2.add(var4.getResourcePack());
      }

      if (this.mcResourcePackRepository.getResourcePackInstance() != null) {
         var2.add(this.mcResourcePackRepository.getResourcePackInstance());
      }

      try {
         this.mcResourceManager.reloadResources(var2);
      } catch (RuntimeException var5) {
         logger.info("Caught error stitching, removing all assigned resourcepacks", var5);
         var2.clear();
         var2.addAll(this.defaultResourcePacks);
         this.mcResourcePackRepository.setRepositories(Collections.emptyList());
         this.mcResourceManager.reloadResources(var2);
         this.gameSettings.resourcePacks.clear();
         this.gameSettings.incompatibleResourcePacks.clear();
         this.gameSettings.saveOptions();
      }

      this.mcLanguageManager.parseLanguageMetadata(var2);
      if (this.renderGlobal != null) {
         this.renderGlobal.loadRenderers();
      }
   }

   public ByteBuffer readImageToBuffer(InputStream var1) throws IOException {
      BufferedImage var3 = ImageIO.read(var1);
      int[] var4 = var3.getRGB(0, 0, var3.getWidth(), var3.getHeight(), (int[])null, 0, var3.getWidth());
      ByteBuffer var5 = ByteBuffer.allocate(4 * var4.length);

      for (int var9 : var4) {
         var5.putInt(var9 << 8 | var9 >> 24 & 0xFF);
      }

      var5.flip();
      return var5;
   }

   public void updateDisplayMode() throws LWJGLException {
      HashSet var2 = Sets.newHashSet();
      Collections.addAll(var2, Display.getAvailableDisplayModes());
      DisplayMode var3 = Display.getDesktopDisplayMode();
      if (!var2.contains(var3) && Util.getOSType() == Util$EnumOS.OSX) {
         for (DisplayMode var5 : client.util.DecompilerRuntime.<DisplayMode>asIterable(macDisplayModes)) {
            boolean var6 = true;

            for (DisplayMode var8 : client.util.DecompilerRuntime.<DisplayMode>asIterable(var2)) {
               if (var8.getBitsPerPixel() == 32 && var8.getWidth() == var5.getWidth() && var8.getHeight() == var5.getHeight()) {
                  var6 = false;
                  break;
               }
            }

            if (!var6) {
               for (DisplayMode var10 : client.util.DecompilerRuntime.<DisplayMode>asIterable(var2)) {
                  if (var10.getBitsPerPixel() == 32 && var10.getWidth() == var5.getWidth() / 2 && var10.getHeight() == var5.getHeight() / 2) {
                     var3 = var10;
                     break;
                  }
               }
            }
         }
      }

      Display.setDisplayMode(var3);
      this.displayWidth = var3.getWidth();
      this.displayHeight = var3.getHeight();
   }

   public void drawSplashScreen(TextureManager var1) throws LWJGLException {
      ScaledResolution var2 = new ScaledResolution(this);
      int var3 = var2.getScaleFactor();
      Framebuffer var4 = new Framebuffer(var2.getScaledWidth() * var3, var2.getScaledHeight() * var3, true);
      var4.bindFramebuffer(false);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.ortho(0.0, var2.getScaledWidth(), var2.getScaledHeight(), 0.0, 1000.0, 3000.0);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      GlStateManager.translate(0.0F, 0.0F, -2000.0F);
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      GlStateManager.disableDepth();
      GlStateManager.enableTexture2D();
      InputStream var5 = null;

      try {
         var5 = this.mcDefaultResourcePack.getInputStream(locationMojangPng);
         this.mojangLogo = var1.getDynamicTextureLocation("bruhnigga", new DynamicTexture(ImageIO.read(var5)));
         var1.bindTexture(this.mojangLogo);
      } catch (IOException var12) {
         logger.error("Unable to load logo: " + locationMojangPng, var12);
      } finally {
         IOUtils.closeQuietly(var5);
      }

      Tessellator var6 = Tessellator.getInstance();
      WorldRenderer var7 = var6.getWorldRenderer();
      var7.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var7.pos(0.0, this.displayHeight, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).w();
      var7.pos(this.displayWidth, this.displayHeight, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).w();
      var7.pos(this.displayWidth, 0.0, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).w();
      var7.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).w();
      var6.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      short var8 = 256;
      short var9 = 256;
      this.b((var2.getScaledWidth() - var8) / 2, (var2.getScaledHeight() - var9) / 2, 0, 0, var8, var9, 255, 255, 255, 255);
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      var4.unbindFramebuffer();
      var4.framebufferRender(var2.getScaledWidth() * var3, var2.getScaledHeight() * var3);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      this.updateDisplay();
   }

   public void b(float var1, float var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10) {
      float var11 = 0.00390625F;
      float var12 = 0.00390625F;
      WorldRenderer var13 = Tessellator.getInstance().getWorldRenderer();
      var13.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var13.pos(var1, var2 + var6, 0.0).tex(var3 * var11, (var4 + var6) * var12).color(var7, var8, var9, var10).w();
      var13.pos(var1 + var5, var2 + var6, 0.0).tex((var3 + var5) * var11, (var4 + var6) * var12).color(var7, var8, var9, var10).w();
      var13.pos(var1 + var5, var2, 0.0).tex((var3 + var5) * var11, var4 * var12).color(var7, var8, var9, var10).w();
      var13.pos(var1, var2, 0.0).tex(var3 * var11, var4 * var12).color(var7, var8, var9, var10).w();
      Tessellator.getInstance().draw();
   }

   public ISaveFormat getSaveLoader() {
      return this.saveLoader;
   }

   public void displayGuiScreen(GuiScreen var1) {
      ScreenOpenEvent var3 = (ScreenOpenEvent)EventBus.getEventForClass(ScreenOpenEvent.class);
      var3.processGuiScreen(var1);
      if (!var3.isCancelled()) {
         GuiScreen var4 = var3.getScreen();
         if (this.currentScreen != null) {
            this.currentScreen.onGuiClosed();
         }

         if (var4 == null && this.theWorld == null) {
            var4 = new ClientMainMenu();
         } else if (var4 == null && this.thePlayer.getHealth() <= 0.0F) {
            var4 = new GuiGameOver();
         }

         if (var4 instanceof GuiMainMenu) {
            this.gameSettings.showDebugInfo = false;
            this.ingameGUI.getChatGUI().clearChatMessages();
         }

         this.currentScreen = var4;
         if (var4 != null) {
            this.setIngameNotInFocus();
            ScaledResolution var5 = new ScaledResolution(this);
            int var6 = var5.getScaledWidth();
            int var7 = var5.getScaledHeight();
            var4.setWorldAndResolution(this, var6, var7);
            this.skipRenderWorld = false;
         } else {
            this.mcSoundHandler.resumeSounds();
            this.setIngameFocus();
         }
      }
   }

   public void checkGLError(String var1) {
      if (this.enableGLErrorChecking) {
         int var2 = GL11.glGetError();
         if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            logger.error("########## GL ERROR ##########");
            logger.error("@ " + var1);
            logger.error(var2 + ": " + var3);
         }
      }
   }

   public void shutdownMinecraftApplet() {
      try {
         this.stream.shutdownStream();
         logger.info("Stopping!");

         try {
            this.loadWorld((WorldClient)null);
         } catch (Throwable var5) {
         }

         this.mcSoundHandler.unloadSounds();
      } finally {
         Display.destroy();
         if (!this.hasCrashed) {
            System.exit(0);
         }
      }

      System.gc();
   }

   public void runGameLoop() throws IOException {
      long var2 = System.nanoTime();
      this.mcProfiler.startSection("root");
      long var4 = Sys.getTime() * 1000L / Sys.getTimerResolution();
      int var6 = (int)(var4 - Client.lastFrameTimeMs);
      Client.lastFrameTimeMs = var4;
      Client.frameDeltaMs = var6;
      if (Display.isCreated() && Display.isCloseRequested()) {
         this.shutdown();
      }

      if (this.w && this.theWorld != null) {
         float var7 = this.timer.renderPartialTicks;
         this.timer.updateTimer();
         this.timer.renderPartialTicks = var7;
      } else {
         this.timer.updateTimer();
      }

      if (Performance.enabled) {
         this.renderChunksMany = (Boolean)Performance.batchrendering.getValue();
      }

      this.mcProfiler.startSection("scheduledExecutables");
      long var14 = this.x();
      this.mcProfiler.endStartSection("preRenderErrors");
      long var9 = System.nanoTime() - var14;
      this.checkGLError("Pre render");
      this.mcProfiler.endStartSection("sound");
      this.mcSoundHandler.setListener(this.thePlayer, this.timer.renderPartialTicks);
      this.mcProfiler.endSection();
      this.mcProfiler.startSection("render");
      BlockAnimationEvent var11 = (BlockAnimationEvent)EventBus.getEventForClass(BlockAnimationEvent.class);
      var11.fire(true, this.timer.renderPartialTicks);
      GlStateManager.pushMatrix();
      GlStateManager.clear(16640);
      this.framebufferMc.bindFramebuffer(true);
      this.mcProfiler.startSection("display");
      GlStateManager.enableTexture2D();
      if (this.thePlayer != null && this.thePlayer.isEntityInsideOpaqueBlock()) {
         this.gameSettings.thirdPersonView = 0;
      }

      this.mcProfiler.endSection();
      if (!this.skipRenderWorld) {
         this.mcProfiler.endStartSection("gameRenderer");
         this.entityRenderer.updateCameraAndRender(this.timer.renderPartialTicks, var2);
         this.mcProfiler.endSection();
      }

      var11.fire(false, this.timer.renderPartialTicks);
      this.mcProfiler.endSection();
      if (this.gameSettings.showDebugInfo && this.gameSettings.showDebugProfilerChart && !this.gameSettings.hideGUI) {
         if (!this.mcProfiler.profilingEnabled) {
            this.mcProfiler.clearProfiling();
         }

         this.mcProfiler.profilingEnabled = true;
         this.displayDebugInfo(var9);
      } else {
         this.mcProfiler.profilingEnabled = false;
         this.prevFrameTime = System.nanoTime();
      }

      this.guiAchievement.updateAchievementWindow();
      this.framebufferMc.unbindFramebuffer();
      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      this.framebufferMc.framebufferRender(this.displayWidth, this.displayHeight);
      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      this.entityRenderer.renderStreamIndicator(this.timer.renderPartialTicks);
      GlStateManager.popMatrix();
      this.mcProfiler.startSection("root");
      this.updateDisplay();
      Thread.yield();
      this.mcProfiler.startSection("stream");
      this.mcProfiler.startSection("update");
      this.stream.updateStream();
      this.mcProfiler.endStartSection("submit");
      this.stream.captureAndSubmitFrame();
      this.mcProfiler.endSection();
      this.mcProfiler.endSection();
      this.checkGLError("Post render");
      this.fpsCounter++;
      this.w = this.isSingleplayer() && this.currentScreen != null && this.currentScreen.doesGuiPauseGame() && !this.theIntegratedServer.getPublic();
      long var12 = System.nanoTime();
      this.frameTimer.addFrame(var12 - this.startNanoTime);
      this.startNanoTime = var12;

      while (getSystemTime() >= this.debugUpdateTime + 1000L) {
         debugFPS = this.fpsCounter;
         this.debug = String.format(
            "%d fps (%d chunk update%s) T: %s%s%s%s%s",
            debugFPS,
            RenderChunk.renderChunksUpdated,
            RenderChunk.renderChunksUpdated != 1 ? "s" : "",
            this.gameSettings.limitFramerate == GameSettings$Options.FRAMERATE_LIMIT.getValueMax() ? "inf" : this.gameSettings.limitFramerate,
            this.gameSettings.enableVsync ? " vsync" : "",
            this.gameSettings.fancyGraphics ? "" : " fast",
            this.gameSettings.clouds == 0 ? "" : (this.gameSettings.clouds == 1 ? " fast-clouds" : " fancy-clouds"),
            OpenGlHelper.useVbo() ? " vbo" : ""
         );
         RenderChunk.renderChunksUpdated = 0;
         this.debugUpdateTime += 1000L;
         this.fpsCounter = 0;
         this.usageSnooper.addMemoryStatsToSnooper();
         if (!this.usageSnooper.isSnooperRunning()) {
            this.usageSnooper.startSnooper();
         }
      }

      if (this.isFramerateLimitBelowMax()) {
         this.mcProfiler.startSection("fpslimit_wait");
         Display.sync(this.getLimitFramerate());
         this.mcProfiler.endSection();
      }

      this.mcProfiler.endSection();
   }

   public void updateDisplay() {
      this.mcProfiler.startSection("display_update");
      Display.update();
      this.mcProfiler.endSection();
      this.checkWindowResize();
   }

   public void checkWindowResize() {
      if (!this.fullscreen && Display.wasResized()) {
         int var1 = this.displayWidth;
         int var2 = this.displayHeight;
         this.displayWidth = Display.getWidth();
         this.displayHeight = Display.getHeight();
         if (this.displayWidth != var1 || this.displayHeight != var2) {
            if (this.displayWidth <= 0) {
               this.displayWidth = 1;
            }

            if (this.displayHeight <= 0) {
               this.displayHeight = 1;
            }

            this.resize(this.displayWidth, this.displayHeight);
         }
      }
   }

   public int getLimitFramerate() {
      if (this.theWorld == null && this.currentScreen != null) {
         return 60;
      } else {
         return Display.isActive()
            ? this.gameSettings.limitFramerate
            : (Performance.enabled ? ((Number)Performance.fps.getValue()).intValue() : this.gameSettings.limitFramerate);
      }
   }

   public boolean isFramerateLimitBelowMax() {
      return this.getLimitFramerate() < GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
   }

   public void freeMemory() {
      try {
         memoryReserve = new byte[0];
         this.renderGlobal.deleteAllDisplayLists();
      } catch (Throwable var3) {
      }

      try {
         System.gc();
         this.loadWorld((WorldClient)null);
      } catch (Throwable var2) {
      }

      System.gc();
   }

   public void updateDebugProfilerName(int var1) {
      List var3 = this.mcProfiler.getProfilingData(this.debugProfilerName);
      if (var3 != null && !var3.isEmpty()) {
         Profiler$Result var4 = (Profiler$Result)var3.remove(0);
         if (var1 == 0) {
            if (var4.r.length() > 0) {
               int var5 = this.debugProfilerName.lastIndexOf(".");
               if (var5 >= 0) {
                  this.debugProfilerName = this.debugProfilerName.substring(0, var5);
               }
            }
         } else {
            var1--;
            if (var1 < var3.size() && !((Profiler$Result)var3.get(var1)).r.equals("unspecified")) {
               if (this.debugProfilerName.length() > 0) {
                  this.debugProfilerName = this.debugProfilerName + ".";
               }

               this.debugProfilerName = this.debugProfilerName + ((Profiler$Result)var3.get(var1)).r;
            }
         }
      }
   }

   public void displayDebugInfo(long var1) {
      if (this.mcProfiler.profilingEnabled) {
         List var4 = this.mcProfiler.getProfilingData(this.debugProfilerName);
         Profiler$Result var5 = (Profiler$Result)var4.remove(0);
         GlStateManager.clear(256);
         GlStateManager.matrixMode(5889);
         GlStateManager.enableColorMaterial();
         GlStateManager.loadIdentity();
         GlStateManager.ortho(0.0, this.displayWidth, this.displayHeight, 0.0, 1000.0, 3000.0);
         GlStateManager.matrixMode(5888);
         GlStateManager.loadIdentity();
         GlStateManager.translate(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         Tessellator var6 = Tessellator.getInstance();
         WorldRenderer var7 = var6.getWorldRenderer();
         short var8 = 160;
         int var9 = this.displayWidth - var8 - 10;
         int var10 = this.displayHeight - var8 * 2;
         GlStateManager.enableBlend();
         var7.begin(7, DefaultVertexFormats.POSITION_COLOR);
         var7.pos(var9 - var8 * 1.1F, var10 - var8 * 0.6F - 16.0F, 0.0).color(200, 0, 0, 0).w();
         var7.pos(var9 - var8 * 1.1F, var10 + var8 * 2, 0.0).color(200, 0, 0, 0).w();
         var7.pos(var9 + var8 * 1.1F, var10 + var8 * 2, 0.0).color(200, 0, 0, 0).w();
         var7.pos(var9 + var8 * 1.1F, var10 - var8 * 0.6F - 16.0F, 0.0).color(200, 0, 0, 0).w();
         var6.draw();
         GlStateManager.disableBlend();
         double var11 = 0.0;

         for (int var13 = 0; var13 < var4.size(); var13++) {
            Profiler$Result var14 = (Profiler$Result)var4.get(var13);
            int var15 = MathHelper.floorDouble(var14.k / 4.0) + 1;
            var7.begin(6, DefaultVertexFormats.POSITION_COLOR);
            int var16 = var14.getColor();
            int var17 = var16 >> 16 & 0xFF;
            int var18 = var16 >> 8 & 0xFF;
            int var19 = var16 & 0xFF;
            var7.pos(var9, var10, 0.0).color(var17, var18, var19, 255).w();

            for (int var20 = var15; var20 >= 0; var20--) {
               float var21 = (float)((var11 + var14.k * var20 / var15) * Math.PI * 2.0 / 100.0);
               float var22 = MathHelper.sin(var21) * var8;
               float var23 = MathHelper.cos(var21) * var8 * 0.5F;
               var7.pos(var9 + var22, var10 - var23, 0.0).color(var17, var18, var19, 255).w();
            }

            var6.draw();
            var7.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for (int var36 = var15; var36 >= 0; var36--) {
               float var37 = (float)((var11 + var14.k * var36 / var15) * Math.PI * 2.0 / 100.0);
               float var38 = MathHelper.sin(var37) * var8;
               float var39 = MathHelper.cos(var37) * var8 * 0.5F;
               var7.pos(var9 + var38, var10 - var39, 0.0).color(var17 >> 1, var18 >> 1, var19 >> 1, 255).w();
               var7.pos(var9 + var38, var10 - var39 + 10.0F, 0.0).color(var17 >> 1, var18 >> 1, var19 >> 1, 255).w();
            }

            var6.draw();
            var11 += var14.k;
         }

         DecimalFormat var24 = new DecimalFormat("##0.00");
         GlStateManager.enableTexture2D();
         String var25 = "";
         if (!var5.r.equals("unspecified")) {
            var25 = var25 + "[0] ";
         }

         if (var5.r.length() == 0) {
            var25 = var25 + "ROOT ";
         } else {
            var25 = var25 + var5.r + " ";
         }

         int var28 = 16777215;
         this.fontRendererObj.drawStringWithShadow(var25, (double)(var9 - var8), (double)(var10 - var8 / 2 - 16), var28);
         this.fontRendererObj
            .drawStringWithShadow(
               var25 = var24.format(var5.A) + "%",
               (double)(var9 + var8 - this.fontRendererObj.getStringWidthCached(var25)),
               (double)(var10 - var8 / 2 - 16),
               var28
            );

         for (int var29 = 0; var29 < var4.size(); var29++) {
            Profiler$Result var30 = (Profiler$Result)var4.get(var29);
            String var31 = "";
            if (var30.r.equals("unspecified")) {
               var31 = var31 + "[?] ";
            } else {
               var31 = var31 + "[" + (var29 + 1) + "] ";
            }

            var31 = var31 + var30.r;
            this.fontRendererObj.drawStringWithShadow(var31, (double)(var9 - var8), (double)(var10 + var8 / 2 + var29 * 8 + 20), var30.getColor());
            this.fontRendererObj
               .drawStringWithShadow(
                  var31 = var24.format(var30.k) + "%",
                  (double)(var9 + var8 - 50 - this.fontRendererObj.getStringWidthCached(var31)),
                  (double)(var10 + var8 / 2 + var29 * 8 + 20),
                  var30.getColor()
               );
            this.fontRendererObj
               .drawStringWithShadow(
                  var31 = var24.format(var30.A) + "%",
                  (double)(var9 + var8 - this.fontRendererObj.getStringWidthCached(var31)),
                  (double)(var10 + var8 / 2 + var29 * 8 + 20),
                  var30.getColor()
               );
         }
      }
   }

   public void shutdown() {
      this.running = false;
   }

   public void setIngameFocus() {
      if (Display.isActive() && !this.inGameHasFocus) {
         this.inGameHasFocus = true;
         if (this.mouseHelper instanceof RawInputMouseHelper) {
            RawInputManager.resetCounters();
         }

         this.mouseHelper.grabMouseCursor();
         this.displayGuiScreen((GuiScreen)null);
         this.leftClickCounter = 10000;
      }
   }

   public void setIngameNotInFocus() {
      if (this.inGameHasFocus) {
         KeyBinding.unPressAllKeys();
         this.inGameHasFocus = false;
         if (this.mouseHelper instanceof RawInputMouseHelper) {
            RawInputManager.resetCounters();
         }

         this.mouseHelper.ungrabMouseCursor();
      }
   }

   public void displayInGameMenu() {
      if (this.currentScreen == null) {
         this.displayGuiScreen(new GuiIngameMenu());
         if (this.isSingleplayer() && !this.theIntegratedServer.getPublic()) {
            this.mcSoundHandler.pauseSounds();
         }
      }
   }

   public void sendClickBlockToController(boolean var1) {
      RenderWorldEvent var3 = new RenderWorldEvent();
      var3.fire();
      if (var3.isCancelled()) {
         this.playerController.resetBlockRemoving();
      } else {
         if (!var1) {
            this.leftClickCounter = 0;
         }

         if (this.leftClickCounter <= 0 && (!this.thePlayer.isUsingItem() || OldAnimations.isSwingWhileUsing())) {
            if (var1 && this.objectMouseOver != null && this.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
               BlockPos var4 = this.objectMouseOver.getBlockPos();
               if (this.theWorld.getBlockState(var4).getBlock().getMaterial() != Material.air
                  && this.playerController.onPlayerDamageBlock(var4, this.objectMouseOver.sideHit)) {
                  this.effectRenderer.addBlockHitEffects(var4, this.objectMouseOver.sideHit);
                  this.thePlayer.swingItem();
               }
            } else {
               this.playerController.resetBlockRemoving();
            }
         }
      }
   }

   public void clickMouse() {
      if (Client.getModuleManager().isClass(NoHitDelay.class)) {
         this.leftClickCounter = 0;
      }

      UpdateEvent var2 = new UpdateEvent();
      var2.fire();
      if (!var2.isCancelled()) {
         if (this.leftClickCounter <= 0) {
            boolean var3 = Client.INSTANCE.checkFlag();
            if (!var3) {
               this.thePlayer.swingItem();
            }

            if (this.objectMouseOver == null) {
               logger.error("Null returned as 'hitResult', this shouldn't happen!");
               if (this.playerController.isNotCreative()) {
                  this.leftClickCounter = 10;
               }
            } else {
               switch (Minecraft$18.$SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[this.objectMouseOver.typeOfHit.ordinal()]) {
                  case 1:
                     this.playerController.attackEntity(this.thePlayer, this.objectMouseOver.entityHit);
                     break;
                  case 2:
                     BlockPos var4 = this.objectMouseOver.getBlockPos();
                     if (this.theWorld.getBlockState(var4).getBlock().getMaterial() != Material.air) {
                        this.playerController.clickBlock(var4, this.objectMouseOver.sideHit);
                        break;
                     }
                  case 3:
                  default:
                     if (this.playerController.isNotCreative()) {
                        this.leftClickCounter = 10;
                     }
               }

               if (var3) {
                  this.thePlayer.swingItem();
               }
            }
         }
      }
   }

   public void rightClickMouse() {
      BlockPlaceEvent var2 = new BlockPlaceEvent();
      var2.fire();
      if (!var2.isCancelled()) {
         if (!this.playerController.getIsHittingBlock()) {
            this.rightClickDelayTimer = 4;
            boolean var3 = true;
            ItemStack var4 = this.thePlayer.inventory.getCurrentItem();
            if (this.objectMouseOver == null) {
               logger.warn("Null returned as 'hitResult', this shouldn't happen!");
            } else {
               switch (Minecraft$18.$SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[this.objectMouseOver.typeOfHit.ordinal()]) {
                  case 1:
                     if (this.playerController.isPlayerRightClickingOnEntity(this.thePlayer, this.objectMouseOver.entityHit, this.objectMouseOver)) {
                        var3 = false;
                     } else if (this.playerController.interactWithEntitySendPacket(this.thePlayer, this.objectMouseOver.entityHit)) {
                        var3 = false;
                     }
                     break;
                  case 2:
                     BlockPos var5 = this.objectMouseOver.getBlockPos();
                     if (this.theWorld.getBlockState(var5).getBlock().getMaterial() != Material.air) {
                        int var6 = var4 != null ? var4.stackSize : 0;
                        if (this.playerController
                           .processRightClickBlockMainHand(this.thePlayer, this.theWorld, var4, var5, this.objectMouseOver.sideHit, this.objectMouseOver.hitVec)
                           )
                         {
                           var3 = false;
                           this.thePlayer.swingItem();
                        }

                        if (var4 == null) {
                           return;
                        }

                        if (var4.stackSize == 0) {
                           this.thePlayer.inventory.mainInventory[this.thePlayer.inventory.currentItem] = null;
                        } else if (var4.stackSize != var6 || this.playerController.isCreativeMode()) {
                           this.entityRenderer.itemRenderer.a();
                        }
                     }
               }
            }

            if (var3) {
               ItemStack var7 = this.thePlayer.inventory.getCurrentItem();
               if (var7 != null && this.playerController.sendUseItemWithEvent(this.thePlayer, this.theWorld, var7)) {
                  this.entityRenderer.itemRenderer.q();
               }
            }
         }
      }
   }

   public void toggleFullscreen() {
      try {
         this.fullscreen = !this.fullscreen;
         this.gameSettings.fullScreen = this.fullscreen;
         if (this.fullscreen) {
            this.updateDisplayMode();
            this.displayWidth = Display.getDisplayMode().getWidth();
            this.displayHeight = Display.getDisplayMode().getHeight();
            if (this.displayWidth <= 0) {
               this.displayWidth = 1;
            }

            if (this.displayHeight <= 0) {
               this.displayHeight = 1;
            }
         } else {
            Display.setDisplayMode(new DisplayMode(this.d, this.wO));
            this.displayWidth = this.d;
            this.displayHeight = this.wO;
            if (this.displayWidth <= 0) {
               this.displayWidth = 1;
            }

            if (this.displayHeight <= 0) {
               this.displayHeight = 1;
            }
         }

         if (this.currentScreen != null) {
            this.resize(this.displayWidth, this.displayHeight);
         } else {
            this.updateFramebufferSize();
         }

         Display.setFullscreen(this.fullscreen);
         Display.setVSyncEnabled(this.gameSettings.enableVsync);
         this.updateDisplay();
      } catch (Exception var3) {
         logger.error("Couldn't toggle fullscreen", var3);
      }
   }

   public void resize(int var1, int var2) {
      this.displayWidth = Math.max(1, var1);
      this.displayHeight = Math.max(1, var2);
      if (this.currentScreen != null) {
         ScaledResolution var3 = new ScaledResolution(this);
         this.currentScreen.onResize(this, var3.getScaledWidth(), var3.getScaledHeight());
      }

      this.loadingScreen = new LoadingScreenRenderer(this);
      this.updateFramebufferSize();
   }

   public void updateFramebufferSize() {
      this.framebufferMc.createBindFramebuffer(this.displayWidth, this.displayHeight);
      if (this.entityRenderer != null) {
         this.entityRenderer.updateShaderGroupSize(this.displayWidth, this.displayHeight);
      }
   }

   public long x() throws IOException {
      if (Client.getModuleManager() == null) {
         synchronized (this.scheduledTasks) {
            while (!this.scheduledTasks.isEmpty()) {
               Util.runTask((FutureTask)this.scheduledTasks.poll(), logger);
            }
         }

         this.mcProfiler.endSection();
         long var15 = System.nanoTime();
         this.mcProfiler.startSection("tick");
         this.runTick();
         return var15;
      } else if (Client.getModuleManager().getObjectForClass(Bypass.class) == null) {
         synchronized (this.scheduledTasks) {
            while (!this.scheduledTasks.isEmpty()) {
               Util.runTask((FutureTask)this.scheduledTasks.poll(), logger);
            }
         }

         this.mcProfiler.endSection();
         long var13 = System.nanoTime();
         this.mcProfiler.startSection("tick");
         this.runTick();
         return var13;
      } else {
         Bypass var2 = (Bypass)((Bypass)Client.getModuleManager().getObjectForClass(Bypass.class)).getModule();
         if (!var2.isGrimPostActive()) {
            synchronized (this.scheduledTasks) {
               while (!this.scheduledTasks.isEmpty()) {
                  Util.runTask((FutureTask)this.scheduledTasks.poll(), logger);
               }
            }
         }

         this.mcProfiler.endSection();
         long var16 = System.nanoTime();
         this.mcProfiler.startSection("tick");

         for (int var5 = 0; var5 < this.timer.elapsedTicks; var5++) {
            if (var2.isGrimPostActive()) {
               this.wp = false;
               this.runTick();
               if (!this.wp) {
                  synchronized (this.scheduledTasks) {
                     while (!this.scheduledTasks.isEmpty()) {
                        Util.runTask((FutureTask)this.scheduledTasks.poll(), logger);
                     }
                  }
               }
            } else {
               this.runTick();
            }
         }

         return var16;
      }
   }

   public MusicTicker getMusicTicker() {
      return this.mcMusicTicker;
   }

   public void runTick() throws IOException {
      GameTickEvent var2 = new GameTickEvent();
      var2.fire(true);
      if (this.rightClickDelayTimer > 0) {
         this.rightClickDelayTimer--;
      }

      this.mcProfiler.startSection("gui");
      if (!this.w) {
         this.ingameGUI.updateTick();
      }

      this.mcProfiler.endSection();
      this.entityRenderer.getMouseOver(1.0F);
      this.mcProfiler.startSection("gameMode");
      if (!this.w && this.theWorld != null) {
         this.playerController.updateController();
      }

      this.mcProfiler.endStartSection("textures");
      if (!this.w) {
         this.renderEngine.tick();
      }

      if (this.currentScreen == null && this.thePlayer != null) {
         if (this.thePlayer.getHealth() <= 0.0F) {
            this.displayGuiScreen((GuiScreen)null);
         } else if (this.thePlayer.isPlayerSleeping() && this.theWorld != null) {
            this.displayGuiScreen(new GuiSleepMP());
         }
      } else if (this.currentScreen != null && this.currentScreen instanceof GuiSleepMP && !this.thePlayer.isPlayerSleeping()) {
         this.displayGuiScreen((GuiScreen)null);
      }

      if (this.currentScreen != null) {
         this.leftClickCounter = 10000;
      }

      if (this.currentScreen != null) {
         try {
            this.currentScreen.handleInput();
         } catch (Throwable var13) {
            CrashReport var4 = CrashReport.makeCrashReport(var13, "Updating screen events");
            CrashReportCategory var5 = var4.makeCategory("Affected screen");
            var5.addCrashSectionCallable("Screen name", new Minecraft$3(this));
            throw new ReportedException(var4);
         }

         if (this.currentScreen != null) {
            try {
               this.currentScreen.updateScreen();
            } catch (Throwable var12) {
               CrashReport var18 = CrashReport.makeCrashReport(var12, "Ticking screen");
               CrashReportCategory var24 = var18.makeCategory("Affected screen");
               var24.addCrashSectionCallable("Screen name", new Minecraft$4(this));
               throw new ReportedException(var18);
            }
         }
      }

      if (this.currentScreen == null || this.currentScreen.allowUserInput) {
         this.mcProfiler.endStartSection("mouse");

         while (Mouse.next()) {
            boolean var3 = this.currentScreen != null;
            KeyHandler.handleMouseInput(var3);
            int var19 = Mouse.getEventButton();
            MouseButtonEvent var25 = (MouseButtonEvent)EventBus.getEventForClass(MouseButtonEvent.class);
            var25.fire(var19, Mouse.getEventButtonState());
            if (!var25.isCancelled()) {
               var19 = var25.getButton();
               KeyBinding.setKeyBindState(var19 - 100, Mouse.getEventButtonState());
               if (Mouse.getEventButtonState()) {
                  if (this.thePlayer.isSpectator() && var19 == 2) {
                     this.ingameGUI.getSpectatorGui().z();
                  } else {
                     KeyBinding.onTick(var19 - 100);
                  }
               }

               long var6 = getSystemTime() - this.systemTime;
               if (var6 <= 200L) {
                  int var8 = Mouse.getEventDWheel();
                  if (var8 != 0) {
                     if (this.thePlayer.isSpectator()) {
                        var8 = var8 < 0 ? -1 : 1;
                        if (this.ingameGUI.getSpectatorGui().A()) {
                           this.ingameGUI.getSpectatorGui().g(-var8);
                        } else {
                           float var9 = MathHelper.clamp_float(this.thePlayer.capabilities.getFlySpeed() + var8 * 0.005F, 0.0F, 0.2F);
                           this.thePlayer.capabilities.setFlySpeed(var9);
                        }
                     } else {
                        MouseEvent var35 = new MouseEvent();
                        var35.fire(-1, var8);
                        if (!var35.isCancelled()) {
                           this.thePlayer.inventory.changeCurrentItem(var8);
                        }
                     }
                  }

                  if (this.currentScreen == null) {
                     if (!this.inGameHasFocus && Mouse.getEventButtonState()) {
                        this.setIngameFocus();
                     }
                  } else if (this.currentScreen != null) {
                     if (ClickGui.isOpen()) {
                        Client.getClickGui().handleMouseInput();
                     } else {
                        this.currentScreen.handleMouseInput();
                     }
                  }
               }
            }
         }

         if (this.leftClickCounter > 0) {
            this.leftClickCounter--;
         }

         this.mcProfiler.endStartSection("keyboard");

         while (Keyboard.next()) {
            int var15 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
            KeyBinding.setKeyBindState(var15, Keyboard.getEventKeyState());
            if (Keyboard.getEventKeyState()) {
               KeyPressEvent var21 = (KeyPressEvent)EventBus.getEventForClass(KeyPressEvent.class);
               var21.fire(var15);
               var15 = var21.getKeyCode();
               boolean var26 = false;

               for (CategoryButton var7 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
                  for (StringSettingField var36 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var7.categoryPanel.arrayList_8)) {
                     if (var36.isTyping || var36.isFocused) {
                        var26 = true;
                     }
                  }
               }

               if (!var26 && (var15 == 54 || var15 == 210 || var15 == 211) && this.currentScreen == null && !Client.getClickGui().panel.isOpen) {
                  HUD var30 = (HUD)((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).getModule();
                  boolean var31 = var15 == 210 && var30.isVirtueTheme();
                  boolean var34 = var30.isModernTheme();
                  if (var34) {
                     this.displayGuiScreen(new ImGuiScreen());
                  } else {
                     this.displayGuiScreen(var31 ? VirtueClickGui.getINSTANCE() : Client.getClickGui());
                  }

                  if (this.currentScreen instanceof ClickGui) {
                     Client.getClickGui().panel.isOpen = true;
                     Keyboard.enableRepeatEvents(true);
                  }
               }

               if (var15 == 41 && this.currentScreen == null && (Boolean)ClickGuiSettings.debug.getValue()) {
                  this.displayGuiScreen(Client.getSourceConsoleGUI());
               }

               KeyBinding.onTick(var15);
            }

            if (this.debugCrashKeyPressTime > 0L) {
               if (getSystemTime() - this.debugCrashKeyPressTime >= 6000L) {
                  throw new ReportedException(new CrashReport("Manually triggered debug crash", new Throwable()));
               }

               if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                  this.debugCrashKeyPressTime = -1L;
               }
            } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
               this.debugCrashKeyPressTime = getSystemTime();
            }

            this.dispatchKeypresses();
            boolean var22 = this.currentScreen != null;
            KeyHandler.handleKeyboardInput(var22);
            if (Keyboard.getEventKeyState()) {
               if (var15 == 62 && this.entityRenderer != null) {
                  this.entityRenderer.switchUseShader();
               }

               if (this.currentScreen != null) {
                  if (ClickGui.isOpen()) {
                     Client.getClickGui().handleKeyboardInput();
                  } else {
                     this.currentScreen.handleKeyboardInput();
                  }
               } else {
                  if (var15 == 1) {
                     this.displayInGameMenu();
                  }

                  if (var15 == 32 && Keyboard.isKeyDown(61) && this.ingameGUI != null) {
                     this.ingameGUI.getChatGUI().clearChatMessages();
                  }

                  if (var15 == 31 && Keyboard.isKeyDown(61)) {
                     this.refreshResources();
                  }

                  if (var15 == 17 && Keyboard.isKeyDown(61)) {
                  }

                  if (var15 == 18 && Keyboard.isKeyDown(61)) {
                  }

                  if (var15 == 47 && Keyboard.isKeyDown(61)) {
                  }

                  if (var15 == 38 && Keyboard.isKeyDown(61)) {
                  }

                  if (var15 == 22 && Keyboard.isKeyDown(61)) {
                  }

                  if (var15 == 20 && Keyboard.isKeyDown(61)) {
                     this.refreshResources();
                  }

                  if (var15 == 33 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.setOptionValue(GameSettings$Options.RENDER_DISTANCE, GuiScreen.isShiftKeyDown() ? -1 : 1);
                  }

                  if (var15 == 30 && Keyboard.isKeyDown(61)) {
                     this.renderGlobal.loadRenderers();
                  }

                  if (var15 == 35 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.advancedItemTooltips = !this.gameSettings.advancedItemTooltips;
                     this.gameSettings.saveOptions();
                  }

                  if (var15 == 48 && Keyboard.isKeyDown(61)) {
                     this.renderManager.setDebugBoundingBox(!this.renderManager.isDebugBoundingBox());
                  }

                  if (var15 == 25 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.pauseOnLostFocus = !this.gameSettings.pauseOnLostFocus;
                     this.gameSettings.saveOptions();
                  }

                  if (var15 == 59) {
                     this.gameSettings.hideGUI = !this.gameSettings.hideGUI;
                  }

                  if (var15 == 61) {
                     this.gameSettings.showDebugInfo = !this.gameSettings.showDebugInfo;
                     this.gameSettings.showDebugProfilerChart = GuiScreen.isShiftKeyDown();
                     this.gameSettings.showLagometer = GuiScreen.isAltKeyDown();
                  }

                  if (this.gameSettings.keyBindTogglePerspective.isPressed()) {
                     this.gameSettings.thirdPersonView++;
                     if (this.gameSettings.thirdPersonView > 2) {
                        this.gameSettings.thirdPersonView = 0;
                     }

                     if (this.gameSettings.thirdPersonView == 0) {
                        this.entityRenderer.loadEntityShader(this.getRenderViewEntity());
                     } else if (this.gameSettings.thirdPersonView == 1) {
                        this.entityRenderer.loadEntityShader((Entity)null);
                     }

                     this.renderGlobal.setDisplayListEntitiesDirty();
                  }

                  if (this.gameSettings.keyBindSmoothCamera.isPressed()) {
                     this.gameSettings.smoothCamera = !this.gameSettings.smoothCamera;
                  }
               }

               if (this.gameSettings.showDebugInfo && this.gameSettings.showDebugProfilerChart) {
                  if (var15 == 11) {
                     this.updateDebugProfilerName(0);
                  }

                  for (int var27 = 0; var27 < 9; var27++) {
                     if (var15 == 2 + var27) {
                        this.updateDebugProfilerName(var27 + 1);
                     }
                  }
               }
            }
         }

         for (int var16 = 0; var16 < 9; var16++) {
            if (this.gameSettings.keyBindsHotbar[var16].isPressed()) {
               if (this.thePlayer.isSpectator()) {
                  this.ingameGUI.getSpectatorGui().I(var16);
               } else {
                  this.thePlayer.inventory.currentItem = var16;
               }
            }
         }

         ((PostTickEvent)EventBus.getEventForClass(PostTickEvent.class)).fire();
         boolean var17 = this.gameSettings.chatVisibility != EntityPlayer$EnumChatVisibility.HIDDEN;

         while (this.gameSettings.keyBindInventory.isPressed()) {
            if (this.playerController.isRidingHorse()) {
               this.thePlayer.K();
            } else {
               this.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
               this.displayGuiScreen(new GuiInventory(this.thePlayer));
            }
         }

         while (this.gameSettings.keyBindDrop.isPressed()) {
            if (!this.thePlayer.isSpectator()) {
               this.thePlayer.dropOneItem(GuiScreen.isCtrlKeyDown());
               if (Client.INSTANCE.checkFlag_2() && this.currentScreen instanceof GuiContainer) {
                  this.thePlayer.swingItem();
               }
            }
         }

         while (this.gameSettings.keyBindChat.isPressed() && var17) {
            this.displayGuiScreen(new GuiChat());
         }

         if (this.currentScreen == null && this.gameSettings.keyBindCommand.isPressed() && var17) {
            this.displayGuiScreen(new GuiChat("/"));
         }

         if (this.thePlayer.isUsingItem()) {
            if (!this.gameSettings.keyBindUseItem.isKeyDown()) {
               this.playerController.onStoppedUsingItem(this.thePlayer);
            }

            while (this.gameSettings.keyBindAttack.isPressed()) {
            }

            while (this.gameSettings.keyBindUseItem.isPressed()) {
            }

            while (this.gameSettings.keyBindPickBlock.isPressed()) {
            }
         } else {
            while (this.gameSettings.keyBindAttack.isPressed()) {
               this.clickMouse();
            }

            while (this.gameSettings.keyBindUseItem.isPressed()) {
               this.rightClickMouse();
            }

            while (this.gameSettings.keyBindPickBlock.isPressed()) {
               this.middleClickMouse();
            }
         }

         if (this.gameSettings.keyBindUseItem.isKeyDown() && this.rightClickDelayTimer == 0 && !this.thePlayer.isUsingItem()) {
            this.rightClickMouse();
         }

         this.sendClickBlockToController(this.currentScreen == null && this.gameSettings.keyBindAttack.isKeyDown() && this.inGameHasFocus);
      }

      if (this.theWorld != null) {
         if (this.thePlayer != null) {
            this.u++;
            if (this.u == 30) {
               this.u = 0;
               this.theWorld.joinEntityInSurroundings(this.thePlayer);
            }
         }

         this.mcProfiler.endStartSection("gameRenderer");
         if (!this.w) {
            this.entityRenderer.updateRenderer();
         }

         this.mcProfiler.endStartSection("levelRenderer");
         if (!this.w) {
            this.renderGlobal.updateClouds();
         }

         this.mcProfiler.endStartSection("level");
         if (!this.w) {
            if (this.theWorld.getLastLightningBolt() > 0) {
               this.theWorld.setLastLightningBolt(this.theWorld.getLastLightningBolt() - 1);
            }

            this.theWorld.updateEntities();
         }
      } else if (this.entityRenderer.isShaderActive()) {
         this.entityRenderer.stopUseShader();
      }

      if (!this.w) {
         this.mcMusicTicker.update();
         this.mcSoundHandler.update();
      }

      if (this.theWorld != null) {
         if (!this.w) {
            this.theWorld.setAllowedSpawnTypes(this.theWorld.getDifficulty() != EnumDifficulty.PEACEFUL, true);

            try {
               this.theWorld.tick();
            } catch (Throwable var14) {
               CrashReport var23 = CrashReport.makeCrashReport(var14, "Exception in world tick");
               if (this.theWorld == null) {
                  CrashReportCategory var28 = var23.makeCategory("Affected level");
                  var28.addCrashSection("Problem", "Level is null!");
               } else {
                  this.theWorld.addWorldInfoToCrashReport(var23);
               }

               throw new ReportedException(var23);
            }
         }

         this.mcProfiler.endStartSection("animateTick");
         if (!this.w && this.theWorld != null) {
            if (Performance.enabled && (Boolean)Performance.lowanimation.getValue()) {
               if ((this.wn++ & 1) == 0) {
                  this.theWorld
                     .doVoidFogParticles(
                        MathHelper.floorDouble(this.thePlayer.posX), MathHelper.floorDouble(this.thePlayer.posY), MathHelper.floorDouble(this.thePlayer.posZ)
                     );
               }
            } else {
               this.theWorld
                  .doVoidFogParticles(
                     MathHelper.floorDouble(this.thePlayer.posX), MathHelper.floorDouble(this.thePlayer.posY), MathHelper.floorDouble(this.thePlayer.posZ)
                  );
            }
         }

         this.mcProfiler.endStartSection("particles");
         if (!this.w) {
            this.effectRenderer.updateEffects();
         }
      } else if (this.myNetworkManager != null) {
         this.mcProfiler.endStartSection("pendingConnection");
         this.myNetworkManager.processReceivedPackets();
      }

      this.mcProfiler.endStartSection("mediaPlayer");
      if (Spotify.spotifyController != null && Spotify.isSpotifySelected()) {
         try {
            Spotify.spotifyController.startPolling();
         } catch (Exception var11) {
            var11.printStackTrace();
         }
      }

      if (Spotify.spotifyMediaSession != null) {
         try {
            Spotify.spotifyMediaSession.startPolling();
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }

      this.mcProfiler.endSection();
      this.systemTime = getSystemTime();
      var2.fire(false);
   }

   public void launchIntegratedServer(String var1, String var2, WorldSettings var3) {
      this.loadWorld((WorldClient)null);
      if (!Performance.enabled || !(Boolean)Performance.fastload.getValue() || !(Boolean)Performance.worldswapping.getValue()) {
         System.gc();
      }

      if (Performance.enabled && (Boolean)Performance.batchrendering.getValue()) {
         this.renderChunksMany = true;
      }

      ISaveHandler var5 = this.saveLoader.getSaveLoader(var1, false);
      WorldInfo var6 = var5.loadWorldInfo();
      if (var6 == null && var3 != null) {
         var6 = new WorldInfo(var3, var1);
         var5.saveWorldInfo(var6);
      }

      if (var3 == null) {
         var3 = new WorldSettings(var6);
      }

      try {
         this.theIntegratedServer = new IntegratedServer(this, var1, var2, var3);
         this.theIntegratedServer.startServerThread();
         this.integratedServerIsRunning = true;
      } catch (Throwable var11) {
         CrashReport var8 = CrashReport.makeCrashReport(var11, "Starting integrated server");
         CrashReportCategory var9 = var8.makeCategory("Starting integrated server");
         var9.addCrashSection("Level ID", var1);
         var9.addCrashSection("Level Name", var2);
         throw new ReportedException(var8);
      }

      this.loadingScreen.displaySavingString(I18n.format("menu.loadingLevel", new Object[0]));

      while (!this.theIntegratedServer.serverIsInRunLoop()) {
         String var7 = this.theIntegratedServer.getUserMessage();
         if (var7 != null) {
            this.loadingScreen.displayLoadingString(I18n.format(var7, new Object[0]));
         } else {
            this.loadingScreen.displayLoadingString("");
         }

         try {
            Thread.sleep(200L);
         } catch (InterruptedException var10) {
         }
      }

      this.displayGuiScreen((GuiScreen)null);
      SocketAddress var12 = this.theIntegratedServer.getNetworkSystem().addLocalEndpoint();
      NetworkManager var13 = NetworkManager.provideLocalClient(var12);
      var13.setNetHandler(new NetHandlerLoginClient(var13, this, (GuiScreen)null));
      var13.P(new C00Handshake(47, var12.toString(), 0, EnumConnectionState.LOGIN));
      var13.P(new C00PacketLoginStart(this.getSession().getProfile()));
      this.myNetworkManager = var13;
   }

   public void loadWorld(WorldClient var1) {
      this.loadWorld(var1, "");
   }

   public void loadWorld(WorldClient var1, String var2) {
      if (var1 == null) {
         NetHandlerPlayClient var4 = this.getNetHandler();
         if (var4 != null) {
            var4.cleanup();
         }

         if (this.theIntegratedServer != null && this.theIntegratedServer.isAnvilFileSet()) {
            this.theIntegratedServer.initiateShutdown();
            this.theIntegratedServer.setStaticInstance();
         }

         this.theIntegratedServer = null;
         this.guiAchievement.clearAchievements();
         this.entityRenderer.getMapItemRenderer().clearLoadedMaps();
      }

      this.renderViewEntity = null;
      this.myNetworkManager = null;
      if (this.loadingScreen != null) {
         this.loadingScreen.resetProgressAndMessage(var2);
         this.loadingScreen.displayLoadingString("");
      }

      if (var1 == null && this.theWorld != null) {
         this.mcResourcePackRepository.clearResourcePack();
         this.ingameGUI.resetPlayersOverlayFooterHeader();
         this.setServerData((ServerData)null);
         this.integratedServerIsRunning = false;
      }

      this.mcSoundHandler.stopSounds();
      this.theWorld = var1;
      if (var1 != null) {
         if (this.renderGlobal != null) {
            this.renderGlobal.setWorldAndLoadRenderers(var1);
         }

         if (this.effectRenderer != null) {
            this.effectRenderer.clearEffects(var1);
         }

         if (this.thePlayer == null) {
            this.thePlayer = this.playerController.createPlayer(var1, new StatFileWriter());
            this.playerController.flipPlayer(this.thePlayer);
         }

         this.thePlayer.preparePlayerToSpawn();
         var1.spawnEntityInWorld(this.thePlayer);
         this.thePlayer.movementInput = new MovementInputFromOptions(this.gameSettings);
         this.playerController.setPlayerCapabilities(this.thePlayer);
         this.renderViewEntity = this.thePlayer;
      } else {
         this.saveLoader.flushCache();
         this.thePlayer = null;
      }

      if (!Performance.enabled || !(Boolean)Performance.fastload.getValue() || !(Boolean)Performance.worldswapping.getValue()) {
         System.gc();
      }

      this.systemTime = 0L;
   }

   public void setDimensionAndSpawnPlayer(int var1) {
      this.theWorld.setInitialSpawnLocation();
      this.theWorld.removeAllEntities();
      int var2 = 0;
      String var3 = null;
      if (this.thePlayer != null) {
         var2 = this.thePlayer.getEntityId();
         this.theWorld.removeEntity(this.thePlayer);
         var3 = this.thePlayer.getClientBrand();
      }

      this.renderViewEntity = null;
      EntityPlayerSP var4 = this.thePlayer;
      this.thePlayer = this.playerController.createPlayer(this.theWorld, this.thePlayer == null ? new StatFileWriter() : this.thePlayer.getStatFileWriter());
      this.thePlayer.getDataWatcher().updateWatchedObjectsFromList(var4.getDataWatcher().e());
      this.thePlayer.dimension = var1;
      this.renderViewEntity = this.thePlayer;
      this.thePlayer.preparePlayerToSpawn();
      this.thePlayer.setClientBrand(var3);
      this.theWorld.spawnEntityInWorld(this.thePlayer);
      this.playerController.flipPlayer(this.thePlayer);
      this.thePlayer.movementInput = new MovementInputFromOptions(this.gameSettings);
      this.thePlayer.setEntityId(var2);
      this.playerController.setPlayerCapabilities(this.thePlayer);
      this.thePlayer.setReducedDebug(var4.hasReducedDebug());
      if (this.currentScreen instanceof GuiGameOver) {
         this.displayGuiScreen((GuiScreen)null);
      }
   }

   public final boolean r() {
      return this.t;
   }

   public NetHandlerPlayClient getNetHandler() {
      return this.thePlayer != null ? this.thePlayer.sendQueue : null;
   }

   public static boolean isGuiEnabled() {
      return theMinecraft == null || !theMinecraft.gameSettings.hideGUI;
   }

   public static boolean isFancyGraphicsEnabled() {
      return theMinecraft != null && theMinecraft.gameSettings.fancyGraphics;
   }

   public static boolean a() {
      return theMinecraft != null && theMinecraft.gameSettings.ambientOcclusion != 0;
   }

   public void middleClickMouse() {
      if (this.objectMouseOver != null) {
         boolean var2 = this.thePlayer.capabilities.isCreativeMode;
         int var3 = 0;
         boolean var4 = false;
         TileEntity var5 = null;
         Item var6;
         if (this.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
            BlockPos var7 = this.objectMouseOver.getBlockPos();
            Block var8 = this.theWorld.getBlockState(var7).getBlock();
            if (var8.getMaterial() == Material.air) {
               return;
            }

            var6 = var8.getItem(this.theWorld, var7);
            if (var6 == null) {
               return;
            }

            if (var2 && GuiScreen.isCtrlKeyDown()) {
               var5 = this.theWorld.getTileEntity(var7);
            }

            Block var9 = var6 instanceof ItemBlock && !var8.isFlowerPot() ? Block.getBlockFromItem(var6) : var8;
            var3 = var9.getDamageValue(this.theWorld, var7);
            var4 = var6.getHasSubtypes();
         } else {
            if (this.objectMouseOver.typeOfHit != MovingObjectPosition$MovingObjectType.ENTITY || this.objectMouseOver.entityHit == null || !var2) {
               return;
            }

            if (this.objectMouseOver.entityHit instanceof EntityPainting) {
               var6 = Items.painting;
            } else if (this.objectMouseOver.entityHit instanceof EntityLeashKnot) {
               var6 = Items.lead;
            } else if (this.objectMouseOver.entityHit instanceof EntityItemFrame var10) {
               ItemStack var13 = var10.getDisplayedItem();
               if (var13 == null) {
                  var6 = Items.item_frame;
               } else {
                  var6 = var13.getItem();
                  var3 = var13.getMetadata();
                  var4 = true;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityMinecart var11) {
               switch (Minecraft$18.Z[var11.getMinecartType().ordinal()]) {
                  case 1:
                     var6 = Items.furnace_minecart;
                     break;
                  case 2:
                     var6 = Items.chest_minecart;
                     break;
                  case 3:
                     var6 = Items.tnt_minecart;
                     break;
                  case 4:
                     var6 = Items.hopper_minecart;
                     break;
                  case 5:
                     var6 = Items.command_block_minecart;
                     break;
                  default:
                     var6 = Items.minecart;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityBoat) {
               var6 = Items.boat;
            } else if (this.objectMouseOver.entityHit instanceof EntityArmorStand) {
               var6 = Items.armor_stand;
            } else {
               var6 = Items.spawn_egg;
               var3 = EntityList.getEntityID(this.objectMouseOver.entityHit);
               var4 = true;
               if (!EntityList.entityEggs.containsKey(var3)) {
                  return;
               }
            }
         }

         InventoryPlayer var12 = this.thePlayer.inventory;
         if (var5 == null) {
            var12.setCurrentItem(var6, var3, var4, var2);
         } else {
            ItemStack var14 = this.pickBlockWithNBT(var6, var3, var5);
            var12.setInventorySlotContents(var12.currentItem, var14);
         }

         if (var2) {
            int var15 = this.thePlayer.inventoryContainer.inventorySlots.size() - 9 + var12.currentItem;
            this.playerController.sendSlotPacket(var12.getStackInSlot(var12.currentItem), var15);
         }
      }
   }

   public ItemStack pickBlockWithNBT(Item var1, int var2, TileEntity var3) {
      ItemStack var4 = new ItemStack(var1, 1, var2);
      NBTTagCompound var5 = new NBTTagCompound();
      var3.writeToNBT(var5);
      if (var1 == Items.skull && var5.hasKey("Owner")) {
         NBTTagCompound var8 = var5.getCompoundTag("Owner");
         NBTTagCompound var9 = new NBTTagCompound();
         var9.setTag("SkullOwner", var8);
         var4.setTagCompound(var9);
         return var4;
      } else {
         var4.setTagInfo("BlockEntityTag", var5);
         NBTTagCompound var6 = new NBTTagCompound();
         NBTTagList var7 = new NBTTagList();
         var7.appendTag(new NBTTagString("(+NBT)"));
         var6.setTag("Lore", var7);
         var4.setTagInfo("display", var6);
         return var4;
      }
   }

   public CrashReport addGraphicsAndWorldToCrashReport(CrashReport var1) {
      var1.getCategory().addCrashSectionCallable("Launched Version", new Minecraft$5(this));
      var1.getCategory().addCrashSectionCallable("LWJGL", new Minecraft$6(this));
      var1.getCategory().addCrashSectionCallable("OpenGL", new Minecraft$7(this));
      var1.getCategory().addCrashSectionCallable("GL Caps", new Minecraft$8(this));
      var1.getCategory().addCrashSectionCallable("Using VBOs", new Minecraft$9(this));
      var1.getCategory().addCrashSectionCallable("Is Modded", new Minecraft$10(this));
      var1.getCategory().addCrashSectionCallable("Type", new Minecraft$11(this));
      var1.getCategory().addCrashSectionCallable("Resource Packs", new Minecraft$12(this));
      var1.getCategory().addCrashSectionCallable("Current Language", new Minecraft$13(this));
      var1.getCategory().addCrashSectionCallable("Profiler Position", new Minecraft$14(this));
      var1.getCategory().addCrashSectionCallable("CPU", new Minecraft$15(this));
      if (this.theWorld != null) {
         this.theWorld.addWorldInfoToCrashReport(var1);
      }

      return var1;
   }

   public static Minecraft getMinecraft() {
      return theMinecraft;
   }

   public ListenableFuture scheduleResourcesRefresh() {
      return this.addScheduledTask(new Minecraft$16(this));
   }

   @Override
   public void addServerStatsToSnooper(PlayerUsageSnooper var1) {
      var1.addClientStat("fps", debugFPS);
      var1.addClientStat("vsync_enabled", this.gameSettings.enableVsync);
      var1.addClientStat("display_frequency", Display.getDisplayMode().getFrequency());
      var1.addClientStat("display_type", this.fullscreen ? "fullscreen" : "windowed");
      var1.addClientStat("run_time", (MinecraftServer.getCurrentTimeMillis() - var1.getMinecraftStartTimeMillis()) / 60L * 1000L);
      var1.addClientStat("current_action", this.getCurrentAction());
      String var3 = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
      var1.addClientStat("endianness", var3);
      var1.addClientStat("resource_packs", this.mcResourcePackRepository.getRepositoryEntries().size());
      int var4 = 0;

      for (ResourcePackRepository$Entry var6 : client.util.DecompilerRuntime.<ResourcePackRepository$Entry>asIterable(this.mcResourcePackRepository.getRepositoryEntries())) {
         var1.addClientStat("resource_pack[" + var4++ + "]", var6.getResourcePackName());
      }

      if (this.theIntegratedServer != null && this.theIntegratedServer.getPlayerUsageSnooper() != null) {
         var1.addClientStat("snooper_partner", this.theIntegratedServer.getPlayerUsageSnooper().getUniqueID());
      }
   }

   public String getCurrentAction() {
      return this.theIntegratedServer != null
         ? (this.theIntegratedServer.getPublic() ? "hosting_lan" : "singleplayer")
         : (this.currentServerData != null ? (this.currentServerData.isOnLAN() ? "playing_lan" : "multiplayer") : "out_of_game");
   }

   @Override
   public void addServerTypeToSnooper(PlayerUsageSnooper var1) {
      var1.addStatToSnooper("opengl_version", GL11.glGetString(7938));
      var1.addStatToSnooper("opengl_vendor", GL11.glGetString(7936));
      var1.addStatToSnooper("client_brand", ClientBrandRetriever.getClientModName());
      var1.addStatToSnooper("launched_version", this.launchedVersion);
      ContextCapabilities var3 = GLContext.getCapabilities();
      var1.addStatToSnooper("gl_caps[ARB_arrays_of_arrays]", var3.GL_ARB_arrays_of_arrays);
      var1.addStatToSnooper("gl_caps[ARB_base_instance]", var3.GL_ARB_base_instance);
      var1.addStatToSnooper("gl_caps[ARB_blend_func_extended]", var3.GL_ARB_blend_func_extended);
      var1.addStatToSnooper("gl_caps[ARB_clear_buffer_object]", var3.GL_ARB_clear_buffer_object);
      var1.addStatToSnooper("gl_caps[ARB_color_buffer_float]", var3.GL_ARB_color_buffer_float);
      var1.addStatToSnooper("gl_caps[ARB_compatibility]", var3.GL_ARB_compatibility);
      var1.addStatToSnooper("gl_caps[ARB_compressed_texture_pixel_storage]", var3.GL_ARB_compressed_texture_pixel_storage);
      var1.addStatToSnooper("gl_caps[ARB_compute_shader]", var3.GL_ARB_compute_shader);
      var1.addStatToSnooper("gl_caps[ARB_copy_buffer]", var3.GL_ARB_copy_buffer);
      var1.addStatToSnooper("gl_caps[ARB_copy_image]", var3.GL_ARB_copy_image);
      var1.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", var3.GL_ARB_depth_buffer_float);
      var1.addStatToSnooper("gl_caps[ARB_compute_shader]", var3.GL_ARB_compute_shader);
      var1.addStatToSnooper("gl_caps[ARB_copy_buffer]", var3.GL_ARB_copy_buffer);
      var1.addStatToSnooper("gl_caps[ARB_copy_image]", var3.GL_ARB_copy_image);
      var1.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", var3.GL_ARB_depth_buffer_float);
      var1.addStatToSnooper("gl_caps[ARB_depth_clamp]", var3.GL_ARB_depth_clamp);
      var1.addStatToSnooper("gl_caps[ARB_depth_texture]", var3.GL_ARB_depth_texture);
      var1.addStatToSnooper("gl_caps[ARB_draw_buffers]", var3.GL_ARB_draw_buffers);
      var1.addStatToSnooper("gl_caps[ARB_draw_buffers_blend]", var3.GL_ARB_draw_buffers_blend);
      var1.addStatToSnooper("gl_caps[ARB_draw_elements_base_vertex]", var3.GL_ARB_draw_elements_base_vertex);
      var1.addStatToSnooper("gl_caps[ARB_draw_indirect]", var3.GL_ARB_draw_indirect);
      var1.addStatToSnooper("gl_caps[ARB_draw_instanced]", var3.GL_ARB_draw_instanced);
      var1.addStatToSnooper("gl_caps[ARB_explicit_attrib_location]", var3.GL_ARB_explicit_attrib_location);
      var1.addStatToSnooper("gl_caps[ARB_explicit_uniform_location]", var3.GL_ARB_explicit_uniform_location);
      var1.addStatToSnooper("gl_caps[ARB_fragment_layer_viewport]", var3.GL_ARB_fragment_layer_viewport);
      var1.addStatToSnooper("gl_caps[ARB_fragment_program]", var3.GL_ARB_fragment_program);
      var1.addStatToSnooper("gl_caps[ARB_fragment_shader]", var3.GL_ARB_fragment_shader);
      var1.addStatToSnooper("gl_caps[ARB_fragment_program_shadow]", var3.GL_ARB_fragment_program_shadow);
      var1.addStatToSnooper("gl_caps[ARB_framebuffer_object]", var3.GL_ARB_framebuffer_object);
      var1.addStatToSnooper("gl_caps[ARB_framebuffer_sRGB]", var3.GL_ARB_framebuffer_sRGB);
      var1.addStatToSnooper("gl_caps[ARB_geometry_shader4]", var3.GL_ARB_geometry_shader4);
      var1.addStatToSnooper("gl_caps[ARB_gpu_shader5]", var3.GL_ARB_gpu_shader5);
      var1.addStatToSnooper("gl_caps[ARB_half_float_pixel]", var3.GL_ARB_half_float_pixel);
      var1.addStatToSnooper("gl_caps[ARB_half_float_vertex]", var3.GL_ARB_half_float_vertex);
      var1.addStatToSnooper("gl_caps[ARB_instanced_arrays]", var3.GL_ARB_instanced_arrays);
      var1.addStatToSnooper("gl_caps[ARB_map_buffer_alignment]", var3.GL_ARB_map_buffer_alignment);
      var1.addStatToSnooper("gl_caps[ARB_map_buffer_range]", var3.GL_ARB_map_buffer_range);
      var1.addStatToSnooper("gl_caps[ARB_multisample]", var3.GL_ARB_multisample);
      var1.addStatToSnooper("gl_caps[ARB_multitexture]", var3.GL_ARB_multitexture);
      var1.addStatToSnooper("gl_caps[ARB_occlusion_query2]", var3.GL_ARB_occlusion_query2);
      var1.addStatToSnooper("gl_caps[ARB_pixel_buffer_object]", var3.GL_ARB_pixel_buffer_object);
      var1.addStatToSnooper("gl_caps[ARB_seamless_cube_map]", var3.GL_ARB_seamless_cube_map);
      var1.addStatToSnooper("gl_caps[ARB_shader_objects]", var3.GL_ARB_shader_objects);
      var1.addStatToSnooper("gl_caps[ARB_shader_stencil_export]", var3.GL_ARB_shader_stencil_export);
      var1.addStatToSnooper("gl_caps[ARB_shader_texture_lod]", var3.GL_ARB_shader_texture_lod);
      var1.addStatToSnooper("gl_caps[ARB_shadow]", var3.GL_ARB_shadow);
      var1.addStatToSnooper("gl_caps[ARB_shadow_ambient]", var3.GL_ARB_shadow_ambient);
      var1.addStatToSnooper("gl_caps[ARB_stencil_texturing]", var3.GL_ARB_stencil_texturing);
      var1.addStatToSnooper("gl_caps[ARB_sync]", var3.GL_ARB_sync);
      var1.addStatToSnooper("gl_caps[ARB_tessellation_shader]", var3.GL_ARB_tessellation_shader);
      var1.addStatToSnooper("gl_caps[ARB_texture_border_clamp]", var3.GL_ARB_texture_border_clamp);
      var1.addStatToSnooper("gl_caps[ARB_texture_buffer_object]", var3.GL_ARB_texture_buffer_object);
      var1.addStatToSnooper("gl_caps[ARB_texture_cube_map]", var3.GL_ARB_texture_cube_map);
      var1.addStatToSnooper("gl_caps[ARB_texture_cube_map_array]", var3.GL_ARB_texture_cube_map_array);
      var1.addStatToSnooper("gl_caps[ARB_texture_non_power_of_two]", var3.GL_ARB_texture_non_power_of_two);
      var1.addStatToSnooper("gl_caps[ARB_uniform_buffer_object]", var3.GL_ARB_uniform_buffer_object);
      var1.addStatToSnooper("gl_caps[ARB_vertex_blend]", var3.GL_ARB_vertex_blend);
      var1.addStatToSnooper("gl_caps[ARB_vertex_buffer_object]", var3.GL_ARB_vertex_buffer_object);
      var1.addStatToSnooper("gl_caps[ARB_vertex_program]", var3.GL_ARB_vertex_program);
      var1.addStatToSnooper("gl_caps[ARB_vertex_shader]", var3.GL_ARB_vertex_shader);
      var1.addStatToSnooper("gl_caps[EXT_bindable_uniform]", var3.GL_EXT_bindable_uniform);
      var1.addStatToSnooper("gl_caps[EXT_blend_equation_separate]", var3.GL_EXT_blend_equation_separate);
      var1.addStatToSnooper("gl_caps[EXT_blend_func_separate]", var3.GL_EXT_blend_func_separate);
      var1.addStatToSnooper("gl_caps[EXT_blend_minmax]", var3.GL_EXT_blend_minmax);
      var1.addStatToSnooper("gl_caps[EXT_blend_subtract]", var3.GL_EXT_blend_subtract);
      var1.addStatToSnooper("gl_caps[EXT_draw_instanced]", var3.GL_EXT_draw_instanced);
      var1.addStatToSnooper("gl_caps[EXT_framebuffer_multisample]", var3.GL_EXT_framebuffer_multisample);
      var1.addStatToSnooper("gl_caps[EXT_framebuffer_object]", var3.GL_EXT_framebuffer_object);
      var1.addStatToSnooper("gl_caps[EXT_framebuffer_sRGB]", var3.GL_EXT_framebuffer_sRGB);
      var1.addStatToSnooper("gl_caps[EXT_geometry_shader4]", var3.GL_EXT_geometry_shader4);
      var1.addStatToSnooper("gl_caps[EXT_gpu_program_parameters]", var3.GL_EXT_gpu_program_parameters);
      var1.addStatToSnooper("gl_caps[EXT_gpu_shader4]", var3.GL_EXT_gpu_shader4);
      var1.addStatToSnooper("gl_caps[EXT_multi_draw_arrays]", var3.GL_EXT_multi_draw_arrays);
      var1.addStatToSnooper("gl_caps[EXT_packed_depth_stencil]", var3.GL_EXT_packed_depth_stencil);
      var1.addStatToSnooper("gl_caps[EXT_paletted_texture]", var3.GL_EXT_paletted_texture);
      var1.addStatToSnooper("gl_caps[EXT_rescale_normal]", var3.GL_EXT_rescale_normal);
      var1.addStatToSnooper("gl_caps[EXT_separate_shader_objects]", var3.GL_EXT_separate_shader_objects);
      var1.addStatToSnooper("gl_caps[EXT_shader_image_load_store]", var3.GL_EXT_shader_image_load_store);
      var1.addStatToSnooper("gl_caps[EXT_shadow_funcs]", var3.GL_EXT_shadow_funcs);
      var1.addStatToSnooper("gl_caps[EXT_shared_texture_palette]", var3.GL_EXT_shared_texture_palette);
      var1.addStatToSnooper("gl_caps[EXT_stencil_clear_tag]", var3.GL_EXT_stencil_clear_tag);
      var1.addStatToSnooper("gl_caps[EXT_stencil_two_side]", var3.GL_EXT_stencil_two_side);
      var1.addStatToSnooper("gl_caps[EXT_stencil_wrap]", var3.GL_EXT_stencil_wrap);
      var1.addStatToSnooper("gl_caps[EXT_texture_3d]", var3.GL_EXT_texture_3d);
      var1.addStatToSnooper("gl_caps[EXT_texture_array]", var3.GL_EXT_texture_array);
      var1.addStatToSnooper("gl_caps[EXT_texture_buffer_object]", var3.GL_EXT_texture_buffer_object);
      var1.addStatToSnooper("gl_caps[EXT_texture_integer]", var3.GL_EXT_texture_integer);
      var1.addStatToSnooper("gl_caps[EXT_texture_lod_bias]", var3.GL_EXT_texture_lod_bias);
      var1.addStatToSnooper("gl_caps[EXT_texture_sRGB]", var3.GL_EXT_texture_sRGB);
      var1.addStatToSnooper("gl_caps[EXT_vertex_shader]", var3.GL_EXT_vertex_shader);
      var1.addStatToSnooper("gl_caps[EXT_vertex_weighting]", var3.GL_EXT_vertex_weighting);
      var1.addStatToSnooper("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
      GL11.glGetError();
      var1.addStatToSnooper("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
      GL11.glGetError();
      var1.addStatToSnooper("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
      GL11.glGetError();
      var1.addStatToSnooper("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
      GL11.glGetError();
      var1.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
      GL11.glGetError();
      var1.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
      GL11.glGetError();
      var1.addStatToSnooper("gl_max_texture_size", V());
   }

   public static int V() {
      for (short var1 = 16384; var1 > 0; var1 >>= 1) {
         GL11.glTexImage2D(32868, 0, 6408, var1, var1, 0, 6408, 5121, (ByteBuffer)null);
         int var2 = GL11.glGetTexLevelParameteri(32868, 0, 4096);
         if (var2 != 0) {
            return var1;
         }
      }

      return -1;
   }

   @Override
   public boolean isSnooperEnabled() {
      return this.gameSettings.snooperEnabled;
   }

   public void setServerData(ServerData var1) {
      this.currentServerData = var1;
   }

   public ServerData getCurrentServerData() {
      return this.currentServerData;
   }

   public boolean isIntegratedServerRunning() {
      return this.integratedServerIsRunning;
   }

   public boolean isSingleplayer() {
      return this.integratedServerIsRunning && this.theIntegratedServer != null;
   }

   public IntegratedServer getIntegratedServer() {
      return this.theIntegratedServer;
   }

   public static void stopIntegratedServer() {
      if (theMinecraft != null) {
         IntegratedServer var0 = theMinecraft.getIntegratedServer();
         if (var0 != null) {
            var0.stopServer();
         }
      }
   }

   public PlayerUsageSnooper getPlayerUsageSnooper() {
      return this.usageSnooper;
   }

   public static long getSystemTime() {
      return Sys.getTime() * 1000L / Sys.getTimerResolution();
   }

   public boolean isFullScreen() {
      return this.fullscreen;
   }

   public Session getSession() {
      return this.session;
   }

   public PropertyMap getTwitchDetails() {
      return this.twitchDetails;
   }

   public PropertyMap getProfileProperties() {
      if (this.profileProperties.isEmpty()) {
         GameProfile var1 = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
         this.profileProperties.putAll(var1.getProperties());
      }

      return this.profileProperties;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public TextureManager getTextureManager() {
      return this.renderEngine;
   }

   public IResourceManager getResourceManager() {
      return this.mcResourceManager;
   }

   public ResourcePackRepository getResourcePackRepository() {
      return this.mcResourcePackRepository;
   }

   public LanguageManager getLanguageManager() {
      return this.mcLanguageManager;
   }

   public TextureMap getTextureMapBlocks() {
      return this.textureMapBlocks;
   }

   public boolean x2() {
      return this.Y;
   }

   public boolean u() {
      return this.w;
   }

   public SoundHandler getSoundHandler() {
      return this.mcSoundHandler;
   }

   public MusicTicker$MusicType getAmbientMusicType() {
      return this.thePlayer != null
         ? (
            this.thePlayer.worldObj.provider instanceof WorldProviderHell
               ? MusicTicker$MusicType.NETHER
               : (
                  this.thePlayer.worldObj.provider instanceof WorldProviderEnd
                     ? (BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? MusicTicker$MusicType.END_BOSS : MusicTicker$MusicType.END)
                     : (
                        this.thePlayer.capabilities.isCreativeMode && this.thePlayer.capabilities.allowFlying
                           ? MusicTicker$MusicType.CREATIVE
                           : MusicTicker$MusicType.GAME
                     )
               )
         )
         : MusicTicker$MusicType.MENU;
   }

   public IStream getTwitchStream() {
      return this.stream;
   }

   public void dispatchKeypresses() {
      int var2 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() : Keyboard.getEventKey();
      if (var2 != 0
         && !Keyboard.isRepeatEvent()
         && (!(this.currentScreen instanceof GuiControls) || ((GuiControls)this.currentScreen).time <= getSystemTime() - 20L)) {
         if (Keyboard.getEventKeyState()) {
            if (var2 == this.gameSettings.d8.getKeyCode()) {
               if (this.getTwitchStream().isBroadcasting()) {
                  this.getTwitchStream().stopBroadcasting();
               } else if (this.getTwitchStream().isReadyToBroadcast()) {
                  this.displayGuiScreen(new GuiYesNo(new Minecraft$17(this), I18n.format("stream.confirm_start", new Object[0]), "", 0));
               } else if (!this.getTwitchStream().isStreamingAvailable() || !this.getTwitchStream().isLoggedIn()) {
                  GuiStreamUnavailable.g(this.currentScreen);
               } else if (this.theWorld != null) {
                  this.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("Not ready to start streaming yet!"));
               }
            } else if (var2 == this.gameSettings.keyBindStreamPauseUnpause.getKeyCode()) {
               if (this.getTwitchStream().isBroadcasting()) {
                  if (this.getTwitchStream().isPaused()) {
                     this.getTwitchStream().resumeStream();
                  } else {
                     this.getTwitchStream().pauseStream();
                  }
               }
            } else if (var2 == this.gameSettings.a.getKeyCode()) {
               if (this.getTwitchStream().isBroadcasting()) {
                  this.getTwitchStream().requestCommercial();
               }
            } else if (var2 == this.gameSettings.keyBindStreamToggleMic.getKeyCode()) {
               this.stream.muteMicrophone(true);
            } else if (var2 == this.gameSettings.keyBindFullscreen.getKeyCode()) {
               this.toggleFullscreen();
            } else if (var2 == this.gameSettings.keyBindScreenshot.getKeyCode()) {
               this.ingameGUI
                  .getChatGUI()
                  .printChatMessage(ScreenShotHelper.saveScreenshot(this.mcDataDir, this.displayWidth, this.displayHeight, this.framebufferMc));
            }
         } else if (var2 == this.gameSettings.keyBindStreamToggleMic.getKeyCode()) {
            this.stream.muteMicrophone(false);
         }
      }
   }

   public MinecraftSessionService getSessionService() {
      return this.sessionService;
   }

   public SkinManager getSkinManager() {
      return this.skinManager;
   }

   public Entity getRenderViewEntity() {
      return this.renderViewEntity;
   }

   public void setRenderViewEntity(Entity var1) {
      this.renderViewEntity = var1;
      this.entityRenderer.loadEntityShader(var1);
   }

   public ListenableFuture addScheduledTask(Callable var1) {
      Validate.notNull(var1);
      if (!this.isCallingFromMinecraftThread()) {
         ListenableFutureTask var2 = ListenableFutureTask.create(var1);
         synchronized (this.scheduledTasks) {
            this.scheduledTasks.add(var2);
            return var2;
         }
      } else {
         try {
            return Futures.immediateFuture(var1.call());
         } catch (Exception var6) {
            return Futures.immediateFailedCheckedFuture(var6);
         }
      }
   }

   @Override
   public ListenableFuture addScheduledTask(Runnable var1) {
      Validate.notNull(var1);
      return this.addScheduledTask(Executors.callable(var1));
   }

   @Override
   public boolean isCallingFromMinecraftThread() {
      return Thread.currentThread() == this.mcThread;
   }

   public BlockRendererDispatcher getBlockRendererDispatcher() {
      return this.blockRenderDispatcher;
   }

   public RenderManager getRenderManager() {
      return this.renderManager;
   }

   public RenderItem getRenderItem() {
      return this.renderItem;
   }

   public ItemRenderer getItemRenderer() {
      return this.itemRenderer;
   }

   public static int getDebugFPS() {
      return debugFPS;
   }

   public FrameTimer getFrameTimer() {
      return this.frameTimer;
   }

   public static Map getSessionInfo() {
      HashMap var0 = Maps.newHashMap();
      var0.put("X-Minecraft-Username", getMinecraft().getSession().N());
      var0.put("X-Minecraft-UUID", getMinecraft().getSession().getPlayerID());
      var0.put("X-Minecraft-Version", "1.8.9");
      return var0;
   }

   public boolean isConnectedToRealms() {
      return this.connectedToRealms;
   }

   public void setConnectedToRealms(boolean var1) {
      this.connectedToRealms = var1;
   }
}
