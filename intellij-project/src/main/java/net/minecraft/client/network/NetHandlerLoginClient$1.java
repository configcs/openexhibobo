package net.minecraft.client.network;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import javax.crypto.SecretKey;

public class NetHandlerLoginClient$1 implements GenericFutureListener {
   final SecretKey val$secretkey;
   final NetHandlerLoginClient this$0;

   NetHandlerLoginClient$1(NetHandlerLoginClient var1, SecretKey var2) {
      this.this$0 = var1;
      this.val$secretkey = var2;
   }

   public void operationComplete(Future var1) throws Exception {
      this.this$0.networkManager.enableEncryption(this.val$secretkey);
   }
}
