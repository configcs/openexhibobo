package client.minecraft.optifine;

import client.minecraft.Shaders;
import client.misc.NoOpErrorHandler;
import client.network.HttpRequestThread;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;

public class CrashReportWriter {
   public static final long REPORT_DELAY_MS = 1000L;

   public static void sendCrashReport(CrashReport var0, CrashReportCategory var1) {
      try {
         Throwable var2 = var0.getCrashCause();
         if (var2 == null) {
            return;
         }

         if (var2.getClass().getName().contains(".fml.client.SplashProgress")) {
            return;
         }

         if (var2.getClass() == Throwable.class) {
            return;
         }

         processCrashReportCategory(var1);
         GameSettings var3 = Config.getGameSettings();
         if (var3 == null) {
            return;
         }

         if (!var3.snooperEnabled) {
            return;
         }

         String var4 = "http://optifine.net/crashReport";
         String var5 = getStringForCrashReport(var0);
         byte[] var6 = var5.getBytes(StandardCharsets.US_ASCII);
         NoOpErrorHandler var7 = new NoOpErrorHandler();
         HashMap var8 = new HashMap();
         var8.put("OF-Version", Config.getVersion());
         var8.put("OF-Summary", getStringForCrashReport_2(var0));
         HttpRequestThread var9 = new HttpRequestThread(var4, var8, var6, var7);
         var9.setPriority(10);
         var9.start();
         Thread.sleep(REPORT_DELAY_MS);
      } catch (Exception var10) {
         String var10000 = var10.getClass().getName();
         Config.info(var10000 + ": " + var10.getMessage());
      }

   }

   public static String getStringForCrashReport(CrashReport var0) {
      String var10000 = Config.getVersion();
      String var10001 = getStringForCrashReport_2(var0);
      String var2 = var0.getCompleteReport();
      String var3 = var10001;
      String var4 = var10000;
      String var1 = "OptiFineVersion: " + var4 + "\nSummary: " + var3 + "\n\n" + var2 + "\n";
      return var1;
   }

   public static String getStringForCrashReport_2(CrashReport var0) {
      Throwable var1 = var0.getCrashCause();
      if (var1 == null) {
         return "Unknown";
      } else {
         StackTraceElement[] var2 = var1.getStackTrace();
         String var3 = "unknown";
         if (var2.length > 0) {
            var3 = var2[0].toString().trim();
         }

         String var10000 = var1.getClass().getName();
         String var10001 = var1.getMessage();
         String var6 = var0.getDescription();
         String var7 = var10001;
         String var4 = var10000 + ": " + var7 + " (" + var6 + ") [" + var3 + "]";
         return var4;
      }
   }

   public static void processCrashReportCategory(CrashReportCategory var0) {
      var0.addCrashSection("OptiFine Version", Config.getVersion());
      var0.addCrashSection("OptiFine Build", Config.getBuild());
      if (Config.getGameSettings() != null) {
         var0.addCrashSection("Render Distance Chunks", "" + Config.getRenderDistance());
         var0.addCrashSection("Mipmaps", "" + Config.getMipmapLevels());
         var0.addCrashSection("Anisotropic Filtering", "" + Config.getAnisotropicFiltering());
         var0.addCrashSection("Antialiasing", "" + Config.getFsaaSamples());
         var0.addCrashSection("Multitexture", "" + Config.isTextureFilteringEnhanced());
      }

      var0.addCrashSection("Shaders", Shaders.getShaderPackName());
      var0.addCrashSection("OpenGlVersion", Config.glVersionString);
      var0.addCrashSection("OpenGlRenderer", Config.glRendererString);
      var0.addCrashSection("OpenGlVendor", Config.glVendorString);
      var0.addCrashSection("CpuCount", "" + Config.getAvailableProcessors());
   }
}
