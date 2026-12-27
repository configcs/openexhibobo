package client.minecraft;

import client.command.ViaCommandHandler;
import client.network.ViaLoadingBasePlatform;
import client.network.ViaPlatformLoaderTask;
import client.network.ViaRewindPlatformImpl;
import client.network.via.ViaBackwardsPlatformImpl;
import client.obf.ReflectionNameResolver;
import client.util.JulLoggerAdapter;
import com.viaversion.viaversion.ViaManagerImpl;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocol.ProtocolManagerImpl;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Logger;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;

public class ViaLoadingBase {
   public static final String VERSION_PLACEHOLDER = "${vialoadingbase_version}";
   public static final Logger LOGGER = new JulLoggerAdapter(LogManager.getLogger("ViaLoadingBase"));
   public static final ViaPlatformLoaderTask viaPlatformLoaderTask = new ViaPlatformLoaderTask("ViaVersion", () -> ViaLoadingBase.handler$static$0(), () -> ViaLoadingBase.handler$static$1(), (java.lang.Object p0) -> ViaLoadingBase.handler$static$2(((java.util.List) p0)));
   public static final ViaPlatformLoaderTask viaPlatformLoaderTask_2 = new ViaPlatformLoaderTask("ViaBackwards", ViaLoadingBase::handler$static$3, ViaLoadingBase::handler$static$4);
   public static final ViaPlatformLoaderTask viaPlatformLoaderTask_3 = new ViaPlatformLoaderTask("ViaRewind", ViaLoadingBase::handler$static$5, ViaLoadingBase::handler$static$6);
   public static final List SUPPORTED_VERSIONS = new ArrayList();
   public static ViaLoadingBase INSTANCE;
   public final LinkedList linkedList;
   public final File file;
   public final int defaultProtocolVersion;
   public final BooleanSupplier booleanSupplier;
   public final Supplier supplier;
   public final Consumer consumer;
   public final Consumer consumer_2;
   public final Consumer consumer_3;
   public ProtocolVersion protocolVersion;
   public ProtocolVersion protocolVersion_2;
   public static final long MAX_PROTOCOL_PATH_SIZE = -8769880761638584321L;

   public ViaLoadingBase(LinkedList var1, File var2, int var3, BooleanSupplier var4, Supplier var5, Consumer var6, Consumer var7, Consumer var8) {
      this.linkedList = var1;
      this.file = new File(Minecraft.getMinecraft().mcDataDir, "ambient/config");
      this.defaultProtocolVersion = var3;
      this.booleanSupplier = var4;
      this.supplier = var5;
      this.consumer = var6;
      this.consumer_2 = var7;
      this.consumer_3 = var8;
      INSTANCE = this;
      this.initPlatform();
   }

   public ProtocolVersion getProtocolVersion() {
      return this.booleanSupplier != null && this.booleanSupplier.getAsBoolean() ? this.protocolVersion : this.protocolVersion_2;
   }

   public void processProtocolVersion(ProtocolVersion var1) {
      this.protocolVersion_2 = var1;
      if (this.consumer_3 != null) {
         this.consumer_3.accept(this.protocolVersion_2);
      }

   }

   public void initPlatform() {
      for(ViaPlatformLoaderTask var3 : client.util.DecompilerRuntime.<ViaPlatformLoaderTask>asIterable(this.linkedList)) {
         var3.notifyPlatformList();
      }

      this.protocolVersion = ProtocolVersion.getProtocol(this.defaultProtocolVersion);
      this.protocolVersion_2 = this.protocolVersion;
      ViaLoadingBasePlatform var5 = new ViaLoadingBasePlatform(LOGGER);
      ViaManagerImpl.ViaManagerBuilder var6 = ViaManagerImpl.builder().platform(var5).loader(new ViaMCPPlatformLoader()).injector(new ViaMCPInjector()).commandHandler(new ViaCommandHandler());
      if (this.consumer_2 != null) {
         this.consumer_2.accept(var6);
      }

      Via.init(var6.build());
      ViaManagerImpl var4 = (ViaManagerImpl)Via.getManager();
      var4.addEnableListener(this::handler$initPlatform$7);
      var4.init();
      var4.onServerLoaded();
      var4.getProtocolManager().setMaxProtocolPathSize((int)MAX_PROTOCOL_PATH_SIZE);
      var4.getProtocolManager().setMaxPathDeltaIncrease(-1);
      ((ProtocolManagerImpl)var4.getProtocolManager()).refreshVersions();
      LOGGER.info("ViaLoadingBase has loaded " + ViaPlatformLoaderTask.loadedCount + "/" + this.linkedList.size() + " platforms");
   }

   public List getPlatformLoaders() {
      return this.linkedList;
   }

   public int getDefaultProtocolVersion() {
      return this.defaultProtocolVersion;
   }

   public static boolean isClassAvailable(String var0) {
      try {
         Class.forName(ReflectionNameResolver.resolveClassName(var0));
         return true;
      } catch (Exception var2) {
         return false;
      }
   }

   /** @deprecated */
   @Deprecated
   public static List getSupportedVersions() {
      return SUPPORTED_VERSIONS;
   }

   @Generated
   public static ViaLoadingBase getINSTANCE() {
      return INSTANCE;
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public Supplier getSupplier() {
      return this.supplier;
   }

   @Generated
   public Consumer getConsumer() {
      return this.consumer;
   }

   public void handler$initPlatform$7() {
      for(ViaPlatformLoaderTask var3 : client.util.DecompilerRuntime.<ViaPlatformLoaderTask>asIterable(this.linkedList)) {
         var3.processLogger(LOGGER);
      }

   }

   public static void handler$static$6() {
      new ViaRewindPlatformImpl(Via.getManager().getPlatform().getDataFolder());
   }

   public static boolean handler$static$5() {
      return isClassAvailable("com.viaversion.viarewind.api.ViaRewindPlatform");
   }

   public static void handler$static$4() {
      new ViaBackwardsPlatformImpl(Via.getManager().getPlatform().getDataFolder());
   }

   public static boolean handler$static$3() {
      return isClassAvailable("com.viaversion.viabackwards.api.ViaBackwardsPlatform");
   }

   public static void handler$static$2(List var0) {
      var0.addAll(ViaLoadingBasePlatform.createVersionList());
   }

   public static void handler$static$1() {
   }

   public static boolean handler$static$0() {
      return true;
   }
}
