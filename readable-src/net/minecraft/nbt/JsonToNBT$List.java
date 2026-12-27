package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;

public class JsonToNBT$List extends JsonToNBT$Any {
   public List P = Lists.newArrayList();

   public JsonToNBT$List(String var1) {
      this.json = var1;
   }

   @Override
   public NBTBase parse() throws NBTException {
      NBTTagList var2 = new NBTTagList();
      Iterator var3 = this.P.iterator();
      if (var3.hasNext()) {
         JsonToNBT$Any var4 = (JsonToNBT$Any)var3.next();
         var2.appendTag(var4.parse());
      }

      return var2;
   }
}
