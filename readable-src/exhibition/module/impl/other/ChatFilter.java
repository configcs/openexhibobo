package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.management.SettingGroup;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;

public class ChatFilter extends Module {
   public final Setting kills = new Setting("KILLS", true);
   public final Setting assists = new Setting("ASSISTS", true);
   public final Setting streaks = new Setting("STREAKS", true);
   public final Setting bounty = new Setting("BOUNTY", false);
   public final Setting levelUp = new Setting("LEVEL UP", true);
   public final Setting showoff = new Setting("SHOWOFF", false);

   public ChatFilter(ModuleInfo var1) {
      super(var1);
      SettingGroup var2 = new SettingGroup("Filters", new Setting[]{this.kills, this.assists, this.streaks, this.bounty, this.levelUp});
      this.settingMap.put("FILTERS", new Setting("FILTERS", var2, "The messages that should be blocked from chat."));
   }

   public Category getCategory() {
      return Category.category_2;
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         PacketEvent var2 = (PacketEvent)var1.getEvent();
         Packet var3 = var2.getPacket();
         if (var3 instanceof S02PacketChat) {
            S02PacketChat var4 = (S02PacketChat)var3;
            String var5 = var4.getChatComponent().getFormattedText();
            if (var5.startsWith("§r") && var5.length() > 4) {
               var5 = var5.substring(2);
            }

            if (var5.startsWith("§a§l")) {
               String var6 = var5.substring(4);
               if ((Boolean)this.kills.getValue() && (var6.contains("KILL!") || var6.contains("PUNCH!") || var6.contains("PENTA KILL"))) {
                  var1.setCancelled(true);
                  return;
               }

               if ((Boolean)this.showoff.getValue() && var6.contains("SHOWOFF")) {
                  var1.setCancelled(true);
                  return;
               }

               if ((Boolean)this.assists.getValue() && var6.contains("ASSIST")) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if (var5.startsWith("§b§l")) {
               String var7 = var5.substring(4);
               if ((Boolean)this.levelUp.getValue() && var7.contains("LEVEL")) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if (var5.startsWith("§c§l")) {
               String var8 = var5.substring(4);
               if ((Boolean)this.streaks.getValue() && var8.contains("STREAK")) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if (var5.startsWith("§b§l")) {
               String var9 = var5.substring(4);
               if ((Boolean)this.streaks.getValue() && var9.contains("STREAK")) {
                  var1.setCancelled(true);
                  return;
               }
            }

            if (var5.startsWith("§6§l")) {
               String var10 = var5.substring(4);
               if ((Boolean)this.bounty.getValue() && var10.contains("BOUNTY")) {
                  var1.setCancelled(true);
                  return;
               }
            }
         }

      }
   }
}
