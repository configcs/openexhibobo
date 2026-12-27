package net.minecraft.client;

import java.util.concurrent.Callable;
import org.lwjgl.opengl.GL11;

public class Minecraft$7 implements Callable {
   Minecraft$7(Minecraft var1) {
   }

   public String call() {
      String var10000 = GL11.glGetString(7937);
      return var10000 + " GL version " + GL11.glGetString(7938) + ", " + GL11.glGetString(7936);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
