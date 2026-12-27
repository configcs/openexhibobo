package client.util;

import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;

public class PositionSampleBuffer {
   public final ArrayBlockingQueue arrayBlockingQueue = new ArrayBlockingQueue(5);
   public int lastSampleTick;

   public PositionSampleBuffer(double var1, double var3) {
      this.arrayBlockingQueue.add(new double[]{var1, var3});
   }

   public void addSample(double var1, double var3, int var5) {
      double var6 = (double)net.minecraft.util.MathHelper.sqrt_double(var1 * var1 + var3 * var3);
      if (var6 >= (double)5.0F) {
         if (this.arrayBlockingQueue.remainingCapacity() == 0) {
            this.arrayBlockingQueue.remove();
         }

         this.arrayBlockingQueue.add(new double[]{(double)0.0F, (double)0.0F});
      } else {
         if (var5 - this.lastSampleTick > 5) {
            this.arrayBlockingQueue.clear();
         }

         if (this.arrayBlockingQueue.remainingCapacity() == 0) {
            this.arrayBlockingQueue.remove();
         }

         this.lastSampleTick = var5;
         this.arrayBlockingQueue.add(new double[]{var1, var3});
      }
   }

   public double[] getValArray() {
      int var2 = this.arrayBlockingQueue.size();
      double var3 = (double)0.0F;
      double var5 = (double)0.0F;
      Iterator var7 = this.arrayBlockingQueue.iterator();
      if (var7.hasNext()) {
         double[] var8 = (double[])var7.next();
         var3 += var8[0];
         var5 += var8[1];
      }

      return new double[]{var3 / (double)var2, var5 / (double)var2};
   }
}
