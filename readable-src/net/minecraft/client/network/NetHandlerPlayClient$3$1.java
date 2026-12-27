package net.minecraft.client.network;

import com.google.common.util.concurrent.Futures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.multiplayer.ServerData$ServerResourceMode;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.client.C19PacketResourcePackStatus$Action;

public class NetHandlerPlayClient$3$1 implements GuiYesNoCallback {
   final NetHandlerPlayClient$3 this$1;

   NetHandlerPlayClient$3$1(NetHandlerPlayClient$3 var1) {
      this.this$1 = var1;
   }

   public void confirmClicked(boolean var1, int var2) {
      this.this$1.this$0.gameController = Minecraft.getMinecraft();
      if (var1) {
         if (this.this$1.this$0.gameController.getCurrentServerData() != null) {
            this.this$1.this$0.gameController.getCurrentServerData().setResourceMode(ServerData$ServerResourceMode.ENABLED);
         }

         this.this$1.this$0.netManager.P(new C19PacketResourcePackStatus(this.this$1.val$s1, C19PacketResourcePackStatus$Action.ACCEPTED));
         Futures.addCallback(this.this$1.this$0.gameController.getResourcePackRepository().downloadResourcePack(this.this$1.val$s, this.this$1.val$s1), new NetHandlerPlayClient$3$1$1(this));
      } else {
         if (this.this$1.this$0.gameController.getCurrentServerData() != null) {
            this.this$1.this$0.gameController.getCurrentServerData().setResourceMode(ServerData$ServerResourceMode.DISABLED);
         }

         this.this$1.this$0.netManager.P(new C19PacketResourcePackStatus(this.this$1.val$s1, C19PacketResourcePackStatus$Action.DECLINED));
      }

      ServerList.l(this.this$1.this$0.gameController.getCurrentServerData());
      this.this$1.this$0.gameController.displayGuiScreen((GuiScreen)null);
   }
}
