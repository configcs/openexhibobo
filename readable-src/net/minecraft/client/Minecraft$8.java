package net.minecraft.client;

import java.util.concurrent.Callable;
import net.minecraft.client.renderer.OpenGlHelper;

public class Minecraft$8 implements Callable {
   Minecraft$8(Minecraft var1) {
   }

   public String call() {
      return OpenGlHelper.getLogText();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
