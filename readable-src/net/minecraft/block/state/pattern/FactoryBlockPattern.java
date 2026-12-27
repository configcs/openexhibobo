package net.minecraft.block.state.pattern;

import com.google.common.base.Joiner;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

public class FactoryBlockPattern {
   public static final Joiner COMMA_JOIN = Joiner.on(",");
   public final List depth = Lists.newArrayList();
   public final Map symbolMap = Maps.newHashMap();
   public int aisleHeight;
   public int rowWidth;

   public FactoryBlockPattern() {
      this.symbolMap.put(' ', Predicates.alwaysTrue());
   }

   public FactoryBlockPattern aisle(String[] var1) {
      if (!ArrayUtils.isEmpty(var1) && !StringUtils.isEmpty(var1[0])) {
         if (this.depth.isEmpty()) {
            this.aisleHeight = var1.length;
            this.rowWidth = var1[0].length();
         }

         if (var1.length != this.aisleHeight) {
            throw new IllegalArgumentException("Expected aisle with height of " + this.aisleHeight + ", but was given one with a height of " + var1.length + ")");
         } else {
            for(String var6 : var1) {
               if (var6.length() != this.rowWidth) {
                  throw new IllegalArgumentException("Not all rows in the given aisle are the correct width (expected " + this.rowWidth + ", found one with " + var6.length() + ")");
               }

               for(char var10 : var6.toCharArray()) {
                  if (!this.symbolMap.containsKey(var10)) {
                     this.symbolMap.put(var10, (Predicate)null);
                  }
               }
            }

            this.depth.add(var1);
            return this;
         }
      } else {
         throw new IllegalArgumentException("Empty pattern for aisle");
      }
   }

   public static FactoryBlockPattern start() {
      return new FactoryBlockPattern();
   }

   public FactoryBlockPattern where(char var1, Predicate var2) {
      this.symbolMap.put(var1, var2);
      return this;
   }

   public BlockPattern build() {
      return new BlockPattern(this.makePredicateArray());
   }

   public Predicate[][][] makePredicateArray() {
      this.checkMissingPredicates();
      Predicate[][][] var2 = (Predicate[][][])Array.newInstance(Predicate.class, new int[]{this.depth.size(), this.aisleHeight, this.rowWidth});

      for(int var3 = 0; var3 < this.depth.size(); ++var3) {
         for(int var4 = 0; var4 < this.aisleHeight; ++var4) {
            for(int var5 = 0; var5 < this.rowWidth; ++var5) {
               var2[var3][var4][var5] = (Predicate)this.symbolMap.get(((String[])this.depth.get(var3))[var4].charAt(var5));
            }
         }
      }

      return var2;
   }

   public void checkMissingPredicates() {
      ArrayList var2 = Lists.newArrayList();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.symbolMap.entrySet())) {
         if (var4.getValue() == null) {
            var2.add((Character)var4.getKey());
         }
      }

      if (!var2.isEmpty()) {
         throw new IllegalStateException("Predicates for character(s) " + COMMA_JOIN.join(var2) + " are missing");
      }
   }
}
