package net.minecraft.src;

import client.minecraft.DynamicLights;
import client.minecraft.GuiMessageScreen;
import client.minecraft.OpenGlErrorSuppressor;
import client.minecraft.OrderedProperties;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import client.minecraft.Shaders;
import client.minecraft.VersionCheckThread;
import client.minecraft.optifine.CustomTextureManager;
import client.util.DisplayModeComparator;
import client.util.RateLimiter;
import client.util.Version;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.ResourcePackRepository$Entry;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;

public class Config {
   public static final String OPTIFINE_NAME = "OptiFine";
   public static final String MC_VERSION = "1.8.9";
   public static final String OF_EDITION = "HD_U";
   public static final String OF_RELEASE = "M6_pre2";
   public static final String OF_VERSION = "OptiFine_1.8.9_HD_U_M6_pre2";
   public static String buildString = null;
   public static String newVersion = null;
   public static boolean java64BitWarning = false;
   public static String glVersionString = null;
   public static String glRendererString = null;
   public static String glVendorString = null;
   public static String[] glExtensions = null;
   public static Version glVersion = null;
   public static Version glslVersion = null;
   public static int x = -1;
   public static boolean fancyFogSupported = false;
   public static boolean occlusionQuerySupported = false;
   public static GameSettings gameSettings = null;
   public static Minecraft mc = Minecraft.getMinecraft();
   public static boolean glInfoInitialized = false;
   public static Thread mainThread = null;
   public static DisplayMode desktopDisplayMode = null;
   public static DisplayMode[] z = null;
   public static int fsaaSamples = 0;
   public static int r = 0;
   public static boolean zoomActive = false;
   public static boolean savedSmoothCamera = false;
   public static int texturePackClouds = 0;
   public static boolean clearWaterUpdatePending = false;
   public static boolean y = false;
   public static boolean isWindowedActive = false;
   public static DefaultResourcePack defaultResourcePack = null;
   public static final Float MIN_VALUE = 0.1F;
   public static final Logger a = LogManager.getLogger();
   public static final boolean logDetail = System.getProperty("log.detail", "false").equals("true");
   public static String lastDebugText = null;
   public static int cachedMaxFps = 0;
   public static float partialTicks;
   public static final long g = 10000L;

   public static String getVersion() {
      return "OptiFine_1.8.9_HD_U_M6_pre2";
   }

   public static String getVersionInfo() {
      StringBuffer var0 = new StringBuffer(32);
      if (isDynamicLights()) {
         var0.append("DL: ");
         var0.append(String.valueOf(DynamicLights.getLightCount()));
         var0.append(", ");
      }

      var0.append("OptiFine_1.8.9_HD_U_M6_pre2");
      String var1 = Shaders.getShaderPackName();
      if (var1 != null) {
         var0.append(", ");
         var0.append(var1);
      }

      return var0.toString();
   }

   public static void init(GameSettings var0) {
      if (gameSettings == null) {
         gameSettings = var0;
         desktopDisplayMode = Display.getDesktopDisplayMode();
         updateAvailableProcessors();
         ReflectorForge.setLaunchBlackboard("optifine.ForgeSplashCompatible", Boolean.TRUE);
      }

   }

   public static void initialize() {
      initGlInfo();
      fsaaSamples = gameSettings.aaLevel;
      applyFsaa();
      updateFullscreen();
      mainThread = Thread.currentThread();
      updateThreadPriorities();
      Shaders.startup(Minecraft.getMinecraft());
   }

   public static void initGlInfo() {
      if (!glInfoInitialized && Display.isCreated()) {
         glInfoInitialized = true;
         logGlInfo();
         startVersionCheck();
      }

   }

   public static void logGlInfo() {
      logInfo("");
      logInfo(getVersion());
      logInfo("Build: " + getBuild());
      String var10000 = System.getProperty("os.name");
      String var10001 = System.getProperty("os.arch");
      String var1 = System.getProperty("os.version");
      String var2 = var10001;
      String var3 = var10000;
      logInfo("OS: " + var3 + " (" + var2 + ") version " + var1);
      logInfo("Java: " + System.getProperty("java.version") + ", " + System.getProperty("java.vendor"));
      var10000 = System.getProperty("java.vm.name");
      var10001 = System.getProperty("java.vm.info");
      String var4 = System.getProperty("java.vm.vendor");
      String var5 = var10001;
      String var6 = var10000;
      logInfo("VM: " + var6 + " (" + var5 + "), " + var4);
      logInfo("LWJGL: " + Sys.getVersion());
      glVersionString = GL11.glGetString(7938);
      glRendererString = GL11.glGetString(7937);
      glVendorString = GL11.glGetString(7936);
      String var7 = glVendorString;
      String var8 = glVersionString;
      String var9 = glRendererString;
      logInfo("OpenGL: " + var9 + ", version " + var8 + ", " + var7);
      logInfo("OpenGL Version: " + getGlVersionString());
      if (!GLContext.getCapabilities().OpenGL12) {
         logInfo("OpenGL Mipmap levels: Not available (GL12.GL_TEXTURE_MAX_LEVEL)");
      }

      fancyFogSupported = GLContext.getCapabilities().GL_NV_fog_distance;
      if (!fancyFogSupported) {
         logInfo("OpenGL Fancy fog: Not available (GL_NV_fog_distance)");
      }

      occlusionQuerySupported = GLContext.getCapabilities().GL_ARB_occlusion_query;
      if (!occlusionQuerySupported) {
         logInfo("OpenGL Occlussion culling: Not available (GL_ARB_occlusion_query)");
      }

      int var0 = CustomTextureManager.getMaxTextureSize();
      info("Maximum texture size: " + var0 + "x" + var0);
   }

   public static String getBuild() {
      if (buildString == null) {
         try {
            InputStream var0 = Config.class.getResourceAsStream("/buildof.txt");
            if (var0 == null) {
               return null;
            }

            buildString = readLines(var0)[0];
         } catch (Exception var1) {
            String var10000 = var1.getClass().getName();
            warn(var10000 + ": " + var1.getMessage());
            buildString = "";
         }
      }

      return buildString;
   }

   public static boolean isFancyFogSupported() {
      return fancyFogSupported;
   }

   public static boolean isOcclusionQuerySupported() {
      return occlusionQuerySupported;
   }

   public static int getMcVersionNumber() {
      if (x < 0) {
         String[] var0 = tokenize("1.8.9", ".");
         int var1 = 0;
         if (var0.length > 0) {
            var1 += 10000 * parseInt(var0[0], 0);
         }

         if (var0.length > 1) {
            var1 += 100 * parseInt(var0[1], 0);
         }

         if (var0.length > 2) {
            var1 += 1 * parseInt(var0[2], 0);
         }

         x = var1;
      }

      return x;
   }

