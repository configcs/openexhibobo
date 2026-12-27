package client.command;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.util.ChatUtil;
import exhibition.util.Timer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3APacketTabComplete;

public class Plugins extends Command implements EventListener {
   boolean isListening;
   Timer timer = new Timer();
   public static final long SCAN_TIMEOUT_MS = 20000L;

   public Plugins(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "";
   }

   public void execute(String[] var1) {
      this.timer.reset();
      this.isListening = true;
      EventBus.processEventListener(this);
      ChatUtil.sendClientMessage("§4[§cE§4]§7 §3Listening...");
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PacketEvent var2) {
         Packet var3 = var2.getPacket();
         if (var2.isInbound() && var3 instanceof S3APacketTabComplete var4 && this.isListening) {
            String[] var5 = var4.o();
            ChatUtil.sendClientMessage("§4[§cE§4]§7 §3Found §7[§3" + var5.length + "§7] §3plugin(s): §8" + String.valueOf(var5) + "§3.");
            EventBus.processEventListener_2(this);
            this.isListening = false;
         }

         if (this.isListening && this.timer.matches(SCAN_TIMEOUT_MS)) {
            EventBus.processEventListener_2(this);
            ChatUtil.sendClientMessage("§4[§cE§4]§7 §fCould not find any plugins!");
            this.isListening = false;
         }
      }

   }
}
