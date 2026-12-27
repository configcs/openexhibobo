package net.minecraft.command;

import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameRules$ValueType;

public class CommandGameRule extends CommandBase {
   public String getCommandName() {
      return "gamerule";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.gamerule.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      GameRules var4 = this.getGameRules();
      String var5 = var2.length > 0 ? var2[0] : "";
      String var6 = var2.length > 1 ? buildString(var2, 1) : "";
      switch (var2.length) {
         case 0:
            var1.addChatMessage(new ChatComponentText(joinNiceString(var4.getRules())));
         case 1:
            if (!var4.hasRule(var5)) {
               throw new CommandException("commands.gamerule.norule", new Object[]{var5});
            } else {
               String var7 = var4.getString(var5);
               var1.addChatMessage((new ChatComponentText(var5)).appendText(" = ").appendText(var7));
               var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, var4.getInt(var5));
            }
         default:
            if (var4.areSameType(var5, GameRules$ValueType.BOOLEAN_VALUE) && !"true".equals(var6) && !"false".equals(var6)) {
               throw new CommandException("commands.generic.boolean.invalid", new Object[]{var6});
            } else {
               var4.setOrCreateGameRule(var5, var6);
               y(var4, var5);
               notifyOperators(var1, this, "commands.gamerule.success", new Object[0]);
            }
      }
   }

   public static void y(GameRules var0, String var1) {
      if ("reducedDebugInfo".equals(var1)) {
         byte var3 = (byte)(var0.getBoolean(var1) ? 22 : 23);
         Iterator var4 = MinecraftServer.getServer().getConfigurationManager().getPlayerList().iterator();
         if (var4.hasNext()) {
            EntityPlayerMP var5 = (EntityPlayerMP)var4.next();
            var5.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(var5, var3));
         }
      }

   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      if (var2.length == 1) {
         return getListOfStringsMatchingLastWord(var2, this.getGameRules().getRules());
      } else {
         if (var2.length == 2) {
            GameRules var4 = this.getGameRules();
            if (var4.areSameType(var2[0], GameRules$ValueType.BOOLEAN_VALUE)) {
               return getListOfStringsMatchingLastWord(var2, new String[]{"true", "false"});
            }
         }

         return null;
      }
   }

   public GameRules getGameRules() {
      return MinecraftServer.getServer().worldServerForDimension(0).getGameRules();
   }
}
