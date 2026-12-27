package net.minecraft.command;

import java.util.List;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class CommandParticle extends CommandBase {
   public String getCommandName() {
      return "particle";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.particle.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 8) {
         throw new WrongUsageException("commands.particle.usage", new Object[0]);
      } else {
         boolean var4 = false;
         EnumParticleTypes var5 = null;

         for(EnumParticleTypes var9 : EnumParticleTypes.values()) {
            if (var9.hasArguments()) {
               if (var2[0].startsWith(var9.getParticleName())) {
                  var4 = true;
                  var5 = var9;
                  break;
               }
            } else if (var2[0].equals(var9.getParticleName())) {
               var4 = true;
               var5 = var9;
               break;
            }
         }

         if (!var4) {
            throw new CommandException("commands.particle.notFound", new Object[]{var2[0]});
         } else {
            String var31 = var2[0];
            Vec3 var32 = var1.getPositionVector();
            double var33 = (double)((float)parseDouble(var32.xCoord, var2[1], true));
            double var10 = (double)((float)parseDouble(var32.yCoord, var2[2], true));
            double var12 = (double)((float)parseDouble(var32.zCoord, var2[3], true));
            double var14 = (double)((float)parseDouble(var2[4]));
            double var16 = (double)((float)parseDouble(var2[5]));
            double var18 = (double)((float)parseDouble(var2[6]));
            double var20 = (double)((float)parseDouble(var2[7]));
            int var22 = 0;
            if (var2.length > 8) {
               var22 = parseInt(var2[8], 0);
            }

            boolean var23 = false;
            if (var2.length > 9 && "force".equals(var2[9])) {
               var23 = true;
            }

            World var24 = var1.getEntityWorld();
            if (var24 instanceof WorldServer) {
               WorldServer var25 = (WorldServer)var24;
               int[] var26 = new int[var5.getArgumentCount()];
               if (var5.hasArguments()) {
                  String[] var27 = var2[0].split("_", 3);
                  int var28 = 1;
                  if (var28 < var27.length) {
                     try {
                        var26[var28 - 1] = Integer.parseInt(var27[var28]);
                     } catch (NumberFormatException var30) {
                        throw new CommandException("commands.particle.notFound", new Object[]{var2[0]});
                     }

                     ++var28;
                  }
               }

               var25.spawnParticle(var5, var23, var33, var10, var12, var22, var14, var16, var18, var20, var26);
               notifyOperators(var1, this, "commands.particle.success", new Object[]{var31, Math.max(var22, 1)});
            }

         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, EnumParticleTypes.getParticleNames()) : (var2.length > 1 && var2.length <= 4 ? l(var2, 1, var3) : (var2.length == 10 ? getListOfStringsMatchingLastWord(var2, new String[]{"normal", "force"}) : null));
   }
}
