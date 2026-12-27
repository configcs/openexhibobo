package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.List;

public class ClassInheritanceMultiMap$1 implements Iterable {
   final Class G;
   final ClassInheritanceMultiMap u;

   ClassInheritanceMultiMap$1(ClassInheritanceMultiMap var1, Class var2) {
      this.u = var1;
      this.G = var2;
   }

   public Iterator iterator() {
      List var1 = (List)this.u.map.get(this.u.initializeClassLookup(this.G));
      if (var1 == null) {
         return Iterators.emptyIterator();
      } else {
         Iterator var2 = var1.iterator();
         return Iterators.filter(var2, this.G);
      }
   }
}
