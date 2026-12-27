package client.misc;

import client.minecraft.ViaLoadingBase;
import client.network.ViaPlatformLoaderTask;
import java.io.File;
import java.util.LinkedList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ViaLoadingBaseBuilder {
   public final LinkedList linkedList = new LinkedList();
   public File file;
   public Integer intVal;
   public BooleanSupplier booleanSupplier;
   public Supplier supplier;
   public Consumer consumer;
   public Consumer consumer_2;
   public Consumer consumer_3;

   public ViaLoadingBaseBuilder() {
      this.linkedList.add(ViaLoadingBase.viaPlatformLoaderTask);
      this.linkedList.add(ViaLoadingBase.viaPlatformLoaderTask_2);
      this.linkedList.add(ViaLoadingBase.viaPlatformLoaderTask_3);
   }

   public static ViaLoadingBaseBuilder getViaLoadingBaseBuilder() {
      return new ViaLoadingBaseBuilder();
   }

   public ViaLoadingBaseBuilder computeViaLoadingBaseBuilder(ViaPlatformLoaderTask var1) {
      this.linkedList.add(var1);
      return this;
   }

   public ViaLoadingBaseBuilder computeViaLoadingBaseBuilder(ViaPlatformLoaderTask var1, int var2) {
      this.linkedList.add(var2, var1);
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForFile(File var1) {
      this.file = var1;
      return this;
   }

   public ViaLoadingBaseBuilder computeViaLoadingBaseBuilder(int var1) {
      this.intVal = var1;
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForBooleanSupplier(BooleanSupplier var1) {
      this.booleanSupplier = var1;
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForSupplier(Supplier var1) {
      this.supplier = var1;
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForConsumer(Consumer var1) {
      this.consumer = var1;
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForConsumer_2(Consumer var1) {
      this.consumer_2 = var1;
      return this;
   }

   public ViaLoadingBaseBuilder getViaLoadingBaseBuilderForConsumer_3(Consumer var1) {
      this.consumer_3 = var1;
      return this;
   }

   public void build() {
      if (ViaLoadingBase.getINSTANCE() != null) {
         ViaLoadingBase.LOGGER.severe("ViaLoadingBase has already started the platform!");
      } else if (this.file != null && this.intVal != null) {
         new ViaLoadingBase(this.linkedList, this.file, this.intVal, this.booleanSupplier, this.supplier, this.consumer, this.consumer_2, this.consumer_3);
      } else {
         ViaLoadingBase.LOGGER.severe("Please check your ViaLoadingBaseBuilder arguments!");
      }
   }
}
