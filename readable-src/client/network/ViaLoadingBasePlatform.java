package client.network;

import client.minecraft.ViaLoadingBase;
import client.misc.PlatformTaskWrapper;
import client.network.via.ViaVersionConfigImpl;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.ViaAPI;
import com.viaversion.viaversion.api.configuration.ViaVersionConfig;
import com.viaversion.viaversion.api.platform.PlatformTask;
import com.viaversion.viaversion.api.platform.ViaPlatform;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.libs.gson.JsonObject;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import lombok.Generated;

public class ViaLoadingBasePlatform implements ViaPlatform {
   public final ViaAPI viaAPI = new ViaVersionAPI();
   public final Logger logger;
   public final ViaVersionConfigImpl viaVersionConfigImpl;

   public ViaLoadingBasePlatform(Logger var1) {
      this.logger = var1;
      this.viaVersionConfigImpl = new ViaVersionConfigImpl(new File(ViaLoadingBase.getINSTANCE().getFile(), "viaversion.yml"), var1);
   }

   public static List createVersionList() {
      List var1 = (List)(new ArrayList(ProtocolVersion.getProtocols())).stream().filter((java.lang.Object p0) -> ViaLoadingBasePlatform.lambda$createVersionList$0(((com.viaversion.viaversion.api.protocol.version.ProtocolVersion) p0))).collect(Collectors.toList());
      Collections.reverse(var1);
      return var1;
   }

   public PlatformTaskWrapper executeTask(Runnable var1) {
      return new PlatformTaskWrapper(Via.getManager().getScheduler().execute(var1));
   }

   public PlatformTaskWrapper scheduleRepeatingTask(Runnable var1, long var2) {
      return new PlatformTaskWrapper(Via.getManager().getScheduler().scheduleRepeating(var1, 0L, var2 * 50L, TimeUnit.MILLISECONDS));
   }

   public PlatformTaskWrapper runSyncTask(Runnable var1) {
      return this.executeTask(var1);
   }

   public PlatformTaskWrapper scheduleDelayedTask(Runnable var1, long var2) {
      return new PlatformTaskWrapper(Via.getManager().getScheduler().schedule(var1, var2 * 50L, TimeUnit.MILLISECONDS));
   }

   public PlatformTaskWrapper runRepeatingSyncTask(Runnable var1, long var2) {
      return this.scheduleRepeatingTask(var1, var2);
   }

   public boolean isProxy() {
      return true;
   }

   public void onReload() {
   }

   public Logger getLogger() {
      return this.logger;
   }

   public ViaVersionConfig getConf() {
      return this.viaVersionConfigImpl;
   }

   public ViaAPI getApi() {
      return this.viaAPI;
   }

   public File getDataFolder() {
      return ViaLoadingBase.getINSTANCE().getFile();
   }

   public String getPluginVersion() {
      return "5.7.2-SNAPSHOT";
   }

   public String getPlatformName() {
      return "ViaLoadingBase";
   }

   public String getPlatformVersion() {
      return "${vialoadingbase_version}";
   }

   public Collection getUnsupportedSoftwareClasses() {
      return java.util.Collections.emptyList();
   }

   public boolean hasPlugin(String var1) {
      return false;
   }

   public JsonObject getDump() {
      return ViaLoadingBase.getINSTANCE().getSupplier() == null ? new JsonObject() : (JsonObject)ViaLoadingBase.getINSTANCE().getSupplier().get();
   }

   @Generated
   public ViaVersionConfigImpl getViaVersionConfigImpl() {
      return this.viaVersionConfigImpl;
   }

   public PlatformTask runRepeatingSync(Runnable var1, long var2) {
      return this.runRepeatingSyncTask(var1, var2);
   }

   public PlatformTask runSync(Runnable var1, long var2) {
      return this.scheduleDelayedTask(var1, var2);
   }

   public PlatformTask runSync(Runnable var1) {
      return this.runSyncTask(var1);
   }

   public PlatformTask runRepeatingAsync(Runnable var1, long var2) {
      return this.scheduleRepeatingTask(var1, var2);
   }

   public PlatformTask runAsync(Runnable var1) {
      return this.executeTask(var1);
   }

   public static boolean lambda$createVersionList$0(ProtocolVersion var0) {
      return var0.newerThanOrEqualTo(ProtocolVersion.v1_8);
   }
}
