package client.util;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class NamedThreadFactory implements ThreadFactory {
   public final AtomicInteger counter = new AtomicInteger(0);
   public static final String THREAD_NAME_PREFIX = "Multithreading Thread ";

   public Thread newThread(Runnable var1) {
      return new Thread(var1, "Multithreading Thread " + this.counter.incrementAndGet());
   }
}
