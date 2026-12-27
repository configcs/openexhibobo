package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import java.util.PriorityQueue;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.IChatComponent;

public class AutoPlay extends Module {
   public PriorityQueue priorityQueue = new PriorityQueue();
   public exhibition.util.Timer timer = new exhibition.util.Timer();
   public Setting delay = new Setting("DELAY", 1250, "Delay to start next game after finishing.", (double)50.0F, (double)100.0F, (double)5000.0F);

   public AutoPlay(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.delay.getText(), this.delay);
   }

   public void resetCooldown() {
      this.timer.reset();
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      PacketEvent var3 = (PacketEvent)var1.getEvent();
      Packet var4 = var3.getPacket();
      if (this.timer.matches((long)((Number)this.delay.getValue()).intValue()) && !this.priorityQueue.isEmpty()) {
         this.timer.reset();
         ((AutoGG)Client.getModuleManager().getObjectForClass(AutoGG.class)).resetCooldown();
         ((KillSults)Client.getModuleManager().getObjectForClass(KillSults.class)).resetCooldown();
         String var5 = (String)this.priorityQueue.poll();
         ChatUtil.sendChatPacket(var5);
      }

      if (var3.isInbound() && var4 instanceof S02PacketChat var10) {
         if (var10.getChatComponent().getUnformattedText().toLowerCase().contains("click") && !var10.getChatComponent().getSiblings().isEmpty()) {
            for(Object var7 : var10.getChatComponent().getSiblings()) {
               IChatComponent var8 = (IChatComponent)var7;
               ClickEvent var9 = var8.getChatStyle().getChatClickEvent();
               if (var9 != null && var9.getAction() == ClickEvent$Action.RUN_COMMAND && var9.getValue().contains("play")) {
                  NotificationManager.getInstance().postNotification("Playing Again!", "Playing again in {s} s.", (long)((Number)this.delay.getValue()).intValue(), NotificationType.notificationType_4);
                  this.timer.reset();
                  this.priorityQueue.add(var9.getValue());
               }
            }
         }
      }

   }
}
