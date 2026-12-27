package net.minecraft.block.state.pattern;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;

public class BlockStateHelper implements Predicate {
   public final BlockState blockstate;
   public final Map propertyPredicates = Maps.newHashMap();
   public static final String a = " cannot support property ";

   public BlockStateHelper(BlockState var1) {
      this.blockstate = var1;
   }

   public static BlockStateHelper forBlock(Block var0) {
      return new BlockStateHelper(var0.getBlockState());
   }

   public boolean apply(IBlockState var1) {
      if (var1 != null && var1.getBlock().equals(this.blockstate.getBlock())) {
         for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.propertyPredicates.entrySet())) {
            Comparable var5 = var1.getValue((IProperty)var4.getKey());
            if (!((Predicate)var4.getValue()).apply(var5)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public BlockStateHelper where(IProperty var1, Predicate var2) {
      if (!this.blockstate.getProperties().contains(var1)) {
         String var10002 = String.valueOf(this.blockstate);
         throw new IllegalArgumentException(var10002 + " cannot support property " + String.valueOf(var1));
      } else {
         this.propertyPredicates.put(var1, var2);
         return this;
      }
   }

   public boolean apply(Object var1) {
      return this.apply((IBlockState)var1);
   }
}
