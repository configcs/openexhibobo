package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.util.ResourceLocation;

public abstract class BlockStateBase implements IBlockState {
   public static final Joiner COMMA_JOINER = Joiner.on(',');
   public static final Function MAP_ENTRY_TO_STRING = new BlockStateBase$1();
   public int m = -1;
   public int g = -1;
   public int u = -1;
   public ResourceLocation O = null;

   public int k() {
      if (this.m < 0) {
         this.m = Block.getIdFromBlock(this.getBlock());
      }

      return this.m;
   }

   public int Q() {
      if (this.g < 0) {
         this.g = Block.getStateId(this);
      }

      return this.g;
   }

   public int e() {
      if (this.u < 0) {
         this.u = this.getBlock().getMetaFromState(this);
      }

      return this.u;
   }

   public ResourceLocation C() {
      if (this.O == null) {
         this.O = (ResourceLocation)Block.blockRegistry.getNameForObject(this.getBlock());
      }

      return this.O;
   }

   public ImmutableTable getPropertyValueTable() {
      return null;
   }

   public IBlockState cycleProperty(IProperty var1) {
      return this.withProperty(var1, (Comparable)cyclePropertyValue(var1.getAllowedValues(), this.getValue(var1)));
   }

   public static Object cyclePropertyValue(Collection var0, Object var1) {
      Iterator var2 = var0.iterator();

      while(var2.hasNext()) {
         if (var2.next().equals(var1)) {
            if (var2.hasNext()) {
               return var2.next();
            }

            return var0.iterator().next();
         }
      }

      return var2.next();
   }

   public String toString() {
      StringBuilder var1 = new StringBuilder();
      var1.append(Block.blockRegistry.getNameForObject(this.getBlock()));
      if (!this.getProperties().isEmpty()) {
         var1.append("[");
         COMMA_JOINER.appendTo(var1, Iterables.transform(this.getProperties().entrySet(), MAP_ENTRY_TO_STRING));
         var1.append("]");
      }

      return var1.toString();
   }
}
