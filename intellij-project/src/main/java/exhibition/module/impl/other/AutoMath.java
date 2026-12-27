package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.Setting;
import exhibition.Client;
import java.util.PriorityQueue;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.StringUtils;

public class AutoMath extends Module {
   public final PriorityQueue priorityQueue = new PriorityQueue();
   public final exhibition.util.Timer timer = new exhibition.util.Timer();
   public final exhibition.util.Timer timer_2 = new exhibition.util.Timer();
   public final ScriptEngine scriptEngine;
   public static final long COOLDOWN_MS = 3000L;

   public AutoMath(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("DELAY", new Setting("DELAY", 0, "Delay before sending your message.", (double)50.0F, (double)0.0F, (double)5000.0F));
      ScriptEngineManager var2 = new ScriptEngineManager();
      this.scriptEngine = var2.getEngineByName("JavaScript");
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      PacketEvent var3 = (PacketEvent)var1.getEvent();
      if (this.timer.matches(COOLDOWN_MS) && this.timer_2.matches(((Number)((Setting)this.settingMap.get("DELAY")).getValue()).longValue()) && this.priorityQueue.peek() != null) {
         this.timer.reset();
         ((AutoPlay)Client.getModuleManager().getObjectForClass(AutoPlay.class)).resetCooldown();
         ((KillSults)Client.getModuleManager().getObjectForClass(KillSults.class)).resetCooldown();
         ((AutoGG)Client.getModuleManager().getObjectForClass(AutoGG.class)).resetCooldown();
         String var4 = (String)this.priorityQueue.poll();
         ChatUtil.sendChatPacket(var4);
      }

      Packet var11 = var3.getPacket();
      if (var11 instanceof S02PacketChat var5) {
         String var6 = var5.getChatComponent().getFormattedText();
         if (var6.contains("Solve: ") && var6.contains("§d§l") && var6.contains("§e") && StringUtils.stripControlCodes(var6).contains("QUICK MATHS!")) {
            try {
               String var7 = StringUtils.j(StringUtils.stripControlCodes(var6));
               String var8 = var7.split("Solve: ")[1].replace("x", "*").replace("÷", "/");
               if (!var8.matches(".s*[A-Za-z].*")) {
                  String var9 = String.valueOf(this.scriptEngine.eval(var8.trim()));
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Solving §e" + var8.trim() + "§7 = §e" + var9);
                  this.priorityQueue.add("/achat " + var9);
                  this.timer_2.reset();
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §cCould not calculate!");
               }
            } catch (Exception var10) {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 §cfailed to solve. " + var10.getMessage());
            }
         }
      }

   }
}
