package net.minecraft.command;

import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public class CommandCompare extends CommandBase {
   public String getCommandName() {
      return "testforblocks";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public String getCommandUsage(ICommandSender var1) {
      return "commands.compare.usage";
   }

   public void processCommand(ICommandSender var1, String[] var2) throws CommandException {
      if (var2.length < 9) {
         throw new WrongUsageException("commands.compare.usage", new Object[0]);
      } else {
         var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, 0);
         BlockPos var4 = parseBlockPos(var1, var2, 0, false);
         BlockPos var5 = parseBlockPos(var1, var2, 3, false);
         BlockPos var6 = parseBlockPos(var1, var2, 6, false);
         StructureBoundingBox var7 = new StructureBoundingBox(var4, var5);
         StructureBoundingBox var8 = new StructureBoundingBox(var6, var6.add(var7.W()));
         int var9 = var7.getXSize() * var7.getYSize() * var7.getZSize();
         if (var9 > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", new Object[]{var9, 524288});
         } else if (var7.minY >= 0 && var7.maxY < 256 && var8.minY >= 0 && var8.maxY < 256) {
            World var10 = var1.getEntityWorld();
            if (var10.isAreaLoaded(var7) && var10.isAreaLoaded(var8)) {
               boolean var11 = false;
               if (var2.length > 9 && var2[9].equals("masked")) {
                  var11 = true;
               }

               var9 = 0;
               BlockPos var12 = new BlockPos(var8.minX - var7.minX, var8.minY - var7.minY, var8.minZ - var7.minZ);
               BlockPos$MutableBlockPos var13 = new BlockPos$MutableBlockPos();
               BlockPos$MutableBlockPos var14 = new BlockPos$MutableBlockPos();
               int var15 = var7.minZ;
               if (var15 <= var7.maxZ) {
                  int var16 = var7.minY;
                  if (var16 <= var7.maxY) {
                     int var17 = var7.minX;
                     if (var17 <= var7.maxX) {
                        var13.set(var17, var16, var15);
                        var14.set(var17 + var12.getX(), var16 + var12.getY(), var15 + var12.getZ());
                        boolean var18 = false;
                        IBlockState var19 = var10.getBlockState(var13);
                        if (!var11 || var19.getBlock() != Blocks.air) {
                           if (var19 == var10.getBlockState(var14)) {
                              TileEntity var20 = var10.getTileEntity(var13);
                              TileEntity var21 = var10.getTileEntity(var14);
                              if (var20 != null && var21 != null) {
                                 NBTTagCompound var22 = new NBTTagCompound();
                                 var20.writeToNBT(var22);
                                 var22.removeTag("x");
                                 var22.removeTag("y");
                                 var22.removeTag("z");
                                 NBTTagCompound var23 = new NBTTagCompound();
                                 var21.writeToNBT(var23);
                                 var23.removeTag("x");
                                 var23.removeTag("y");
                                 var23.removeTag("z");
                                 if (!var22.equals(var23)) {
                                    var18 = true;
                                 }
                              }

                              if (var20 != null) {
                                 var18 = true;
                              }
                           }

                           var18 = true;
                           ++var9;
                           if (var18) {
                              throw new CommandException("commands.compare.failed", new Object[0]);
                           }
                        }

                        ++var17;
                     }

                     ++var16;
                  }

                  ++var15;
               }

               var1.setCommandStat(CommandResultStats$Type.AFFECTED_BLOCKS, var9);
               notifyOperators(var1, this, "commands.compare.success", new Object[]{var9});
            }

            throw new CommandException("commands.compare.outOfWorld", new Object[0]);
         } else {
            throw new CommandException("commands.compare.outOfWorld", new Object[0]);
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2, BlockPos var3) {
      return var2.length > 0 && var2.length <= 3 ? l(var2, 0, var3) : (var2.length > 3 && var2.length <= 6 ? l(var2, 3, var3) : (var2.length > 6 && var2.length <= 9 ? l(var2, 6, var3) : (var2.length == 10 ? getListOfStringsMatchingLastWord(var2, new String[]{"masked", "all"}) : null)));
   }
}
