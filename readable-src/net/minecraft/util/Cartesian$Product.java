package net.minecraft.util;

import java.util.Collections;
import java.util.Iterator;

public class Cartesian$Product implements Iterable {
   public final Class clazz;
   public final Iterable[] iterables;

   public Cartesian$Product(Class var1, Iterable[] var2) {
      this.clazz = var1;
      this.iterables = var2;
   }

   public Iterator iterator() {
      return (Iterator)(this.iterables.length <= 0 ? Collections.singletonList(Cartesian.createArray(this.clazz, 0)).iterator() : new Cartesian$Product$ProductIterator(this.clazz, this.iterables));
   }
}
