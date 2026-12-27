package client.network;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.minecraft.MinecraftHolder;
import client.module.Category;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.Vec3;

public final class PacketLag extends PacketProcessor implements EventListener {
   public final PacketDelayProcessor packetDelayProcessor = new PacketDelayProcessor(this);
   public final Set bypassPackets = Collections.newSetFromMap(Collections.synchronizedMap(new IdentityHashMap()));
   public volatile Vec3 vec3;
   public static final String PACKETLAG = "PacketLag";

   public PacketLag() {
      EventBus.processEventListener(this);
   }

   public void processPacketQueueGate(PacketQueueGate var1) {
      this.packetDelayProcessor.processPacketQueueGate(var1);
   }

   public void releaseDelayedPackets(PacketDirection var1, long var2) {
      this.packetDelayProcessor.releaseDelayedPackets(var1, var2);
   }

   public Vec3 getVec3() {
      return this.vec3;
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {PacketEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (MinecraftHolder.mc.getNetHandler() == null) {
         this.packetDelayProcessor.clearQueues();
         this.resetPosition();
      } else {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1;
            Packet var4 = var3.getPacket();
            if (var1.isCancelled()) {
               return;
            }

            boolean var5 = this.isPacket(var4);
            if (var5) {
               if (var3.isOutbound()) {
                  this.processPacket_3(var4);
               }

               return;
            }

            PacketDirection var6 = var3.isOutbound() ? PacketDirection.OUTBOUND : PacketDirection.INBOUND;
            if (this.packetDelayProcessor.isPacket(var4, var6)) {
               var3.setCancelled(true);
               return;
            }

            if (var3.isOutbound()) {
               this.processPacket_3(var4);
            }
         }

         if (var1 instanceof GameTickEvent) {
            GameTickEvent var7 = (GameTickEvent)var1;
            if (var7.isPreTick()) {
               this.packetDelayProcessor.isPacket((Packet)null, (PacketDirection)null);
            }
         }

      }
   }

   public void processPacket_2(Packet var1) {
      this.bypassPackets.add(var1);
   }

   public boolean isPacket(Packet var1) {
      return this.bypassPackets.remove(var1);
   }

   public void processPacket_3(Packet var1) {
      if (var1 instanceof C03PacketPlayer var2) {
         if (var2.isMoving()) {
            this.vec3 = new Vec3(var2.H(), var2.O(), var2.t());
         }
      }
   }

   public void resetPosition() {
      this.vec3 = null;
   }

   public void processPacket(Packet var1) {
      this.processPacket_3(var1);
   }

   public String getMain() {
      return "PacketLag";
   }
}
