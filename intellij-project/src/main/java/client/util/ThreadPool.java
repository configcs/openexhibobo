package client.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPool {
   public static final ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(3, new PoolThreadFactory());
   public static ExecutorService executorService = Executors.newCachedThreadPool(new NamedThreadFactory());

   public static void scheduleAtFixedRate(Runnable var0, long var1, long var3, TimeUnit var5) {
      scheduledExecutorService.scheduleAtFixedRate(var0, var1, var3, var5);
   }

   public static ScheduledFuture computeScheduledFuture(Runnable var0, long var1, TimeUnit var3) {
      return scheduledExecutorService.schedule(var0, var1, var3);
   }

   public static int getActiveThreadCount() {
      return ((ThreadPoolExecutor)executorService).getActiveCount();
   }

   public static void processRunnable(Runnable var0) {
      executorService.execute(var0);
   }
}
