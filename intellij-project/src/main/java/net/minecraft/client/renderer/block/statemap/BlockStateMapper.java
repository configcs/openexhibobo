package net.minecraft.client.renderer.block.statemap;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;

public class BlockStateMapper {
   public Map blockStateMap = Maps.newIdentityHashMap();
   public Set setBuiltInBlocks = Sets.newIdentityHashSet();

   public void registerBlockStateMapper(Block var1, IStateMapper var2) {
      this.blockStateMap.put(var1, var2);
   }

   public void registerBuiltInBlocks(Block[] var1) {
      Collections.addAll(this.setBuiltInBlocks, var1);
   }

   public Map putAllStateModelLocations() {
      IdentityHashMap var2 = Maps.newIdentityHashMap();

      for(Block var4 : client.util.DecompilerRuntime.<Block>asIterable(Block.blockRegistry)) {
         if (!this.setBuiltInBlocks.contains(var4)) {
            var2.putAll(((IStateMapper)Objects.firstNonNull((IStateMapper)this.blockStateMap.get(var4), new DefaultStateMapper())).putStateModelLocations(var4));
         }
      }

      return var2;
   }
}
