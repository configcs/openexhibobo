package net.minecraft.server.integrated;

import com.google.common.collect.Lists;
import net.minecraft.entity.player.EntityPlayerMP;

public class IntegratedServer$3 implements Runnable {
   final IntegratedServer this$0;

   IntegratedServer$3(IntegratedServer var1) {
      this.this$0 = var1;
   }

   public void run() {
      for(EntityPlayerMP var3 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(Lists.newArrayList(this.this$0.getConfigurationManager().getPlayerList()))) {
         this.this$0.getConfigurationManager().playerLoggedOut(var3);
      }

   }
}
