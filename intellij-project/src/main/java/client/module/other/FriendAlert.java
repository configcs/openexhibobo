package client.module.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.management.FriendManager;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.management.notifications.NotificationManager;
import exhibition.util.Timer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem$Action;
import net.minecraft.network.play.server.S38PacketPlayerListItem$AddPlayerData;

public class FriendAlert extends Module {
   public boolean hasAlerted;
   public String lastFriendName;
   public int friendCount;
   public int lastFriendCount;
   Timer timer = new Timer();
   public static final long ALERT_DURATION = 2500L;

   public FriendAlert(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      PacketEvent var3 = (PacketEvent)var1;
      Packet var4 = var3.getPacket();
      if (var3.isInbound() && var4 instanceof S38PacketPlayerListItem var5) {
         if (var5.getAction() == S38PacketPlayerListItem$Action.ADD_PLAYER) {
            for(Object var7 : var5.f()) {
               S38PacketPlayerListItem$AddPlayerData var8 = (S38PacketPlayerListItem$AddPlayerData)var7;
               if (FriendManager.isFriend(var8.profile.getName())) {
                  NotificationManager.getInstance().postNotification("Friend Alert", "§b" + var8.profile.getName() + " has joined!", ALERT_DURATION, NotificationType.notificationType_3);
               }
            }
         }
      }

   }
}
