package net.minecraft.block.state;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;

public class BlockState$StateImplementation extends BlockStateBase {
   public final Block block;
   public final ImmutableMap properties;
   public ImmutableTable propertyValueTable;

   public BlockState$StateImplementation(Block var1, ImmutableMap var2) {
      this.block = var1;
      this.properties = var2;
   }

   public Collection getPropertyNames() {
      return Collections.unmodifiableCollection(this.properties.keySet());
   }

   public Comparable getValue(IProperty var1) {
      if (!this.properties.containsKey(var1)) {
         throw new IllegalArgumentException("Cannot get property " + String.valueOf(var1) + " as it does not exist in " + String.valueOf(this.block.getBlockState()));
      } else {
         return (Comparable)var1.getValueClass().cast(this.properties.get(var1));
      }
   }

   public IBlockState withProperty(IProperty var1, Comparable var2) {
      if (!this.properties.containsKey(var1)) {
         throw new IllegalArgumentException("Cannot set property " + String.valueOf(var1) + " as it does not exist in " + String.valueOf(this.block.getBlockState()));
      } else if (!var1.getAllowedValues().contains(var2)) {
         String var10002 = String.valueOf(var1);
         String var10003 = String.valueOf(var2);
         String var3 = String.valueOf(Block.blockRegistry.getNameForObject(this.block));
         String var4 = var10003;
         String var5 = var10002;
         throw new IllegalArgumentException("Cannot set property " + var5 + " to " + var4 + " on block " + var3 + ", it is not an allowed value");
      } else {
         return (IBlockState)(this.properties.get(var1) == var2 ? this : (IBlockState)this.propertyValueTable.get(var1, var2));
      }
   }

   public ImmutableMap getProperties() {
      return this.properties;
   }

   public Block getBlock() {
      return this.block;
   }

   public boolean equals(Object var1) {
      return this == var1;
   }

   public int hashCode() {
      return this.properties.hashCode();
   }

   public void buildPropertyValueTable(Map var1) {
      if (this.propertyValueTable != null) {
         throw new IllegalStateException();
      } else {
         HashBasedTable var3 = HashBasedTable.create();
         UnmodifiableIterator var4 = this.properties.keySet().iterator();

         while(var4.hasNext()) {
            IProperty var5 = (IProperty)var4.next();

            for(Comparable var7 : client.util.DecompilerRuntime.<Comparable>asIterable(var5.getAllowedValues())) {
               if (var7 != this.properties.get(var5)) {
                  var3.put(var5, var7, (IBlockState)var1.get(this.getPropertiesWithValue(var5, var7)));
               }
            }
         }

         this.propertyValueTable = ImmutableTable.copyOf(var3);
      }
   }

   public Map getPropertiesWithValue(IProperty var1, Comparable var2) {
      HashMap var3 = Maps.newHashMap(this.properties);
      var3.put(var1, var2);
      return var3;
   }
}
