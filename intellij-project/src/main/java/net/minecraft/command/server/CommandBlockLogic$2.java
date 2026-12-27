package net.minecraft.command.server;

import java.util.concurrent.Callable;

public class CommandBlockLogic$2 implements Callable {
   final CommandBlockLogic o;

   CommandBlockLogic$2(CommandBlockLogic var1) {
      this.o = var1;
   }

   public String call() throws Exception {
      return this.o.getName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
