package net.minecraft.command;

public class PlayerNotFoundException extends CommandException {
   public static final String a = "commands.generic.player.notFound";

   public PlayerNotFoundException() {
      this("commands.generic.player.notFound", new Object[0]);
   }

   public PlayerNotFoundException(String var1, Object[] var2) {
      super(var1, var2);
   }
}
