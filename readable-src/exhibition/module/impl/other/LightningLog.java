package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.management.NotificationType;
import client.management.waypoints.Waypoint;
import client.misc.TimedEntry;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.ColorUtil;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.util.Vec3;

public class LightningLog extends Module {
   public final List pendingWaypoints = new ArrayList();

   public LightningLog(ModuleInfo var1) {
      super(var1);
   }

   public void onWorldJoin() {
      for(TimedEntry var3 : client.util.DecompilerRuntime.<TimedEntry>asIterable(this.pendingWaypoints)) {
         if (Client.waypointManager.getWaypoints().contains(var3.waypoint)) {
            Client.waypointManager.processWaypoint(var3.waypoint);
         }
      }

      this.pendingWaypoints.clear();
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1.getEvent();
            Packet var4 = var3.getPacket();
            if (var4 instanceof S2CPacketSpawnGlobalEntity) {
               S2CPacketSpawnGlobalEntity var5 = (S2CPacketSpawnGlobalEntity)var4;
               int var6 = (int)Math.round((double)var5.f() / (double)32.0F);
               int var7 = (int)Math.round((double)var5.a() / (double)32.0F);
               int var8 = (int)Math.round((double)var5.x() / (double)32.0F);
               ChatUtil.sendClientMessage("§4[§cE§4]§7 §eLightning struck at (" + var6 + ", " + var7 + ", " + var8 + ")");
               int var9 = ColorUtil.toArgb((int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()), (int)((double)255.0F * Math.random()));
               NotificationManager.getInstance().postNotification("Lightning Struck (" + var6 + ", " + var7 + ", " + var8 + ")", "Someone may have died here.", 5000L, NotificationType.notificationType_2);
               String var10 = mc.getCurrentServerData() == null ? "SINGLEPLAYER" : mc.getCurrentServerData().serverIP;
               Waypoint var11 = Client.waypointManager.computeWaypoint(String.format("Lightning (%o, %o, %o)", var6, var7, var8), new Vec3((double)var6, (double)var7, (double)var8), var9, var10);
               this.pendingWaypoints.add(new TimedEntry(var11, System.currentTimeMillis()));
            }
         } else if (var1 instanceof PlayerTickEvent) {
            ArrayList var18 = new ArrayList();

            for(TimedEntry var21 : client.util.DecompilerRuntime.<TimedEntry>asIterable(this.pendingWaypoints)) {
               if (System.currentTimeMillis() - var21.createdAt > 180000L) {
                  var18.add(var21);
               }
            }

            for(TimedEntry var22 : client.util.DecompilerRuntime.<TimedEntry>asIterable(var18)) {
               Client.waypointManager.processWaypoint(var22.waypoint);
               this.pendingWaypoints.remove(var22);
            }
         }

      }
   }
}
