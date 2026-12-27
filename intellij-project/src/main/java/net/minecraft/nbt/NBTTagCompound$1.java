package net.minecraft.nbt;

import java.util.concurrent.Callable;

public class NBTTagCompound$1 implements Callable {
   final String val$key;
   final NBTTagCompound this$0;

   NBTTagCompound$1(NBTTagCompound var1, String var2) {
      this.this$0 = var1;
      this.val$key = var2;
   }

   public String call() throws Exception {
      return NBTBase.NBT_TYPES[((NBTBase)this.this$0.tagMap.get(this.val$key)).getId()];
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
