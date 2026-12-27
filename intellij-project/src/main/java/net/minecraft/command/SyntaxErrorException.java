package net.minecraft.command;

public class SyntaxErrorException extends CommandException {
   public static final String a = "commands.generic.snytax";

   public SyntaxErrorException() {
      this("commands.generic.snytax", new Object[0]);
   }

   public SyntaxErrorException(String var1, Object[] var2) {
      super(var1, var2);
   }
}
