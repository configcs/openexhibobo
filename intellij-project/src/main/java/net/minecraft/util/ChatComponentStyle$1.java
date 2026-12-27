package net.minecraft.util;

import com.google.common.base.Function;
import java.util.Iterator;

public class ChatComponentStyle$1 implements Function {
   public Iterator apply(IChatComponent var1) {
      return var1.iterator();
   }

   public Object apply(Object var1) {
      return this.apply((IChatComponent)var1);
   }
}
