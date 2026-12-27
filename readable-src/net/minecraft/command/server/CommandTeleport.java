package net.minecraft.command.server;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandBase$CoordinateArg;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S08PacketPlayerPosLook$EnumFlags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class CommandTeleport extends CommandBase {
   public String getCommandName() {
      return "tp";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.tp.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 1) {
         throw new WrongUsageException("commands.tp.usage", new Object[0]);
      } else {
         byte var4 = 0;
         Object var5;
         if (var2.length != 2 && var2.length != 4 && var2.length != 6) {
            var5 = getCommandSenderAsPlayer(var1);
         } else {
            var5 = getEntity(var1, var2[0]);
            var4 = 1;
         }

         if (var2.length != 1 && var2.length != 2) {
            if (var2.length < var4 + 3) {
               throw new WrongUsageException("commands.tp.usage", new Object[0]);
            }

            if (((Entity)var5).worldObj != null) {
               int var15 = var4 + 1;
               CommandBase$CoordinateArg var7 = parseCoordinate(((Entity)var5).posX, var2[var4], true);
               CommandBase$CoordinateArg var8 = parseCoordinate(((Entity)var5).posY, var2[var15++], 0, 0, false);
               CommandBase$CoordinateArg var9 = parseCoordinate(((Entity)var5).posZ, var2[var15++], true);
               CommandBase$CoordinateArg var10 = parseCoordinate((double)((Entity)var5).rotationYaw, var2.length > var15 ? var2[var15++] : "~", false);
               CommandBase$CoordinateArg var11 = parseCoordinate((double)((Entity)var5).rotationPitch, var2.length > var15 ? var2[var15] : "~", false);
               if (var5 instanceof EntityPlayerMP) {
                  EnumSet var18 = EnumSet.noneOf(S08PacketPlayerPosLook$EnumFlags.class);
                  if (var7.W()) {
                     var18.add(S08PacketPlayerPosLook$EnumFlags.X);
                  }

                  if (var8.W()) {
                     var18.add(S08PacketPlayerPosLook$EnumFlags.Y);
                  }

                  if (var9.W()) {
                     var18.add(S08PacketPlayerPosLook$EnumFlags.Z);
                  }

                  if (var11.W()) {
                     var18.add(S08PacketPlayerPosLook$EnumFlags.X_ROT);
                  }

                  if (var10.W()) {
                     var18.add(S08PacketPlayerPosLook$EnumFlags.Y_ROT);
                  }

                  float var19 = (float)var10.J();
                  if (!var10.W()) {
                     var19 = MathHelper.wrapAngleTo180_float(var19);
                  }

                  float var14 = (float)var11.J();
                  if (!var11.W()) {
                     var14 = MathHelper.wrapAngleTo180_float(var14);
                  }

                  if (var14 > 90.0F || var14 < -90.0F) {
                     var14 = MathHelper.wrapAngleTo180_float(180.0F - var14);
                     var19 = MathHelper.wrapAngleTo180_float(var19 + 180.0F);
                  }

                  ((Entity)var5).mountEntity((Entity)null);
                  ((EntityPlayerMP)var5).playerNetServerHandler.setPlayerLocation(var7.J(), var8.J(), var9.J(), var19, var14, var18);
                  ((Entity)var5).setRotationYawHead(var19);
               } else {
                  float var12 = (float)MathHelper.wrapAngleTo180_double(var10.s());
                  float var13 = (float)MathHelper.wrapAngleTo180_double(var11.s());
                  if (var13 > 90.0F || var13 < -90.0F) {
                     var13 = MathHelper.wrapAngleTo180_float(180.0F - var13);
                     var12 = MathHelper.wrapAngleTo180_float(var12 + 180.0F);
                  }

                  ((Entity)var5).setLocationAndAngles(var7.s(), var8.s(), var9.s(), var12, var13);
                  ((Entity)var5).setRotationYawHead(var12);
               }

               notifyOperators(var1, this, "commands.tp.success.coordinates", new Object[]{((Entity)var5).getName(), var7.s(), var8.s(), var9.s()});
            }
         } else {
            Entity var6 = getEntity(var1, var2[var2.length - 1]);
            if (var6.worldObj != ((Entity)var5).worldObj) {
               throw new CommandException("commands.tp.notSameDimension", new Object[0]);
            }

            ((Entity)var5).mountEntity((Entity)null);
            if (var5 instanceof EntityPlayerMP) {
               ((EntityPlayerMP)var5).playerNetServerHandler.setPlayerLocation(var6.posX, var6.posY, var6.posZ, var6.rotationYaw, var6.rotationPitch);
            } else {
               ((Entity)var5).setLocationAndAngles(var6.posX, var6.posY, var6.posZ, var6.rotationYaw, var6.rotationPitch);
            }

            notifyOperators(var1, this, "commands.tp.success", new Object[]{((Entity)var5).getName(), var6.getName()});
         }

      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length != 1 && var2.length != 2 ? null : getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames());
   }

   public boolean isUsernameIndex(String[] var1, int var2) {
      return var2 == 0;
   }
}