   public static String getGlVersionString() {
      Version var0 = getGlVersion();
      int var10000 = var0.getMajor();
      String var1 = var10000 + "." + var0.getMinor() + "." + var0.getPatch();
      return var1;
   }

   public static Version detectGlVersion() {
      return GLContext.getCapabilities().OpenGL44 ? new Version(4, 4) : (GLContext.getCapabilities().OpenGL43 ? new Version(4, 3) : (GLContext.getCapabilities().OpenGL42 ? new Version(4, 2) : (GLContext.getCapabilities().OpenGL41 ? new Version(4, 1) : (GLContext.getCapabilities().OpenGL40 ? new Version(4, 0) : (GLContext.getCapabilities().OpenGL33 ? new Version(3, 3) : (GLContext.getCapabilities().OpenGL32 ? new Version(3, 2) : (GLContext.getCapabilities().OpenGL31 ? new Version(3, 1) : (GLContext.getCapabilities().OpenGL30 ? new Version(3, 0) : (GLContext.getCapabilities().OpenGL21 ? new Version(2, 1) : (GLContext.getCapabilities().OpenGL20 ? new Version(2, 0) : (GLContext.getCapabilities().OpenGL15 ? new Version(1, 5) : (GLContext.getCapabilities().OpenGL14 ? new Version(1, 4) : (GLContext.getCapabilities().OpenGL13 ? new Version(1, 3) : (GLContext.getCapabilities().OpenGL12 ? new Version(1, 2) : (GLContext.getCapabilities().OpenGL11 ? new Version(1, 1) : new Version(1, 0))))))))))))))));
   }

   public static Version getGlVersion() {
      if (glVersion == null) {
         String var0 = GL11.glGetString(7938);
         glVersion = parseVersion(var0, (Version)null);
         if (glVersion == null) {
            glVersion = detectGlVersion();
         }

         if (glVersion == null) {
            glVersion = new Version(1, 0);
         }
      }

      return glVersion;
   }

   public static Version getGlslVersion() {
      if (glslVersion == null) {
         String var0 = GL11.glGetString(35724);
         glslVersion = parseVersion(var0, (Version)null);
         if (glslVersion == null) {
            glslVersion = new Version(1, 10);
         }
      }

      return glslVersion;
   }

   public static Version parseVersion(String var0, Version var1) {
      try {
         if (var0 == null) {
            return var1;
         } else {
            Pattern var2 = Pattern.compile("([0-9]+)\\.([0-9]+)(\\.([0-9]+))?(.+)?");
            Matcher var3 = var2.matcher(var0);
            if (!var3.matches()) {
               return var1;
            } else {
               int var4 = Integer.parseInt(var3.group(1));
               int var5 = Integer.parseInt(var3.group(2));
               int var6 = var3.group(4) != null ? Integer.parseInt(var3.group(4)) : 0;
               String var7 = var3.group(5);
               return new Version(var4, var5, var6, var7);
            }
         }
      } catch (Exception var8) {
         var8.printStackTrace();
         return var1;
      }
   }

   public static String[] getGlExtensions() {
      if (glExtensions == null) {
         glExtensions = readGlExtensions();
      }

      return glExtensions;
   }

