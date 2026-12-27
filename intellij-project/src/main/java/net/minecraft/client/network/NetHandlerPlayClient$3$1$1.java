package net.minecraft.client.network;

import com.google.common.util.concurrent.FutureCallback;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.client.C19PacketResourcePackStatus$Action;

public class NetHandlerPlayClient$3$1$1 implements FutureCallback {
   final NetHandlerPlayClient$3$1 this$2;

   NetHandlerPlayClient$3$1$1(NetHandlerPlayClient$3$1 var1) {
      this.this$2 = var1;
   }

   public void onSuccess(Object var1) {
      this.this$2.this$1.this$0.netManager.P(new C19PacketResourcePackStatus(this.this$2.this$1.val$s1, C19PacketResourcePackStatus$Action.SUCCESSFULLY_LOADED));
   }

   public void onFailure(Throwable var1) {
      this.this$2.this$1.this$0.netManager.P(new C19PacketResourcePackStatus(this.this$2.this$1.val$s1, C19PacketResourcePackStatus$Action.FAILED_DOWNLOAD));
   }
}
