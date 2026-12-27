package net.minecraft.command.server;

import java.util.concurrent.Callable;

public class CommandBlockLogic$1 implements Callable {
   final CommandBlockLogic K;

   CommandBlockLogic$1(CommandBlockLogic var1) {
      this.K = var1;
   }

   public String call() throws Exception {
      return this.K.getCommand();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
