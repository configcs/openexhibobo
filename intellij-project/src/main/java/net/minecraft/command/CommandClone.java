package net.minecraft.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandClone extends CommandBase {
   public String getCommandName() {
      return "clone";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.clone.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 9) {
         throw new WrongUsageException("commands.clone.usage", new Object[0]);
      } else {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, 0);
         BlockPos var4 = parseBlockPos(var1, var2, 0, false);
         BlockPos var5 = parseBlockPos(var1, var2, 3, false);
         BlockPos var6 = parseBlockPos(var1, var2, 6, false);
         StructureBoundingBox var7 = new StructureBoundingBox(var4, var5);
         StructureBoundingBox var8 = new StructureBoundingBox(var6, var6.add(var7.W()));
         int var9 = var7.getXSize() * var7.getYSize() * var7.getZSize();
         if (var9 > 32768) {
            throw new CommandException("commands.clone.tooManyBlocks", new Object[]{var9, 32768});
         } else {
            boolean var10 = false;
            Block var11 = null;
            int var12 = -1;
            if ((var2.length < 11 || !var2[10].equals("force") && !var2[10].equals("move")) && var7.intersectsWith(var8)) {
               throw new CommandException("commands.clone.noOverlap", new Object[0]);
            } else {
               if (var2.length >= 11 && var2[10].equals("move")) {
                  var10 = true;
               }

               if (var7.minY >= 0 && var7.maxY < 256 && var8.minY >= 0 && var8.maxY < 256) {
                  World var13 = var1.getEntityWorld();
                  if (var13.isAreaLoaded(var7) && var13.isAreaLoaded(var8)) {
                     boolean var14 = false;
                     if (var2.length >= 10) {
                        if (var2[9].equals("masked")) {
                           var14 = true;
                        }

                        if (var2[9].equals("filtered")) {
                           if (var2.length < 12) {
                              throw new WrongUsageException("commands.clone.usage", new Object[0]);
                           }

                           var11 = getBlockByText(var1, var2[11]);
                           if (var2.length >= 13) {
                              var12 = parseInt(var2[12], 0, 15);
                           }
                        }
                     }

                     ArrayList var15 = Lists.newArrayList();
                     ArrayList var16 = Lists.newArrayList();
                     ArrayList var17 = Lists.newArrayList();
                     LinkedList var18 = Lists.newLinkedList();
                     BlockPos var19 = new BlockPos(var8.minX - var7.minX, var8.minY - var7.minY, var8.minZ - var7.minZ);
                     int var20 = var7.minZ;
                     if (var20 <= var7.maxZ) {
                        int var21 = var7.minY;
                        if (var21 <= var7.maxY) {
                           int var22 = var7.minX;
                           if (var22 <= var7.maxX) {
                              BlockPos var23 = new BlockPos(var22, var21, var20);
                              BlockPos var24 = var23.add(var19);
                              IBlockState var25 = var13.getBlockState(var23);
                              if ((!var14 || var25.getBlock() != Blocks.air) && (var11 == null || var25.getBlock() == var11 && (var12 < 0 || var25.getBlock().getMetaFromState(var25) == var12))) {
                                 TileEntity var26 = var13.getTileEntity(var23);
                                 if (var26 != null) {
                                    NBTTagCompound var27 = new NBTTagCompound();
                                    var26.writeToNBT(var27);
                                    var16.add(new CommandClone$StaticCloneData(var24, var25, var27));
                                    var18.addLast(var23);
                                 }

                                 if (!var25.getBlock().a() && !var25.getBlock().isFullCube()) {
                                    var17.add(new CommandClone$StaticCloneData(var24, var25, (NBTTagCompound)null));
                                    var18.addFirst(var23);
                                 }

                                 var15.add(new CommandClone$StaticCloneData(var24, var25, (NBTTagCompound)null));
                                 var18.addLast(var23);
                              }

                              ++var22;
                           }

                           ++var21;
                        }

                        ++var20;
                     }

                     if (var10) {
                        Iterator var30 = var18.iterator();
                        if (var30.hasNext()) {
                           BlockPos var34 = (BlockPos)var30.next();
                           TileEntity var38 = var13.getTileEntity(var34);
                           if (var38 instanceof IInventory) {
                              ((IInventory)var38).clear();
                           }

                           var13.setBlockState(var34, Blocks.barrier.getDefaultState(), 2);
                        }

                        var30 = var18.iterator();
                        if (var30.hasNext()) {
                           BlockPos var35 = (BlockPos)var30.next();
                           var13.setBlockState(var35, Blocks.air.getDefaultState(), 3);
                        }
                     }

                     ArrayList var32 = Lists.newArrayList();
                     var32.addAll(var15);
                     var32.addAll(var16);
                     var32.addAll(var17);
                     List var36 = Lists.reverse(var32);
                     Iterator var39 = var36.iterator();
                     if (var39.hasNext()) {
                        CommandClone$StaticCloneData var44 = (CommandClone$StaticCloneData)var39.next();
                        TileEntity var49 = var13.getTileEntity(var44.pos);
                        if (var49 instanceof IInventory) {
                           ((IInventory)var49).clear();
                        }

                        var13.setBlockState(var44.pos, Blocks.barrier.getDefaultState(), 2);
                     }

                     var9 = 0;
                     var39 = var32.iterator();
                     if (var39.hasNext()) {
                        CommandClone$StaticCloneData var45 = (CommandClone$StaticCloneData)var39.next();
                        if (var13.setBlockState(var45.pos, var45.blockState, 2)) {
                           ++var9;
                        }
                     }

                     var39 = var16.iterator();
                     if (var39.hasNext()) {
                        CommandClone$StaticCloneData var46 = (CommandClone$StaticCloneData)var39.next();
                        TileEntity var50 = var13.getTileEntity(var46.pos);
                        if (var46.compound != null && var50 != null) {
                           var46.compound.setInteger("x", var46.pos.getX());
                           var46.compound.setInteger("y", var46.pos.getY());
                           var46.compound.setInteger("z", var46.pos.getZ());
                           var50.readFromNBT(var46.compound);
                           var50.markDirty();
                        }

                        var13.setBlockState(var46.pos, var46.blockState, 2);
                     }

                     var39 = var36.iterator();
                     if (var39.hasNext()) {
                        CommandClone$StaticCloneData var47 = (CommandClone$StaticCloneData)var39.next();
                        var13.notifyNeighborsRespectDebug(var47.pos, var47.blockState.getBlock());
                     }

                     List var43 = var13.q(var7, false);
                     if (var43 != null) {
                        Iterator var48 = var43.iterator();
                        if (var48.hasNext()) {
                           NextTickListEntry var51 = (NextTickListEntry)var48.next();
                           if (var7.isVecInside(var51.position)) {
                              BlockPos var52 = var51.position.add(var19);
                              var13.scheduleBlockUpdate(var52, var51.getBlock(), (int)(var51.scheduledTime - var13.getWorldInfo().getWorldTotalTime()), var51.priority);
                           }
                        }
                     }

                     if (var9 <= 0) {
                        throw new CommandException("commands.clone.failed", new Object[0]);
                     } else {
                        var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, var9);
                        notifyOperators(var1, this, "commands.clone.success", new Object[]{var9});
                     }
                  } else {
                     throw new CommandException("commands.clone.outOfWorld", new Object[0]);
                  }
               } else {
                  throw new CommandException("commands.clone.outOfWorld", new Object[0]);
               }
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length > 0 && var2.length <= 3 ? l(var2, 0, var3) : (var2.length > 3 && var2.length <= 6 ? l(var2, 3, var3) : (var2.length > 6 && var2.length <= 9 ? l(var2, 6, var3) : (var2.length == 10 ? getListOfStringsMatchingLastWord(var2, new String[]{"replace", "masked", "filtered"}) : (var2.length == 11 ? getListOfStringsMatchingLastWord(var2, new String[]{"normal", "force", "move"}) : (var2.length == 12 && "filtered".equals(var2[9]) ? getListOfStringsMatchingLastWord(var2, Block.blockRegistry.getKeys()) : null)))));
   }
}
