package exhibition.util.security.hwid;

import client.security.ComputerSystemIdentifier;
import client.security.DisplayIdentifiers;
import client.security.GpuIdentifier;
import client.security.HardwareIdentifier;
import client.security.Identifier;
import client.security.OperatingSystemInfo;
import client.security.hwid.DiskInfo;
import client.security.hwid.FirmwareInfo;
import client.security.hwid.GraphicsCardInfo;
import client.util.security.hwid.BaseboardInfo;
import client.util.security.hwid.DiskStoreInfo;
import client.util.security.hwid.NetworkAdapterInfo;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.util.Date;
import oshi.SystemInfo;
import oshi.hardware.Baseboard;
import oshi.hardware.CentralProcessor;
import oshi.hardware.ComputerSystem;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.OperatingSystem;

public class HardwareIdentification implements HardwareIdentifier {
   public final OperatingSystemInfo operatingSystemInfo;
   public final String processorName;
   public final ComputerSystemIdentifier computerSystemIdentifier;
   public final BaseboardInfo baseboardInfo;
   public final FirmwareInfo firmwareInfo;
   public final GraphicsCardInfo graphicsCardInfo;
   public final DisplayIdentifiers displayIdentifiers;
   public final NetworkAdapterIdentifiers networkAdapterIdentifiers;
   public final DiskStoreInfo diskStoreInfo;
   public static final long MILLIS_PER_SECOND = 1000L;

