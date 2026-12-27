package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.management.NotificationType;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.management.notifications.NotificationManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class StaffAlert extends Module {
   public List alertedPlayers = new ArrayList();
   public static final long ALERT_COOLDOWN_MS = 2000L;

   public StaffAlert(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_7;
   }

   public void onEnable() {
      this.alertedPlayers.clear();
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.getIntegratedServer() == null && mc.getCurrentServerData() != null) {
         try {
            for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
               if (var4 instanceof EntityPlayer && var4 != mc.thePlayer) {
                  String var5 = var4.getDisplayName().getUnformattedText().toLowerCase();
                  String var6 = var4.getDisplayName().getFormattedText();
                  if ((var5.contains("[helper]") || var5.contains("[mod]") || var6.contains("§9" + var4.getName()) && !var6.contains("§l")) && !this.alertedPlayers.contains(var4.getName())) {
                     NotificationManager.getInstance().postNotification("Staff Detected!", "Staff member in your Lobby! " + var4.getDisplayName().getUnformattedText(), ALERT_COOLDOWN_MS, NotificationType.notificationType_2);
                     this.alertedPlayers.add(var4.getName());
                  }
               }
            }
         } catch (Exception var7) {
         }

      }
   }
}
