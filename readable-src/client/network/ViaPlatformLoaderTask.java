package client.network;

import client.minecraft.ViaLoadingBase;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.logging.Logger;

public class ViaPlatformLoaderTask {
   public static int loadedCount = 0;
   public final String platformName;
   public final BooleanSupplier booleanSupplier;
   public final Runnable runnable;
   public final Consumer consumer;

   public ViaPlatformLoaderTask(String var1, BooleanSupplier var2, Runnable var3) {
      this(var1, var2, var3, (Consumer)null);
   }

   public ViaPlatformLoaderTask(String var1, BooleanSupplier var2, Runnable var3, Consumer var4) {
      this.platformName = var1;
      this.booleanSupplier = var2;
      this.runnable = var3;
      this.consumer = var4;
   }

   public String getText() {
      return this.platformName;
   }

   public void notifyPlatformList() {
      if (this.consumer != null) {
         this.consumer.accept(ViaLoadingBase.SUPPORTED_VERSIONS);
      }

   }

   public void processLogger(Logger var1) {
      if (this.booleanSupplier.getAsBoolean()) {
         try {
            this.runnable.run();
            var1.info("Loaded Platform " + this.platformName);
            ++loadedCount;
         } catch (Throwable var4) {
            var1.severe("An error occurred while loading Platform " + this.platformName + ":");
            var4.printStackTrace();
         }

      } else {
         var1.severe("Platform " + this.platformName + " is not present");
      }
   }
}
