package client.gui.component;

import client.minecraft.ProfilerTimer;
import client.util.MemoryMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.profiler.Profiler;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public class FrameTimeGraph {
   public static Minecraft mc;
   public static GameSettings gameSettings;
   public static Profiler profiler;
   public static boolean isActive = false;
   public static ProfilerTimer profilerTimer = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_2 = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_3 = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_4 = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_5 = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_6 = new ProfilerTimer();
   public static ProfilerTimer profilerTimer_7 = new ProfilerTimer();
   public static final long[] timeArray = new long[512];
   public static final long[] timeArray_2 = new long[512];
   public static final long[] timeArray_3 = new long[512];
   public static final long[] timeArray_4 = new long[512];
   public static final long[] timeArray_5 = new long[512];
   public static final long[] timeArray_6 = new long[512];
   public static final long[] timeArray_7 = new long[512];
   public static final long[] timeArray_8 = new long[512];
   public static final boolean[] flagArray = new boolean[512];
   public static int sampleIndex = 0;
   public static long lastSampleTime = -1L;
   public static long lastRenderTime = 0L;

   public static void update() {
      if (mc == null) {
         mc = Minecraft.getMinecraft();
         gameSettings = mc.gameSettings;
         profiler = mc.mcProfiler;
      }

      if (gameSettings.showDebugInfo && (gameSettings.lagometer || gameSettings.showLagometer)) {
         isActive = true;
         long var1 = System.nanoTime();
         if (lastSampleTime == -1L) {
            lastSampleTime = var1;
         } else {
            int var3 = sampleIndex & timeArray.length - 1;
            ++sampleIndex;
            boolean var4 = MemoryMonitor.isGcDetected();
            timeArray[var3] = var1 - lastSampleTime - lastRenderTime;
            timeArray_2[var3] = profilerTimer.elapsedTime;
            timeArray_3[var3] = profilerTimer_2.elapsedTime;
            timeArray_4[var3] = profilerTimer_3.elapsedTime;
            timeArray_5[var3] = profilerTimer_4.elapsedTime;
            timeArray_6[var3] = profilerTimer_5.elapsedTime;
            timeArray_7[var3] = profilerTimer_6.elapsedTime;
            timeArray_8[var3] = profilerTimer_7.elapsedTime;
            flagArray[var3] = var4;
            profilerTimer.reset();
            profilerTimer_2.reset();
            profilerTimer_5.reset();
            profilerTimer_4.reset();
            profilerTimer_3.reset();
            profilerTimer_6.reset();
            profilerTimer_7.reset();
            lastSampleTime = System.nanoTime();
         }
      } else {
         isActive = false;
         lastSampleTime = -1L;
      }

   }

   public static void render(ScaledResolution var0) {
      if (gameSettings != null && (gameSettings.lagometer || gameSettings.showLagometer)) {
         long var2 = System.nanoTime();
         GlStateManager.clear(256);
         GlStateManager.matrixMode(5889);
         GlStateManager.pushMatrix();
         GlStateManager.enableColorMaterial();
         GlStateManager.loadIdentity();
         GlStateManager.ortho((double)0.0F, (double)mc.displayWidth, (double)mc.displayHeight, (double)0.0F, (double)1000.0F, (double)3000.0F);
         GlStateManager.matrixMode(5888);
         GlStateManager.pushMatrix();
         GlStateManager.loadIdentity();
         GlStateManager.translate(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GlStateManager.disableTexture2D();
         Tessellator var4 = Tessellator.getInstance();
         WorldRenderer var5 = var4.getWorldRenderer();
         var5.begin(1, DefaultVertexFormats.POSITION_COLOR);
         int var6 = 0;
         if (var6 < timeArray.length) {
            int var7 = (var6 - sampleIndex & timeArray.length - 1) * 100 / timeArray.length;
            var7 += 155;
            float var8 = (float)mc.displayHeight;
            long var9 = 0L;
            if (flagArray[var6]) {
               drawVerticalBar(var6, timeArray[var6], var7, var7 / 2, 0, var8, var5);
            }

            drawVerticalBar(var6, timeArray[var6], var7, var7, var7, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_8[var6], var7 / 2, var7 / 2, var7 / 2, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_7[var6], 0, var7, 0, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_6[var6], var7, var7, 0, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_5[var6], var7, 0, 0, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_4[var6], var7, 0, var7, var8, var5);
            var8 -= (float)drawVerticalBar(var6, timeArray_3[var6], 0, 0, var7, var8, var5);
            float var10000 = var8 - (float)drawVerticalBar(var6, timeArray_2[var6], 0, var7, var7, var8, var5);
            ++var6;
         }

         drawHorizontalBar(0, timeArray.length, 33333333L, 196, 196, 196, (float)mc.displayHeight, var5);
         drawHorizontalBar(0, timeArray.length, 16666666L, 196, 196, 196, (float)mc.displayHeight, var5);
         var4.draw();
         GlStateManager.enableTexture2D();
         var6 = mc.displayHeight - 80;
         int var19 = mc.displayHeight - 160;
         mc.fontRendererObj.drawStringWithShadow("30", 2.0F, (float)(var19 + 1), -8947849);
         mc.fontRendererObj.drawStringWithShadow("30", 1.0F, (float)var19, -3881788);
         mc.fontRendererObj.drawStringWithShadow("60", 2.0F, (float)(var6 + 1), -8947849);
         mc.fontRendererObj.drawStringWithShadow("60", 1.0F, (float)var6, -3881788);
         GlStateManager.matrixMode(5889);
         GlStateManager.popMatrix();
         GlStateManager.matrixMode(5888);
         GlStateManager.popMatrix();
         GlStateManager.enableTexture2D();
         float var26 = 1.0F - (float)((double)(System.currentTimeMillis() - MemoryMonitor.getTime()) / (double)1000.0F);
         var26 = Config.clamp(var26, 0.0F, 1.0F);
         int var28 = (int)(170.0F + var26 * 85.0F);
         int var10 = (int)(100.0F + var26 * 55.0F);
         int var11 = (int)(10.0F + var26 * 10.0F);
         int var12 = var28 << 16 | var10 << 8 | var11;
         int var13 = 512 / var0.getScaleFactor() + 2;
         int var14 = mc.displayHeight / var0.getScaleFactor() - 8;
         GuiIngame var15 = mc.ingameGUI;
         GuiIngame.H((float)(var13 - 1), (float)(var14 - 1), (float)(var13 + 50), (float)(var14 + 10), -1605349296);
         mc.fontRendererObj.drawStringWithShadow(" " + MemoryMonitor.getMemoryRateMb() + " MB/s", (float)var13, (float)var14, var12);
         lastRenderTime = System.nanoTime() - var2;
      }

   }

   public static long drawVerticalBar(int var0, long var1, int var3, int var4, int var5, float var6, WorldRenderer var7) {
      long var8 = var1 / 200000L;
      if (var8 < 3L) {
         return 0L;
      } else {
         var7.pos((double)((float)var0 + 0.5F), (double)(var6 - (float)var8 + 0.5F), (double)0.0F).color(var3, var4, var5, 255).w();
         var7.pos((double)((float)var0 + 0.5F), (double)(var6 + 0.5F), (double)0.0F).color(var3, var4, var5, 255).w();
         return var8;
      }
   }

   public static long drawHorizontalBar(int var0, int var1, long var2, int var4, int var5, int var6, float var7, WorldRenderer var8) {
      long var9 = var2 / 200000L;
      if (var9 < 3L) {
         return 0L;
      } else {
         var8.pos((double)((float)var0 + 0.5F), (double)(var7 - (float)var9 + 0.5F), (double)0.0F).color(var4, var5, var6, 255).w();
         var8.pos((double)((float)var1 + 0.5F), (double)(var7 - (float)var9 + 0.5F), (double)0.0F).color(var4, var5, var6, 255).w();
         return var9;
      }
   }

   public static boolean isActive() {
      return isActive;
   }
}
