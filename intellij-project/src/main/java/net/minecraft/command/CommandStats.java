package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandStats extends CommandBase {
   public String getCommandName() {
      return "stats";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.stats.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 1) {
         throw new WrongUsageException("commands.stats.usage", new Object[0]);
      } else {
         if (var2[0].equals("entity")) {
            boolean var4 = false;
         }

         if (!var2[0].equals("block")) {
            throw new WrongUsageException("commands.stats.usage", new Object[0]);
         } else {
            boolean var12 = true;
            if (var12) {
               if (var2.length < 5) {
                  throw new WrongUsageException("commands.stats.block.usage", new Object[0]);
               }

               boolean var5 = true;
            }

            if (var2.length < 3) {
               throw new WrongUsageException("commands.stats.entity.usage", new Object[0]);
            } else {
               int var13 = 2;
               String var6 = var2[var13++];
               if ("set".equals(var6)) {
                  if (var2.length < var13 + 3) {
                     if (var13 == 5) {
                        throw new WrongUsageException("commands.stats.block.set.usage", new Object[0]);
                     }

                     throw new WrongUsageException("commands.stats.entity.set.usage", new Object[0]);
                  }
               } else {
                  if (!"clear".equals(var6)) {
                     throw new WrongUsageException("commands.stats.usage", new Object[0]);
                  }

                  if (var2.length < var13 + 1) {
                     if (var13 == 5) {
                        throw new WrongUsageException("commands.stats.block.clear.usage", new Object[0]);
                     }

                     throw new WrongUsageException("commands.stats.entity.clear.usage", new Object[0]);
                  }
               }

               CommandResultStats$Type var7 = CommandResultStats$Type.getTypeByName(var2[var13++]);
               if (var7 == null) {
                  throw new CommandException("commands.stats.failed", new Object[0]);
               } else {
                  World var8 = var1.getEntityWorld();
                  if (var12) {
                     BlockPos var10 = parseBlockPos(var1, var2, 1, false);
                     TileEntity var11 = var8.getTileEntity(var10);
                     if (var11 == null) {
                        throw new CommandException("commands.stats.noCompatibleBlock", new Object[]{var10.getX(), var10.getY(), var10.getZ()});
                     }

                     if (var11 instanceof TileEntityCommandBlock) {
                        CommandResultStats var9 = ((TileEntityCommandBlock)var11).getCommandResultStats();
                     }

                     if (!(var11 instanceof TileEntitySign)) {
                        throw new CommandException("commands.stats.noCompatibleBlock", new Object[]{var10.getX(), var10.getY(), var10.getZ()});
                     }

                     CommandResultStats var17 = ((TileEntitySign)var11).getStats();
                  }

                  Entity var19 = getEntity(var1, var2[1]);
                  CommandResultStats var18 = var19.getCommandStats();
                  if ("set".equals(var6)) {
                     String var20 = var2[var13++];
                     String var22 = var2[var13];
                     if (var20.length() == 0 || var22.length() == 0) {
                        throw new CommandException("commands.stats.failed", new Object[0]);
                     }

                     CommandResultStats.setScoreBoardStat(var18, var7, var20, var22);
                     notifyOperators(var1, this, "commands.stats.success", new Object[]{var7.getTypeName(), var22, var20});
                  }

                  if ("clear".equals(var6)) {
                     CommandResultStats.setScoreBoardStat(var18, var7, (String)null, (String)null);
                     notifyOperators(var1, this, "commands.stats.cleared", new Object[]{var7.getTypeName()});
                  }

                  if (var12) {
                     BlockPos var21 = parseBlockPos(var1, var2, 1, false);
                     TileEntity var23 = var8.getTileEntity(var21);
                     var23.markDirty();
                  }

               }
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, new String[]{"entity", "block"}) : (var2.length == 2 && var2[0].equals("entity") ? getListOfStringsMatchingLastWord(var2, this.g()) : (var2.length >= 2 && var2.length <= 4 && var2[0].equals("block") ? l(var2, 1, var3) : ((var2.length != 3 || !var2[0].equals("entity")) && (var2.length != 5 || !var2[0].equals("block")) ? ((var2.length != 4 || !var2[0].equals("entity")) && (var2.length != 6 || !var2[0].equals("block")) ? (var2.length == 6 && var2[0].equals("entity") || var2.length == 8 && var2[0].equals("block") ? getListOfStringsMatchingLastWord(var2, this.z()) : null) : getListOfStringsMatchingLastWord(var2, CommandResultStats$Type.getTypeNames())) : getListOfStringsMatchingLastWord(var2, new String[]{"set", "clear"}))));
   }

   public String[] g() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   public List z() {
      Collection var2 = MinecraftServer.getServer().worldServerForDimension(0).getScoreboard().getScoreObjectives();
      ArrayList var3 = Lists.newArrayList();
      Iterator var4 = var2.iterator();
      if (var4.hasNext()) {
         ScoreObjective var5 = (ScoreObjective)var4.next();
         if (!var5.getCriteria().isReadOnly()) {
            var3.add(var5.B());
         }
      }

      return var3;
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var1.length > 0 && var1[0].equals("entity") && var2 == 1;
   }
}
