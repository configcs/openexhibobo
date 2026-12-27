package net.minecraft.command.server;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class CommandSummon extends CommandBase {
   public String getCommandName() {
      return "summon";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.summon.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 1) {
         throw new WrongUsageException("commands.summon.usage", new Object[0]);
      } else {
         String var4 = var2[0];
         BlockPos var5 = var1.getPosition();
         Vec3 var6 = var1.getPositionVector();
         double var7 = var6.xCoord;
         double var9 = var6.yCoord;
         double var11 = var6.zCoord;
         if (var2.length >= 4) {
            var7 = parseDouble(var7, var2[1], true);
            var9 = parseDouble(var9, var2[2], false);
            var11 = parseDouble(var11, var2[3], true);
            var5 = new BlockPos(var7, var9, var11);
         }

         World var13 = var1.getEntityWorld();
         if (!var13.isBlockLoaded(var5)) {
            throw new CommandException("commands.summon.outOfWorld", new Object[0]);
         } else {
            if ("LightningBolt".equals(var4)) {
               var13.addWeatherEffect(new EntityLightningBolt(var13, var7, var9, var11));
               notifyOperators(var1, this, "commands.summon.success", new Object[0]);
            } else {
               NBTTagCompound var14 = new NBTTagCompound();
               boolean var15 = false;
               if (var2.length >= 5) {
                  IChatComponent var16 = getChatComponentFromNthArg(var1, var2, 4);

                  try {
                     var14 = JsonToNBT.getTagFromJson(var16.getUnformattedText());
                     var15 = true;
                  } catch (NBTException var21) {
                     throw new CommandException("commands.summon.tagError", new Object[]{var21.getMessage()});
                  }
               }

               var14.setString("id", var4);

               Entity var22;
               try {
                  var22 = EntityList.createEntityFromNBT(var14, var13);
               } catch (RuntimeException var20) {
                  throw new CommandException("commands.summon.failed", new Object[0]);
               }

               if (var22 == null) {
                  throw new CommandException("commands.summon.failed", new Object[0]);
               }

               var22.setLocationAndAngles(var7, var9, var11, var22.rotationYaw, var22.rotationPitch);
               if (!var15 && var22 instanceof EntityLiving) {
                  ((EntityLiving)var22).onInitialSpawn(var13.getDifficultyForLocation(new BlockPos(var22)), (IEntityLivingData)null);
               }

               var13.spawnEntityInWorld(var22);
               Entity var17 = var22;

               for(NBTTagCompound var18 = var14; var17 != null && var18.hasKey("Riding", 10); var18 = var18.getCompoundTag("Riding")) {
                  Entity var19 = EntityList.createEntityFromNBT(var18.getCompoundTag("Riding"), var13);
                  if (var19 != null) {
                     var19.setLocationAndAngles(var7, var9, var11, var19.rotationYaw, var19.rotationPitch);
                     var13.spawnEntityInWorld(var19);
                     var17.mountEntity(var19);
                  }

                  var17 = var19;
               }

               notifyOperators(var1, this, "commands.summon.success", new Object[0]);
            }

         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length == 1 ? getListOfStringsMatchingLastWord(var2, EntityList.getEntityNameList()) : (var2.length > 1 && var2.length <= 4 ? l(var2, 1, var3) : null);
   }
}
