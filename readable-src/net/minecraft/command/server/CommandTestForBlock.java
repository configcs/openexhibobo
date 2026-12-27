package net.minecraft.command.server;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandTestForBlock extends CommandBase {
   public String getCommandName() {
      return "testforblock";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.testforblock.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 4) {
         throw new WrongUsageException("commands.testforblock.usage", new Object[0]);
      } else {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, 0);
         BlockPos var4 = parseBlockPos(var1, var2, 0, false);
         Block var5 = Block.getBlockFromName(var2[3]);
         if (var5 == null) {
            throw new NumberInvalidException("commands.setblock.notFound", new Object[]{var2[3]});
         } else {
            int var6 = -1;
            if (var2.length >= 5) {
               var6 = parseInt(var2[4], -1, 15);
            }

            World var7 = var1.getEntityWorld();
            if (!var7.isBlockLoaded(var4)) {
               throw new CommandException("commands.testforblock.outOfWorld", new Object[0]);
            } else {
               NBTTagCompound var8 = new NBTTagCompound();
               boolean var9 = false;
               if (var2.length >= 6 && var5.F()) {
                  String var10 = getChatComponentFromNthArg(var1, var2, 5).getUnformattedText();

                  try {
                     var8 = JsonToNBT.getTagFromJson(var10);
                     var9 = true;
                  } catch (NBTException var14) {
                     throw new CommandException("commands.setblock.tagError", new Object[]{var14.getMessage()});
                  }
               }

               IBlockState var15 = var7.getBlockState(var4);
               Block var11 = var15.getBlock();
               if (var11 != var5) {
                  throw new CommandException("commands.testforblock.failed.tile", new Object[]{var4.getX(), var4.getY(), var4.getZ(), var11.getLocalizedName(), var5.getLocalizedName()});
               } else {
                  if (var6 > -1) {
                     int var12 = var15.getBlock().getMetaFromState(var15);
                     if (var12 != var6) {
                        throw new CommandException("commands.testforblock.failed.data", new Object[]{var4.getX(), var4.getY(), var4.getZ(), var12, var6});
                     }
                  }

                  if (var9) {
                     TileEntity var16 = var7.getTileEntity(var4);
                     if (var16 == null) {
                        throw new CommandException("commands.testforblock.failed.tileEntity", new Object[]{var4.getX(), var4.getY(), var4.getZ()});
                     }

                     NBTTagCompound var13 = new NBTTagCompound();
                     var16.writeToNBT(var13);
                     if (!NBTUtil.W(var8, var13, true)) {
                        throw new CommandException("commands.testforblock.failed.nbt", new Object[]{var4.getX(), var4.getY(), var4.getZ()});
                     }
                  }

                  var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, 1);
                  notifyOperators(var1, this, "commands.testforblock.success", new Object[]{var4.getX(), var4.getY(), var4.getZ()});
               }
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length > 0 && var2.length <= 3 ? l(var2, 0, var3) : (var2.length == 4 ? getListOfStringsMatchingLastWord(var2, Block.blockRegistry.getKeys()) : null);
   }
}
