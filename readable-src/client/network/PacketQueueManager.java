package client.network;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.minecraft.MinecraftHolder;
import client.misc.PacketQueueMode;
import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;

public class PacketQueueManager implements EventListener {
   public PacketQueueMode packetQueueMode;
   public boolean active;
   public Deque deque;

   public PacketQueueManager() {
      this.packetQueueMode = PacketQueueMode.NONE;
      this.active = false;
      this.deque = new ConcurrentLinkedDeque();
      this.active = false;
      EventBus.processEventListener(this);
   }

   public boolean isPacket(Packet var1) {
      if (this.packetQueueMode != PacketQueueMode.NONE && !(var1 instanceof C00PacketKeepAlive) && !(var1 instanceof C01PacketChatMessage)) {
         if (this.deque.isEmpty() && var1 instanceof C0FPacketConfirmTransaction) {
            return false;
         } else {
            this.deque.offer(var1);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean matches(boolean var1, PacketQueueMode var2) {
      if (var2 == PacketQueueMode.NONE) {
         return false;
      } else {
         if (var1) {
            this.packetQueueMode = var2;
            this.active = true;
         } else {
            if (this.packetQueueMode != var2) {
               return false;
            }

            this.active = false;
            if (Minecraft.getMinecraft().getNetHandler() != null && this.deque.isEmpty()) {
               return true;
            }

            for(Packet var5 : client.util.DecompilerRuntime.<Packet>asIterable(this.deque)) {
               PacketUtil.processPacket(var5);
            }

            this.deque.clear();
            this.packetQueueMode = PacketQueueMode.NONE;
         }

         return true;
      }
   }

   public PacketQueueMode getPacketQueueMode() {
      return this.packetQueueMode;
   }

   public long getMovementPacketCount() {
      return this.deque.stream().filter((java.lang.Object p0) -> PacketQueueManager.lambda$countMovement$0(((net.minecraft.network.Packet) p0))).count();
   }

   public boolean isActive() {
      return this.active;
   }

   public void processPacket(Packet var1) {
      this.deque.offer(var1);
   }

   public String getMain() {
      return "";
   }

   @EventSubscribe(
      x = {PacketEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PacketEvent var3) {
         if (var3.getPacket() instanceof C00Handshake || var3.getPacket() instanceof C00PacketLoginStart || var3.getPacket() instanceof C00PacketServerQuery || var3.getPacket() instanceof C01PacketPing || var3.getPacket() instanceof C01PacketEncryptionResponse) {
            this.matches(false, this.packetQueueMode);
         }
      }

      if (var1 instanceof GameTickEvent var4) {
         if (!var4.isPreTick() && MinecraftHolder.mc.thePlayer.isDead) {
            this.matches(false, this.packetQueueMode);
         }
      }

   }

   public static boolean lambda$countMovement$0(Packet var0) {
      return var0 instanceof C03PacketPlayer;
   }
}
