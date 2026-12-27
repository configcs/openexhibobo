package client.minecraft;

import client.gui.component.FrameTimeGraph;

public class ProfilerTimer {
   public long startTime = 0L;
   public long elapsedTime = 0L;

   public void start() {
      if (FrameTimeGraph.isActive && this.startTime == 0L) {
         this.startTime = System.nanoTime();
      }

   }

   public void stop() {
      if (FrameTimeGraph.isActive && this.startTime != 0L) {
         this.elapsedTime += System.nanoTime() - this.startTime;
         this.startTime = 0L;
      }

   }

   public void reset() {
      this.elapsedTime = 0L;
      this.startTime = 0L;
   }
}
