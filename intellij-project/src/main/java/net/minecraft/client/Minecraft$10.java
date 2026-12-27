package net.minecraft.client;

import java.util.concurrent.Callable;

public class Minecraft$10 implements Callable {
   Minecraft$10(Minecraft var1) {
   }

   public String call() throws Exception {
      String var1 = ClientBrandRetriever.getClientModName();
      return !var1.equals("vanilla") ? "Definitely; Client brand changed to '" + var1 + "'" : (Minecraft.class.getSigners() == null ? "Very likely; Jar signature invalidated" : "Probably not. Jar signature remains and client brand is untouched.");
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
