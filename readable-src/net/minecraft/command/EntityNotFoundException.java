package net.minecraft.command;

public class EntityNotFoundException extends CommandException {
   public static final String a = "commands.generic.entity.notFound";

   public EntityNotFoundException() {
      this("commands.generic.entity.notFound", new Object[0]);
   }

   public EntityNotFoundException(String var1, Object[] var2) {
      super(var1, var2);
   }
}