   public static String[] readGlExtensions() {
      try {
         Version var1 = getGlVersion();
         if (var1.getMajor() >= 3) {
            int var2 = GL11.glGetInteger(33309);
            if (var2 > 0) {
               String[] var3 = new String[var2];

               for(int var4 = 0; var4 < var2; ++var4) {
                  var3[var4] = GL30.glGetStringi(7939, var4);
               }

               return var3;
            }
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      try {
         String var7 = GL11.glGetString(7939);
         String[] var8 = var7.split(" ");
         return var8;
      } catch (Exception var5) {
         var5.printStackTrace();
         return new String[0];
      }
   }

   public static void updateThreadPriorities() {
      updateAvailableProcessors();
      boolean var1 = true;
      if (isSingleProcessor()) {
         if (S6()) {
            mainThread.setPriority(10);
            setThreadPriority("Server thread", 1);
         } else {
            mainThread.setPriority(5);
            setThreadPriority("Server thread", 5);
         }
      } else {
         mainThread.setPriority(10);
         setThreadPriority("Server thread", 5);
      }

   }

   public static void setThreadPriority(String var0, int var1) {
      try {
         ThreadGroup var3 = Thread.currentThread().getThreadGroup();
         if (var3 == null) {
            return;
         }

         int var4 = (var3.activeCount() + 10) * 2;
         Thread[] var5 = new Thread[var4];
         var3.enumerate(var5, false);

         for(int var6 = 0; var6 < var5.length; ++var6) {
            Thread var7 = var5[var6];
            if (var7 != null && var7.getName().startsWith(var0)) {
               var7.setPriority(var1);
            }
         }
      } catch (Throwable var8) {
         String var10000 = var8.getClass().getName();
         warn(var10000 + ": " + var8.getMessage());
      }

   }

   public static boolean isMainThread() {
      return Thread.currentThread() == mainThread;
   }

   public static void startVersionCheck() {
      VersionCheckThread var0 = new VersionCheckThread();
      var0.start();
   }

   public static boolean hasMipmaps() {
      return gameSettings.mipmapLevels > 0;
   }

   public static int getMipmapLevels() {
      return gameSettings.mipmapLevels;
   }

   public static int getMipmapFilter() {
      switch (gameSettings.mipmapType) {
         case 0:
            return 9986;
         case 1:
            return 9986;
         case 2:
            if (isTextureFilteringEnhanced()) {
               return 9985;
            }

            return 9986;
         case 3:
            if (isTextureFilteringEnhanced()) {
               return 9987;
            }

            return 9986;
         default:
            return 9986;
      }
   }

   public static boolean isAboveMinValue() {
      float var0 = getMinValue();
      return var0 > MIN_VALUE + 1.0E-5F;
   }

   public static float getMinValue() {
      return MIN_VALUE;
   }

   public static boolean isFancyFogEnabled() {
      return !isFancyFogSupported() ? false : gameSettings.fogType == 2;
   }

   public static boolean S8() {
      return gameSettings.fogType == 1;
   }

   public static boolean S1() {
      return gameSettings.fogType == 3;
   }

   public static boolean isFogEnabled() {
      return gameSettings.fogType != 3;
   }

   public static float getFogStart() {
      return gameSettings.fogStart;
   }

   public static void debug(String var0) {
      if (logDetail) {
         a.info("[OptiFine] " + var0);
      }

   }

   public static void info(String var0) {
      a.info("[OptiFine] " + var0);
   }

   public static void warn(String var0) {
      a.warn("[OptiFine] " + var0);
   }

   public static void error(String var0) {
      a.error("[OptiFine] " + var0);
   }

   public static void logInfo(String var0) {
      info(var0);
   }

   public static int getChunkUpdates() {
      return gameSettings.chunkUpdates;
   }

   public static boolean isDynamicChunkUpdates() {
      return gameSettings.dynamicChunkUpdates;
   }

   public static boolean isRainFancy() {
      return gameSettings.rainMode == 0 ? gameSettings.fancyGraphics : gameSettings.rainMode == 2;
   }

   public static boolean isRainOff() {
      return gameSettings.rainMode == 3;
   }

   public static boolean isCloudsFancy() {
      return gameSettings.cloudsMode != 0 ? gameSettings.cloudsMode == 2 : (isShaders() && !Shaders.renderQualityOption.isDefault() ? Shaders.renderQualityOption.isFancy() : (texturePackClouds != 0 ? texturePackClouds == 2 : gameSettings.fancyGraphics));
   }

   public static boolean isCloudsOff() {
      return gameSettings.cloudsMode != 0 ? gameSettings.cloudsMode == 3 : (isShaders() && !Shaders.renderQualityOption.isDefault() ? Shaders.renderQualityOption.isOff() : (texturePackClouds != 0 ? texturePackClouds == 3 : false));
   }

   public static void updateTexturePackClouds() {
      texturePackClouds = 0;
      IResourceManager var0 = getResourceManager();
      if (var0 != null) {
         try {
            InputStream var1 = var0.getResource(new ResourceLocation("mcpatcher/color.properties")).getInputStream();
            if (var1 == null) {
               return;
            }

            OrderedProperties var2 = new OrderedProperties();
            ((Properties)var2).load(var1);
            var1.close();
            String var3 = ((Properties)var2).getProperty("clouds");
            if (var3 == null) {
               return;
            }

            info("Texture pack clouds: " + var3);
            var3 = var3.toLowerCase();
            if (var3.equals("fast")) {
               texturePackClouds = 1;
            }

            if (var3.equals("fancy")) {
               texturePackClouds = 2;
            }

            if (var3.equals("off")) {
               texturePackClouds = 3;
            }
         } catch (Exception var4) {
         }
      }

   }

   public static ModelManager getModelManager() {
      return mc.getRenderItem().T;
   }

   public static boolean isTreesFancy() {
      return gameSettings.treesMode == 0 ? gameSettings.fancyGraphics : gameSettings.treesMode != 1;
   }

   public static boolean isTreesSmart() {
      return gameSettings.treesMode == 4;
   }

   public static boolean isTreesFastOrSmart() {
      return gameSettings.treesMode == 0 ? !gameSettings.fancyGraphics : gameSettings.treesMode == 4;
   }

   public static boolean isDroppedItemsFancy() {
      return gameSettings.droppedItemsMode == 0 ? gameSettings.fancyGraphics : gameSettings.droppedItemsMode == 2;
   }

   public static int clamp(int var0, int var1, int var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   public static float clamp(float var0, float var1, float var2) {
      return var0 < var1 ? var1 : (var0 > var2 ? var2 : var0);
   }

   public static double clamp(double var0, double var2, double var4) {
      return var0 < var2 ? var2 : (var0 > var4 ? var4 : var0);
   }

   public static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
   }

   public static boolean isAnimatedWater() {
      return gameSettings.animatedWaterMode != 2;
   }

   public static boolean isAnimatedWaterDynamic() {
      return gameSettings.animatedWaterMode == 1;
   }

   public static boolean isAnimatedPortal() {
      return gameSettings.d0;
   }

   public static boolean isAnimatedLava() {
      return gameSettings.animatedLavaMode != 2;
   }

   public static boolean isAnimatedLavaDynamic() {
      return gameSettings.animatedLavaMode == 1;
   }

   public static boolean isAnimatedFire() {
      return gameSettings.animatedFire;
   }

   public static boolean isAnimatedRedstone() {
      return gameSettings.animatedRedstone;
   }

   public static boolean isAnimatedExplosion() {
      return gameSettings.animatedExplosion;
   }

   public static boolean S0() {
      return gameSettings.animatedFlame;
   }

   public static boolean isAnimatedSmoke() {
      return gameSettings.animatedSmoke;
   }

   public static boolean isVoidParticles() {
      return gameSettings.voidParticles;
   }

   public static boolean isWaterParticles() {
      return gameSettings.waterParticles;
   }

   public static boolean isRainSplash() {
      return gameSettings.rainSplash;
   }

   public static boolean S3() {
      return gameSettings.portalParticles;
   }

   public static boolean isPotionParticles() {
      return gameSettings.potionParticles;
   }

   public static boolean isFireworkParticles() {
      return gameSettings.fireworkParticles;
   }

   public static float getAoLevel() {
      return isShaders() && Shaders.ambientOcclusionLevel >= 0.0F ? Shaders.ambientOcclusionLevel : gameSettings.aoLevel;
   }

   public static String join(List var0) {
      return join(var0, ", ");
   }

   public static String join(List var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.size() * 5);

         for(int var4 = 0; var4 < var0.size(); ++var4) {
            Object var5 = var0.get(var4);
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(String.valueOf(var5));
         }

         return var3.toString();
      }
   }

   public static String join(Object[] var0) {
      return join(var0, ", ");
   }

