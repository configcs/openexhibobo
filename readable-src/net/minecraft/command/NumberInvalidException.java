package net.minecraft.command;

public class NumberInvalidException extends CommandException {
   public static final String a = "commands.generic.num.invalid";

   public NumberInvalidException() {
      this("commands.generic.num.invalid", new Object[0]);
   }

   public NumberInvalidException(String var1, Object[] var2) {
      super(var1, var2);
   }
}
