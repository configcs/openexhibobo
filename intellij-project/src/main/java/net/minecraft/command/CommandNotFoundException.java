package net.minecraft.command;

public class CommandNotFoundException extends CommandException {
   public static final String a = "commands.generic.notFound";

   public CommandNotFoundException() {
      this("commands.generic.notFound", new Object[0]);
   }

   public CommandNotFoundException(String var1, Object[] var2) {
      super(var1, var2);
   }
}
