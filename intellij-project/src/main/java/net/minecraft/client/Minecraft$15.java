package net.minecraft.client;

import java.util.concurrent.Callable;
import net.minecraft.client.renderer.OpenGlHelper;

public class Minecraft$15 implements Callable {
   Minecraft$15(Minecraft var1) {
   }

   public String call() {
      return OpenGlHelper.getCpu();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
