package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import java.util.Map;
import net.minecraft.network.play.server.S02PacketChat;

public class AutoTPA extends Module {
   public AutoTPA(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         PacketEvent var3 = (PacketEvent)var1;
         if (var3.isInbound() && var3.getPacket() instanceof S02PacketChat) {
            S02PacketChat var4 = (S02PacketChat)var3.getPacket();
            if (var4.getChatComponent().getFormattedText().contains("has requested to teleport to you") || var4.getChatComponent().getFormattedText().contains("has requested that you teleport to them")) {
               for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(FriendManager.hashMap.entrySet())) {
                  String var7 = (String)var6.getKey();
                  String var8 = (String)var6.getValue();
                  if (var4.getChatComponent().getFormattedText().contains(var7) || var4.getChatComponent().getFormattedText().contains(var8)) {
                     ChatUtil.sendChatPacket("/tpaccept");
                     break;
                  }
               }
            }
         }

      }
   }
}
