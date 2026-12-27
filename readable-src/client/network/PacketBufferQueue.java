package client.network;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class PacketBufferQueue {
   public final Queue queue = new ConcurrentLinkedQueue();

   public PacketBufferQueue() {
   }

   public PacketBufferQueue(List var1) {
      this.queue.addAll(var1);
   }

   public Queue getQueue() {
      return this.queue;
   }
}
