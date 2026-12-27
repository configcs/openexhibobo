package client.network;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.minecraft.MinecraftHolder;
import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.network.Packet;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.util.Vec3;

public class PacketDelayManager implements EventListener {
   public final Deque deque = new ConcurrentLinkedDeque();
   public int delayTicks = 0;
   public boolean flushing = false;
   public Vec3 vec3 = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);

   public PacketDelayManager() {
      EventBus.processEventListener(this);
   }

   public void flushQueuedPacket() {
      if (MinecraftHolder.mc.getNetHandler() == null) {
         this.deque.clear();
      }

      this.flushing = true;
      if (!this.deque.isEmpty()) {
         QueuedPacket var2 = (QueuedPacket)this.deque.peek();
         if (this.delayTicks > 0 && var2.delayTicks <= this.delayTicks) {
         }

         PacketUtil.processPacket(var2.packet);
         if (var2.packet instanceof C03PacketPlayer) {
            C03PacketPlayer var3 = (C03PacketPlayer)var2.packet;
            if (var3.isMoving()) {
               this.vec3 = new Vec3(var3.H(), var3.O(), var3.t());
            }
         }

         this.deque.poll();
      }

      this.flushing = false;
   }

   public void incrementQueuedDelays() {
      this.deque.forEach((java.lang.Object p0) -> PacketDelayManager.lambda$incrementDelays$0(((client.network.QueuedPacket) p0)));
   }

   public boolean isPacket(Packet var1) {
      this.flushQueuedPacket();
      if (!(var1 instanceof C00PacketKeepAlive) && !(var1 instanceof C01PacketChatMessage)) {
         if ((long)this.delayTicks > 0L) {
            this.deque.offer(new QueuedPacket(var1));
            return true;
         } else {
            if (var1 instanceof C03PacketPlayer) {
               C03PacketPlayer var2 = (C03PacketPlayer)var1;
               if (var2.isMoving()) {
                  this.vec3 = new Vec3(var2.H(), var2.O(), var2.t());
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public void setDelayTicks(int var1) {
      this.delayTicks = var1;
   }

   public Vec3 getVec3() {
      return this.vec3;
   }

   public boolean isFlushing() {
      return this.flushing;
   }

   public String getMain() {
      return "";
   }

   @EventSubscribe(
      x = {GameTickEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var2) {
         if (!var2.isPreTick()) {
            if (MinecraftHolder.mc.thePlayer.isDead) {
               this.setDelayTicks(0);
            }

            this.incrementQueuedDelays();
            this.flushQueuedPacket();
         }
      }

      if (var1 instanceof PacketEvent var4) {
         Packet var3 = var4.getPacket();
         if (var3 instanceof C00Handshake || var3 instanceof C00PacketLoginStart || var3 instanceof C00PacketServerQuery || var3 instanceof C01PacketPing || var3 instanceof C01PacketEncryptionResponse) {
            this.setDelayTicks(0);
         }
      }

   }

   public static void lambda$incrementDelays$0(QueuedPacket var0) {
      ++var0.delayTicks;
   }
}
