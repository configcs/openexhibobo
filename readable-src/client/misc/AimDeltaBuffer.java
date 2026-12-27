package client.misc;

import client.util.RotationUtil;
import exhibition.module.impl.gta.Aimbot;
import java.util.concurrent.ArrayBlockingQueue;

public class AimDeltaBuffer {
   public final ArrayBlockingQueue arrayBlockingQueue;
   public int lastNonZeroTime;
   public float accumulatedAngle;
   final Aimbot aimbot;

   public AimDeltaBuffer(Aimbot var1, double var2, double var4) {
      this.aimbot = var1;
      this.arrayBlockingQueue = new ArrayBlockingQueue(10);
      this.accumulatedAngle = 0.0F;
      this.arrayBlockingQueue.add(new double[]{var2, var4});
   }

   public void addSample(double var1, double var3, int var5) {
      if (!(Math.hypot(var1, var3) > (double)1.0F) && Math.hypot(var1, var3) != (double)0.0F) {
         int var7 = var5 - this.lastNonZeroTime;
         if (var7 > 2) {
            this.arrayBlockingQueue.clear();
         }

         while(this.arrayBlockingQueue.remainingCapacity() == 0 || this.arrayBlockingQueue.size() > ((Number)this.aimbot.buffer.getValue()).intValue()) {
            this.arrayBlockingQueue.remove();
         }

         float var8 = RotationUtil.getYawDeltaTo(var1, var3, this.accumulatedAngle);
         this.accumulatedAngle += var8;
         if (var8 >= 120.0F && this.arrayBlockingQueue.size() > 1) {
            this.arrayBlockingQueue.remove();
         }

         if (var1 != (double)0.0F && var3 != (double)0.0F) {
            this.lastNonZeroTime = var5;
         }

         this.arrayBlockingQueue.add(new double[]{var1 / (double)var7, var3 / (double)var7});
      } else {
         this.arrayBlockingQueue.clear();
      }
   }

   public double[] getValArray() {
      int var2 = this.arrayBlockingQueue.size();
      double var3 = (double)0.0F;
      double var5 = (double)0.0F;

      for(double[] var8 : client.util.DecompilerRuntime.<double[]>asIterable(this.arrayBlockingQueue)) {
         var3 += var8[0];
         var5 += var8[1];
      }

      return new double[]{var3 / (double)var2, var5 / (double)var2};
   }
}
