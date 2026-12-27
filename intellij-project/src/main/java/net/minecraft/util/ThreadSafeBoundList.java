package net.minecraft.util;

import java.lang.reflect.Array;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ThreadSafeBoundList {
   public final Object[] h;
   public final Class k;
   public final ReadWriteLock o = new ReentrantReadWriteLock();
   public int c;
   public int r;

   public ThreadSafeBoundList(Class var1, int var2) {
      this.k = var1;
      this.h = (Object[]) Array.newInstance(var1, var2);
   }

   public Object s(Object var1) {
      this.o.writeLock().lock();
      this.h[this.r] = var1;
      this.r = (this.r + 1) % this.R();
      if (this.c < this.R()) {
         ++this.c;
      }

      this.o.writeLock().unlock();
      return var1;
   }

   public int R() {
      this.o.readLock().lock();
      int var1 = this.h.length;
      this.o.readLock().unlock();
      return var1;
   }

   public Object[] Q() {
      Object[] var2 = (Object[])Array.newInstance(this.k, this.c);      this.o.readLock().lock();

      for(int var3 = 0; var3 < this.c; ++var3) {
         int var4 = (this.r - this.c + var3) % this.R();
         if (var4 < 0) {
            var4 += this.R();
         }

         var2[var3] = this.h[var4];
      }

      this.o.readLock().unlock();
      return var2;
   }
}
