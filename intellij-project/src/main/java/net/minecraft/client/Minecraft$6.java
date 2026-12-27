package net.minecraft.client;

import java.util.concurrent.Callable;
import org.lwjgl.Sys;

public class Minecraft$6 implements Callable {
   Minecraft$6(Minecraft var1) {
   }

   public String call() {
      return Sys.getVersion();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
