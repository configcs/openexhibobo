package net.minecraft.world.storage;

import java.util.concurrent.Callable;

public class WorldInfo$9 implements Callable {
   final WorldInfo this$0;
   public static final String a = "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b";

   WorldInfo$9(WorldInfo var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      return String.format("Game mode: %s (ID %d). Hardcore: %b. Cheats: %b", this.this$0.theGameType.getName(), this.this$0.theGameType.getID(), this.this$0.hardcore, this.this$0.allowCommands);
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
