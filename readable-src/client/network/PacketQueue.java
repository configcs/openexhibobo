package client.network;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.Packet;

public final class PacketQueue {
   public final List tasks;
   public final PacketProcessor packetProcessor;
   public PacketQueueGate packetQueueGate = null;

   public PacketQueue(List var1, PacketProcessor var2) {
      this.tasks = var1;
      this.packetProcessor = var2;
   }

   public synchronized void processPacketQueueGate(PacketQueueGate var1) {
      this.tasks.add(new PacketBatch(var1));
   }

   public synchronized boolean isPacket(Packet var1, PacketDirection var2) {
      if (!this.tasks.isEmpty() || this.packetQueueGate != null && !this.packetQueueGate.getIPacketCondition().isConditionMet()) {
         if (var1 != null) {
            this.tasks.add(new QueuedPacketTask(var1, var2));
         }

         PacketQueueGate var4 = this.packetQueueGate;

         try {
            if (var4 == null || var4.getIPacketCondition().isConditionMet()) {
               PacketTask var5 = this.getPacketTask();
               if (var5 == null) {
                  var4 = null;
               } else {
                  if (var5 instanceof QueuedPacketTask) {
                     ((QueuedPacketTask)var5).processPacketProcessor(this.packetProcessor);
                  }

                  if (var5 instanceof PacketBatch) {
                     var4 = ((PacketBatch)var5).getPacketQueueGate();
                  }
               }
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }

         this.packetQueueGate = var4;
         return true;
      } else {
         this.packetQueueGate = null;
         return false;
      }
   }

   public synchronized void releaseExpired(long var1) {
      long var4 = System.currentTimeMillis() - var1;
      ArrayList var6 = new ArrayList();
      Iterator var7 = (new ArrayList(this.tasks)).iterator();
      if (var7.hasNext()) {
         PacketTask var8 = (PacketTask)var7.next();
         if (var8 instanceof QueuedPacketTask) {
            QueuedPacketTask var9 = (QueuedPacketTask)var8;
            if (var9.getTime() <= var4) {
               var6.add(var9);
            }
         }
      }

      if (!var6.isEmpty()) {
         this.tasks.removeAll(var6);
         var7 = var6.iterator();
         if (var7.hasNext()) {
            QueuedPacketTask var11 = (QueuedPacketTask)var7.next();
            var11.processPacketProcessor(this.packetProcessor);
         }

      }
   }

   public synchronized void clear() {
      this.tasks.clear();
      this.packetQueueGate = null;
   }

   public PacketTask getPacketTask() {
      return this.tasks.isEmpty() ? null : (PacketTask)this.tasks.remove(0);
   }
}
