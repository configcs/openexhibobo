package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.util.Cartesian;
import net.minecraft.util.MapPopulator;

public class BlockState {
   public static final Joiner COMMA_JOINER = Joiner.on(", ");
   public static final Function GET_NAME_FUNC = new BlockState$1();
   public final Block block;
   public final ImmutableList properties;
   public final ImmutableList validStates;

   public BlockState(Block var1, IProperty[] var2) {
      this.block = var1;
      Arrays.sort(var2, new BlockState$2(this));
      this.properties = ImmutableList.copyOf(var2);
      LinkedHashMap var4 = Maps.newLinkedHashMap();
      ArrayList var5 = Lists.newArrayList();
      Iterator var6 = Cartesian.cartesianProduct(this.getAllowedValues()).iterator();
      if (var6.hasNext()) {
         List var7 = (List)var6.next();
         Map var8 = MapPopulator.createMap(this.properties, var7);
         BlockState$StateImplementation var9 = new BlockState$StateImplementation(var1, ImmutableMap.copyOf(var8));
         var4.put(var8, var9);
         var5.add(var9);
      }

      var6 = var5.iterator();
      if (var6.hasNext()) {
         BlockState$StateImplementation var11 = (BlockState$StateImplementation)var6.next();
         var11.buildPropertyValueTable(var4);
      }

      this.validStates = ImmutableList.copyOf(var5);
   }

   public ImmutableList getValidStates() {
      return this.validStates;
   }

   public List getAllowedValues() {
      ArrayList var2 = Lists.newArrayList();
      int var3 = 0;
      if (var3 < this.properties.size()) {
         var2.add(((IProperty)this.properties.get(var3)).getAllowedValues());
         ++var3;
      }

      return var2;
   }

   public IBlockState getBaseState() {
      return (IBlockState)this.validStates.get(0);
   }

   public Block getBlock() {
      return this.block;
   }

   public Collection getProperties() {
      return this.properties;
   }

   public String toString() {
      return Objects.toStringHelper(this).add("block", Block.blockRegistry.getNameForObject(this.block)).add("properties", Iterables.transform(this.properties, GET_NAME_FUNC)).toString();
   }
}
