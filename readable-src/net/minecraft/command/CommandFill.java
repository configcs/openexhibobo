package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class CommandFill extends CommandBase {
   public String getCommandName() {
      return "fill";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.fill.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 7) {
         throw new WrongUsageException("commands.fill.usage", new Object[0]);
      } else {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, 0);
         BlockPos var4 = parseBlockPos(var1, var2, 0, false);
         BlockPos var5 = parseBlockPos(var1, var2, 3, false);
         Block var6 = CommandBase.getBlockByText(var1, var2[6]);
         int var7 = 0;
         if (var2.length >= 8) {
            var7 = parseInt(var2[7], 0, 15);
         }

         BlockPos var8 = new BlockPos(Math.min(var4.getX(), var5.getX()), Math.min(var4.getY(), var5.getY()), Math.min(var4.getZ(), var5.getZ()));
         BlockPos var9 = new BlockPos(Math.max(var4.getX(), var5.getX()), Math.max(var4.getY(), var5.getY()), Math.max(var4.getZ(), var5.getZ()));
         int var10 = (var9.getX() - var8.getX() + 1) * (var9.getY() - var8.getY() + 1) * (var9.getZ() - var8.getZ() + 1);
         if (var10 > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", new Object[]{var10, 32768});
         } else {
            if (var8.getY() >= 0 && var9.getY() < 256) {
               World var11 = var1.getEntityWorld();
               int var12 = var8.getZ();
               if (var12 < var9.getZ() + 16) {
                  int var13 = var8.getX();
                  if (var13 < var9.getX() + 16) {
                     if (!var11.isBlockLoaded(new BlockPos(var13, var9.getY() - var8.getY(), var12))) {
                        throw new CommandException("commands.fill.outOfWorld", new Object[0]);
                     }

                     var13 += 16;
                  }

                  var12 += 16;
               }

               NBTTagCompound var25 = new NBTTagCompound();
               boolean var27 = false;
               if (var2.length >= 10 && var6.F()) {
                  String var14 = getChatComponentFromNthArg(var1, var2, 9).getUnformattedText();

                  try {
                     var25 = JsonToNBT.getTagFromJson(var14);
                     var27 = true;
                  } catch (NBTException var22) {
                     throw new CommandException("commands.fill.tagError", new Object[]{var22.getMessage()});
                  }
               }

               ArrayList var28 = Lists.newArrayList();
               var10 = 0;
               int var15 = var8.getZ();
               if (var15 <= var9.getZ()) {
                  int var16 = var8.getY();
                  if (var16 <= var9.getY()) {
                     int var17 = var8.getX();
                     if (var17 <= var9.getX()) {
                        label148: {
                           BlockPos var18 = new BlockPos(var17, var16, var15);
                           if (var2.length >= 9) {
                              label124: {
                                 if (!var2[8].equals("outline") && !var2[8].equals("hollow")) {
                                    if (var2[8].equals("destroy")) {
                                       var11.destroyBlock(var18, true);
                                    }

                                    if (var2[8].equals("keep") && var11.isAirBlock(var18) || !var2[8].equals("replace") || var6.F()) {
                                       break label124;
                                    }

                                    if (var2.length > 9) {
                                       Block var19 = CommandBase.getBlockByText(var1, var2[9]);
                                       if (var11.getBlockState(var18).getBlock() != var19) {
                                       }
                                    }

                                    if (var2.length <= 10) {
                                       break label124;
                                    }

                                    int var35 = CommandBase.parseInt(var2[10]);
                                    IBlockState var20 = var11.getBlockState(var18);
                                    if (var20.getBlock().getMetaFromState(var20) != var35) {
                                    }
                                 }

                                 if (var17 != var8.getX() && var17 != var9.getX() && var16 != var8.getY() && var16 != var9.getY() && var15 != var8.getZ() && var15 != var9.getZ()) {
                                    if (!var2[8].equals("hollow")) {
                                       break label148;
                                    }

                                    var11.setBlockState(var18, Blocks.air.getDefaultState(), 2);
                                    var28.add(var18);
                                 }
                              }
                           }

                           TileEntity var36 = var11.getTileEntity(var18);
                           if (var36 != null) {
                              if (var36 instanceof IInventory) {
                                 ((IInventory)var36).clear();
                              }

                              var11.setBlockState(var18, Blocks.barrier.getDefaultState(), var6 == Blocks.barrier ? 2 : 4);
                           }

                           IBlockState var37 = var6.getStateFromMeta(var7);
                           if (var11.setBlockState(var18, var37, 2)) {
                              var28.add(var18);
                              ++var10;
                              if (var27) {
                                 TileEntity var21 = var11.getTileEntity(var18);
                                 if (var21 != null) {
                                    var25.setInteger("x", var18.getX());
                                    var25.setInteger("y", var18.getY());
                                    var25.setInteger("z", var18.getZ());
                                    var21.readFromNBT(var25);
                                 }
                              }
                           }
                        }

                        ++var17;
                     }

                     ++var16;
                  }

                  ++var15;
               }

               Iterator var30 = var28.iterator();
               if (var30.hasNext()) {
                  BlockPos var32 = (BlockPos)var30.next();
                  Block var34 = var11.getBlockState(var32).getBlock();
                  var11.notifyNeighborsRespectDebug(var32, var34);
               }

               if (var10 <= 0) {
                  throw new CommandException("commands.fill.failed", new Object[0]);
               }

               var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, var10);
               notifyOperators(var1, this, "commands.fill.success", new Object[]{var10});
            }

            throw new CommandException("commands.fill.outOfWorld", new Object[0]);
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length > 0 && var2.length <= 3 ? l(var2, 0, var3) : (var2.length > 3 && var2.length <= 6 ? l(var2, 3, var3) : (var2.length == 7 ? getListOfStringsMatchingLastWord(var2, Block.blockRegistry.getKeys()) : (var2.length == 9 ? getListOfStringsMatchingLastWord(var2, new String[]{"replace", "destroy", "keep", "hollow", "outline"}) : (var2.length == 10 && "replace".equals(var2[8]) ? getListOfStringsMatchingLastWord(var2, Block.blockRegistry.getKeys()) : null))));
   }
}
