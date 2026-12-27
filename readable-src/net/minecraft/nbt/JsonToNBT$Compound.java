package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;

public class JsonToNBT$Compound extends JsonToNBT$Any {
   public List q = Lists.newArrayList();

   public JsonToNBT$Compound(String var1) {
      this.json = var1;
   }

   @Override
   public NBTBase parse() throws NBTException {
      NBTTagCompound var2 = new NBTTagCompound();
      Iterator var3 = this.q.iterator();
      if (var3.hasNext()) {
         JsonToNBT$Any var4 = (JsonToNBT$Any)var3.next();
         var2.setTag(var4.json, var4.parse());
      }

      return var2;
   }
}
