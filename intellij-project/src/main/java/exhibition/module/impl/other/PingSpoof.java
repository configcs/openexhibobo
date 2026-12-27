package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.movement.Blink;
import java.util.Set;

public class PingSpoof extends Module {
   public final ModeSetting modeSetting = new ModeSetting("MODE", "Outbound", new String[]{"Inbound", "Outbound", "Both"});
   public final Setting delay = new Setting("DELAY", 150, "Packet hold time in milliseconds.", (double)20.0F, (double)0.0F, (double)1500.0F);
   public PacketQueueGate packetQueueGate;
   public String activeMode = "";
   public int activeDelay = -1;

   public PingSpoof(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("MODE", this.modeSetting, "Which packet direction to delay."));
      this.registerSettings(new Setting[]{this.delay});
   }

   public Set getDelayedDirections() {
      switch (this.modeSetting.getText_2()) {
         case "Inbound":
            return PacketDirection.ONLY_INBOUND;
         case "Both":
            return PacketDirection.BIDIRECTIONAL;
         case "Outbound":
         default:
            return PacketDirection.ONLY_OUTBOUND;
      }
   }

   public void applyPacketGate() {
      if (this.packetQueueGate != null) {
         this.packetQueueGate.getIPacketCondition().force();
      }

      this.packetQueueGate = new PacketQueueGate(this.getDelayedDirections(), new PacketCondition(this));
      Client.packetLag.processPacketQueueGate(this.packetQueueGate);
   }

   public void releasePacketGate() {
      if (this.packetQueueGate != null) {
         this.packetQueueGate.getIPacketCondition().force();
         this.packetQueueGate = null;
      }

   }

   public void onEnable() {
      if (mc != null && !mc.isSingleplayer()) {
         if (Client.getModuleManager().isClass(Blink.class)) {
            NotificationManager.getInstance().postTyped("PingSpoof", "Cannot use PingSpoof while Blink is enabled.", NotificationType.notificationType_2);
            this.toggle();
         } else if (((Number)this.delay.getValue()).intValue() <= 0) {
            this.toggle();
         } else {
            this.activeMode = this.modeSetting.getText_2();
            this.activeDelay = ((Number)this.delay.getValue()).intValue();
            this.applyPacketGate();
         }
      } else {
         NotificationManager.getInstance().postTyped("PingSpoof", "Fake lag cannot be enabled in singleplayer.", NotificationType.notificationType_2);
         this.toggle();
      }
   }

   public void onDisable() {
      this.releasePacketGate();
      this.activeMode = "";
      this.activeDelay = -1;
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var2) {
         if (var2.isPreTick() && this.isEnabled()) {
            if (mc.thePlayer != null && mc.theWorld != null) {
               long var3 = ((Number)this.delay.getValue()).longValue();
               if (var3 <= 0L) {
                  this.toggle();
               } else {
                  this.setText(var3 + "ms");
                  if (!this.modeSetting.getText_2().equals(this.activeMode) || ((Number)this.delay.getValue()).intValue() != this.activeDelay) {
                     this.activeMode = this.modeSetting.getText_2();
                     this.activeDelay = ((Number)this.delay.getValue()).intValue();
                     this.applyPacketGate();
                  }

                  Set var5 = this.getDelayedDirections();
                  if (var5.contains(PacketDirection.INBOUND)) {
                     Client.packetLag.releaseDelayedPackets(PacketDirection.INBOUND, var3);
                  }

                  if (var5.contains(PacketDirection.OUTBOUND)) {
                     Client.packetLag.releaseDelayedPackets(PacketDirection.OUTBOUND, var3);
                  }

               }
            } else {
               this.toggle();
            }
         }
      }
   }
}
