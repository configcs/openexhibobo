package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandOp extends CommandBase {
   public String getCommandName() {
      return "op";
   }

   public int getRequiredPermissionLevel() {
      return 3;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.op.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length == 1 && var2[0].length() > 0) {
         MinecraftServer var4 = MinecraftServer.getServer();
         GameProfile var5 = var4.getPlayerProfileCache().getGameProfileForUsername(var2[0]);
         if (var5 == null) {
            throw new CommandException("commands.op.failed", new Object[]{var2[0]});
         } else {
            var4.getConfigurationManager().addOp(var5);
            notifyOperators(var1, this, "commands.op.success", new Object[]{var2[0]});
         }
      } else {
         throw new WrongUsageException("commands.op.usage", new Object[0]);
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      if (var2.length == 1) {
         String var5 = var2[var2.length - 1];
         ArrayList var6 = Lists.newArrayList();

         for(GameProfile var10 : MinecraftServer.getServer().getGameProfiles()) {
            if (!MinecraftServer.getServer().getConfigurationManager().canSendCommands(var10) && doesStringStartWith(var5, var10.getName())) {
               var6.add(var10.getName());
            }
         }

         return var6;
      } else {
         return null;
      }
   }
}
