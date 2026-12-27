package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandEffect extends CommandBase {
   public static final long d = 1645055350057943616L;

   public String getCommandName() {
      return "effect";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.effect.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 2) {
         throw new WrongUsageException("commands.effect.usage", new Object[0]);
      } else {
         EntityLivingBase var4 = (EntityLivingBase)getEntity(var1, var2[0], EntityLivingBase.class);
         if (var2[1].equals("clear")) {
            if (var4.getActivePotionEffects().isEmpty()) {
               throw new CommandException("commands.effect.failure.notActive.all", new Object[]{var4.getName()});
            }

            var4.clearActivePotions();
            notifyOperators(var1, this, "commands.effect.success.removed.all", new Object[]{var4.getName()});
         }

         int var5;
         try {
            var5 = parseInt(var2[1], 1);
         } catch (NumberInvalidException var12) {
            Potion var7 = Potion.getPotionFromResourceLocation(var2[1]);
            if (var7 == null) {
               throw var12;
            }

            var5 = var7.id;
         }

         int var6 = 600;
         int var13 = 30;
         int var8 = 0;
         if (var5 >= 0 && var5 < Potion.potionTypes.length && Potion.potionTypes[var5] != null) {
            Potion var9 = Potion.potionTypes[var5];
            if (var2.length >= 3) {
               var13 = parseInt(var2[2], 0, (int)d);
               if (var9.isInstant()) {
                  ;
               }

               var6 = var13 * 20;
            }

            if (var9.isInstant()) {
               var6 = 1;
            }

            if (var2.length >= 4) {
               var8 = parseInt(var2[3], 0, 255);
            }

            boolean var10 = true;
            if (var2.length >= 5 && "true".equalsIgnoreCase(var2[4])) {
               var10 = false;
            }

            if (var13 > 0) {
               PotionEffect var11 = new PotionEffect(var5, var6, var8, false, var10);
               var4.addPotionEffect(var11);
               notifyOperators(var1, this, "commands.effect.success", new Object[]{new ChatComponentTranslation(var11.getEffectName(), new Object[0]), var5, var8, var4.getName(), var13});
            }

            if (var4.isPotionActive(var5)) {
               var4.removePotionEffect(var5);
               notifyOperators(var1, this, "commands.effect.success.removed", new Object[]{new ChatComponentTranslation(var9.getName(), new Object[0]), var4.getName()});
            }

            throw new CommandException("commands.effect.failure.notActive", new Object[]{new ChatComponentTranslation(var9.getName(), new Object[0]), var4.getName()});
         } else {
            throw new NumberInvalidException("commands.effect.notFound", new Object[]{var5});
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, this.getAllUsernames()) : (var2.length == 2 ? getListOfStringsMatchingLastWord(var2, Potion.getPotionLocations()) : (var2.length == 5 ? getListOfStringsMatchingLastWord(var2, new String[]{"true", "false"}) : null));
   }

   public String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 0;
   }
}