   public HardwareIdentification(Object var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("SystemInfo cannot be null");
      } else {
         OperatingSystem var3 = ((SystemInfo)var1).getOperatingSystem();
         if (var3 == null) {
            throw new IllegalStateException("Failed to get Operating System information");
         } else {
            HardwareAbstractionLayer var4 = ((SystemInfo)var1).getHardware();
            if (var4 == null) {
               throw new IllegalStateException("Failed to get Hardware information");
            } else {
               CentralProcessor var5 = var4.getProcessor();
               if (var5 != null && var5.getProcessorIdentifier() != null) {
                  this.operatingSystemInfo = new OperatingSystemInfo(var3);
                  this.processorName = this.normalizeIdentifier(var5.getProcessorIdentifier().getName());
                  GlobalMemory var6 = var4.getMemory();
                  ComputerSystem var7 = var4.getComputerSystem();
                  int var8 = var6 != null ? (int)Math.round((double)var6.getTotal() / Math.pow((double)1024.0F, (double)3.0F)) : 0;
                  this.computerSystemIdentifier = new ComputerSystemIdentifier(var7, var8);
                  Baseboard var9 = var7 != null ? var7.getBaseboard() : null;
                  this.baseboardInfo = new BaseboardInfo(var9);
                  this.firmwareInfo = new FirmwareInfo(var7 != null ? var7.getFirmware() : null);
                  this.graphicsCardInfo = new GraphicsCardInfo(var4.getGraphicsCards());
                  this.displayIdentifiers = new DisplayIdentifiers(var4.getDisplays());
                  this.networkAdapterIdentifiers = new NetworkAdapterIdentifiers(var4.getNetworkIFs());
                  this.diskStoreInfo = new DiskStoreInfo(var4.getDiskStores());
               } else {
                  throw new IllegalStateException("Failed to get Processor information");
               }
            }
         }
      }
   }

   public String toJson() {
      Gson var2 = (new GsonBuilder()).create();
      JsonObject var3 = new JsonObject();
      JsonObject var4 = new JsonObject();
      String var10002 = this.operatingSystemInfo.getText();
      var4.addProperty("name", var10002 + " " + this.operatingSystemInfo.getText_2());
      var4.addProperty("build", this.operatingSystemInfo.getText_3());

      try {
         if (this.operatingSystemInfo.getText().equals("Windows")) {
            String var5 = "SOFTWARE\\Microsoft\\Windows NT\\CurrentVersion";
            if (Advapi32Util.registryKeyExists(WinReg.HKEY_LOCAL_MACHINE, var5) && Advapi32Util.registryValueExists(WinReg.HKEY_LOCAL_MACHINE, var5, "InstallDate")) {
               long var6 = (long)Advapi32Util.registryGetIntValue(WinReg.HKEY_LOCAL_MACHINE, var5, "InstallDate") * MILLIS_PER_SECOND;
               var4.addProperty("date", (new Date(var6)).toString());
            }
         }
      } catch (Exception var19) {
      }

      var3.add("OS", var4);
      JsonObject var20 = new JsonObject();
      var20.addProperty("name", this.processorName);
      var3.add("CPU", var20);
      JsonObject var21 = new JsonObject();
      var21.addProperty("manufacturer", this.baseboardInfo.getText());
      var21.addProperty("model", this.baseboardInfo.getText_3());
      var21.addProperty("serial", this.baseboardInfo.getText_2());
      var3.add("Baseboard", var21);
      JsonObject var7 = new JsonObject();
      var7.addProperty("manufacturer", this.computerSystemIdentifier.getText());
      var7.addProperty("model", this.computerSystemIdentifier.getText_3());
      var7.addProperty("serial", this.computerSystemIdentifier.getText_2());
      var7.addProperty("totalram", this.computerSystemIdentifier.getTotalRam());
      var3.add("System", var7);
      JsonObject var8 = new JsonObject();
      var8.addProperty("manufacturer", this.firmwareInfo.getText());
      var8.addProperty("date", this.firmwareInfo.getText_3());
      var8.addProperty("version", this.firmwareInfo.getText_2());
      var3.add("Firmware", var8);
      JsonArray var9 = new JsonArray();

      for(Identifier var13 : this.displayIdentifiers.getIdentifierArray()) {
         JsonObject var14 = new JsonObject();
         var14.addProperty("name", var13.getText());
         var14.addProperty("serial", var13.getText_2());
         var9.add(var14);
      }

      var3.add("Displays", var9);
      JsonArray var22 = new JsonArray();

      for(GpuIdentifier var31 : this.graphicsCardInfo.getGpuIdentifierArray()) {
         JsonObject var15 = new JsonObject();
         var15.addProperty("name", var31.getText());
         var15.addProperty("version", var31.getText_2());
         var15.addProperty("deviceId", var31.getText_3());
         var15.addProperty("vendor", var31.getText_4());
         var22.add(var15);
      }

      var3.add("Graphics", var22);
      JsonArray var24 = new JsonArray();

      for(DiskInfo var34 : this.diskStoreInfo.getDiskInfoArray()) {
         JsonObject var16 = new JsonObject();
         var16.addProperty("model", var34.getText());
         var16.addProperty("serial", var34.getText_2());
         var24.add(var16);
      }

      var3.add("Disks", var24);
      JsonArray var27 = new JsonArray();
      JsonArray var30 = new JsonArray();

      for(NetworkAdapterInfo var17 : this.networkAdapterIdentifiers.getNetworkAdapterInfoArray()) {
         JsonObject var18 = new JsonObject();
         var18.addProperty("name", var17.getText());
         var18.addProperty("mac", var17.getText_2());
         if (var17.isVirtual()) {
            var27.add(var18);
         } else {
            var30.add(var18);
         }
      }

      if (var30.size() > 0) {
         var3.add("Network_Adapters", var30);
      }

      if (var27.size() > 0) {
         var3.add("Virtual_Adapters", var27);
      }

      return var2.toJson(var3);
   }

   public String getFingerprint() {
      String var10000 = this.processorName;
      String var2 = var10000 + this.baseboardInfo.getText_3() + this.baseboardInfo.getText_2() + this.computerSystemIdentifier.getText_3() + this.computerSystemIdentifier.getText_2();

      for(Identifier var6 : this.displayIdentifiers.getIdentifierArray()) {
         var2 = var2 + var6.getText_2();
      }

      for(DiskInfo var10 : this.diskStoreInfo.getDiskInfoArray()) {
         var2 = var2 + var10.getText_2();
      }

      return var2.trim();
   }
}
