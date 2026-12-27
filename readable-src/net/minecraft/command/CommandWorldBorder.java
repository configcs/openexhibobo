package net.minecraft.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.border.WorldBorder;

public class CommandWorldBorder extends CommandBase {
   public String getCommandName() {
      return "worldborder";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.worldborder.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 1) {
         throw new WrongUsageException("commands.worldborder.usage", new Object[0]);
      } else {
         WorldBorder var4 = this.getWorldBorder();
         if (var2[0].equals("set")) {
            if (var2.length != 2 && var2.length != 3) {
               throw new WrongUsageException("commands.worldborder.set.usage", new Object[0]);
            }

            double var5 = var4.getTargetSize();
            double var7 = parseDouble(var2[1], (double)1.0F, (double)6.0E7F);
            long var9 = var2.length > 2 ? parseLong(var2[2], 0L, 9223372036854775L) * 1000L : 0L;
            if (var9 > 0L) {
               var4.setTransition(var5, var7, var9);
               if (var5 > var7) {
                  notifyOperators(var1, this, "commands.worldborder.setSlowly.shrink.success", new Object[]{String.format("%.1f", var7), String.format("%.1f", var5), Long.toString(var9 / 1000L)});
               }

               notifyOperators(var1, this, "commands.worldborder.setSlowly.grow.success", new Object[]{String.format("%.1f", var7), String.format("%.1f", var5), Long.toString(var9 / 1000L)});
            }

            var4.setTransition(var7);
            notifyOperators(var1, this, "commands.worldborder.set.success", new Object[]{String.format("%.1f", var7), String.format("%.1f", var5)});
         }

         if (var2[0].equals("add")) {
            if (var2.length != 2 && var2.length != 3) {
               throw new WrongUsageException("commands.worldborder.add.usage", new Object[0]);
            }

            double var11 = var4.getDiameter();
            double var19 = var11 + parseDouble(var2[1], -var11, (double)6.0E7F - var11);
            long var22 = var4.getTimeUntilTarget() + (var2.length > 2 ? parseLong(var2[2], 0L, 9223372036854775L) * 1000L : 0L);
            if (var22 > 0L) {
               var4.setTransition(var11, var19, var22);
               if (var11 > var19) {
                  notifyOperators(var1, this, "commands.worldborder.setSlowly.shrink.success", new Object[]{String.format("%.1f", var19), String.format("%.1f", var11), Long.toString(var22 / 1000L)});
               }

               notifyOperators(var1, this, "commands.worldborder.setSlowly.grow.success", new Object[]{String.format("%.1f", var19), String.format("%.1f", var11), Long.toString(var22 / 1000L)});
            }

            var4.setTransition(var19);
            notifyOperators(var1, this, "commands.worldborder.set.success", new Object[]{String.format("%.1f", var19), String.format("%.1f", var11)});
         }

         if (var2[0].equals("center")) {
            if (var2.length != 3) {
               throw new WrongUsageException("commands.worldborder.center.usage", new Object[0]);
            }

            BlockPos var12 = var1.getPosition();
            double var6 = parseDouble((double)var12.getX() + (double)0.5F, var2[1], true);
            double var8 = parseDouble((double)var12.getZ() + (double)0.5F, var2[2], true);
            var4.setCenter(var6, var8);
            notifyOperators(var1, this, "commands.worldborder.center.success", new Object[]{var6, var8});
         }

         if (var2[0].equals("damage")) {
            if (var2.length < 2) {
               throw new WrongUsageException("commands.worldborder.damage.usage", new Object[0]);
            }

            if (var2[1].equals("buffer")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.worldborder.damage.buffer.usage", new Object[0]);
               }

               double var13 = parseDouble(var2[2], (double)0.0F);
               double var20 = var4.O();
               var4.m(var13);
               notifyOperators(var1, this, "commands.worldborder.damage.buffer.success", new Object[]{String.format("%.1f", var13), String.format("%.1f", var20)});
            }

            if (!var2[1].equals("amount")) {
               return;
            }

            if (var2.length != 3) {
               throw new WrongUsageException("commands.worldborder.damage.amount.usage", new Object[0]);
            }

            double var14 = parseDouble(var2[2], (double)0.0F);
            double var21 = var4.z();
            var4.k(var14);
            notifyOperators(var1, this, "commands.worldborder.damage.amount.success", new Object[]{String.format("%.2f", var14), String.format("%.2f", var21)});
         }

         if (var2[0].equals("warning")) {
            if (var2.length < 2) {
               throw new WrongUsageException("commands.worldborder.warning.usage", new Object[0]);
            }

            int var15 = parseInt(var2[2], 0);
            if (var2[1].equals("time")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.worldborder.warning.time.usage", new Object[0]);
               }

               int var17 = var4.C();
               var4.H(var15);
               notifyOperators(var1, this, "commands.worldborder.warning.time.success", new Object[]{var15, var17});
            }

            if (var2[1].equals("distance")) {
               if (var2.length != 3) {
                  throw new WrongUsageException("commands.worldborder.warning.distance.usage", new Object[0]);
               }

               int var18 = var4.e();
               var4.G(var15);
               notifyOperators(var1, this, "commands.worldborder.warning.distance.success", new Object[]{var15, var18});
            }
         }

         if (!var2[0].equals("get")) {
            throw new WrongUsageException("commands.worldborder.usage", new Object[0]);
         } else {
            double var16 = var4.getDiameter();
            var1.setCommandStat(CommandResultStats$Type.QUERY_RESULT, MathHelper.floorDouble(var16 + (double)0.5F));
            var1.addChatMessage(new ChatComponentTranslation("commands.worldborder.get.success", new Object[]{String.format("%.0f", var16)}));
         }
      }
   }

   public WorldBorder getWorldBorder() {
      return MinecraftServer.getServer().worldServers[0].getWorldBorder();
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"set", "center", "damage", "warning", "add", "get"}) : (var2.length == 2 && var2[0].equals("damage") ? getListOfStringsMatchingLastWord(var2, new String[]{"buffer", "amount"}) : (var2.length >= 2 && var2.length <= 3 && var2[0].equals("center") ? J(var2, 1, var3) : (var2.length == 2 && var2[0].equals("warning") ? getListOfStringsMatchingLastWord(var2, new String[]{"time", "distance"}) : null)));
   }
}
