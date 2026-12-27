package net.minecraft.client.settings;

import client.gui.CustomContainerGuiLoader;
import client.minecraft.ClearWater;
import client.minecraft.CustomColors;
import client.minecraft.CustomSky;
import client.minecraft.DynamicLights;
import client.minecraft.RandomEntities;
import client.minecraft.Reflector;
import client.minecraft.Shaders;
import client.util.KeybindUtil;
import client.util.LanguageFileLoader;
import client.util.NaturalTextures;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.entity.player.EntityPlayer$EnumChatVisibility;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

public class GameSettings {
   public static final Logger logger = LogManager.getLogger();
   public static final Gson gson = new Gson();
   public static final ParameterizedType typeListString = new GameSettings$1();
   public static final String[] GUI_SCALE_OPTIONS = new String[]{"options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"};
   public static final String[] PARTICLE_OPTIONS = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
   public static final String[] AO_OPTIONS = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
   public static final String[] STREAM_COMPRESSION_OPTIONS = new String[]{"options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"};
   public static final String[] STREAM_CHAT_ENABLED_OPTIONS = new String[]{"options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"};
   public static final String[] STREAM_CHAT_USER_FILTER_OPTIONS = new String[]{"options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"};
   public static final String[] STREAM_MIC_TOGGLE_OPTIONS = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
   public static final String[] CLOUDS_OPTIONS = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
   public float mouseSensitivity = 0.5F;
   public boolean invertMouse;
   public int renderDistanceChunks = -1;
   public boolean viewBobbing = true;
   public boolean anaglyph;
   public boolean fboEnable = true;
   public int limitFramerate = 120;
   public int clouds = 2;
   public boolean fancyGraphics = true;
   public int ambientOcclusion = 2;
   public List resourcePacks = Lists.newArrayList();
   public List incompatibleResourcePacks = Lists.newArrayList();
   public EntityPlayer$EnumChatVisibility chatVisibility;
   public boolean chatColours;
   public boolean d4;
   public boolean chatLinksPrompt;
   public float chatOpacity;
   public boolean snooperEnabled;
   public boolean fullScreen;
   public boolean enableVsync;
   public boolean useVbo;
   public boolean allowBlockAlternatives;
   public boolean reducedDebugInfo;
   public boolean hideServerAddress;
   public boolean advancedItemTooltips;
   public boolean pauseOnLostFocus;
   public final Set setModelParts;
   public boolean touchscreen;
   public int overrideWidth;
   public int overrideHeight;
   public boolean heldItemTooltips;
   public float chatScale;
   public float chatWidth;
   public float chatHeightUnfocused;
   public float chatHeightFocused;
   public boolean showInventoryAchievementHint;
   public int mipmapLevels;
   public Map mapSoundLevels;
   public float streamBytesPerPixel;
   public float streamMicVolume;
   public float streamSystemVolume;
   public float streamKbps;
   public float streamFps;
   public int streamCompression;
   public boolean streamSendMetadata;
   public String streamPreferredServer;
   public int d2;
   public int streamChatUserFilter;
   public int streamMicToggleBehavior;
   public boolean useNativeTransport;
   public boolean entityShadows;
   public boolean realmsNotifications;
   public KeyBinding keyBindForward;
   public KeyBinding keyBindLeft;
   public KeyBinding keyBindBack;
   public KeyBinding keyBindRight;
   public KeyBinding keyBindJump;
   public KeyBinding keyBindSneak;
   public KeyBinding keyBindSprint;
   public KeyBinding keyBindInventory;
   public KeyBinding keyBindUseItem;
   public KeyBinding keyBindDrop;
   public KeyBinding keyBindAttack;
   public KeyBinding keyBindPickBlock;
   public KeyBinding keyBindChat;
   public KeyBinding keyBindPlayerList;
   public KeyBinding keyBindCommand;
   public KeyBinding keyBindScreenshot;
   public KeyBinding keyBindTogglePerspective;
   public KeyBinding keyBindSmoothCamera;
   public KeyBinding keyBindFullscreen;
   public KeyBinding keyBindSpectatorOutlines;
   public KeyBinding d8;
   public KeyBinding keyBindStreamPauseUnpause;
   public KeyBinding a;
   public KeyBinding keyBindStreamToggleMic;
   public KeyBinding[] keyBindsHotbar;
   public KeyBinding[] keyBindings;
   public Minecraft mc;
   public File optionsFile;
   public EnumDifficulty difficulty;
   public boolean hideGUI;
   public int thirdPersonView;
   public boolean showDebugInfo;
   public boolean showDebugProfilerChart;
   public boolean showLagometer;
   public String lastServer;
   public boolean smoothCamera;
   public boolean debugCamera;
   public float fovSetting;
   public float gammaSetting;
   public float saturation;
   public int guiScale;
   public int particleSetting;
   public String language;
   public boolean forceUnicodeFont;
   public int fogType;
   public float fogStart;
   public int mipmapType;
   public boolean O7;
   public boolean smoothFps;
   public boolean smoothWorld;
   public boolean lazyChunkLoading;
   public boolean renderRegions;
   public boolean smartAnimations;
   public float aoLevel;
   public int aaLevel;
   public int afLevel;
   public int cloudsMode;
   public float d5;
   public int treesMode;
   public int rainMode;
   public int droppedItemsMode;
   public int betterGrassMode;
   public int autoSaveTicks;
   public boolean lagometer;
   public boolean profiler;
   public boolean showFps;
   public boolean weather;
   public boolean sky;
   public boolean stars;
   public boolean sunMoon;
   public int vignette;
   public int chunkUpdates;
   public boolean dynamicChunkUpdates;
   public int timeMode;
   public boolean clearWater;
   public boolean betterSnow;
   public String fullscreenMode;
   public boolean swampColors;
   public boolean O8;
   public boolean smoothBiomes;
   public boolean customFonts;
   public boolean customColors;
   public boolean customSky;
   public boolean r;
   public int connectedTexturesMode;
   public boolean customItems;
   public boolean O5;
   public boolean emissiveTextures;
   public boolean fastMath;
   public boolean fastRender;
   public int translucentBlocks;
   public boolean dynamicFov;
   public boolean alternateBlocks;
   public int y;
   public boolean customEntityModels;
   public boolean customGuis;
   public boolean O6;
   public int screenshotSize;
   public int animatedWaterMode;
   public int animatedLavaMode;
   public boolean animatedFire;
   public boolean d0;
   public boolean animatedRedstone;
   public boolean animatedExplosion;
   public boolean animatedFlame;
   public boolean animatedSmoke;
   public boolean voidParticles;
   public boolean waterParticles;
   public boolean rainSplash;
   public boolean portalParticles;
   public boolean potionParticles;
   public boolean fireworkParticles;
   public boolean x;
   public boolean O4;
   public boolean animatedTextures;
   public static final int UNUSED_CONSTANT_0 = 0;
   public static final int UNUSED_CONSTANT_1 = 1;
   public static final int UNUSED_CONSTANT_2 = 2;
   public static final int O2 = 3;
   public static final int UNUSED_CONSTANT_4 = 4;
   public static final int UNUSED_MODE_0 = 0;
   public static final int UNUSED_MODE_1 = 1;
   public static final int UNUSED_MODE_2 = 2;
   public static final String DEFAULT_FULLSCREEN_MODE = "Default";
   public static final int[] TREE_OPTION_VALUES = new int[]{0, 1, 4, 2};
   public static final int[] DYNAMIC_LIGHTS_VALUES = new int[]{3, 1, 2};
   public static final String[] DYNAMIC_LIGHTS_OPTIONS = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
   public KeyBinding O1;
   public File optionsOfFile;

