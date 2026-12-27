package net.minecraft.profiler;

import client.gui.component.FrameTimeGraph;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.src.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler {
   public static final Logger logger = LogManager.getLogger();
   public final List sectionList = Lists.newArrayList();
   public final List timestampList = Lists.newArrayList();
   public boolean profilingEnabled;
   public String profilingSection = "";
   public final Map profilingMap = Maps.newHashMap();
   public boolean e = true;
   public boolean S;
   public static final String G = "scheduledExecutables";
   public static final String M = "tick";
   public static final String j = "preRenderErrors";
   public static final String o = "render";
   public static final String s = "display";
   public static final int A = "scheduledExecutables".hashCode();
   public static final int Q = "tick".hashCode();
   public static final int r = "preRenderErrors".hashCode();
   public static final int X = "render".hashCode();
   public static final int m = "display".hashCode();

   public Profiler() {
      this.S = this.e;
   }

   public void clearProfiling() {
      this.profilingMap.clear();
      this.profilingSection = "";
      this.sectionList.clear();
      this.S = this.e;
   }

   public void startSection(String var1) {
      if (FrameTimeGraph.isActive()) {
         int var3 = var1.hashCode();
         if (var3 == A && var1.equals("scheduledExecutables")) {
            FrameTimeGraph.profilerTimer_2.start();
         } else if (var3 == Q && var1.equals("tick") && Config.isMainThread()) {
            FrameTimeGraph.profilerTimer_2.stop();
            FrameTimeGraph.profilerTimer.start();
         } else if (var3 == r && var1.equals("preRenderErrors")) {
            FrameTimeGraph.profilerTimer.stop();
         }
      }

      if (Config.isFastRender()) {
         int var4 = var1.hashCode();
         if (var4 == X && var1.equals("render")) {
            GlStateManager.clearEnabled = false;
         } else if (var4 == m && var1.equals("display")) {
            GlStateManager.clearEnabled = true;
         }
      }

      if (this.S && this.profilingEnabled) {
         if (this.profilingSection.length() > 0) {
            this.profilingSection = this.profilingSection + ".";
         }

         this.profilingSection = this.profilingSection + var1;
         this.sectionList.add(this.profilingSection);
         this.timestampList.add(System.nanoTime());
      }

   }

   public void endSection() {
      if (this.S && this.profilingEnabled) {
         long var2 = System.nanoTime();
         long var4 = (Long)this.timestampList.remove(this.timestampList.size() - 1);
         this.sectionList.remove(this.sectionList.size() - 1);
         long var6 = var2 - var4;
         if (this.profilingMap.containsKey(this.profilingSection)) {
            this.profilingMap.put(this.profilingSection, (Long)this.profilingMap.get(this.profilingSection) + var6);
         } else {
            this.profilingMap.put(this.profilingSection, var6);
         }

         if (var6 > 100000000L) {
            double var8 = (double)var6 / (double)1000000.0F;
            String var10 = this.profilingSection;
            logger.warn("Something's taking too long! '" + var10 + "' took aprox " + var8 + " ms");
         }

         this.profilingSection = !this.sectionList.isEmpty() ? (String)this.sectionList.get(this.sectionList.size() - 1) : "";
      }

   }

   public List getProfilingData(String var1) {
      if (!this.profilingEnabled) {
         return null;
      } else {
         long var3 = this.profilingMap.containsKey("root") ? (Long)this.profilingMap.get("root") : 0L;
         long var5 = this.profilingMap.containsKey(var1) ? (Long)this.profilingMap.get(var1) : -1L;
         ArrayList var7 = Lists.newArrayList();
         if (var1.length() > 0) {
            var1 = var1 + ".";
         }

         long var8 = 0L;

         for(String var11 : client.util.DecompilerRuntime.<String>asIterable(this.profilingMap.keySet())) {
            if (var11.length() > var1.length() && var11.startsWith(var1) && var11.indexOf(".", var1.length() + 1) < 0) {
               var8 += (Long)this.profilingMap.get(var11);
            }
         }

         float var20 = (float)var8;
         if (var8 < var5) {
            var8 = var5;
         }

         if (var3 < var8) {
            var3 = var8;
         }

         for(String var12 : client.util.DecompilerRuntime.<String>asIterable(this.profilingMap.keySet())) {
            if (var12.length() > var1.length() && var12.startsWith(var1) && var12.indexOf(".", var1.length() + 1) < 0) {
               long var13 = (Long)this.profilingMap.get(var12);
               double var15 = (double)var13 * (double)100.0F / (double)var8;
               double var17 = (double)var13 * (double)100.0F / (double)var3;
               String var19 = var12.substring(var1.length());
               var7.add(new Profiler$Result(var19, var15, var17));
            }
         }

         for(String var23 : client.util.DecompilerRuntime.<String>asIterable(this.profilingMap.keySet())) {
            this.profilingMap.put(var23, (Long)this.profilingMap.get(var23) * 950L / 1000L);
         }

         if ((float)var8 > var20) {
            var7.add(new Profiler$Result("unspecified", (double)((float)var8 - var20) * (double)100.0F / (double)var8, (double)((float)var8 - var20) * (double)100.0F / (double)var3));
         }

         Collections.sort(var7);
         var7.add(0, new Profiler$Result(var1, (double)100.0F, (double)var8 * (double)100.0F / (double)var3));
         return var7;
      }
   }

   public void endStartSection(String var1) {
      if (this.S) {
         this.endSection();
         this.startSection(var1);
      }

   }

   public String getNameOfLastSection() {
      return this.sectionList.size() == 0 ? "[UNKNOWN]" : (String)this.sectionList.get(this.sectionList.size() - 1);
   }

   public void X(Class var1) {
      if (this.profilingEnabled) {
         this.startSection(var1.getSimpleName());
      }

   }
}
