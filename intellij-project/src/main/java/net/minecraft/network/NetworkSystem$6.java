package net.minecraft.network;

import java.util.concurrent.Callable;

public class NetworkSystem$6 implements Callable {
   final NetworkManager val$networkmanager;

   NetworkSystem$6(NetworkSystem var1, NetworkManager var2) {
      this.val$networkmanager = var2;
   }

   public String call() throws Exception {
      return this.val$networkmanager.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
