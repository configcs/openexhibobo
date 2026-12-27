package client.util;

import exhibition.module.impl.gta.ZombieAim;
import java.util.concurrent.ArrayBlockingQueue;

public class MouseSmoothing {
   public final ArrayBlockingQueue arrayBlockingQueue;
   public int lastTick;
   public float movementYaw;
   final ZombieAim zombieAim;

   public MouseSmoothing(ZombieAim var1, double var2, double var4) {
      this.zombieAim = var1;
      this.arrayBlockingQueue = new ArrayBlockingQueue(10);
      this.movementYaw = 0.0F;
      this.arrayBlockingQueue.add(new double[]{var2, var4});
   }

   public void addMovement(double var1, double var3, int var5) {
      int var7 = var5 - this.lastTick;
      if (var5 - this.lastTick > 3) {
         this.arrayBlockingQueue.clear();
      }

      while(this.arrayBlockingQueue.remainingCapacity() == 0 || this.arrayBlockingQueue.size() > ((Number)this.zombieAim.buffer.getValue()).intValue()) {
         this.arrayBlockingQueue.remove();
      }

      float var8 = RotationUtil.getYawDeltaTo(var1, var3, this.movementYaw);
      this.movementYaw += var8;
      if (var8 >= 45.0F) {
         while(this.arrayBlockingQueue.size() >= 2) {
            this.arrayBlockingQueue.remove();
         }
      }

      if (var1 != (double)0.0F && var3 != (double)0.0F) {
         this.lastTick = var5;
      }

      this.arrayBlockingQueue.add(new double[]{var1 / (double)var7, var3 / (double)var7});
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
