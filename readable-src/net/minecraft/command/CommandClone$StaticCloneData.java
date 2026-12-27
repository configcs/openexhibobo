package net.minecraft.command;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;

public class CommandClone$StaticCloneData {
   public final BlockPos pos;
   public final IBlockState blockState;
   public final NBTTagCompound compound;

   public CommandClone$StaticCloneData(BlockPos var1, IBlockState var2, NBTTagCompound var3) {
      this.pos = var1;
      this.blockState = var2;
      this.compound = var3;
   }
}
