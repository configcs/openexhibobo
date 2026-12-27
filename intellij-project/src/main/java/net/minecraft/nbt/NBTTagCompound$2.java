package net.minecraft.nbt;

import java.util.concurrent.Callable;

public class NBTTagCompound$2 implements Callable {
   final int val$expectedType;

   NBTTagCompound$2(NBTTagCompound var1, int var2) {
      this.val$expectedType = var2;
   }

   public String call() throws Exception {
      return NBTBase.NBT_TYPES[this.val$expectedType];
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
