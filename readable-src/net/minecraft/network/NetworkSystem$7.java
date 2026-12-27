package net.minecraft.network;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.util.ChatComponentText;

public class NetworkSystem$7 implements GenericFutureListener {
   final NetworkManager val$networkmanager;
   final ChatComponentText val$chatcomponenttext;

   NetworkSystem$7(NetworkSystem var1, NetworkManager var2, ChatComponentText var3) {
      this.val$networkmanager = var2;
      this.val$chatcomponenttext = var3;
   }

   public void operationComplete(Future var1) throws Exception {
      this.val$networkmanager.closeChannel(this.val$chatcomponenttext);
   }
}
