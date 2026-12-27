package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.util.ChatUtil;
import client.util.Setting;
import exhibition.Client;
import java.util.PriorityQueue;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle$Type;

public class AutoGG extends Module {
   public PriorityQueue priorityQueue = new PriorityQueue();
   public exhibition.util.Timer timer = new exhibition.util.Timer();
   public exhibition.util.Timer timer_2 = new exhibition.util.Timer();
   public static final long COOLDOWN_MS = 3000L;

   public AutoGG(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("DELAY", new Setting("DELAY", 0, "Delay before sending your message.", (double)50.0F, (double)0.0F, (double)5000.0F));
      this.settingMap.put("WORDS", new Setting("WORDS", "gg", "Message to send on #VictoryRoyale."));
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
      if (this.timer.matches(COOLDOWN_MS) && this.timer_2.matches(((Number)((Setting)this.settingMap.get("DELAY")).getValue()).longValue()) && this.priorityQueue.peek() != null) {
         this.timer.reset();
         ((AutoPlay)Client.getModuleManager().getObjectForClass(AutoPlay.class)).resetCooldown();
         ((KillSults)Client.getModuleManager().getObjectForClass(KillSults.class)).resetCooldown();
         String var5 = (String)this.priorityQueue.poll();
         ChatUtil.sendChatPacket(var5);
      }

      if (var4 instanceof S45PacketTitle var7) {
         if (var7.getType().equals(S45PacketTitle$Type.TITLE) && var7.getMessage() != null) {
            String var6 = var7.getMessage().getUnformattedText();
            if (!var6.equals("VICTORY!") && !var6.endsWith("YOU WON!")) {
               if (var6.equals("GAME OVER") && ((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).isEnabled()) {
                  this.priorityQueue.add("/achat gg");
                  this.timer_2.reset();
               }
            } else {
               this.priorityQueue.add("/achat " + ((Setting)this.settingMap.get("WORDS")).getValue().toString());
               this.timer_2.reset();
            }
         }
      }

   }
}