   public GameSettings(Minecraft var1, File var2) {
      this.chatVisibility = EntityPlayer$EnumChatVisibility.FULL;
      this.chatColours = true;
      this.d4 = true;
      this.chatLinksPrompt = true;
      this.chatOpacity = 1.0F;
      this.snooperEnabled = true;
      this.enableVsync = true;
      this.useVbo = false;
      this.allowBlockAlternatives = true;
      this.reducedDebugInfo = false;
      this.pauseOnLostFocus = true;
      this.setModelParts = Sets.newHashSet(EnumPlayerModelParts.values());
      this.heldItemTooltips = true;
      this.chatScale = 1.0F;
      this.chatWidth = 1.0F;
      this.chatHeightUnfocused = 0.44366196F;
      this.chatHeightFocused = 1.0F;
      this.showInventoryAchievementHint = true;
      this.mipmapLevels = 4;
      this.mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
      this.streamBytesPerPixel = 0.5F;
      this.streamMicVolume = 1.0F;
      this.streamSystemVolume = 1.0F;
      this.streamKbps = 0.5412844F;
      this.streamFps = 0.31690142F;
      this.streamCompression = 1;
      this.streamSendMetadata = true;
      this.streamPreferredServer = "";
      this.d2 = 0;
      this.streamChatUserFilter = 0;
      this.streamMicToggleBehavior = 0;
      this.useNativeTransport = true;
      this.entityShadows = true;
      this.realmsNotifications = true;
      this.keyBindForward = new KeyBinding("key.forward", 17, "key.categories.movement");
      this.keyBindLeft = new KeyBinding("key.left", 30, "key.categories.movement");
      this.keyBindBack = new KeyBinding("key.back", 31, "key.categories.movement");
      this.keyBindRight = new KeyBinding("key.right", 32, "key.categories.movement");
      this.keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
      this.keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
      this.keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.movement");
      this.keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
      this.keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
      this.keyBindDrop = new KeyBinding("key.drop", 16, "key.categories.gameplay");
      this.keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
      this.keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
      this.keyBindChat = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
      this.keyBindPlayerList = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
      this.keyBindCommand = new KeyBinding("key.command", 53, "key.categories.multiplayer");
      this.keyBindScreenshot = new KeyBinding("key.screenshot", 60, "key.categories.misc");
      this.keyBindTogglePerspective = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
      this.keyBindSmoothCamera = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
      this.keyBindFullscreen = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
      this.keyBindSpectatorOutlines = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
      this.d8 = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
      this.keyBindStreamPauseUnpause = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
      this.a = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
      this.keyBindStreamToggleMic = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
      this.keyBindsHotbar = new KeyBinding[]{new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"), new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"), new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"), new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"), new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"), new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"), new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"), new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"), new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")};
      this.fogType = 1;
      this.fogStart = 0.8F;
      this.mipmapType = 0;
      this.O7 = false;
      this.smoothFps = false;
      this.smoothWorld = Config.isSingleProcessor();
      this.lazyChunkLoading = Config.isSingleProcessor();
      this.renderRegions = false;
      this.smartAnimations = false;
      this.aoLevel = 1.0F;
      this.aaLevel = 0;
      this.afLevel = 1;
      this.cloudsMode = 0;
      this.d5 = 0.0F;
      this.treesMode = 0;
      this.rainMode = 0;
      this.droppedItemsMode = 0;
      this.betterGrassMode = 3;
      this.autoSaveTicks = 4000;
      this.lagometer = false;
      this.profiler = false;
      this.showFps = false;
      this.weather = true;
      this.sky = true;
      this.stars = true;
      this.sunMoon = true;
      this.vignette = 0;
      this.chunkUpdates = 1;
      this.dynamicChunkUpdates = false;
      this.timeMode = 0;
      this.clearWater = false;
      this.betterSnow = false;
      this.fullscreenMode = "Default";
      this.swampColors = true;
      this.O8 = true;
      this.smoothBiomes = true;
      this.customFonts = true;
      this.customColors = true;
      this.customSky = true;
      this.r = true;
      this.connectedTexturesMode = 2;
      this.customItems = true;
      this.O5 = false;
      this.emissiveTextures = true;
      this.fastMath = false;
      this.fastRender = false;
      this.translucentBlocks = 0;
      this.dynamicFov = true;
      this.alternateBlocks = true;
      this.y = 3;
      this.customEntityModels = true;
      this.customGuis = true;
      this.O6 = true;
      this.screenshotSize = 1;
      this.animatedWaterMode = 0;
      this.animatedLavaMode = 0;
      this.animatedFire = true;
      this.d0 = true;
      this.animatedRedstone = true;
      this.animatedExplosion = true;
      this.animatedFlame = true;
      this.animatedSmoke = true;
      this.voidParticles = true;
      this.waterParticles = true;
      this.rainSplash = true;
      this.portalParticles = true;
      this.potionParticles = true;
      this.fireworkParticles = true;
      this.x = true;
      this.O4 = true;
      this.animatedTextures = true;
      this.keyBindings = (KeyBinding[])ArrayUtils.addAll(new KeyBinding[]{this.keyBindAttack, this.keyBindUseItem, this.keyBindForward, this.keyBindLeft, this.keyBindBack, this.keyBindRight, this.keyBindJump, this.keyBindSneak, this.keyBindSprint, this.keyBindDrop, this.keyBindInventory, this.keyBindChat, this.keyBindPlayerList, this.keyBindPickBlock, this.keyBindCommand, this.keyBindScreenshot, this.keyBindTogglePerspective, this.keyBindSmoothCamera, this.d8, this.keyBindStreamPauseUnpause, this.a, this.keyBindStreamToggleMic, this.keyBindFullscreen, this.keyBindSpectatorOutlines}, this.keyBindsHotbar);
      this.difficulty = EnumDifficulty.NORMAL;
      this.lastServer = "";
      this.fovSetting = 70.0F;
      this.language = "en_US";
      this.forceUnicodeFont = false;
      this.mc = var1;
      this.optionsFile = new File(var2, "options.txt");
      if (var1.x2() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
         GameSettings$Options.RENDER_DISTANCE.setValueMax(32.0F);
         long var4 = 1000000L;
         if (Runtime.getRuntime().maxMemory() >= 1500L * var4) {
            GameSettings$Options.RENDER_DISTANCE.setValueMax(48.0F);
         }

         if (Runtime.getRuntime().maxMemory() >= 2500L * var4) {
            GameSettings$Options.RENDER_DISTANCE.setValueMax(64.0F);
         }
      }

      GameSettings$Options.RENDER_DISTANCE.setValueMax(16.0F);
      this.renderDistanceChunks = var1.x2() ? 12 : 8;
      this.optionsOfFile = new File(var2, "optionsof.txt");
      this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
      this.O1 = new KeyBinding("of.key.zoom", 46, "key.categories.misc");
      this.keyBindings = (KeyBinding[])ArrayUtils.add(this.keyBindings, this.O1);
      KeybindUtil.clearConflictingKeybinds(this.keyBindings, new KeyBinding[]{this.O1});
      this.renderDistanceChunks = 8;
      this.loadOptions();
      Config.init(this);
   }

   public GameSettings() {
      this.chatVisibility = EntityPlayer$EnumChatVisibility.FULL;
      this.chatColours = true;
      this.d4 = true;
      this.chatLinksPrompt = true;
      this.chatOpacity = 1.0F;
      this.snooperEnabled = true;
      this.enableVsync = true;
      this.useVbo = false;
      this.allowBlockAlternatives = true;
      this.reducedDebugInfo = false;
      this.pauseOnLostFocus = true;
      this.setModelParts = Sets.newHashSet(EnumPlayerModelParts.values());
      this.heldItemTooltips = true;
      this.chatScale = 1.0F;
      this.chatWidth = 1.0F;
      this.chatHeightUnfocused = 0.44366196F;
      this.chatHeightFocused = 1.0F;
      this.showInventoryAchievementHint = true;
      this.mipmapLevels = 4;
      this.mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
      this.streamBytesPerPixel = 0.5F;
      this.streamMicVolume = 1.0F;
      this.streamSystemVolume = 1.0F;
      this.streamKbps = 0.5412844F;
      this.streamFps = 0.31690142F;
      this.streamCompression = 1;
      this.streamSendMetadata = true;
      this.streamPreferredServer = "";
      this.d2 = 0;
      this.streamChatUserFilter = 0;
      this.streamMicToggleBehavior = 0;
      this.useNativeTransport = true;
      this.entityShadows = true;
      this.realmsNotifications = true;
      this.keyBindForward = new KeyBinding("key.forward", 17, "key.categories.movement");
      this.keyBindLeft = new KeyBinding("key.left", 30, "key.categories.movement");
      this.keyBindBack = new KeyBinding("key.back", 31, "key.categories.movement");
      this.keyBindRight = new KeyBinding("key.right", 32, "key.categories.movement");
      this.keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
      this.keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
      this.keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.movement");
      this.keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
      this.keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
      this.keyBindDrop = new KeyBinding("key.drop", 16, "key.categories.gameplay");
      this.keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
      this.keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
      this.keyBindChat = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
      this.keyBindPlayerList = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
      this.keyBindCommand = new KeyBinding("key.command", 53, "key.categories.multiplayer");
      this.keyBindScreenshot = new KeyBinding("key.screenshot", 60, "key.categories.misc");
      this.keyBindTogglePerspective = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
      this.keyBindSmoothCamera = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
      this.keyBindFullscreen = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
      this.keyBindSpectatorOutlines = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
      this.d8 = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
      this.keyBindStreamPauseUnpause = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
      this.a = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
      this.keyBindStreamToggleMic = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
      this.keyBindsHotbar = new KeyBinding[]{new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"), new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"), new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"), new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"), new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"), new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"), new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"), new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"), new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")};
      this.fogType = 1;
      this.fogStart = 0.8F;
      this.mipmapType = 0;
      this.O7 = false;
      this.smoothFps = false;
      this.smoothWorld = Config.isSingleProcessor();
      this.lazyChunkLoading = Config.isSingleProcessor();
      this.renderRegions = false;
      this.smartAnimations = false;
      this.aoLevel = 1.0F;
      this.aaLevel = 0;
      this.afLevel = 1;
      this.cloudsMode = 0;
      this.d5 = 0.0F;
      this.treesMode = 0;
      this.rainMode = 0;
      this.droppedItemsMode = 0;
      this.betterGrassMode = 3;
      this.autoSaveTicks = 4000;
      this.lagometer = false;
      this.profiler = false;
      this.showFps = false;
      this.weather = true;
      this.sky = true;
      this.stars = true;
      this.sunMoon = true;
      this.vignette = 0;
      this.chunkUpdates = 1;
      this.dynamicChunkUpdates = false;
      this.timeMode = 0;
      this.clearWater = false;
      this.betterSnow = false;
      this.fullscreenMode = "Default";
      this.swampColors = true;
      this.O8 = true;
      this.smoothBiomes = true;
      this.customFonts = true;
      this.customColors = true;
      this.customSky = true;
      this.r = true;
      this.connectedTexturesMode = 2;
      this.customItems = true;
      this.O5 = false;
      this.emissiveTextures = true;
      this.fastMath = false;
      this.fastRender = false;
      this.translucentBlocks = 0;
      this.dynamicFov = true;
      this.alternateBlocks = true;
      this.y = 3;
      this.customEntityModels = true;
      this.customGuis = true;
      this.O6 = true;
      this.screenshotSize = 1;
      this.animatedWaterMode = 0;
      this.animatedLavaMode = 0;
      this.animatedFire = true;
      this.d0 = true;
      this.animatedRedstone = true;
      this.animatedExplosion = true;
      this.animatedFlame = true;
      this.animatedSmoke = true;
      this.voidParticles = true;
      this.waterParticles = true;
      this.rainSplash = true;
      this.portalParticles = true;
      this.potionParticles = true;
      this.fireworkParticles = true;
      this.x = true;
      this.O4 = true;
      this.animatedTextures = true;
      this.keyBindings = (KeyBinding[])ArrayUtils.addAll(new KeyBinding[]{this.keyBindAttack, this.keyBindUseItem, this.keyBindForward, this.keyBindLeft, this.keyBindBack, this.keyBindRight, this.keyBindJump, this.keyBindSneak, this.keyBindSprint, this.keyBindDrop, this.keyBindInventory, this.keyBindChat, this.keyBindPlayerList, this.keyBindPickBlock, this.keyBindCommand, this.keyBindScreenshot, this.keyBindTogglePerspective, this.keyBindSmoothCamera, this.d8, this.keyBindStreamPauseUnpause, this.a, this.keyBindStreamToggleMic, this.keyBindFullscreen, this.keyBindSpectatorOutlines}, this.keyBindsHotbar);
      this.difficulty = EnumDifficulty.NORMAL;
      this.lastServer = "";
      this.fovSetting = 70.0F;
      this.language = "en_US";
      this.forceUnicodeFont = false;
   }

   public static String getKeyDisplayString(int var0) {
      return var0 < 0 ? I18n.format("key.mouseButton", new Object[]{var0 + 101}) : (var0 < 256 ? Keyboard.getKeyName(var0) : String.format("%c", (char)(var0 - 256)).toUpperCase());
   }

   public static boolean isKeyDown(KeyBinding var0) {
      return var0.getKeyCode() == 0 ? false : (var0.getKeyCode() < 0 ? Mouse.isButtonDown(var0.getKeyCode() + 100) : Keyboard.isKeyDown(var0.getKeyCode()));
   }

   public void setOptionKeyBinding(KeyBinding var1, int var2) {
      var1.setKeyCode(var2);
      this.saveOptions();
   }

   public void setOptionFloatValue(GameSettings$Options var1, float var2) {
      this.setOfOptionFloatValue(var1, var2);
      if (var1 == GameSettings$Options.SENSITIVITY) {
         this.mouseSensitivity = var2;
      }

      if (var1 == GameSettings$Options.FOV) {
         this.fovSetting = var2;
      }

      if (var1 == GameSettings$Options.GAMMA) {
         this.gammaSetting = var2;
      }

      if (var1 == GameSettings$Options.FRAMERATE_LIMIT) {
         this.limitFramerate = (int)var2;
         this.enableVsync = false;
         if (this.limitFramerate <= 0) {
            this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
            this.enableVsync = true;
         }

         this.updateVSync();
      }

      if (var1 == GameSettings$Options.CHAT_OPACITY) {
         this.chatOpacity = var2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (var1 == GameSettings$Options.CHAT_HEIGHT_FOCUSED) {
         this.chatHeightFocused = var2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (var1 == GameSettings$Options.CHAT_HEIGHT_UNFOCUSED) {
         this.chatHeightUnfocused = var2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (var1 == GameSettings$Options.CHAT_WIDTH) {
         this.chatWidth = var2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (var1 == GameSettings$Options.CHAT_SCALE) {
         this.chatScale = var2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (var1 == GameSettings$Options.MIPMAP_LEVELS) {
         int var3 = this.mipmapLevels;
         this.mipmapLevels = (int)var2;
         if ((float)var3 != var2) {
            this.mc.getTextureMapBlocks().setMipmapLevels(this.mipmapLevels);
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.mc.getTextureMapBlocks().setBlurMipmapDirect(false, this.mipmapLevels > 0);
            this.mc.scheduleResourcesRefresh();
         }
      }

      if (var1 == GameSettings$Options.BLOCK_ALTERNATIVES) {
         this.allowBlockAlternatives = !this.allowBlockAlternatives;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.RENDER_DISTANCE) {
         this.renderDistanceChunks = (int)var2;
         this.mc.renderGlobal.setDisplayListEntitiesDirty();
      }

      if (var1 == GameSettings$Options.STREAM_BYTES_PER_PIXEL) {
         this.streamBytesPerPixel = var2;
      }

      if (var1 == GameSettings$Options.STREAM_VOLUME_MIC) {
         this.streamMicVolume = var2;
         this.mc.getTwitchStream().updateStreamVolume();
      }

      if (var1 == GameSettings$Options.STREAM_VOLUME_SYSTEM) {
         this.streamSystemVolume = var2;
         this.mc.getTwitchStream().updateStreamVolume();
      }

      if (var1 == GameSettings$Options.STREAM_KBPS) {
         this.streamKbps = var2;
      }

      if (var1 == GameSettings$Options.STREAM_FPS) {
         this.streamFps = var2;
      }

   }

   public void setOptionValue(GameSettings$Options var1, int var2) {
      this.setOfOptionValue(var1, var2);
      if (var1 == GameSettings$Options.INVERT_MOUSE) {
         this.invertMouse = !this.invertMouse;
      }

      if (var1 == GameSettings$Options.GUI_SCALE) {
         this.guiScale += var2;
         if (GuiScreen.isShiftKeyDown()) {
            this.guiScale = 0;
         }

         DisplayMode var3 = Config.getMaxDisplayMode();
         int var4 = var3.getWidth() / 320;
         int var5 = var3.getHeight() / 240;
         int var6 = Math.min(var4, var5);
         if (this.guiScale < 0) {
            this.guiScale = var6 - 1;
         }

         if (this.mc.isUnicode() && this.guiScale % 2 != 0) {
            this.guiScale += var2;
         }

         if (this.guiScale < 0 || this.guiScale >= var6) {
            this.guiScale = 0;
         }
      }

      if (var1 == GameSettings$Options.PARTICLES) {
         this.particleSetting = (this.particleSetting + var2) % 3;
      }

      if (var1 == GameSettings$Options.VIEW_BOBBING) {
         this.viewBobbing = !this.viewBobbing;
      }

      if (var1 == GameSettings$Options.RENDER_CLOUDS) {
         this.clouds = (this.clouds + var2) % 3;
      }

      if (var1 == GameSettings$Options.FORCE_UNICODE_FONT) {
         this.forceUnicodeFont = !this.forceUnicodeFont;
         this.mc.fontRendererObj.setUnicodeFlag(this.mc.getLanguageManager().isCurrentLocaleUnicode() || this.forceUnicodeFont);
      }

      if (var1 == GameSettings$Options.FBO_ENABLE) {
         this.fboEnable = !this.fboEnable;
      }

      if (var1 == GameSettings$Options.ANAGLYPH) {
         if (!this.anaglyph && Config.isShaders()) {
            Config.showMessageScreen(LanguageFileLoader.translate("of.message.an.shaders1"), LanguageFileLoader.translate("of.message.an.shaders2"));
            return;
         }

         this.anaglyph = !this.anaglyph;
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.GRAPHICS) {
         this.fancyGraphics = !this.fancyGraphics;
         this.updateCloudsSetting();
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.AMBIENT_OCCLUSION) {
         this.ambientOcclusion = (this.ambientOcclusion + var2) % 3;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.CHAT_VISIBILITY) {
         this.chatVisibility = EntityPlayer$EnumChatVisibility.getEnumChatVisibility((this.chatVisibility.getChatVisibility() + var2) % 3);
      }

      if (var1 == GameSettings$Options.STREAM_COMPRESSION) {
         this.streamCompression = (this.streamCompression + var2) % 3;
      }

      if (var1 == GameSettings$Options.STREAM_SEND_METADATA) {
         this.streamSendMetadata = !this.streamSendMetadata;
      }

      if (var1 == GameSettings$Options.STREAM_CHAT_ENABLED) {
         this.d2 = (this.d2 + var2) % 3;
      }

      if (var1 == GameSettings$Options.STREAM_CHAT_USER_FILTER) {
         this.streamChatUserFilter = (this.streamChatUserFilter + var2) % 3;
      }

      if (var1 == GameSettings$Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
         this.streamMicToggleBehavior = (this.streamMicToggleBehavior + var2) % 2;
      }

      if (var1 == GameSettings$Options.CHAT_COLOR) {
         this.chatColours = !this.chatColours;
      }

      if (var1 == GameSettings$Options.CHAT_LINKS) {
         this.d4 = !this.d4;
      }

      if (var1 == GameSettings$Options.CHAT_LINKS_PROMPT) {
         this.chatLinksPrompt = !this.chatLinksPrompt;
      }

      if (var1 == GameSettings$Options.SNOOPER_ENABLED) {
         this.snooperEnabled = !this.snooperEnabled;
      }

      if (var1 == GameSettings$Options.TOUCHSCREEN) {
         this.touchscreen = !this.touchscreen;
      }

      if (var1 == GameSettings$Options.USE_FULLSCREEN) {
         this.fullScreen = !this.fullScreen;
         if (this.mc.isFullScreen() != this.fullScreen) {
            this.mc.toggleFullscreen();
         }
      }

      if (var1 == GameSettings$Options.ENABLE_VSYNC) {
         this.enableVsync = !this.enableVsync;
         Display.setVSyncEnabled(this.enableVsync);
      }

      if (var1 == GameSettings$Options.USE_VBO) {
         this.useVbo = !this.useVbo;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.BLOCK_ALTERNATIVES) {
         this.allowBlockAlternatives = !this.allowBlockAlternatives;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.REDUCED_DEBUG_INFO) {
         this.reducedDebugInfo = !this.reducedDebugInfo;
      }

      if (var1 == GameSettings$Options.ENTITY_SHADOWS) {
         this.entityShadows = !this.entityShadows;
      }

      if (var1 == GameSettings$Options.REALMS_NOTIFICATIONS) {
         this.realmsNotifications = !this.realmsNotifications;
      }

      this.saveOptions();
   }

   public float getOptionFloatValue(GameSettings$Options var1) {
      float var2 = this.getOfOptionFloatValue(var1);
      return var2 != Float.MAX_VALUE ? var2 : (var1 == GameSettings$Options.FOV ? this.fovSetting : (var1 == GameSettings$Options.GAMMA ? this.gammaSetting : (var1 == GameSettings$Options.SATURATION ? this.saturation : (var1 == GameSettings$Options.SENSITIVITY ? this.mouseSensitivity : (var1 == GameSettings$Options.CHAT_OPACITY ? this.chatOpacity : (var1 == GameSettings$Options.CHAT_HEIGHT_FOCUSED ? this.chatHeightFocused : (var1 == GameSettings$Options.CHAT_HEIGHT_UNFOCUSED ? this.chatHeightUnfocused : (var1 == GameSettings$Options.CHAT_SCALE ? this.chatScale : (var1 == GameSettings$Options.CHAT_WIDTH ? this.chatWidth : (var1 == GameSettings$Options.FRAMERATE_LIMIT ? (float)this.limitFramerate : (var1 == GameSettings$Options.MIPMAP_LEVELS ? (float)this.mipmapLevels : (var1 == GameSettings$Options.RENDER_DISTANCE ? (float)this.renderDistanceChunks : (var1 == GameSettings$Options.STREAM_BYTES_PER_PIXEL ? this.streamBytesPerPixel : (var1 == GameSettings$Options.STREAM_VOLUME_MIC ? this.streamMicVolume : (var1 == GameSettings$Options.STREAM_VOLUME_SYSTEM ? this.streamSystemVolume : (var1 == GameSettings$Options.STREAM_KBPS ? this.streamKbps : (var1 == GameSettings$Options.STREAM_FPS ? this.streamFps : 0.0F)))))))))))))))));
   }

   public boolean getOptionOrdinalValue(GameSettings$Options var1) {
      switch (var1.ordinal()) {
         case 0:
            return this.invertMouse;
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 8:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 18:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 38:
         case 39:
         case 40:
         default:
            return false;
         case 6:
            return this.viewBobbing;
         case 7:
            return this.anaglyph;
         case 9:
            return this.fboEnable;
         case 16:
            return this.chatColours;
         case 17:
            return this.d4;
         case 19:
            return this.chatLinksPrompt;
         case 20:
            return this.snooperEnabled;
         case 21:
            return this.fullScreen;
         case 22:
            return this.enableVsync;
         case 23:
            return this.useVbo;
         case 24:
            return this.touchscreen;
         case 30:
            return this.forceUnicodeFont;
         case 37:
            return this.streamSendMetadata;
         case 41:
            return this.allowBlockAlternatives;
         case 42:
            return this.reducedDebugInfo;
         case 43:
            return this.entityShadows;
         case 44:
            return this.realmsNotifications;
      }
   }

   public static String getTranslation(String[] var0, int var1) {
      if (var1 < 0 || var1 >= var0.length) {
         var1 = 0;
      }

      return I18n.format(var0[var1], new Object[0]);
   }

   public String getKeyBinding(GameSettings$Options var1) {
      String var2 = this.getOfKeyBinding(var1);
      if (var2 != null) {
         return var2;
      } else {
         String var10000 = I18n.format(var1.getEnumString(), new Object[0]);
         String var3 = var10000 + ": ";
         if (!var1.H()) {
            if (var1.x()) {
               boolean var7 = this.getOptionOrdinalValue(var1);
               return var7 ? var3 + I18n.format("options.on", new Object[0]) : var3 + I18n.format("options.off", new Object[0]);
            } else if (var1 == GameSettings$Options.GUI_SCALE) {
               return this.guiScale >= GUI_SCALE_OPTIONS.length ? var3 + this.guiScale + "x" : var3 + getTranslation(GUI_SCALE_OPTIONS, this.guiScale);
            } else if (var1 == GameSettings$Options.CHAT_VISIBILITY) {
               return var3 + I18n.format(this.chatVisibility.getResourceKey(), new Object[0]);
            } else if (var1 == GameSettings$Options.PARTICLES) {
               return var3 + getTranslation(PARTICLE_OPTIONS, this.particleSetting);
            } else if (var1 == GameSettings$Options.AMBIENT_OCCLUSION) {
               return var3 + getTranslation(AO_OPTIONS, this.ambientOcclusion);
            } else if (var1 == GameSettings$Options.STREAM_COMPRESSION) {
               return var3 + getTranslation(STREAM_COMPRESSION_OPTIONS, this.streamCompression);
            } else if (var1 == GameSettings$Options.STREAM_CHAT_ENABLED) {
               return var3 + getTranslation(STREAM_CHAT_ENABLED_OPTIONS, this.d2);
            } else if (var1 == GameSettings$Options.STREAM_CHAT_USER_FILTER) {
               return var3 + getTranslation(STREAM_CHAT_USER_FILTER_OPTIONS, this.streamChatUserFilter);
            } else if (var1 == GameSettings$Options.STREAM_MIC_TOGGLE_BEHAVIOR) {
               return var3 + getTranslation(STREAM_MIC_TOGGLE_OPTIONS, this.streamMicToggleBehavior);
            } else if (var1 == GameSettings$Options.RENDER_CLOUDS) {
               return var3 + getTranslation(CLOUDS_OPTIONS, this.clouds);
            } else if (var1 == GameSettings$Options.GRAPHICS) {
               if (this.fancyGraphics) {
                  return var3 + I18n.format("options.graphics.fancy", new Object[0]);
               } else {
                  String var6 = "options.graphics.fast";
                  return var3 + I18n.format("options.graphics.fast", new Object[0]);
               }
            } else {
               return var3;
            }
         } else {
            float var4 = this.getOptionFloatValue(var1);
            float var5 = var1.r(var4);
            return var1 == GameSettings$Options.MIPMAP_LEVELS && (double)var4 >= (double)4.0F ? var3 + LanguageFileLoader.translate("of.general.max") : (var1 == GameSettings$Options.SENSITIVITY ? (var5 == 0.0F ? var3 + I18n.format("options.sensitivity.min", new Object[0]) : (var5 == 1.0F ? var3 + I18n.format("options.sensitivity.max", new Object[0]) : var3 + (int)(var5 * 200.0F) + "%")) : (var1 == GameSettings$Options.FOV ? (var4 == 70.0F ? var3 + I18n.format("options.fov.min", new Object[0]) : (var4 == 110.0F ? var3 + I18n.format("options.fov.max", new Object[0]) : var3 + (int)var4)) : (var1 == GameSettings$Options.FRAMERATE_LIMIT ? (var4 == var1.valueMax ? var3 + I18n.format("options.framerateLimit.max", new Object[0]) : var3 + (int)var4 + " fps") : (var1 == GameSettings$Options.RENDER_CLOUDS ? (var4 == var1.valueMin ? var3 + I18n.format("options.cloudHeight.min", new Object[0]) : var3 + ((int)var4 + 128)) : (var1 == GameSettings$Options.GAMMA ? (var5 == 0.0F ? var3 + I18n.format("options.gamma.min", new Object[0]) : (var5 == 1.0F ? var3 + I18n.format("options.gamma.max", new Object[0]) : var3 + "+" + (int)(var5 * 100.0F) + "%")) : (var1 == GameSettings$Options.SATURATION ? var3 + (int)(var5 * 400.0F) + "%" : (var1 == GameSettings$Options.CHAT_OPACITY ? var3 + (int)(var5 * 90.0F + 10.0F) + "%" : (var1 == GameSettings$Options.CHAT_HEIGHT_UNFOCUSED ? var3 + GuiNewChat.calculateChatboxHeight(var5) + "px" : (var1 == GameSettings$Options.CHAT_HEIGHT_FOCUSED ? var3 + GuiNewChat.calculateChatboxHeight(var5) + "px" : (var1 == GameSettings$Options.CHAT_WIDTH ? var3 + GuiNewChat.calculateChatboxWidth(var5) + "px" : (var1 == GameSettings$Options.RENDER_DISTANCE ? var3 + (int)var4 + " chunks" : (var1 == GameSettings$Options.MIPMAP_LEVELS ? (var4 == 0.0F ? var3 + I18n.format("options.off", new Object[0]) : var3 + (int)var4) : (var1 == GameSettings$Options.STREAM_FPS ? var3 + TwitchStream.formatStreamFps(var5) + " fps" : (var1 == GameSettings$Options.STREAM_KBPS ? var3 + TwitchStream.formatStreamKbps(var5) + " Kbps" : (var1 == GameSettings$Options.STREAM_BYTES_PER_PIXEL ? var3 + String.format("%.3f bpp", TwitchStream.formatStreamBps(var5)) : (var5 == 0.0F ? var3 + I18n.format("options.off", new Object[0]) : var3 + (int)(var5 * 100.0F) + "%"))))))))))))))));
         }
      }
   }

   public void loadOptions() {
      FileInputStream var2 = null;

      label693: {
         try {
            if (this.optionsFile.exists()) {
               BufferedReader var3 = new BufferedReader(new InputStreamReader(var2 = new FileInputStream(this.optionsFile)));
               String var4 = "";
               this.mapSoundLevels.clear();

               while((var4 = var3.readLine()) != null) {
                  try {
                     String[] var5 = var4.split(":");
                     if (var5[0].equals("mouseSensitivity")) {
                        this.mouseSensitivity = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("fov")) {
                        this.fovSetting = this.parseFloat(var5[1]) * 40.0F + 70.0F;
                     }

                     if (var5[0].equals("gamma")) {
                        this.gammaSetting = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("saturation")) {
                        this.saturation = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("invertYMouse")) {
                        this.invertMouse = var5[1].equals("true");
                     }

                     if (var5[0].equals("renderDistance")) {
                        this.renderDistanceChunks = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("guiScale")) {
                        this.guiScale = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("particles")) {
                        this.particleSetting = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("bobView")) {
                        this.viewBobbing = var5[1].equals("true");
                     }

                     if (var5[0].equals("anaglyph3d")) {
                        this.anaglyph = var5[1].equals("true");
                     }

                     if (var5[0].equals("maxFps")) {
                        this.limitFramerate = Integer.parseInt(var5[1]);
                        if (this.enableVsync) {
                           this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
                        }

                        if (this.limitFramerate <= 0) {
                           this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
                        }
                     }

                     if (var5[0].equals("fboEnable")) {
                        this.fboEnable = var5[1].equals("true");
                     }

                     if (var5[0].equals("difficulty")) {
                        this.difficulty = EnumDifficulty.getDifficultyEnum(Integer.parseInt(var5[1]));
                     }

                     if (var5[0].equals("fancyGraphics")) {
                        this.fancyGraphics = var5[1].equals("true");
                        this.updateCloudsSetting();
                     }

                     if (var5[0].equals("ao")) {
                        if (var5[1].equals("true")) {
                           this.ambientOcclusion = 2;
                        } else if (var5[1].equals("false")) {
                           this.ambientOcclusion = 0;
                        } else {
                           this.ambientOcclusion = Integer.parseInt(var5[1]);
                        }
                     }

                     if (var5[0].equals("renderClouds")) {
                        if (var5[1].equals("true")) {
                           this.clouds = 2;
                        } else if (var5[1].equals("false")) {
                           this.clouds = 0;
                        } else if (var5[1].equals("fast")) {
                           this.clouds = 1;
                        }
                     }

                     if (var5[0].equals("resourcePacks")) {
                        this.resourcePacks = (List)gson.fromJson(var4.substring(var4.indexOf(58) + 1), typeListString);
                        if (this.resourcePacks == null) {
                           this.resourcePacks = Lists.newArrayList();
                        }
                     }

                     if (var5[0].equals("incompatibleResourcePacks")) {
                        this.incompatibleResourcePacks = (List)gson.fromJson(var4.substring(var4.indexOf(58) + 1), typeListString);
                        if (this.incompatibleResourcePacks == null) {
                           this.incompatibleResourcePacks = Lists.newArrayList();
                        }
                     }

                     if (var5[0].equals("lastServer") && var5.length >= 2) {
                        this.lastServer = var4.substring(var4.indexOf(58) + 1);
                     }

                     if (var5[0].equals("lang") && var5.length >= 2) {
                        this.language = var5[1];
                     }

                     if (var5[0].equals("chatVisibility")) {
                        this.chatVisibility = EntityPlayer$EnumChatVisibility.getEnumChatVisibility(Integer.parseInt(var5[1]));
                     }

                     if (var5[0].equals("chatColors")) {
                        this.chatColours = var5[1].equals("true");
                     }

                     if (var5[0].equals("chatLinks")) {
                        this.d4 = var5[1].equals("true");
                     }

                     if (var5[0].equals("chatLinksPrompt")) {
                        this.chatLinksPrompt = var5[1].equals("true");
                     }

                     if (var5[0].equals("chatOpacity")) {
                        this.chatOpacity = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("snooperEnabled")) {
                        this.snooperEnabled = var5[1].equals("true");
                     }

                     if (var5[0].equals("fullscreen")) {
                        this.fullScreen = var5[1].equals("true");
                     }

                     if (var5[0].equals("enableVsync")) {
                        this.enableVsync = var5[1].equals("true");
                        if (this.enableVsync) {
                           this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
                        }

                        this.updateVSync();
                     }

                     if (var5[0].equals("useVbo")) {
                        this.useVbo = var5[1].equals("true");
                     }

                     if (var5[0].equals("hideServerAddress")) {
                        this.hideServerAddress = var5[1].equals("true");
                     }

                     if (var5[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = var5[1].equals("true");
                     }

                     if (var5[0].equals("pauseOnLostFocus")) {
                        this.pauseOnLostFocus = var5[1].equals("true");
                     }

                     if (var5[0].equals("touchscreen")) {
                        this.touchscreen = var5[1].equals("true");
                     }

                     if (var5[0].equals("overrideHeight")) {
                        this.overrideHeight = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("overrideWidth")) {
                        this.overrideWidth = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("heldItemTooltips")) {
                        this.heldItemTooltips = var5[1].equals("true");
                     }

                     if (var5[0].equals("chatHeightFocused")) {
                        this.chatHeightFocused = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("chatHeightUnfocused")) {
                        this.chatHeightUnfocused = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("chatScale")) {
                        this.chatScale = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("chatWidth")) {
                        this.chatWidth = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("showInventoryAchievementHint")) {
                        this.showInventoryAchievementHint = var5[1].equals("true");
                     }

                     if (var5[0].equals("mipmapLevels")) {
                        this.mipmapLevels = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("streamBytesPerPixel")) {
                        this.streamBytesPerPixel = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("streamMicVolume")) {
                        this.streamMicVolume = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("streamSystemVolume")) {
                        this.streamSystemVolume = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("streamKbps")) {
                        this.streamKbps = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("streamFps")) {
                        this.streamFps = this.parseFloat(var5[1]);
                     }

                     if (var5[0].equals("streamCompression")) {
                        this.streamCompression = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("streamSendMetadata")) {
                        this.streamSendMetadata = var5[1].equals("true");
                     }

                     if (var5[0].equals("streamPreferredServer") && var5.length >= 2) {
                        this.streamPreferredServer = var4.substring(var4.indexOf(58) + 1);
                     }

                     if (var5[0].equals("streamChatEnabled")) {
                        this.d2 = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("streamChatUserFilter")) {
                        this.streamChatUserFilter = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("streamMicToggleBehavior")) {
                        this.streamMicToggleBehavior = Integer.parseInt(var5[1]);
                     }

                     if (var5[0].equals("forceUnicodeFont")) {
                        this.forceUnicodeFont = var5[1].equals("true");
                     }

                     if (var5[0].equals("allowBlockAlternatives")) {
                        this.allowBlockAlternatives = var5[1].equals("true");
                     }

                     if (var5[0].equals("reducedDebugInfo")) {
                        this.reducedDebugInfo = var5[1].equals("true");
                     }

                     if (var5[0].equals("useNativeTransport")) {
                        this.useNativeTransport = var5[1].equals("true");
                     }

                     if (var5[0].equals("entityShadows")) {
                        this.entityShadows = var5[1].equals("true");
                     }

                     if (var5[0].equals("realmsNotifications")) {
                        this.realmsNotifications = var5[1].equals("true");
                     }

                     for(KeyBinding var9 : this.keyBindings) {
                        if (var5[0].equals("key_" + var9.getKeyDescription())) {
                           var9.setKeyCode(Integer.parseInt(var5[1]));
                        }
                     }

                     for(SoundCategory var24 : SoundCategory.values()) {
                        if (var5[0].equals("soundCategory_" + var24.getCategoryName())) {
                           this.mapSoundLevels.put(var24, this.parseFloat(var5[1]));
                        }
                     }

                     for(EnumPlayerModelParts var25 : EnumPlayerModelParts.values()) {
                        if (var5[0].equals("modelPart_" + var25.getPartName())) {
                           this.setModelPartEnabled(var25, var5[1].equals("true"));
                        }
                     }
                  } catch (Exception var14) {
                     logger.warn("Skipping bad option: " + var4);
                     var14.printStackTrace();
                  }
               }

               KeyBinding.resetKeyBindingArrayAndHash();
               var3.close();
               break label693;
            }
         } catch (Exception var15) {
            logger.error("Failed to load options", var15);
            break label693;
         } finally {
            IOUtils.closeQuietly(var2);
         }

         return;
      }

      this.loadOfOptions();
   }

   public float parseFloat(String var1) {
      return var1.equals("true") ? 1.0F : (var1.equals("false") ? 0.0F : Float.parseFloat(var1));
   }

   public void saveOptions() {
      if (Reflector.reflectorClass_14.exists()) {
         Object var2 = Reflector.invokeStaticObject(Reflector.reflectorMethod_7, new Object[0]);
         if (var2 != null && Reflector.invokeBoolean(var2, Reflector.reflectorMethod_9, new Object[0])) {
            return;
         }
      }

      try {
         PrintWriter var8 = new PrintWriter(new FileWriter(this.optionsFile));
         var8.println("invertYMouse:" + this.invertMouse);
         var8.println("mouseSensitivity:" + this.mouseSensitivity);
         var8.println("fov:" + (this.fovSetting - 70.0F) / 40.0F);
         var8.println("gamma:" + this.gammaSetting);
         var8.println("saturation:" + this.saturation);
         var8.println("renderDistance:" + this.renderDistanceChunks);
         var8.println("guiScale:" + this.guiScale);
         var8.println("particles:" + this.particleSetting);
         var8.println("bobView:" + this.viewBobbing);
         var8.println("anaglyph3d:" + this.anaglyph);
         var8.println("maxFps:" + this.limitFramerate);
         var8.println("fboEnable:" + this.fboEnable);
         var8.println("difficulty:" + this.difficulty.getDifficultyId());
         var8.println("fancyGraphics:" + this.fancyGraphics);
         var8.println("ao:" + this.ambientOcclusion);
         switch (this.clouds) {
            case 0:
               var8.println("renderClouds:false");
            case 1:
               var8.println("renderClouds:fast");
            case 2:
               var8.println("renderClouds:true");
            default:
               var8.println("resourcePacks:" + gson.toJson(this.resourcePacks));
               var8.println("incompatibleResourcePacks:" + gson.toJson(this.incompatibleResourcePacks));
               var8.println("lastServer:" + this.lastServer);
               var8.println("lang:" + this.language);
               var8.println("chatVisibility:" + this.chatVisibility.getChatVisibility());
               var8.println("chatColors:" + this.chatColours);
               var8.println("chatLinks:" + this.d4);
               var8.println("chatLinksPrompt:" + this.chatLinksPrompt);
               var8.println("chatOpacity:" + this.chatOpacity);
               var8.println("snooperEnabled:" + this.snooperEnabled);
               var8.println("fullscreen:" + this.fullScreen);
               var8.println("enableVsync:" + this.enableVsync);
               var8.println("useVbo:" + this.useVbo);
               var8.println("hideServerAddress:" + this.hideServerAddress);
               var8.println("advancedItemTooltips:" + this.advancedItemTooltips);
               var8.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
               var8.println("touchscreen:" + this.touchscreen);
               var8.println("overrideWidth:" + this.overrideWidth);
               var8.println("overrideHeight:" + this.overrideHeight);
               var8.println("heldItemTooltips:" + this.heldItemTooltips);
               var8.println("chatHeightFocused:" + this.chatHeightFocused);
               var8.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
               var8.println("chatScale:" + this.chatScale);
               var8.println("chatWidth:" + this.chatWidth);
               var8.println("showInventoryAchievementHint:" + this.showInventoryAchievementHint);
               var8.println("mipmapLevels:" + this.mipmapLevels);
               var8.println("streamBytesPerPixel:" + this.streamBytesPerPixel);
               var8.println("streamMicVolume:" + this.streamMicVolume);
               var8.println("streamSystemVolume:" + this.streamSystemVolume);
               var8.println("streamKbps:" + this.streamKbps);
               var8.println("streamFps:" + this.streamFps);
               var8.println("streamCompression:" + this.streamCompression);
               var8.println("streamSendMetadata:" + this.streamSendMetadata);
               var8.println("streamPreferredServer:" + this.streamPreferredServer);
               var8.println("streamChatEnabled:" + this.d2);
               var8.println("streamChatUserFilter:" + this.streamChatUserFilter);
               var8.println("streamMicToggleBehavior:" + this.streamMicToggleBehavior);
               var8.println("forceUnicodeFont:" + this.forceUnicodeFont);
               var8.println("allowBlockAlternatives:" + this.allowBlockAlternatives);
               var8.println("reducedDebugInfo:" + this.reducedDebugInfo);
               var8.println("useNativeTransport:" + this.useNativeTransport);
               var8.println("entityShadows:" + this.entityShadows);
               var8.println("realmsNotifications:" + this.realmsNotifications);
               KeyBinding[] var3 = this.keyBindings;
               int var4 = var3.length;
               int var5 = 0;
               if (var5 < var4) {
                  KeyBinding var6 = var3[var5];
                  var8.println("key_" + var6.getKeyDescription() + ":" + var6.getKeyCode());
                  ++var5;
               }

               SoundCategory[] var9 = SoundCategory.values();
               var4 = var9.length;
               var5 = 0;
               if (var5 < var4) {
                  SoundCategory var18 = var9[var5];
                  var8.println("soundCategory_" + var18.getCategoryName() + ":" + this.getSoundLevel(var18));
                  ++var5;
               }

               EnumPlayerModelParts[] var10 = EnumPlayerModelParts.values();
               var4 = var10.length;
               var5 = 0;
               if (var5 < var4) {
                  EnumPlayerModelParts var19 = var10[var5];
                  var8.println("modelPart_" + var19.getPartName() + ":" + this.setModelParts.contains(var19));
                  ++var5;
               }

               var8.close();
         }
      } catch (Exception var7) {
         logger.error("Failed to save options", var7);
      }

      this.saveOfOptions();
      this.sendSettingsToServer();
   }

   public float getSoundLevel(SoundCategory var1) {
      return this.mapSoundLevels.containsKey(var1) ? (Float)this.mapSoundLevels.get(var1) : 1.0F;
   }

   public void setSoundLevel(SoundCategory var1, float var2) {
      this.mc.getSoundHandler().setSoundLevel(var1, var2);
      this.mapSoundLevels.put(var1, var2);
   }

   public void sendSettingsToServer() {
      if (this.mc.thePlayer != null) {
         int var2 = 0;

         for(EnumPlayerModelParts var4 : client.util.DecompilerRuntime.<EnumPlayerModelParts>asIterable(this.setModelParts)) {
            var2 |= var4.x();
         }

         this.mc.thePlayer.sendQueue.addToSendQueue(new C15PacketClientSettings(this.language, this.renderDistanceChunks, this.chatVisibility, this.chatColours, var2));
      }

   }

   public Set getModelParts() {
      return ImmutableSet.copyOf(this.setModelParts);
   }

   public void setModelPartEnabled(EnumPlayerModelParts var1, boolean var2) {
      if (var2) {
         this.setModelParts.add(var1);
      }

      this.setModelParts.remove(var1);
      this.sendSettingsToServer();
   }

   public void switchModelPartEnabled(EnumPlayerModelParts var1) {
      if (!this.getModelParts().contains(var1)) {
         this.setModelParts.add(var1);
      }

      this.setModelParts.remove(var1);
      this.sendSettingsToServer();
   }

   public int shouldRenderClouds() {
      return this.renderDistanceChunks >= 4 ? this.clouds : 0;
   }

   public boolean isUsingNativeTransport() {
      return this.useNativeTransport;
   }

   public void setOfOptionFloatValue(GameSettings$Options var1, float var2) {
      if (var1 == GameSettings$Options.CLOUD_HEIGHT) {
         this.d5 = var2;
         this.mc.renderGlobal.resetCloudDisplayList();
      }

      if (var1 == GameSettings$Options.AO_LEVEL) {
         this.aoLevel = var2;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.AA_LEVEL) {
         int var4 = (int)var2;
         if (var4 > 0 && Config.isShaders()) {
            Config.showMessageScreen(LanguageFileLoader.translate("of.message.aa.shaders1"), LanguageFileLoader.translate("of.message.aa.shaders2"));
            return;
         }

         int[] var5 = new int[]{0, 2, 4, 6, 8, 12, 16};
         this.aaLevel = 0;

         for(int var6 = 0; var6 < var5.length; ++var6) {
            if (var4 >= var5[var6]) {
               this.aaLevel = var5[var6];
            }
         }

         this.aaLevel = Config.clamp(this.aaLevel, 0, 16);
      }

      if (var1 == GameSettings$Options.AF_LEVEL) {
         int var7 = (int)var2;
         if (var7 > 1 && Config.isShaders()) {
            Config.showMessageScreen(LanguageFileLoader.translate("of.message.af.shaders1"), LanguageFileLoader.translate("of.message.af.shaders2"));
            return;
         }

         for(this.afLevel = 1; this.afLevel * 2 <= var7; this.afLevel *= 2) {
         }

         this.afLevel = Config.clamp(this.afLevel, 1, 16);
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.MIPMAP_TYPE) {
         int var8 = (int)var2;
         this.mipmapType = Config.clamp(var8, 0, 3);
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.FULLSCREEN_MODE) {
         int var9 = (int)var2 - 1;
         String[] var10 = Config.getDisplayModeNames();
         if (var9 < 0 || var9 >= var10.length) {
            this.fullscreenMode = "Default";
            return;
         }

         this.fullscreenMode = var10[var9];
      }

   }

   public float getOfOptionFloatValue(GameSettings$Options var1) {
      if (var1 == GameSettings$Options.CLOUD_HEIGHT) {
         return this.d5;
      } else if (var1 == GameSettings$Options.AO_LEVEL) {
         return this.aoLevel;
      } else if (var1 == GameSettings$Options.AA_LEVEL) {
         return (float)this.aaLevel;
      } else if (var1 == GameSettings$Options.AF_LEVEL) {
         return (float)this.afLevel;
      } else if (var1 == GameSettings$Options.MIPMAP_TYPE) {
         return (float)this.mipmapType;
      } else if (var1 != GameSettings$Options.FRAMERATE_LIMIT) {
         if (var1 == GameSettings$Options.FULLSCREEN_MODE) {
            if (this.fullscreenMode.equals("Default")) {
               return 0.0F;
            } else {
               List var2 = Arrays.asList(Config.getDisplayModeNames());
               int var3 = var2.indexOf(this.fullscreenMode);
               return var3 < 0 ? 0.0F : (float)(var3 + 1);
            }
         } else {
            return Float.MAX_VALUE;
         }
      } else {
         return (float)this.limitFramerate == GameSettings$Options.FRAMERATE_LIMIT.getValueMax() && this.enableVsync ? 0.0F : (float)this.limitFramerate;
      }
   }

   public void setOfOptionValue(GameSettings$Options var1, int var2) {
      if (var1 == GameSettings$Options.FOG_FANCY) {
         switch (this.fogType) {
            case 1:
               this.fogType = 2;
               if (Config.isFancyFogSupported()) {
                  break;
               }

               this.fogType = 3;
            case 2:
               this.fogType = 3;
            case 3:
               this.fogType = 1;
            default:
               this.fogType = 1;
         }
      }

      if (var1 == GameSettings$Options.FOG_START) {
         this.fogStart += 0.2F;
         if (this.fogStart > 0.81F) {
            this.fogStart = 0.2F;
         }
      }

      if (var1 == GameSettings$Options.SMOOTH_FPS) {
         this.smoothFps = !this.smoothFps;
      }

      if (var1 == GameSettings$Options.SMOOTH_WORLD) {
         this.smoothWorld = !this.smoothWorld;
         Config.updateThreadPriorities();
      }

      if (var1 == GameSettings$Options.CLOUDS) {
         ++this.cloudsMode;
         if (this.cloudsMode > 3) {
            this.cloudsMode = 0;
         }

         this.updateCloudsSetting();
         this.mc.renderGlobal.resetCloudDisplayList();
      }

      if (var1 == GameSettings$Options.TREES) {
         this.treesMode = getNextValue(this.treesMode, TREE_OPTION_VALUES);
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.DROPPED_ITEMS) {
         ++this.droppedItemsMode;
         if (this.droppedItemsMode > 2) {
            this.droppedItemsMode = 0;
         }
      }

      if (var1 == GameSettings$Options.RAIN) {
         ++this.rainMode;
         if (this.rainMode > 3) {
            this.rainMode = 0;
         }
      }

      if (var1 == GameSettings$Options.ANIMATED_WATER) {
         ++this.animatedWaterMode;
         if (this.animatedWaterMode == 1) {
            ++this.animatedWaterMode;
         }

         if (this.animatedWaterMode > 2) {
            this.animatedWaterMode = 0;
         }
      }

      if (var1 == GameSettings$Options.ANIMATED_LAVA) {
         ++this.animatedLavaMode;
         if (this.animatedLavaMode == 1) {
            ++this.animatedLavaMode;
         }

         if (this.animatedLavaMode > 2) {
            this.animatedLavaMode = 0;
         }
      }

      if (var1 == GameSettings$Options.ANIMATED_FIRE) {
         this.animatedFire = !this.animatedFire;
      }

      if (var1 == GameSettings$Options.ANIMATED_PORTAL) {
         this.d0 = !this.d0;
      }

      if (var1 == GameSettings$Options.ANIMATED_REDSTONE) {
         this.animatedRedstone = !this.animatedRedstone;
      }

      if (var1 == GameSettings$Options.ANIMATED_EXPLOSION) {
         this.animatedExplosion = !this.animatedExplosion;
      }

      if (var1 == GameSettings$Options.ANIMATED_FLAME) {
         this.animatedFlame = !this.animatedFlame;
      }

      if (var1 == GameSettings$Options.ANIMATED_SMOKE) {
         this.animatedSmoke = !this.animatedSmoke;
      }

      if (var1 == GameSettings$Options.VOID_PARTICLES) {
         this.voidParticles = !this.voidParticles;
      }

      if (var1 == GameSettings$Options.WATER_PARTICLES) {
         this.waterParticles = !this.waterParticles;
      }

      if (var1 == GameSettings$Options.PORTAL_PARTICLES) {
         this.portalParticles = !this.portalParticles;
      }

      if (var1 == GameSettings$Options.POTION_PARTICLES) {
         this.potionParticles = !this.potionParticles;
      }

      if (var1 == GameSettings$Options.FIREWORK_PARTICLES) {
         this.fireworkParticles = !this.fireworkParticles;
      }

      if (var1 == GameSettings$Options.DRIPPING_WATER_LAVA) {
         this.x = !this.x;
      }

      if (var1 == GameSettings$Options.ANIMATED_TERRAIN) {
         this.O4 = !this.O4;
      }

      if (var1 == GameSettings$Options.ANIMATED_TEXTURES) {
         this.animatedTextures = !this.animatedTextures;
      }

      if (var1 == GameSettings$Options.RAIN_SPLASH) {
         this.rainSplash = !this.rainSplash;
      }

      if (var1 == GameSettings$Options.LAGOMETER) {
         this.lagometer = !this.lagometer;
      }

      if (var1 == GameSettings$Options.SHOW_FPS) {
         this.showFps = !this.showFps;
      }

      if (var1 == GameSettings$Options.AUTOSAVE_TICKS) {
         short var4 = 900;
         this.autoSaveTicks = Math.max(this.autoSaveTicks / var4 * var4, var4);
         this.autoSaveTicks *= 2;
         if (this.autoSaveTicks > 32 * var4) {
            this.autoSaveTicks = var4;
         }
      }

      if (var1 == GameSettings$Options.BETTER_GRASS) {
         ++this.betterGrassMode;
         if (this.betterGrassMode > 3) {
            this.betterGrassMode = 1;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.CONNECTED_TEXTURES) {
         ++this.connectedTexturesMode;
         if (this.connectedTexturesMode > 3) {
            this.connectedTexturesMode = 1;
         }

         if (this.connectedTexturesMode == 2) {
            this.mc.renderGlobal.loadRenderers();
         }

         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.WEATHER) {
         this.weather = !this.weather;
      }

      if (var1 == GameSettings$Options.SKY) {
         this.sky = !this.sky;
      }

      if (var1 == GameSettings$Options.STARS) {
         this.stars = !this.stars;
      }

      if (var1 == GameSettings$Options.SUN_MOON) {
         this.sunMoon = !this.sunMoon;
      }

      if (var1 == GameSettings$Options.VIGNETTE) {
         ++this.vignette;
         if (this.vignette > 2) {
            this.vignette = 0;
         }
      }

      if (var1 == GameSettings$Options.CHUNK_UPDATES) {
         ++this.chunkUpdates;
         if (this.chunkUpdates > 5) {
            this.chunkUpdates = 1;
         }
      }

      if (var1 == GameSettings$Options.CHUNK_UPDATES_DYNAMIC) {
         this.dynamicChunkUpdates = !this.dynamicChunkUpdates;
      }

      if (var1 == GameSettings$Options.TIME) {
         ++this.timeMode;
         if (this.timeMode > 2) {
            this.timeMode = 0;
         }
      }

      if (var1 == GameSettings$Options.CLEAR_WATER) {
         this.clearWater = !this.clearWater;
         this.updateClearWater();
      }

      if (var1 == GameSettings$Options.PROFILER) {
         this.profiler = !this.profiler;
      }

      if (var1 == GameSettings$Options.BETTER_SNOW) {
         this.betterSnow = !this.betterSnow;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.SWAMP_COLORS) {
         this.swampColors = !this.swampColors;
         CustomColors.updateColorBlending();
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.RANDOM_ENTITIES) {
         this.O8 = !this.O8;
         RandomEntities.reload();
      }

      if (var1 == GameSettings$Options.SMOOTH_BIOMES) {
         this.smoothBiomes = !this.smoothBiomes;
         CustomColors.updateColorBlending();
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.CUSTOM_FONTS) {
         this.customFonts = !this.customFonts;
         this.mc.fontRendererObj.onResourceManagerReload(Config.getResourceManager());
         this.mc.standardGalacticFontRenderer.onResourceManagerReload(Config.getResourceManager());
      }

      if (var1 == GameSettings$Options.CUSTOM_COLORS) {
         this.customColors = !this.customColors;
         CustomColors.reloadColors();
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.CUSTOM_ITEMS) {
         this.customItems = !this.customItems;
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.CUSTOM_SKY) {
         this.customSky = !this.customSky;
         CustomSky.reloadSkyLayers();
      }

      if (var1 == GameSettings$Options.SHOW_CAPES) {
         this.r = !this.r;
      }

      if (var1 == GameSettings$Options.NATURAL_TEXTURES) {
         this.O5 = !this.O5;
         NaturalTextures.loadConfig();
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.EMISSIVE_TEXTURES) {
         this.emissiveTextures = !this.emissiveTextures;
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.FAST_MATH) {
         this.fastMath = !this.fastMath;
         MathHelper.fastMath = this.fastMath;
      }

      if (var1 == GameSettings$Options.FAST_RENDER) {
         if (!this.fastRender && Config.isShaders()) {
            Config.showMessageScreen(LanguageFileLoader.translate("of.message.fr.shaders1"), LanguageFileLoader.translate("of.message.fr.shaders2"));
            return;
         }

         this.fastRender = !this.fastRender;
         if (this.fastRender) {
            this.mc.entityRenderer.stopUseShader();
         }

         Config.resizeFramebuffer();
      }

      if (var1 == GameSettings$Options.TRANSLUCENT_BLOCKS) {
         if (this.translucentBlocks == 0) {
            this.translucentBlocks = 1;
         }

         if (this.translucentBlocks == 1) {
            this.translucentBlocks = 2;
         }

         if (this.translucentBlocks == 2) {
            this.translucentBlocks = 0;
         }

         this.translucentBlocks = 0;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.LAZY_CHUNK_LOADING) {
         this.lazyChunkLoading = !this.lazyChunkLoading;
      }

      if (var1 == GameSettings$Options.RENDER_REGIONS) {
         this.renderRegions = !this.renderRegions;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.SMART_ANIMATIONS) {
         this.smartAnimations = !this.smartAnimations;
         this.mc.renderGlobal.loadRenderers();
      }

      if (var1 == GameSettings$Options.DYNAMIC_FOV) {
         this.dynamicFov = !this.dynamicFov;
      }

      if (var1 == GameSettings$Options.ALTERNATE_BLOCKS) {
         this.alternateBlocks = !this.alternateBlocks;
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.DYNAMIC_LIGHTS) {
         this.y = getNextValue(this.y, DYNAMIC_LIGHTS_VALUES);
         DynamicLights.processRenderGlobal_3(this.mc.renderGlobal);
      }

      if (var1 == GameSettings$Options.SCREENSHOT_SIZE) {
         ++this.screenshotSize;
         if (this.screenshotSize > 4) {
            this.screenshotSize = 1;
         }

         if (!OpenGlHelper.isFramebufferEnabled()) {
            this.screenshotSize = 1;
         }
      }

      if (var1 == GameSettings$Options.CUSTOM_ENTITY_MODELS) {
         this.customEntityModels = !this.customEntityModels;
         this.mc.refreshResources();
      }

      if (var1 == GameSettings$Options.CUSTOM_GUIS) {
         this.customGuis = !this.customGuis;
         CustomContainerGuiLoader.reload();
      }

      if (var1 == GameSettings$Options.SHOW_GL_ERRORS) {
         this.O6 = !this.O6;
      }

      if (var1 == GameSettings$Options.HELD_ITEM_TOOLTIPS) {
         this.heldItemTooltips = !this.heldItemTooltips;
      }

      if (var1 == GameSettings$Options.ADVANCED_TOOLTIPS) {
         this.advancedItemTooltips = !this.advancedItemTooltips;
      }

   }

   public String getOfKeyBinding(GameSettings$Options var1) {
      String var10000 = I18n.format(var1.getEnumString(), new Object[0]);
      String var2 = var10000 + ": ";
      if (var2 == null) {
         var2 = var1.getEnumString();
      }

      if (var1 == GameSettings$Options.RENDER_DISTANCE) {
         int var11 = (int)this.getOptionFloatValue(var1);
         String var4 = I18n.format("options.renderDistance.tiny", new Object[0]);
         byte var5 = 2;
         if (var11 >= 4) {
            var4 = I18n.format("options.renderDistance.short", new Object[0]);
            var5 = 4;
         }

         if (var11 >= 8) {
            var4 = I18n.format("options.renderDistance.normal", new Object[0]);
            var5 = 8;
         }

         if (var11 >= 16) {
            var4 = I18n.format("options.renderDistance.far", new Object[0]);
            var5 = 16;
         }

         if (var11 >= 32) {
            var4 = LanguageFileLoader.translate("of.options.renderDistance.extreme");
            var5 = 32;
         }

         if (var11 >= 48) {
            var4 = LanguageFileLoader.translate("of.options.renderDistance.insane");
            var5 = 48;
         }

         if (var11 >= 64) {
            var4 = LanguageFileLoader.translate("of.options.renderDistance.ludicrous");
            var5 = 64;
         }

         int var6 = this.renderDistanceChunks - var5;
         String var7 = var4;
         if (var6 > 0) {
            var7 = var4 + "+";
         }

         return var2 + var11 + " " + var7;
      } else if (var1 == GameSettings$Options.FOG_FANCY) {
         switch (this.fogType) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            case 3 -> {
               return var2 + LanguageFileLoader.getOffText();
            }
            default -> {
               return var2 + LanguageFileLoader.getOffText();
            }
         }
      } else if (var1 == GameSettings$Options.FOG_START) {
         return var2 + this.fogStart;
      } else if (var1 == GameSettings$Options.MIPMAP_TYPE) {
         switch (this.mipmapType) {
            case 0 -> {
               return var2 + LanguageFileLoader.translate("of.options.mipmap.nearest");
            }
            case 1 -> {
               return var2 + LanguageFileLoader.translate("of.options.mipmap.linear");
            }
            case 2 -> {
               return var2 + LanguageFileLoader.translate("of.options.mipmap.bilinear");
            }
            case 3 -> {
               return var2 + LanguageFileLoader.translate("of.options.mipmap.trilinear");
            }
            default -> {
               return var2 + "of.options.mipmap.nearest";
            }
         }
      } else if (var1 == GameSettings$Options.SMOOTH_FPS) {
         return this.smoothFps ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SMOOTH_WORLD) {
         return this.smoothWorld ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CLOUDS) {
         switch (this.cloudsMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            case 3 -> {
               return var2 + LanguageFileLoader.getOffText();
            }
            default -> {
               return var2 + LanguageFileLoader.getDefaultText();
            }
         }
      } else if (var1 == GameSettings$Options.TREES) {
         switch (this.treesMode) {
            case 1:
               return var2 + LanguageFileLoader.getFastGraphicsText();
            case 2:
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            case 3:
            default:
               return var2 + LanguageFileLoader.getDefaultText();
            case 4:
               return var2 + LanguageFileLoader.translate("of.general.smart");
         }
      } else if (var1 == GameSettings$Options.DROPPED_ITEMS) {
         switch (this.droppedItemsMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            default -> {
               return var2 + LanguageFileLoader.getDefaultText();
            }
         }
      } else if (var1 == GameSettings$Options.RAIN) {
         switch (this.rainMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            case 3 -> {
               return var2 + LanguageFileLoader.getOffText();
            }
            default -> {
               return var2 + LanguageFileLoader.getDefaultText();
            }
         }
      } else if (var1 == GameSettings$Options.ANIMATED_WATER) {
         switch (this.animatedWaterMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.translate("of.options.animation.dynamic");
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getOffText();
            }
            default -> {
               return var2 + LanguageFileLoader.getOnText();
            }
         }
      } else if (var1 == GameSettings$Options.ANIMATED_LAVA) {
         switch (this.animatedLavaMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.translate("of.options.animation.dynamic");
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getOffText();
            }
            default -> {
               return var2 + LanguageFileLoader.getOnText();
            }
         }
      } else if (var1 == GameSettings$Options.ANIMATED_FIRE) {
         return this.animatedFire ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_PORTAL) {
         return this.d0 ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_REDSTONE) {
         return this.animatedRedstone ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_EXPLOSION) {
         return this.animatedExplosion ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_FLAME) {
         return this.animatedFlame ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_SMOKE) {
         return this.animatedSmoke ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.VOID_PARTICLES) {
         return this.voidParticles ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.WATER_PARTICLES) {
         return this.waterParticles ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.PORTAL_PARTICLES) {
         return this.portalParticles ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.POTION_PARTICLES) {
         return this.potionParticles ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.FIREWORK_PARTICLES) {
         return this.fireworkParticles ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.DRIPPING_WATER_LAVA) {
         return this.x ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_TERRAIN) {
         return this.O4 ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ANIMATED_TEXTURES) {
         return this.animatedTextures ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.RAIN_SPLASH) {
         return this.rainSplash ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.LAGOMETER) {
         return this.lagometer ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SHOW_FPS) {
         return this.showFps ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.AUTOSAVE_TICKS) {
         short var10 = 900;
         return this.autoSaveTicks <= var10 ? var2 + LanguageFileLoader.translate("of.options.save.45s") : (this.autoSaveTicks <= 2 * var10 ? var2 + LanguageFileLoader.translate("of.options.save.90s") : (this.autoSaveTicks <= 4 * var10 ? var2 + LanguageFileLoader.translate("of.options.save.3min") : (this.autoSaveTicks <= 8 * var10 ? var2 + LanguageFileLoader.translate("of.options.save.6min") : (this.autoSaveTicks <= 16 * var10 ? var2 + LanguageFileLoader.translate("of.options.save.12min") : var2 + LanguageFileLoader.translate("of.options.save.24min")))));
      } else if (var1 == GameSettings$Options.BETTER_GRASS) {
         switch (this.betterGrassMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            default -> {
               return var2 + LanguageFileLoader.getOffText();
            }
         }
      } else if (var1 == GameSettings$Options.CONNECTED_TEXTURES) {
         switch (this.connectedTexturesMode) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            default -> {
               return var2 + LanguageFileLoader.getOffText();
            }
         }
      } else if (var1 == GameSettings$Options.WEATHER) {
         return this.weather ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SKY) {
         return this.sky ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.STARS) {
         return this.stars ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SUN_MOON) {
         return this.sunMoon ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.VIGNETTE) {
         switch (this.vignette) {
            case 1 -> {
               return var2 + LanguageFileLoader.getFastGraphicsText();
            }
            case 2 -> {
               return var2 + LanguageFileLoader.getFancyGraphicsText();
            }
            default -> {
               return var2 + LanguageFileLoader.getDefaultText();
            }
         }
      } else if (var1 == GameSettings$Options.CHUNK_UPDATES) {
         return var2 + this.chunkUpdates;
      } else if (var1 == GameSettings$Options.CHUNK_UPDATES_DYNAMIC) {
         return this.dynamicChunkUpdates ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.TIME) {
         return this.timeMode == 1 ? var2 + LanguageFileLoader.translate("of.options.time.dayOnly") : (this.timeMode == 2 ? var2 + LanguageFileLoader.translate("of.options.time.nightOnly") : var2 + LanguageFileLoader.getDefaultText());
      } else if (var1 == GameSettings$Options.CLEAR_WATER) {
         return this.clearWater ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.AA_LEVEL) {
         String var9 = "";
         if (this.aaLevel != Config.getFsaaSamples()) {
            var9 = " (" + LanguageFileLoader.translate("of.general.restart") + ")";
         }

         return this.aaLevel == 0 ? var2 + LanguageFileLoader.getOffText() + var9 : var2 + this.aaLevel + var9;
      } else if (var1 == GameSettings$Options.AF_LEVEL) {
         return this.afLevel == 1 ? var2 + LanguageFileLoader.getOffText() : var2 + this.afLevel;
      } else if (var1 == GameSettings$Options.PROFILER) {
         return this.profiler ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.BETTER_SNOW) {
         return this.betterSnow ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SWAMP_COLORS) {
         return this.swampColors ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.RANDOM_ENTITIES) {
         return this.O8 ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SMOOTH_BIOMES) {
         return this.smoothBiomes ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CUSTOM_FONTS) {
         return this.customFonts ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CUSTOM_COLORS) {
         return this.customColors ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CUSTOM_SKY) {
         return this.customSky ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SHOW_CAPES) {
         return this.r ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CUSTOM_ITEMS) {
         return this.customItems ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.NATURAL_TEXTURES) {
         return this.O5 ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.EMISSIVE_TEXTURES) {
         return this.emissiveTextures ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.FAST_MATH) {
         return this.fastMath ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.FAST_RENDER) {
         return this.fastRender ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.TRANSLUCENT_BLOCKS) {
         return this.translucentBlocks == 1 ? var2 + LanguageFileLoader.getFastGraphicsText() : (this.translucentBlocks == 2 ? var2 + LanguageFileLoader.getFancyGraphicsText() : var2 + LanguageFileLoader.getDefaultText());
      } else if (var1 == GameSettings$Options.LAZY_CHUNK_LOADING) {
         return this.lazyChunkLoading ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.RENDER_REGIONS) {
         return this.renderRegions ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SMART_ANIMATIONS) {
         return this.smartAnimations ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.DYNAMIC_FOV) {
         return this.dynamicFov ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ALTERNATE_BLOCKS) {
         return this.alternateBlocks ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.DYNAMIC_LIGHTS) {
         int var8 = indexOfValue(this.y, DYNAMIC_LIGHTS_VALUES);
         return var2 + getTranslation(DYNAMIC_LIGHTS_OPTIONS, var8);
      } else if (var1 == GameSettings$Options.SCREENSHOT_SIZE) {
         return this.screenshotSize <= 1 ? var2 + LanguageFileLoader.getDefaultText() : var2 + this.screenshotSize + "x";
      } else if (var1 == GameSettings$Options.CUSTOM_ENTITY_MODELS) {
         return this.customEntityModels ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.CUSTOM_GUIS) {
         return this.customGuis ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.SHOW_GL_ERRORS) {
         return this.O6 ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.FULLSCREEN_MODE) {
         return this.fullscreenMode.equals("Default") ? var2 + LanguageFileLoader.getDefaultText() : var2 + this.fullscreenMode;
      } else if (var1 == GameSettings$Options.HELD_ITEM_TOOLTIPS) {
         return this.heldItemTooltips ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.ADVANCED_TOOLTIPS) {
         return this.advancedItemTooltips ? var2 + LanguageFileLoader.getOnText() : var2 + LanguageFileLoader.getOffText();
      } else if (var1 == GameSettings$Options.FRAMERATE_LIMIT) {
         float var3 = this.getOptionFloatValue(var1);
         return var3 == 0.0F ? var2 + LanguageFileLoader.translate("of.options.framerateLimit.vsync") : (var3 == var1.valueMax ? var2 + I18n.format("options.framerateLimit.max", new Object[0]) : var2 + (int)var3 + " fps");
      } else {
         return null;
      }
   }

   public void loadOfOptions() {
      try {
         File var2 = this.optionsOfFile;
         if (!var2.exists()) {
            var2 = this.optionsFile;
         }

         if (!var2.exists()) {
            return;
         }

         BufferedReader var3 = new BufferedReader(new InputStreamReader(new FileInputStream(var2), "UTF-8"));
         String var4 = "";

         while((var4 = var3.readLine()) != null) {
            try {
               String[] var5 = var4.split(":");
               if (var5[0].equals("ofRenderDistanceChunks") && var5.length >= 2) {
                  this.renderDistanceChunks = Integer.valueOf(var5[1]);
                  this.renderDistanceChunks = Config.clamp(this.renderDistanceChunks, 2, 1024);
               }

               if (var5[0].equals("ofFogType") && var5.length >= 2) {
                  this.fogType = Integer.valueOf(var5[1]);
                  this.fogType = Config.clamp(this.fogType, 1, 3);
               }

               if (var5[0].equals("ofFogStart") && var5.length >= 2) {
                  this.fogStart = Float.valueOf(var5[1]);
                  if (this.fogStart < 0.2F) {
                     this.fogStart = 0.2F;
                  }

                  if (this.fogStart > 0.81F) {
                     this.fogStart = 0.8F;
                  }
               }

               if (var5[0].equals("ofMipmapType") && var5.length >= 2) {
                  this.mipmapType = Integer.valueOf(var5[1]);
                  this.mipmapType = Config.clamp(this.mipmapType, 0, 3);
               }

               if (var5[0].equals("ofOcclusionFancy") && var5.length >= 2) {
                  this.O7 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSmoothFps") && var5.length >= 2) {
                  this.smoothFps = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSmoothWorld") && var5.length >= 2) {
                  this.smoothWorld = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAoLevel") && var5.length >= 2) {
                  this.aoLevel = Float.valueOf(var5[1]);
                  this.aoLevel = Config.clamp(this.aoLevel, 0.0F, 1.0F);
               }

               if (var5[0].equals("ofClouds") && var5.length >= 2) {
                  this.cloudsMode = Integer.valueOf(var5[1]);
                  this.cloudsMode = Config.clamp(this.cloudsMode, 0, 3);
                  this.updateCloudsSetting();
               }

               if (var5[0].equals("ofCloudsHeight") && var5.length >= 2) {
                  this.d5 = Float.valueOf(var5[1]);
                  this.d5 = Config.clamp(this.d5, 0.0F, 1.0F);
               }

               if (var5[0].equals("ofTrees") && var5.length >= 2) {
                  this.treesMode = Integer.valueOf(var5[1]);
                  this.treesMode = getValidValue(this.treesMode, TREE_OPTION_VALUES);
               }

               if (var5[0].equals("ofDroppedItems") && var5.length >= 2) {
                  this.droppedItemsMode = Integer.valueOf(var5[1]);
                  this.droppedItemsMode = Config.clamp(this.droppedItemsMode, 0, 2);
               }

               if (var5[0].equals("ofRain") && var5.length >= 2) {
                  this.rainMode = Integer.valueOf(var5[1]);
                  this.rainMode = Config.clamp(this.rainMode, 0, 3);
               }

               if (var5[0].equals("ofAnimatedWater") && var5.length >= 2) {
                  this.animatedWaterMode = Integer.valueOf(var5[1]);
                  this.animatedWaterMode = Config.clamp(this.animatedWaterMode, 0, 2);
               }

               if (var5[0].equals("ofAnimatedLava") && var5.length >= 2) {
                  this.animatedLavaMode = Integer.valueOf(var5[1]);
                  this.animatedLavaMode = Config.clamp(this.animatedLavaMode, 0, 2);
               }

               if (var5[0].equals("ofAnimatedFire") && var5.length >= 2) {
                  this.animatedFire = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedPortal") && var5.length >= 2) {
                  this.d0 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedRedstone") && var5.length >= 2) {
                  this.animatedRedstone = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedExplosion") && var5.length >= 2) {
                  this.animatedExplosion = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedFlame") && var5.length >= 2) {
                  this.animatedFlame = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedSmoke") && var5.length >= 2) {
                  this.animatedSmoke = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofVoidParticles") && var5.length >= 2) {
                  this.voidParticles = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofWaterParticles") && var5.length >= 2) {
                  this.waterParticles = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofPortalParticles") && var5.length >= 2) {
                  this.portalParticles = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofPotionParticles") && var5.length >= 2) {
                  this.potionParticles = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofFireworkParticles") && var5.length >= 2) {
                  this.fireworkParticles = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofDrippingWaterLava") && var5.length >= 2) {
                  this.x = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedTerrain") && var5.length >= 2) {
                  this.O4 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAnimatedTextures") && var5.length >= 2) {
                  this.animatedTextures = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofRainSplash") && var5.length >= 2) {
                  this.rainSplash = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofLagometer") && var5.length >= 2) {
                  this.lagometer = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofShowFps") && var5.length >= 2) {
                  this.showFps = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAutoSaveTicks") && var5.length >= 2) {
                  this.autoSaveTicks = Integer.valueOf(var5[1]);
                  this.autoSaveTicks = Config.clamp(this.autoSaveTicks, 40, 40000);
               }

               if (var5[0].equals("ofBetterGrass") && var5.length >= 2) {
                  this.betterGrassMode = Integer.valueOf(var5[1]);
                  this.betterGrassMode = Config.clamp(this.betterGrassMode, 1, 3);
               }

               if (var5[0].equals("ofConnectedTextures") && var5.length >= 2) {
                  this.connectedTexturesMode = Integer.valueOf(var5[1]);
                  this.connectedTexturesMode = Config.clamp(this.connectedTexturesMode, 1, 3);
               }

               if (var5[0].equals("ofWeather") && var5.length >= 2) {
                  this.weather = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSky") && var5.length >= 2) {
                  this.sky = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofStars") && var5.length >= 2) {
                  this.stars = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSunMoon") && var5.length >= 2) {
                  this.sunMoon = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofVignette") && var5.length >= 2) {
                  this.vignette = Integer.valueOf(var5[1]);
                  this.vignette = Config.clamp(this.vignette, 0, 2);
               }

               if (var5[0].equals("ofChunkUpdates") && var5.length >= 2) {
                  this.chunkUpdates = Integer.valueOf(var5[1]);
                  this.chunkUpdates = Config.clamp(this.chunkUpdates, 1, 5);
               }

               if (var5[0].equals("ofChunkUpdatesDynamic") && var5.length >= 2) {
                  this.dynamicChunkUpdates = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofTime") && var5.length >= 2) {
                  this.timeMode = Integer.valueOf(var5[1]);
                  this.timeMode = Config.clamp(this.timeMode, 0, 2);
               }

               if (var5[0].equals("ofClearWater") && var5.length >= 2) {
                  this.clearWater = Boolean.valueOf(var5[1]);
                  this.updateClearWater();
               }

               if (var5[0].equals("ofAaLevel") && var5.length >= 2) {
                  this.aaLevel = Integer.valueOf(var5[1]);
                  this.aaLevel = Config.clamp(this.aaLevel, 0, 16);
               }

               if (var5[0].equals("ofAfLevel") && var5.length >= 2) {
                  this.afLevel = Integer.valueOf(var5[1]);
                  this.afLevel = Config.clamp(this.afLevel, 1, 16);
               }

               if (var5[0].equals("ofProfiler") && var5.length >= 2) {
                  this.profiler = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofBetterSnow") && var5.length >= 2) {
                  this.betterSnow = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSwampColors") && var5.length >= 2) {
                  this.swampColors = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofRandomEntities") && var5.length >= 2) {
                  this.O8 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSmoothBiomes") && var5.length >= 2) {
                  this.smoothBiomes = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofCustomFonts") && var5.length >= 2) {
                  this.customFonts = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofCustomColors") && var5.length >= 2) {
                  this.customColors = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofCustomItems") && var5.length >= 2) {
                  this.customItems = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofCustomSky") && var5.length >= 2) {
                  this.customSky = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofShowCapes") && var5.length >= 2) {
                  this.r = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofNaturalTextures") && var5.length >= 2) {
                  this.O5 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofEmissiveTextures") && var5.length >= 2) {
                  this.emissiveTextures = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofLazyChunkLoading") && var5.length >= 2) {
                  this.lazyChunkLoading = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofRenderRegions") && var5.length >= 2) {
                  this.renderRegions = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofSmartAnimations") && var5.length >= 2) {
                  this.smartAnimations = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofDynamicFov") && var5.length >= 2) {
                  this.dynamicFov = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofAlternateBlocks") && var5.length >= 2) {
                  this.alternateBlocks = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofDynamicLights") && var5.length >= 2) {
                  this.y = Integer.valueOf(var5[1]);
                  this.y = getValidValue(this.y, DYNAMIC_LIGHTS_VALUES);
               }

               if (var5[0].equals("ofScreenshotSize") && var5.length >= 2) {
                  this.screenshotSize = Integer.valueOf(var5[1]);
                  this.screenshotSize = Config.clamp(this.screenshotSize, 1, 4);
               }

               if (var5[0].equals("ofCustomEntityModels") && var5.length >= 2) {
                  this.customEntityModels = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofCustomGuis") && var5.length >= 2) {
                  this.customGuis = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofShowGlErrors") && var5.length >= 2) {
                  this.O6 = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofFullscreenMode") && var5.length >= 2) {
                  this.fullscreenMode = var5[1];
               }

               if (var5[0].equals("ofFastMath") && var5.length >= 2) {
                  this.fastMath = Boolean.valueOf(var5[1]);
                  MathHelper.fastMath = this.fastMath;
               }

               if (var5[0].equals("ofFastRender") && var5.length >= 2) {
                  this.fastRender = Boolean.valueOf(var5[1]);
               }

               if (var5[0].equals("ofTranslucentBlocks") && var5.length >= 2) {
                  this.translucentBlocks = Integer.valueOf(var5[1]);
                  this.translucentBlocks = Config.clamp(this.translucentBlocks, 0, 2);
               }

               if (var5[0].equals("key_" + this.O1.getKeyDescription())) {
                  this.O1.setKeyCode(Integer.parseInt(var5[1]));
               }
            } catch (Exception var6) {
               Config.info("Skipping bad option: " + var4);
               var6.printStackTrace();
               break;
            }
         }

         KeybindUtil.clearConflictingKeybinds(this.keyBindings, new KeyBinding[]{this.O1});
         KeyBinding.resetKeyBindingArrayAndHash();
         var3.close();
      } catch (Exception var7) {
         Config.warn("Failed to load options");
         var7.printStackTrace();
      }

   }

   public void saveOfOptions() {
      try {
         PrintWriter var1 = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsOfFile), "UTF-8"));
         var1.println("ofFogType:" + this.fogType);
         var1.println("ofFogStart:" + this.fogStart);
         var1.println("ofMipmapType:" + this.mipmapType);
         var1.println("ofOcclusionFancy:" + this.O7);
         var1.println("ofSmoothFps:" + this.smoothFps);
         var1.println("ofSmoothWorld:" + this.smoothWorld);
         var1.println("ofAoLevel:" + this.aoLevel);
         var1.println("ofClouds:" + this.cloudsMode);
         var1.println("ofCloudsHeight:" + this.d5);
         var1.println("ofTrees:" + this.treesMode);
         var1.println("ofDroppedItems:" + this.droppedItemsMode);
         var1.println("ofRain:" + this.rainMode);
         var1.println("ofAnimatedWater:" + this.animatedWaterMode);
         var1.println("ofAnimatedLava:" + this.animatedLavaMode);
         var1.println("ofAnimatedFire:" + this.animatedFire);
         var1.println("ofAnimatedPortal:" + this.d0);
         var1.println("ofAnimatedRedstone:" + this.animatedRedstone);
         var1.println("ofAnimatedExplosion:" + this.animatedExplosion);
         var1.println("ofAnimatedFlame:" + this.animatedFlame);
         var1.println("ofAnimatedSmoke:" + this.animatedSmoke);
         var1.println("ofVoidParticles:" + this.voidParticles);
         var1.println("ofWaterParticles:" + this.waterParticles);
         var1.println("ofPortalParticles:" + this.portalParticles);
         var1.println("ofPotionParticles:" + this.potionParticles);
         var1.println("ofFireworkParticles:" + this.fireworkParticles);
         var1.println("ofDrippingWaterLava:" + this.x);
         var1.println("ofAnimatedTerrain:" + this.O4);
         var1.println("ofAnimatedTextures:" + this.animatedTextures);
         var1.println("ofRainSplash:" + this.rainSplash);
         var1.println("ofLagometer:" + this.lagometer);
         var1.println("ofShowFps:" + this.showFps);
         var1.println("ofAutoSaveTicks:" + this.autoSaveTicks);
         var1.println("ofBetterGrass:" + this.betterGrassMode);
         var1.println("ofConnectedTextures:" + this.connectedTexturesMode);
         var1.println("ofWeather:" + this.weather);
         var1.println("ofSky:" + this.sky);
         var1.println("ofStars:" + this.stars);
         var1.println("ofSunMoon:" + this.sunMoon);
         var1.println("ofVignette:" + this.vignette);
         var1.println("ofChunkUpdates:" + this.chunkUpdates);
         var1.println("ofChunkUpdatesDynamic:" + this.dynamicChunkUpdates);
         var1.println("ofTime:" + this.timeMode);
         var1.println("ofClearWater:" + this.clearWater);
         var1.println("ofAaLevel:" + this.aaLevel);
         var1.println("ofAfLevel:" + this.afLevel);
         var1.println("ofProfiler:" + this.profiler);
         var1.println("ofBetterSnow:" + this.betterSnow);
         var1.println("ofSwampColors:" + this.swampColors);
         var1.println("ofRandomEntities:" + this.O8);
         var1.println("ofSmoothBiomes:" + this.smoothBiomes);
         var1.println("ofCustomFonts:" + this.customFonts);
         var1.println("ofCustomColors:" + this.customColors);
         var1.println("ofCustomItems:" + this.customItems);
         var1.println("ofCustomSky:" + this.customSky);
         var1.println("ofShowCapes:" + this.r);
         var1.println("ofNaturalTextures:" + this.O5);
         var1.println("ofEmissiveTextures:" + this.emissiveTextures);
         var1.println("ofLazyChunkLoading:" + this.lazyChunkLoading);
         var1.println("ofRenderRegions:" + this.renderRegions);
         var1.println("ofSmartAnimations:" + this.smartAnimations);
         var1.println("ofDynamicFov:" + this.dynamicFov);
         var1.println("ofAlternateBlocks:" + this.alternateBlocks);
         var1.println("ofDynamicLights:" + this.y);
         var1.println("ofScreenshotSize:" + this.screenshotSize);
         var1.println("ofCustomEntityModels:" + this.customEntityModels);
         var1.println("ofCustomGuis:" + this.customGuis);
         var1.println("ofShowGlErrors:" + this.O6);
         var1.println("ofFullscreenMode:" + this.fullscreenMode);
         var1.println("ofFastMath:" + this.fastMath);
         var1.println("ofFastRender:" + this.fastRender);
         var1.println("ofTranslucentBlocks:" + this.translucentBlocks);
         var1.println("key_" + this.O1.getKeyDescription() + ":" + this.O1.getKeyCode());
         var1.close();
      } catch (Exception var2) {
         Config.warn("Failed to save options");
         var2.printStackTrace();
      }

   }

   public void updateCloudsSetting() {
      switch (this.cloudsMode) {
         case 1:
            this.clouds = 1;
         case 2:
            this.clouds = 2;
         case 3:
            this.clouds = 0;
         default:
            if (this.fancyGraphics) {
               this.clouds = 2;
            }

            this.clouds = 1;
      }
   }

   public void resetSettings() {
      this.renderDistanceChunks = 8;
      this.viewBobbing = true;
      this.anaglyph = false;
      this.limitFramerate = (int)GameSettings$Options.FRAMERATE_LIMIT.getValueMax();
      this.enableVsync = false;
      this.updateVSync();
      this.mipmapLevels = 4;
      this.fancyGraphics = true;
      this.ambientOcclusion = 2;
      this.clouds = 2;
      this.fovSetting = 70.0F;
      this.gammaSetting = 0.0F;
      this.guiScale = 0;
      this.particleSetting = 0;
      this.heldItemTooltips = true;
      this.useVbo = false;
      this.forceUnicodeFont = false;
      this.fogType = 1;
      this.fogStart = 0.8F;
      this.mipmapType = 0;
      this.O7 = false;
      this.smartAnimations = false;
      this.smoothFps = false;
      Config.updateAvailableProcessors();
      this.smoothWorld = Config.isSingleProcessor();
      this.lazyChunkLoading = false;
      this.renderRegions = false;
      this.fastMath = false;
      this.fastRender = false;
      this.translucentBlocks = 0;
      this.dynamicFov = true;
      this.alternateBlocks = true;
      this.y = 3;
      this.screenshotSize = 1;
      this.customEntityModels = true;
      this.customGuis = true;
      this.O6 = true;
      this.aoLevel = 1.0F;
      this.aaLevel = 0;
      this.afLevel = 1;
      this.cloudsMode = 0;
      this.d5 = 0.0F;
      this.treesMode = 0;
      this.rainMode = 0;
      this.betterGrassMode = 3;
      this.autoSaveTicks = 4000;
      this.lagometer = false;
      this.showFps = false;
      this.profiler = false;
      this.weather = true;
      this.sky = true;
      this.stars = true;
      this.sunMoon = true;
      this.vignette = 0;
      this.chunkUpdates = 1;
      this.dynamicChunkUpdates = false;
      this.timeMode = 0;
      this.clearWater = false;
      this.betterSnow = false;
      this.fullscreenMode = "Default";
      this.swampColors = true;
      this.O8 = true;
      this.smoothBiomes = true;
      this.customFonts = true;
      this.customColors = true;
      this.customItems = true;
      this.customSky = true;
      this.r = true;
      this.connectedTexturesMode = 2;
      this.O5 = false;
      this.emissiveTextures = true;
      this.animatedWaterMode = 0;
      this.animatedLavaMode = 0;
      this.animatedFire = true;
      this.d0 = true;
      this.animatedRedstone = true;
      this.animatedExplosion = true;
      this.animatedFlame = true;
      this.animatedSmoke = true;
      this.voidParticles = true;
      this.waterParticles = true;
      this.rainSplash = true;
      this.portalParticles = true;
      this.potionParticles = true;
      this.fireworkParticles = true;
      this.x = true;
      this.O4 = true;
      this.animatedTextures = true;
      Shaders.setShaderPack("OFF");
      Shaders.configAntialiasingLevel = 0;
      Shaders.uninit();
      Shaders.storeConfig();
      this.updateClearWater();
      this.mc.refreshResources();
      this.saveOptions();
   }

   public void updateVSync() {
      Display.setVSyncEnabled(this.enableVsync);
   }

   public void updateClearWater() {
      if (Config.isSingleplayer()) {
         Config.clearWaterUpdatePending = true;
      }

      ClearWater.updateClearWater(this, this.mc.theWorld);
   }

   public void setAllAnimations(boolean var1) {
      int var2 = var1 ? 0 : 2;
      this.animatedWaterMode = var2;
      this.animatedLavaMode = var2;
      this.animatedFire = var1;
      this.d0 = var1;
      this.animatedRedstone = var1;
      this.animatedExplosion = var1;
      this.animatedFlame = var1;
      this.animatedSmoke = var1;
      this.voidParticles = var1;
      this.waterParticles = var1;
      this.rainSplash = var1;
      this.portalParticles = var1;
      this.potionParticles = var1;
      this.fireworkParticles = var1;
      this.particleSetting = var1 ? 0 : 2;
      this.x = var1;
      this.O4 = var1;
      this.animatedTextures = var1;
   }

   public static int getNextValue(int var0, int[] var1) {
      int var2 = indexOfValue(var0, var1);
      if (var2 < 0) {
         return var1[0];
      } else {
         ++var2;
         if (var2 >= var1.length) {
            var2 = 0;
         }

         return var1[var2];
      }
   }

   public static int getValidValue(int var0, int[] var1) {
      int var2 = indexOfValue(var0, var1);
      return var2 < 0 ? var1[0] : var0;
   }

   public static int indexOfValue(int var0, int[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         if (var1[var3] == var0) {
            return var3;
         }
      }

      return -1;
   }
}
