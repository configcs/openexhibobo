package net.minecraft.client.resources;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.SettableFuture;
import java.io.File;

public class ResourcePackRepository$3 implements FutureCallback {
   final File P;
   final SettableFuture g;
   final ResourcePackRepository u;

   ResourcePackRepository$3(ResourcePackRepository var1, File var2, SettableFuture var3) {
      this.u = var1;
      this.P = var2;
      this.g = var3;
   }

   public void onSuccess(Object var1) {
      this.u.setResourcePackInstance(this.P);
      this.g.set((Object)null);
   }

   public void onFailure(Throwable var1) {
      this.g.setException(var1);
   }
}
