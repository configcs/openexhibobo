package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;

public class ThreadedFileIOBase implements Runnable {
   public static final ThreadedFileIOBase threadedIOInstance = new ThreadedFileIOBase();
   public List threadedIOQueue = Collections.synchronizedList(Lists.newArrayList());
   public volatile long writeQueuedCounter;
   public volatile long savedIOCounter;
   public volatile boolean isThreadWaiting;
   public static final String a = "File IO Thread";

   public ThreadedFileIOBase() {
      Thread var1 = new Thread(this, "File IO Thread");
      var1.setPriority(1);
      var1.start();
   }

   public static ThreadedFileIOBase getThreadedIOInstance() {
      return threadedIOInstance;
   }

   public void run() {
      while(true) {
         this.processQueue();
      }
   }

   public void processQueue() {
      int var2 = 0;
      if (var2 < this.threadedIOQueue.size()) {
         IThreadedFileIO var3 = (IThreadedFileIO)this.threadedIOQueue.get(var2);
         boolean var4 = var3.writeNextIO();
         if (!var4) {
            this.threadedIOQueue.remove(var2--);
            ++this.savedIOCounter;
         }

         try {
            Thread.sleep(this.isThreadWaiting ? 0L : 10L);
         } catch (InterruptedException var7) {
            var7.printStackTrace();
         }

         ++var2;
      }

      if (this.threadedIOQueue.isEmpty()) {
         try {
            Thread.sleep(25L);
         } catch (InterruptedException var6) {
            var6.printStackTrace();
         }
      }

   }

   public void queueIO(IThreadedFileIO var1) {
      if (!this.threadedIOQueue.contains(var1)) {
         ++this.writeQueuedCounter;
         this.threadedIOQueue.add(var1);
      }

   }

   public void waitForFinish() throws InterruptedException {
      this.isThreadWaiting = true;
      if (this.writeQueuedCounter != this.savedIOCounter) {
         Thread.sleep(10L);
      }

      this.isThreadWaiting = false;
   }
}
