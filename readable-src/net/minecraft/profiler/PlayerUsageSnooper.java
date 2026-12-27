package net.minecraft.profiler;

import com.google.common.collect.Maps;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;

public class PlayerUsageSnooper {
   public final Map snooperStats = Maps.newHashMap();
   public final Map clientStats = Maps.newHashMap();
   public final String uniqueID = UUID.randomUUID().toString();
   public final URL serverUrl;
   public final IPlayerUsage playerStatsCollector;
   public final Timer threadTrigger = new Timer("Snooper Timer", true);
   public final Object syncLock = new Object();
   public final long minecraftStartTimeMilis;
   public boolean isRunning;
   public int selfCounter;
   public static final long d = 900000L;

   public PlayerUsageSnooper(String var1, IPlayerUsage var2, long var3) {
      try {
         this.serverUrl = new URL("http://snoop.minecraft.net/" + var1 + "?version=2");
      } catch (MalformedURLException var7) {
         throw new IllegalArgumentException();
      }

      this.playerStatsCollector = var2;
      this.minecraftStartTimeMilis = var3;
   }

   public void startSnooper() {
      if (!this.isRunning) {
         this.isRunning = true;
         this.addOSData();
         this.threadTrigger.schedule(new PlayerUsageSnooper$1(this), 0L, d);
      }

   }

   public void addOSData() {
      this.addJvmArgsToSnooper();
      this.addClientStat("snooper_token", this.uniqueID);
      this.addStatToSnooper("snooper_token", this.uniqueID);
      this.addStatToSnooper("os_name", System.getProperty("os.name"));
      this.addStatToSnooper("os_version", System.getProperty("os.version"));
      this.addStatToSnooper("os_architecture", System.getProperty("os.arch"));
      this.addStatToSnooper("java_version", System.getProperty("java.version"));
      this.addClientStat("version", "1.8.9");
      this.playerStatsCollector.addServerTypeToSnooper(this);
   }

   public void addJvmArgsToSnooper() {
      RuntimeMXBean var2 = ManagementFactory.getRuntimeMXBean();
      List var3 = var2.getInputArguments();
      int var4 = 0;

      for(String var6 : client.util.DecompilerRuntime.<String>asIterable(var3)) {
         if (var6.startsWith("-X")) {
            this.addClientStat("jvm_arg[" + var4++ + "]", var6);
         }
      }

      this.addClientStat("jvm_args", var4);
   }

   public void addMemoryStatsToSnooper() {
      this.addStatToSnooper("memory_total", Runtime.getRuntime().totalMemory());
      this.addStatToSnooper("memory_max", Runtime.getRuntime().maxMemory());
      this.addStatToSnooper("memory_free", Runtime.getRuntime().freeMemory());
      this.addStatToSnooper("cpu_cores", Runtime.getRuntime().availableProcessors());
      this.playerStatsCollector.addServerStatsToSnooper(this);
   }

   public void addClientStat(String var1, Object var2) {
      synchronized(this.syncLock) {
         this.clientStats.put(var1, var2);
      }
   }

   public void addStatToSnooper(String var1, Object var2) {
      synchronized(this.syncLock) {
         this.snooperStats.put(var1, var2);
      }
   }

   public Map getCurrentStats() {
      LinkedHashMap var2 = Maps.newLinkedHashMap();
      synchronized(this.syncLock) {
         this.addMemoryStatsToSnooper();

         for(Map.Entry var5 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.snooperStats.entrySet())) {
            var2.put((String)var5.getKey(), var5.getValue().toString());
         }

         for(Map.Entry var9 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.clientStats.entrySet())) {
            var2.put((String)var9.getKey(), var9.getValue().toString());
         }

         return var2;
      }
   }

   public boolean isSnooperRunning() {
      return this.isRunning;
   }

   public void stopSnooper() {
      this.threadTrigger.cancel();
   }

   public String getUniqueID() {
      return this.uniqueID;
   }

   public long getMinecraftStartTimeMillis() {
      return this.minecraftStartTimeMilis;
   }
}
