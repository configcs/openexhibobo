package client.module.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.network.play.client.C01PacketChatMessage;

public class AutoAccept extends Module {
   public boolean acceptedPolicy = false;
   public static final String ACCEPT_COMMAND = "/policies accept";

   public AutoAccept(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.currentScreen instanceof GuiScreenBook) {
         if (!this.acceptedPolicy) {
            PacketUtil.processPacket_2(new C01PacketChatMessage("/policies accept"));
            mc.displayGuiScreen((GuiScreen)null);
            this.acceptedPolicy = true;
         }
      } else {
         this.acceptedPolicy = false;
      }

   }
}
