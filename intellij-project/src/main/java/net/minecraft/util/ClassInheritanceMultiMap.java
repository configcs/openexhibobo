package net.minecraft.util;

import client.minecraft.IteratorPool;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ClassInheritanceMultiMap extends AbstractSet {
   public static final Set q = Collections.newSetFromMap(new ConcurrentHashMap());
   public final Map map = Maps.newHashMap();
   public final Set knownKeys = Sets.newIdentityHashSet();
   public final Class baseClass;
   public final List values = Lists.newArrayList();
   public boolean v;
   public static final String b = "Don't know how to search for ";

   public ClassInheritanceMultiMap(Class var1) {
      this.baseClass = var1;
      this.knownKeys.add(var1);
      this.map.put(var1, this.values);

      for(Class var3 : client.util.DecompilerRuntime.<Class>asIterable(q)) {
         this.createLookup(var3);
      }

      this.v = this.values.size() == 0;
   }

   public void createLookup(Class var1) {
      q.add(var1);
      int var2 = this.values.size();

      for(int var3 = 0; var3 < var2; ++var3) {
         Object var4 = this.values.get(var3);
         if (var1.isAssignableFrom(var4.getClass())) {
            this.addForClass(var4, var1);
         }
      }

      this.knownKeys.add(var1);
   }

   public Class initializeClassLookup(Class var1) {
      if (this.baseClass.isAssignableFrom(var1)) {
         if (!this.knownKeys.contains(var1)) {
            this.createLookup(var1);
         }

         return var1;
      } else {
         throw new IllegalArgumentException("Don't know how to search for " + String.valueOf(var1));
      }
   }

   public boolean add(Object var1) {
      for(Class var4 : client.util.DecompilerRuntime.<Class>asIterable(this.knownKeys)) {
         if (var4.isAssignableFrom(var1.getClass())) {
            this.addForClass(var1, var4);
         }
      }

      this.v = this.values.size() == 0;
      return true;
   }

   public void addForClass(Object var1, Class var2) {
      List var3 = (List)this.map.get(var2);
      if (var3 == null) {
         this.map.put(var2, Lists.newArrayList(new Object[]{var1}));
      } else {
         var3.add(var1);
      }

      this.v = this.values.size() == 0;
   }

   public boolean remove(Object var1) {
      Object var3 = var1;
      boolean var4 = false;

      for(Class var6 : client.util.DecompilerRuntime.<Class>asIterable(this.knownKeys)) {
         if (var6.isAssignableFrom(var3.getClass())) {
            List var7 = (List)this.map.get(var6);
            if (var7 != null && var7.remove(var3)) {
               var4 = true;
            }
         }
      }

      this.v = this.values.size() == 0;
      return var4;
   }

   public boolean contains(Object var1) {
      return Iterators.contains(this.getByClass(var1.getClass()).iterator(), var1);
   }

   public Iterable getByClass(Class var1) {
      return new ClassInheritanceMultiMap$1(this, var1);
   }

   public Iterator iterator() {
      return (Iterator)(this.values.isEmpty() ? Iterators.emptyIterator() : IteratorPool.getIteratorForList(this.values));
   }

   public int size() {
      return this.values.size();
   }

   public boolean isEmpty() {
      return this.v;
   }
}
