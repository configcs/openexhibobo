package net.minecraft.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CommandSpreadPlayers extends CommandBase {
   public String getCommandName() {
      return "spreadplayers";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.spreadplayers.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 6) {
         throw new WrongUsageException("commands.spreadplayers.usage", new Object[0]);
      } else {
         int var4 = 0;
         BlockPos var5 = var1.getPosition();
         double var6 = parseDouble((double)var5.getX(), var2[var4++], true);
         double var8 = parseDouble((double)var5.getZ(), var2[var4++], true);
         double var10 = parseDouble(var2[var4++], (double)0.0F);
         double var12 = parseDouble(var2[var4++], var10 + (double)1.0F);
         boolean var14 = parseBoolean(var2[var4++]);
         ArrayList var15 = Lists.newArrayList();
         if (var4 < var2.length) {
            String var16 = var2[var4++];
            if (PlayerSelector.hasArguments(var16)) {
               List var17 = PlayerSelector.matchEntities(var1, var16, Entity.class);
               if (var17.size() == 0) {
                  throw new EntityNotFoundException();
               }

               var15.addAll(var17);
            }

            EntityPlayerMP var24 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(var16);
            if (var24 == null) {
               throw new PlayerNotFoundException();
            }

            var15.add(var24);
         }

         var1.setCommandStat(CommandResultStats$Type.AFFECTED_ENTITIES, var15.size());
         if (var15.isEmpty()) {
            throw new EntityNotFoundException();
         } else {
            var1.addChatMessage(new ChatComponentTranslation("commands.spreadplayers.spreading." + (var14 ? "teams" : "players"), new Object[]{var15.size(), var12, var6, var8, var10}));
            this.l(var1, var15, new CommandSpreadPlayers$Position(var6, var8), var10, var12, ((Entity)var15.get(0)).worldObj, var14);
         }
      }
   }

   public void l(ICommandSender var1, List var2, CommandSpreadPlayers$Position var3, double var4, double var6, World var8, boolean var9) throws CommandException {
      Random var10 = new Random();
      double var11 = var3.Q - var6;
      double var13 = var3.l - var6;
      double var15 = var3.Q + var6;
      double var17 = var3.l + var6;
      CommandSpreadPlayers$Position[] var19 = this.U(var10, var9 ? this.C(var2) : var2.size(), var11, var13, var15, var17);
      int var20 = this.l(var3, var4, var8, var10, var11, var13, var15, var17, var19, var9);
      double var21 = this.x(var2, var8, var19, var9);
      notifyOperators(var1, this, "commands.spreadplayers.success." + (var9 ? "teams" : "players"), new Object[]{var19.length, var3.Q, var3.l});
      if (var19.length > 1) {
         var1.addChatMessage(new ChatComponentTranslation("commands.spreadplayers.info." + (var9 ? "teams" : "players"), new Object[]{String.format("%.2f", var21), var20}));
      }

   }

   public int C(List var1) {
      HashSet var3 = Sets.newHashSet();
      Iterator var4 = var1.iterator();
      if (var4.hasNext()) {
         Entity var5 = (Entity)var4.next();
         if (var5 instanceof EntityPlayer) {
            var3.add(((EntityPlayer)var5).getTeam());
         }

         var3.add((Team)null);
      }

      return var3.size();
   }

   public int l(CommandSpreadPlayers$Position var1, double var2, World var4, Random var5, double var6, double var8, double var10, double var12, CommandSpreadPlayers$Position[] var14, boolean var15) throws CommandException {
      boolean var17 = true;
      double var18 = (double)Float.MAX_VALUE;
      int var20 = 0;
      if (var20 < 10000 && var17) {
         var17 = false;
         var18 = (double)Float.MAX_VALUE;
         int var21 = 0;
         if (var21 < var14.length) {
            CommandSpreadPlayers$Position var22 = var14[var21];
            int var23 = 0;
            CommandSpreadPlayers$Position var24 = new CommandSpreadPlayers$Position();
            int var25 = 0;
            if (var25 < var14.length) {
               if (var21 != var25) {
                  CommandSpreadPlayers$Position var26 = var14[var25];
                  double var27 = var22.B(var26);
                  var18 = Math.min(var27, var18);
                  if (var27 < var2) {
                     ++var23;
                     var24.Q += var26.Q - var22.Q;
                     var24.l += var26.l - var22.l;
                  }
               }

               ++var25;
            }

            if (var23 > 0) {
               var24.Q /= (double)var23;
               var24.l /= (double)var23;
               double var37 = (double)var24.y();
               if (var37 > (double)0.0F) {
                  var24.n();
                  var22.h(var24);
               }

               var22.A(var5, var6, var8, var10, var12);
               var17 = true;
            }

            if (var22.G(var6, var8, var10, var12)) {
               var17 = true;
            }

            ++var21;
         }

         if (!var17) {
            int var32 = var14.length;
            int var33 = 0;
            if (var33 < var32) {
               CommandSpreadPlayers$Position var35 = var14[var33];
               if (!var35.r(var4)) {
                  var35.A(var5, var6, var8, var10, var12);
                  var17 = true;
               }

               ++var33;
            }
         }

         ++var20;
      }

      if (var20 >= 10000) {
         throw new CommandException("commands.spreadplayers.failure." + (var15 ? "teams" : "players"), new Object[]{var14.length, var1.Q, var1.l, String.format("%.2f", var18)});
      } else {
         return var20;
      }
   }

   public double x(List var1, World var2, CommandSpreadPlayers$Position[] var3, boolean var4) {
      double var6 = (double)0.0F;
      int var8 = 0;
      HashMap var9 = Maps.newHashMap();
      int var10 = 0;
      if (var10 < var1.size()) {
         Entity var11 = (Entity)var1.get(var10);
         if (var4) {
            Team var13 = var11 instanceof EntityPlayer ? ((EntityPlayer)var11).getTeam() : null;
            if (!var9.containsKey(var13)) {
               var9.put(var13, var3[var8++]);
            }

            CommandSpreadPlayers$Position var12 = (CommandSpreadPlayers$Position)var9.get(var13);
         }

         CommandSpreadPlayers$Position var21 = var3[var8++];
         var11.setPositionAndUpdate((double)((float)MathHelper.floorDouble(var21.Q) + 0.5F), (double)var21.G(var2), (double)MathHelper.floorDouble(var21.l) + (double)0.5F);
         double var22 = Double.MAX_VALUE;
         int var15 = 0;
         if (var15 < var3.length) {
            if (var21 != var3[var15]) {
               double var16 = var21.B(var3[var15]);
               var22 = Math.min(var16, var22);
            }

            ++var15;
         }

         var6 += var22;
         ++var10;
      }

      var6 /= (double)var1.size();
      return var6;
   }

   public CommandSpreadPlayers$Position[] U(Random var1, int var2, double var3, double var5, double var7, double var9) {
      CommandSpreadPlayers$Position[] var12 = new CommandSpreadPlayers$Position[var2];
      int var13 = 0;
      if (var13 < var12.length) {
         CommandSpreadPlayers$Position var14 = new CommandSpreadPlayers$Position();
         var14.A(var1, var3, var5, var7, var9);
         var12[var13] = var14;
         ++var13;
      }

      return var12;
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length >= 1 && var2.length <= 2 ? J(var2, 0, var3) : null;
   }
}