   public static String join(Object[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);

         for(int var4 = 0; var4 < var0.length; ++var4) {
            Object var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(String.valueOf(var5));
         }

         return var3.toString();
      }
   }

   public static String join(int[] var0) {
      return join(var0, ", ");
   }

   public static String join(int[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);

         for(int var4 = 0; var4 < var0.length; ++var4) {
            int var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(String.valueOf(var5));
         }

         return var3.toString();
      }
   }

   public static String join(float[] var0) {
      return join(var0, ", ");
   }

   public static String join(float[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);

         for(int var4 = 0; var4 < var0.length; ++var4) {
            float var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(String.valueOf(var5));
         }

         return var3.toString();
      }
   }

   public static Minecraft getMinecraft() {
      return mc;
   }

   public static TextureManager getTextureManager() {
      return mc.getTextureManager();
   }

   public static IResourceManager getResourceManager() {
      return mc.getResourceManager();
   }

   public static InputStream getResourceStream(ResourceLocation var0) throws IOException {
      return getResourceStream(mc.getResourceManager(), var0);
   }

   public static InputStream getResourceStream(IResourceManager var0, ResourceLocation var1) throws IOException {
      IResource var2 = var0.getResource(var1);
      return var2 == null ? null : var2.getInputStream();
   }

   public static IResource getResource(ResourceLocation var0) throws IOException {
      return mc.getResourceManager().getResource(var0);
   }

   public static boolean hasResource(ResourceLocation var0) {
      if (var0 == null) {
         return false;
      } else {
         IResourcePack var1 = findResourcePack(var0);
         return var1 != null;
      }
   }

   public static boolean hasResource(IResourceManager var0, ResourceLocation var1) {
      try {
         IResource var2 = var0.getResource(var1);
         return var2 != null;
      } catch (IOException var3) {
         return false;
      }
   }

   public static IResourcePack[] getResourcePacks() {
      ResourcePackRepository var1 = mc.getResourcePackRepository();
      List var2 = var1.getRepositoryEntries();
      ArrayList var3 = new ArrayList();

      for(Object var5 : var2) {
         ResourcePackRepository$Entry var6 = (ResourcePackRepository$Entry)var5;
         var3.add(var6.getResourcePack());
      }

      if (var1.getResourcePackInstance() != null) {
         var3.add(var1.getResourcePackInstance());
      }

      IResourcePack[] var7 = (IResourcePack[])var3.toArray(new IResourcePack[var3.size()]);
      return var7;
   }

   public static String getResourcePackNames() {
      if (mc.getResourcePackRepository() == null) {
         return "";
      } else {
         IResourcePack[] var1 = getResourcePacks();
         if (var1.length <= 0) {
            return getDefaultResourcePack().getPackName();
         } else {
            String[] var2 = new String[var1.length];

            for(int var3 = 0; var3 < var1.length; ++var3) {
               var2[var3] = var1[var3].getPackName();
            }

            String var4 = join(var2);
            return var4;
         }
      }
   }

   public static DefaultResourcePack getDefaultResourcePack() {
      if (defaultResourcePack == null) {
         Minecraft var0 = Minecraft.getMinecraft();
         defaultResourcePack = (DefaultResourcePack)Reflector.getFieldValue(var0, Reflector.reflectorField_32);
         if (defaultResourcePack == null) {
            ResourcePackRepository var1 = var0.getResourcePackRepository();
            if (var1 != null) {
               defaultResourcePack = (DefaultResourcePack)var1.rprDefaultResourcePack;
            }
         }
      }

      return defaultResourcePack;
   }

   public static boolean isResourceFromDefaultPack(ResourceLocation var0) {
      IResourcePack var1 = findResourcePack(var0);
      return var1 == getDefaultResourcePack();
   }

   public static IResourcePack findResourcePack(ResourceLocation var0) {
      ResourcePackRepository var2 = mc.getResourcePackRepository();
      IResourcePack var3 = var2.getResourcePackInstance();
      if (var3 != null && var3.resourceExists(var0)) {
         return var3;
      } else {
         List var4 = var2.repositoryEntries;

         for(int var5 = var4.size() - 1; var5 >= 0; --var5) {
            ResourcePackRepository$Entry var6 = (ResourcePackRepository$Entry)var4.get(var5);
            IResourcePack var7 = var6.getResourcePack();
            if (var7.resourceExists(var0)) {
               return var7;
            }
         }

         if (getDefaultResourcePack().resourceExists(var0)) {
            return getDefaultResourcePack();
         } else {
            return null;
         }
      }
   }

   public static RenderGlobal getRenderGlobal() {
      return mc.renderGlobal;
   }

   public static boolean isBetterGrass() {
      return gameSettings.betterGrassMode != 3;
   }

   public static boolean isBetterGrassFancy() {
      return gameSettings.betterGrassMode == 2;
   }

   public static boolean isWeather() {
      return gameSettings.weather;
   }

   public static boolean isSky() {
      return gameSettings.sky;
   }

   public static boolean isSunMoon() {
      return gameSettings.sunMoon;
   }

   public static boolean isSunEnabled() {
      return !isSunMoon() ? false : !isShaders() || Shaders.isSun();
   }

   public static boolean isMoonEnabled() {
      return !isSunMoon() ? false : !isShaders() || Shaders.isMoon();
   }

   public static boolean isVignetteEnabled() {
      return isShaders() && !Shaders.isVignette() ? false : (gameSettings.vignette == 0 ? gameSettings.fancyGraphics : gameSettings.vignette == 2);
   }

   public static boolean isStars() {
      return gameSettings.stars;
   }

   public static void sleep(long var0) {
      try {
         Thread.sleep(var0);
      } catch (InterruptedException var3) {
         var3.printStackTrace();
      }

   }

   public static boolean isTimeDayOnly() {
      return gameSettings.timeMode == 1;
   }

   public static boolean isTimeDefault() {
      return gameSettings.timeMode == 0;
   }

   public static boolean isTimeNightOnly() {
      return gameSettings.timeMode == 2;
   }

   public static boolean isClearWater() {
      return gameSettings.clearWater;
   }

   public static int getAnisotropicFiltering() {
      return gameSettings.afLevel;
   }

   public static boolean isAnisotropicFiltering() {
      return getAnisotropicFiltering() > 1;
   }

   public static int getFsaaSamples() {
      return fsaaSamples;
   }

   public static boolean hasFsaa() {
      return getFsaaSamples() > 0;
   }

   public static boolean hasAntialiasing() {
      return getGameSettings().aaLevel > 0;
   }

   public static boolean isTextureFilteringEnhanced() {
      return getAnisotropicFiltering() > 1 ? true : getFsaaSamples() > 0;
   }

   public static boolean isInRange(int var0, int var1, int var2) {
      return var0 >= var1 && var0 <= var2;
   }

   public static boolean isInRange(float var0, float var1, float var2) {
      return var0 >= var1 && var0 <= var2;
   }

   public static boolean isDrippingWaterLava() {
      return gameSettings.x;
   }

   public static boolean isBetterSnow() {
      return gameSettings.betterSnow;
   }

   public static Dimension getFullscreenDimension() {
      if (desktopDisplayMode == null) {
         return null;
      } else if (gameSettings == null) {
         return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
      } else {
         String var0 = gameSettings.fullscreenMode;
         if (var0.equals("Default")) {
            return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
         } else {
            String[] var1 = tokenize(var0, " x");
            return var1.length < 2 ? new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight()) : new Dimension(parseInt(var1[0], -1), parseInt(var1[1], -1));
         }
      }
   }

   public static int parseInt(String var0, int var1) {
      try {
         if (var0 == null) {
            return var1;
         } else {
            var0 = var0.trim();
            return Integer.parseInt(var0);
         }
      } catch (NumberFormatException var3) {
         return var1;
      }
   }

   public static float parseFloat(String var0, float var1) {
      try {
         if (var0 == null) {
            return var1;
         } else {
            var0 = var0.trim();
            return Float.parseFloat(var0);
         }
      } catch (NumberFormatException var3) {
         return var1;
      }
   }

   public static boolean parseBoolean(String var0, boolean var1) {
      try {
         if (var0 == null) {
            return var1;
         } else {
            var0 = var0.trim();
            return Boolean.parseBoolean(var0);
         }
      } catch (NumberFormatException var3) {
         return var1;
      }
   }

   public static Boolean parseBoolean(String var0, Boolean var1) {
      try {
         if (var0 == null) {
            return var1;
         } else {
            var0 = var0.trim().toLowerCase();
            return var0.equals("true") ? Boolean.TRUE : (var0.equals("false") ? Boolean.FALSE : var1);
         }
      } catch (NumberFormatException var3) {
         return var1;
      }
   }

   public static String[] tokenize(String var0, String var1) {
      StringTokenizer var3 = new StringTokenizer(var0, var1);
      ArrayList var4 = new ArrayList();

      while(var3.hasMoreTokens()) {
         String var5 = var3.nextToken();
         var4.add(var5);
      }

      String[] var6 = (String[])var4.toArray(new String[var4.size()]);
      return var6;
   }

   public static DisplayMode getDesktopDisplayMode() {
      return desktopDisplayMode;
   }

   public static DisplayMode[] getDisplayModes() {
      if (z == null) {
         try {
            DisplayMode[] var0 = Display.getAvailableDisplayModes();
            Set var1 = collectDisplayDimensions(var0);
            ArrayList var2 = new ArrayList();

            for(Dimension var4 : client.util.DecompilerRuntime.<Dimension>asIterable(var1)) {
               DisplayMode[] var5 = filterDisplayModes(var0, var4);
               DisplayMode var6 = findDisplayMode(var5, desktopDisplayMode);
               if (var6 != null) {
                  var2.add(var6);
               }
            }

            DisplayMode[] var8 = (DisplayMode[])var2.toArray(new DisplayMode[var2.size()]);
            Arrays.sort(var8, new DisplayModeComparator());
            return var8;
         } catch (Exception var7) {
            var7.printStackTrace();
            z = new DisplayMode[]{desktopDisplayMode};
         }
      }

      return z;
   }

   public static DisplayMode getMaxDisplayMode() {
      DisplayMode[] var0 = getDisplayModes();
      if (var0 != null && var0.length >= 1) {
         DisplayMode var1 = var0[var0.length - 1];
         return desktopDisplayMode.getWidth() > var1.getWidth() ? desktopDisplayMode : (desktopDisplayMode.getWidth() == var1.getWidth() && desktopDisplayMode.getHeight() > var1.getHeight() ? desktopDisplayMode : var1);
      } else {
         return desktopDisplayMode;
      }
   }

   public static Set collectDisplayDimensions(DisplayMode[] var0) {
      HashSet var1 = new HashSet();

      for(int var2 = 0; var2 < var0.length; ++var2) {
         DisplayMode var3 = var0[var2];
         Dimension var4 = new Dimension(var3.getWidth(), var3.getHeight());
         var1.add(var4);
      }

      return var1;
   }

   public static DisplayMode[] filterDisplayModes(DisplayMode[] var0, Dimension var1) {
      ArrayList var2 = new ArrayList();

      for(int var3 = 0; var3 < var0.length; ++var3) {
         DisplayMode var4 = var0[var3];
         if ((double)var4.getWidth() == var1.getWidth() && (double)var4.getHeight() == var1.getHeight()) {
            var2.add(var4);
         }
      }

      DisplayMode[] var5 = (DisplayMode[])var2.toArray(new DisplayMode[var2.size()]);
      return var5;
   }

   public static DisplayMode findDisplayMode(DisplayMode[] var0, DisplayMode var1) {
      if (var1 != null) {
         for(int var2 = 0; var2 < var0.length; ++var2) {
            DisplayMode var3 = var0[var2];
            if (var3.getBitsPerPixel() == var1.getBitsPerPixel() && var3.getFrequency() == var1.getFrequency()) {
               return var3;
            }
         }
      }

      if (var0.length <= 0) {
         return null;
      } else {
         Arrays.sort(var0, new DisplayModeComparator());
         return var0[var0.length - 1];
      }
   }

   public static String[] getDisplayModeNames() {
      DisplayMode[] var1 = getDisplayModes();
      String[] var2 = new String[var1.length];

      for(int var3 = 0; var3 < var1.length; ++var3) {
         DisplayMode var4 = var1[var3];
         int var10000 = var4.getWidth();
         String var5 = var10000 + "x" + var4.getHeight();
         var2[var3] = var5;
      }

      return var2;
   }

   public static DisplayMode getDisplayMode(Dimension var0) throws LWJGLException {
      DisplayMode[] var2 = getDisplayModes();

      for(int var3 = 0; var3 < var2.length; ++var3) {
         DisplayMode var4 = var2[var3];
         if (var4.getWidth() == var0.width && var4.getHeight() == var0.height) {
            return var4;
         }
      }

      return desktopDisplayMode;
   }

   public static boolean isAnimatedTerrain() {
      return gameSettings.O4;
   }

   public static boolean isAnimatedTextures() {
      return gameSettings.animatedTextures;
   }

   public static boolean isSwampColors() {
      return gameSettings.swampColors;
   }

   public static boolean isRandomEntities() {
      return gameSettings.O8;
   }

   public static void checkGlError(String var0) {
      int var1 = GlStateManager.getError();
      if (var1 != 0 && OpenGlErrorSuppressor.matches(var1)) {
         String var2 = getGlErrorString(var1);
         String var3 = String.format("OpenGL error: %s (%s), at: %s", var1, var2, var0);
         error(var3);
         if (isShowGlErrors() && RateLimiter.tryAcquire("ShowGlError", g)) {
            String var4 = I18n.format("of.message.openglError", new Object[]{var1, var2});
            mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var4));
         }
      }

   }

   public static boolean isSmoothBiomes() {
      return gameSettings.smoothBiomes;
   }

   public static boolean isCustomColors() {
      return gameSettings.customColors;
   }

   public static boolean isCustomSky() {
      return gameSettings.customSky;
   }

   public static boolean isCustomFonts() {
      return gameSettings.customFonts;
   }

   public static boolean isShowCapes() {
      return gameSettings.r;
   }

   public static boolean isConnectedTextures() {
      return gameSettings.connectedTexturesMode != 3;
   }

   public static boolean isNaturalTextures() {
      return gameSettings.O5;
   }

   public static boolean isEmissiveTextures() {
      return gameSettings.emissiveTextures;
   }

   public static boolean S7() {
      return gameSettings.connectedTexturesMode == 2;
   }

   public static boolean isFastRender() {
      return gameSettings.fastRender;
   }

   public static boolean isTranslucentBlocksFancy() {
      return gameSettings.translucentBlocks == 0 ? gameSettings.fancyGraphics : gameSettings.translucentBlocks == 2;
   }

   public static boolean isShaders() {
      return Shaders.shaderPackLoaded;
   }

   public static String[] readLines(File var0) throws IOException {
      FileInputStream var1 = new FileInputStream(var0);
      return readLines((InputStream)var1);
   }

   public static String[] readLines(InputStream var0) throws IOException {
      ArrayList var1 = new ArrayList();
      InputStreamReader var2 = new InputStreamReader(var0, "ASCII");
      BufferedReader var3 = new BufferedReader(var2);

      while(true) {
         String var4 = var3.readLine();
         if (var4 == null) {
            String[] var5 = (String[])var1.toArray(new String[var1.size()]);
            return var5;
         }

         var1.add(var4);
      }
   }

   public static String readText(File var0) throws IOException {
      FileInputStream var1 = new FileInputStream(var0);
      return readText(var1, "ASCII");
   }

   public static String readText(InputStream var0) throws IOException {
      return readText(var0, "ASCII");
   }

   public static String readText(InputStream var0, String var1) throws IOException {
      InputStreamReader var2 = new InputStreamReader(var0, var1);
      BufferedReader var3 = new BufferedReader(var2);
      StringBuffer var4 = new StringBuffer();

      while(true) {
         String var5 = var3.readLine();
         if (var5 == null) {
            return var4.toString();
         }

         var4.append(var5);
         var4.append("\n");
      }
   }

   public static byte[] readAllBytes(InputStream var0) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      byte[] var2 = new byte[1024];

      while(true) {
         int var3 = var0.read(var2);
         if (var3 < 0) {
            var0.close();
            byte[] var4 = var1.toByteArray();
            return var4;
         }

         var1.write(var2, 0, var3);
      }
   }

   public static GameSettings getGameSettings() {
      return gameSettings;
   }

   public static String getNewVersion() {
      return newVersion;
   }

   public static void setNewVersion(String var0) {
      newVersion = var0;
   }

   public static int compareVersions(String var0, String var1) {
      String[] var2 = parseVersionParts(var0);
      String[] var3 = parseVersionParts(var1);
      String var4 = var2[0];
      String var5 = var3[0];
      if (!var4.equals(var5)) {
         return var4.compareTo(var5);
      } else {
         int var6 = parseInt(var2[1], -1);
         int var7 = parseInt(var3[1], -1);
         if (var6 != var7) {
            return var6 - var7;
         } else {
            String var8 = var2[2];
            String var9 = var3[2];
            if (!var8.equals(var9)) {
               if (var8.isEmpty()) {
                  return 1;
               }

               if (var9.isEmpty()) {
                  return -1;
               }
            }

            return var8.compareTo(var9);
         }
      }
   }

   public static String[] parseVersionParts(String var0) {
      if (var0 != null && var0.length() > 0) {
         Pattern var1 = Pattern.compile("([A-Z])([0-9]+)(.*)");
         Matcher var2 = var1.matcher(var0);
         if (!var2.matches()) {
            return new String[]{"", "", ""};
         } else {
            String var3 = nullToEmpty(var2.group(1));
            String var4 = nullToEmpty(var2.group(2));
            String var5 = nullToEmpty(var2.group(3));
            return new String[]{var3, var4, var5};
         }
      } else {
         return new String[]{"", "", ""};
      }
   }

   public static int hash(int var0) {
      var0 = var0 ^ 61 ^ var0 >> 16;
      var0 += var0 << 3;
      var0 ^= var0 >> 4;
      var0 *= 668265261;
      var0 ^= var0 >> 15;
      return var0;
   }

   public static int getBlockHash(BlockPos var0, int var1) {
      int var2 = hash(var1 + 37);
      var2 = hash(var2 + var0.getX());
      var2 = hash(var2 + var0.getZ());
      var2 = hash(var2 + var0.getY());
      return var2;
   }

   public static int getAvailableProcessors() {
      return r;
   }

   public static void updateAvailableProcessors() {
      r = Runtime.getRuntime().availableProcessors();
   }

   public static boolean isSingleProcessor() {
      return getAvailableProcessors() <= 1;
   }

   public static boolean S6() {
      return gameSettings.smoothWorld;
   }

   public static boolean isLazyChunkLoading() {
      return gameSettings.lazyChunkLoading;
   }

   public static boolean isDynamicFov() {
      return gameSettings.dynamicFov;
   }

   public static boolean isAlternateBlocks() {
      return gameSettings.alternateBlocks;
   }

   public static int getRenderDistance() {
      if (gameSettings == null) {
         return 10;
      } else {
         int var0 = gameSettings.renderDistanceChunks;
         return var0;
      }
   }

   public static boolean equals(Object var0, Object var1) {
      return var0 == var1 ? true : (var0 == null ? false : var0.equals(var1));
   }

   public static boolean contains(Object var0, Object[] var1) {
      if (var1 == null) {
         return false;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            Object var4 = var1[var3];
            if (equals(var0, var4)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean contains(int var0, int[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         if (var1[var3] == var0) {
            return true;
         }
      }

      return false;
   }

   public static boolean containsIdentity(Object var0, Object[] var1) {
      if (var1 == null) {
         return false;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            Object var4 = var1[var3];
            if (var0 == var4) {
               return true;
            }
         }

         return false;
      }
   }

   public static String nullToEmpty(String var0) {
      return var0 == null ? "" : var0;
   }

   public static void applyFsaa() {
      int var0 = getFsaaSamples();
      if (var0 > 0) {
         DisplayMode var1 = Display.getDisplayMode();
         info("FSAA Samples: " + var0);

         try {
            Display.destroy();
            Display.setDisplayMode(var1);
            Display.create((new PixelFormat()).withDepthBits(24).withSamples(var0));
            if (Util.getOSType() == Util$EnumOS.WINDOWS) {
               Display.setResizable(false);
               Display.setResizable(true);
            }
         } catch (LWJGLException var15) {
            warn("Error setting FSAA: " + var0 + "x");
            var15.printStackTrace();

            try {
               Display.setDisplayMode(var1);
               Display.create((new PixelFormat()).withDepthBits(24));
               if (Util.getOSType() == Util$EnumOS.WINDOWS) {
                  Display.setResizable(false);
                  Display.setResizable(true);
               }
            } catch (LWJGLException var14) {
               var14.printStackTrace();

               try {
                  Display.setDisplayMode(var1);
                  Display.create();
                  if (Util.getOSType() == Util$EnumOS.WINDOWS) {
                     Display.setResizable(false);
                     Display.setResizable(true);
                  }
               } catch (LWJGLException var13) {
                  var13.printStackTrace();
               }
            }
         }

         if (!Minecraft.isRunningOnMac && getDefaultResourcePack() != null) {
            InputStream var2 = null;
            InputStream var3 = null;

            try {
               var2 = getDefaultResourcePack().getInputStreamAssets(new ResourceLocation("icons/icon_16x16.png"));
               var3 = getDefaultResourcePack().getInputStreamAssets(new ResourceLocation("icons/icon_32x32.png"));
               if (var2 != null && var3 != null) {
                  Display.setIcon(new ByteBuffer[]{loadIconBuffer(var2), loadIconBuffer(var3)});
               }
            } catch (IOException var11) {
               warn("Error setting window icon: " + var11.getClass().getName() + ": " + var11.getMessage());
            } finally {
               IOUtils.closeQuietly(var2);
               IOUtils.closeQuietly(var3);
            }
         }
      }

   }

   public static ByteBuffer loadIconBuffer(InputStream var0) throws IOException {
      BufferedImage var2 = ImageIO.read(var0);
      int[] var3 = var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), (int[])null, 0, var2.getWidth());
      ByteBuffer var4 = ByteBuffer.allocate(4 * var3.length);

      for(int var8 : var3) {
         var4.putInt(var8 << 8 | var8 >> 24 & 255);
      }

      var4.flip();
      return var4;
   }

   public static void updateFullscreen() {
      try {
         if (mc.isFullScreen()) {
            if (y) {
               return;
            }

            y = true;
            isWindowedActive = false;
            DisplayMode var1 = Display.getDisplayMode();
            Dimension var2 = getFullscreenDimension();
            if (var2 == null) {
               return;
            }

            if (var1.getWidth() == var2.width && var1.getHeight() == var2.height) {
               return;
            }

            DisplayMode var3 = getDisplayMode(var2);
            if (var3 == null) {
               return;
            }

            Display.setDisplayMode(var3);
            mc.displayWidth = Display.getDisplayMode().getWidth();
            mc.displayHeight = Display.getDisplayMode().getHeight();
            if (mc.displayWidth <= 0) {
               mc.displayWidth = 1;
            }

            if (mc.displayHeight <= 0) {
               mc.displayHeight = 1;
            }

            if (mc.currentScreen != null) {
               ScaledResolution var4 = new ScaledResolution(mc);
               int var5 = var4.getScaledWidth();
               int var6 = var4.getScaledHeight();
               mc.currentScreen.setWorldAndResolution(mc, var5, var6);
            }

            resizeFramebuffer();
            Display.setFullscreen(true);
            mc.gameSettings.updateVSync();
            GlStateManager.enableTexture2D();
         } else {
            if (isWindowedActive) {
               return;
            }

            isWindowedActive = true;
            y = false;
            mc.gameSettings.updateVSync();
            Display.update();
            GlStateManager.enableTexture2D();
            if (Util.getOSType() == Util$EnumOS.WINDOWS) {
               Display.setResizable(false);
               Display.setResizable(true);
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
         gameSettings.fullscreenMode = "Default";
         gameSettings.saveOfOptions();
      }

   }

   public static void resizeFramebuffer() {
      mc.getFramebuffer().createBindFramebuffer(mc.displayWidth, mc.displayHeight);
      if (mc.entityRenderer != null) {
         mc.entityRenderer.updateShaderGroupSize(mc.displayWidth, mc.displayHeight);
      }

      mc.loadingScreen = new LoadingScreenRenderer(mc);
   }

   public static Object[] append(Object[] var0, Object var1) {
      if (var0 == null) {
         throw new NullPointerException("The given array is NULL");
      } else {
         int var2 = var0.length;
         int var3 = var2 + 1;
         Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);         System.arraycopy(var0, 0, var4, 0, var2);
         var4[var2] = var1;
         return var4;
      }
   }

   public static Object[] insert(Object[] var0, Object var1, int var2) {
      ArrayList var3 = new ArrayList(Arrays.asList(var0));
      var3.add(var2, var1);
      Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3.size());      return var3.toArray(var4);
   }

   public static Object[] concat(Object[] var0, Object[] var1) {
      if (var0 == null) {
         throw new NullPointerException("The given array is NULL");
      } else if (var1.length == 0) {
         return var0;
      } else {
         int var2 = var0.length;
         int var3 = var2 + var1.length;
         Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);         System.arraycopy(var0, 0, var4, 0, var2);
         System.arraycopy(var1, 0, var4, var2, var1.length);
         return var4;
      }
   }

   public static Object[] remove(Object[] var0, Object var1) {
      ArrayList var2 = new ArrayList(Arrays.asList(var0));
      var2.remove(var1);
      Object[] var3 = toArray(var2, var0.getClass().getComponentType());
      return var3;
   }

   public static Object[] toArray(Collection var0, Class var1) {
      if (var0 == null) {
         return null;
      } else if (var1 == null) {
         return null;
      } else if (var1.isPrimitive()) {
         throw new IllegalArgumentException("Can not make arrays with primitive elements (int, double), element class: " + String.valueOf(var1));
      } else {
         Object[] var2 = (Object[])Array.newInstance(var1, var0.size());         return var0.toArray(var2);
      }
   }

   public static boolean isCustomItems() {
      return gameSettings.customItems;
   }

   public static void drawDebugInfo() {
      int var1 = Minecraft.getDebugFPS();
      String var2 = parseGpuName(mc.debug);
      int var3 = mc.renderGlobal.getRenderedChunkCount();
      int var4 = mc.renderGlobal.getRenderedEntityCount();
      int var5 = mc.renderGlobal.getRenderedTileEntityCount();
      int var11 = getMaxFps();
      String var6 = var1 + "/" + var11 + " fps, C: " + var3 + ", E: " + var4 + "+" + var5 + ", U: " + var2;
      mc.fontRendererObj.drawStringWithShadow(var6, 2.0F, 2.0F, -2039584);
   }

   public static int getMaxFps() {
      if (mc.debug == lastDebugText) {
         return cachedMaxFps;
      } else {
         lastDebugText = mc.debug;
         FrameTimer var1 = mc.getFrameTimer();
         long[] var2 = var1.getFrames();
         int var3 = var1.getIndex();
         int var4 = var1.getLastIndex();
         if (var3 == var4) {
            return cachedMaxFps;
         } else {
            int var5 = Minecraft.getDebugFPS();
            if (var5 <= 0) {
               var5 = 1;
            }

            long var6 = (long)((double)1.0F / (double)var5 * (double)1.0E9F);
            long var8 = var6;
            long var10 = 0L;

            for(int var12 = MathHelper.normalizeAngle(var3 - 1, var2.length); var12 != var4 && (double)var10 < (double)1.0E9F; var12 = MathHelper.normalizeAngle(var12 - 1, var2.length)) {
               long var13 = var2[var12];
               if (var13 > var8) {
                  var8 = var13;
               }

               var10 += var13;
            }

            double var15 = (double)var8 / (double)1.0E9F;
            cachedMaxFps = (int)((double)1.0F / var15);
            return cachedMaxFps;
         }
      }
   }

   public static String parseGpuName(String var0) {
      int var1 = var0.indexOf(40);
      if (var1 < 0) {
         return "";
      } else {
         int var2 = var0.indexOf(32, var1);
         return var2 < 0 ? "" : var0.substring(var1 + 1, var2);
      }
   }

   public static int getOsBitness() {
      String var0 = System.getenv("ProgramFiles(X86)");
      return var0 != null ? 64 : 32;
   }

   public static int getJavaBitness() {
      String[] var1 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for(int var2 = 0; var2 < var1.length; ++var2) {
         String var3 = var1[var2];
         String var4 = System.getProperty(var3);
         if (var4 != null && var4.contains("64")) {
            return 64;
         }
      }

      return 32;
   }

   public static boolean isJava64BitWarning() {
      return java64BitWarning;
   }

   public static void setJava64BitWarning(boolean var0) {
      java64BitWarning = var0;
   }

   public static boolean isUnusedFalse() {
      return false;
   }

   public static void showMessageScreen(String var0, String var1) {
      GuiMessageScreen var2 = new GuiMessageScreen(mc.currentScreen, var0, var1);
      mc.displayGuiScreen(var2);
   }

   public static int[] append(int[] var0, int var1) {
      return concat(var0, new int[]{var1});
   }

   public static int[] concat(int[] var0, int[] var1) {
      if (var0 != null && var1 != null) {
         int var3 = var0.length;
         int var4 = var3 + var1.length;
         int[] var5 = new int[var4];
         System.arraycopy(var0, 0, var5, 0, var3);

         for(int var6 = 0; var6 < var1.length; ++var6) {
            var5[var6 + var3] = var1[var6];
         }

         return var5;
      } else {
         throw new NullPointerException("The given array is NULL");
      }
   }

   public static DynamicTexture loadTitleLogo(DynamicTexture var0) {
      try {
         ResourceLocation var1 = new ResourceLocation("textures/gui/title/mojang.png");
         InputStream var2 = getResourceStream(var1);
         if (var2 == null) {
            return var0;
         } else {
            BufferedImage var3 = ImageIO.read(var2);
            if (var3 == null) {
               return var0;
            } else {
               DynamicTexture var4 = new DynamicTexture(var3);
               return var4;
            }
         }
      } catch (Exception var5) {
         String var10000 = var5.getClass().getName();
         warn(var10000 + ": " + var5.getMessage());
         return var0;
      }
   }

   public static void writeText(File var0, String var1) throws IOException {
      FileOutputStream var2 = new FileOutputStream(var0);
      byte[] var3 = var1.getBytes("ASCII");
      var2.write(var3);
      var2.close();
   }

   public static TextureMap getTextureMapBlocks() {
      return getMinecraft().getTextureMapBlocks();
   }

   public static boolean isDynamicLights() {
      return gameSettings.y != 3;
   }

   public static boolean isDynamicLightsFast() {
      return gameSettings.y == 1;
   }

   public static boolean isDynamicLightsActive() {
      return !isDynamicLights() ? false : (isShaders() ? Shaders.isDynamicHandLight() : true);
   }

   public static boolean isCustomEntityModels() {
      return gameSettings.customEntityModels;
   }

   public static boolean isCustomGuis() {
      return gameSettings.customGuis;
   }

   public static int getScreenshotSize() {
      return gameSettings.screenshotSize;
   }

   public static int[] toIntArray(Integer[] var0) {
      if (var0 == null) {
         return null;
      } else if (var0.length == 0) {
         return new int[0];
      } else {
         int[] var2 = new int[var0.length];

         for(int var3 = 0; var3 < var2.length; ++var3) {
            var2[var3] = var0[var3];
         }

         return var2;
      }
   }

   public static boolean isRenderRegions() {
      return gameSettings.renderRegions;
   }

   public static boolean isVboEnabled() {
      return OpenGlHelper.useVbo();
   }

   public static boolean isSmoothFps() {
      return gameSettings.smoothFps;
   }

   public static boolean openLink(URI var0) {
      try {
         Desktop.getDesktop().browse(var0);
         return true;
      } catch (Exception var2) {
         warn("Error opening link: " + String.valueOf(var0));
         String var10000 = var2.getClass().getName();
         warn(var10000 + ": " + var2.getMessage());
         return false;
      }
   }

   public static boolean isShowGlErrors() {
      return gameSettings.O6;
   }

   public static String join(boolean[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);

         for(int var4 = 0; var4 < var0.length; ++var4) {
            boolean var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(String.valueOf(var5));
         }

         return var3.toString();
      }
   }

   public static boolean isSingleplayer() {
      return mc.getIntegratedServer() == null ? false : mc.isIntegratedServerRunning();
   }

   public static IntBuffer createIntBuffer(int var0) {
      return GLAllocation.createDirectByteBuffer(var0 << 2).asIntBuffer();
   }

   public static String getGlErrorString(int var0) {
      switch (var0) {
         case 0 -> {
            return "No error";
         }
         case 1280 -> {
            return "Invalid enum";
         }
         case 1281 -> {
            return "Invalid value";
         }
         case 1282 -> {
            return "Invalid operation";
         }
         case 1283 -> {
            return "Stack overflow";
         }
         case 1284 -> {
            return "Stack underflow";
         }
         case 1285 -> {
            return "Out of memory";
         }
         case 1286 -> {
            return "Invalid framebuffer operation";
         }
         default -> {
            return "Unknown";
         }
      }
   }

   public static boolean isTrue(Boolean var0) {
      return var0 != null && var0;
   }

   public static boolean isShadersGeometryWorkaround() {
      return !isShaders() ? false : !Shaders.canRenderQuads();
   }

   public static void checkNotNull(Object var0, String var1) throws NullPointerException {
      if (var0 == null) {
         throw new NullPointerException(var1);
      }
   }
}
