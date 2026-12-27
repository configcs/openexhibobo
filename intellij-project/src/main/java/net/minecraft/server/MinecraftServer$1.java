package net.minecraft.server;

import net.minecraft.util.IProgressUpdate;

public class MinecraftServer$1 implements IProgressUpdate {
   public long startTime = System.currentTimeMillis();
   public static final String a = "Converting... ";
   public static final long b = 1000L;

   MinecraftServer$1(MinecraftServer var1) {
   }

   public void displaySavingString(String var1) {
   }

   public void resetProgressAndMessage(String var1) {
   }

   public void setLoadingProgress(int var1) {
      if (System.currentTimeMillis() - this.startTime >= b) {
         this.startTime = System.currentTimeMillis();
         MinecraftServer.logger.info("Converting... " + var1 + "%");
      }

   }

   public void setDoneWorking() {
   }

   public void displayLoadingString(String var1) {
   }
}
