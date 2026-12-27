package net.minecraft.block.properties;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.minecraft.util.IStringSerializable;

public class PropertyEnum extends PropertyHelper {
   public final ImmutableSet allowedValues;
   public final Map nameToValue = Maps.newHashMap();
   public static final String c = "Multiple values have the same name '";

   public PropertyEnum(String var1, Class var2, Collection var3) {
      super(var1, var2);
      this.allowedValues = ImmutableSet.copyOf(var3);

      for(Enum var5 : client.util.DecompilerRuntime.<Enum>asIterable(var3)) {
         String var6 = ((IStringSerializable)var5).getName();
         if (this.nameToValue.containsKey(var6)) {
            throw new IllegalArgumentException("Multiple values have the same name '" + var6 + "'");
         }

         this.nameToValue.put(var6, var5);
      }

   }

   public Collection getAllowedValues() {
      return this.allowedValues;
   }

   public String getName(Enum var1) {
      return ((IStringSerializable)var1).getName();
   }

   public static PropertyEnum create(String var0, Class var1) {
      return create(var0, var1, Predicates.alwaysTrue());
   }

   public static PropertyEnum create(String var0, Class var1, Predicate var2) {
      return create(var0, var1, Collections2.filter(Lists.newArrayList((Enum[])var1.getEnumConstants()), var2));
   }

   public static PropertyEnum create(String var0, Class var1, Enum[] var2) {
      return create(var0, var1, (Collection)Lists.newArrayList(var2));
   }

   public static PropertyEnum create(String var0, Class var1, Collection var2) {
      return new PropertyEnum(var0, var1, var2);
   }

   public String getName(Comparable var1) {
      return this.getName((Enum)var1);
   }
}
