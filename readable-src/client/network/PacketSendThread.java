package client.network;

import client.util.Stopwatch;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;

public class PacketSendThread extends Thread {
   public final Stopwatch stopwatch = new Stopwatch();
   public boolean running;
   public boolean processing;
   public PacketBufferQueue packetBufferQueue;

   public void processPacketBufferQueue(PacketBufferQueue var1) {
      this.clearProcessing();
      this.packetBufferQueue = var1;
   }

   public void run() {
      this.running = true;

      while(this.running) {
         synchronized(this) {
            if (this.packetBufferQueue != null) {
               this.processing = true;
               boolean var3 = false;
               Queue var4 = this.packetBufferQueue.getQueue();
               if (var4.peek() != null && Minecraft.getMinecraft().thePlayer != null && this.processing) {
                  PacketUtil.processPacket_2((Packet)var4.poll());
                  this.throttle((double)0.25F);
               }

               this.processing = false;
               break;
            }

            this.sleepMillis(1L);
         }
      }

   }

   public boolean isRunning() {
      return this.running;
   }

   public void stopThread() {
      this.clearProcessing();
      this.running = false;
   }

   public void sleepMillis(long var1) {
      try {
         Thread.sleep(var1);
      } catch (Exception var4) {
      }

   }

   public void throttle(double var1) {
      if (!this.stopwatch.matches(var1)) {
         Thread.yield();
      }

      this.stopwatch.reset();
   }

   public void clearProcessing() {
      synchronized(this) {
         if (this.processing) {
            this.processing = false;
         }

      }
   }
}
