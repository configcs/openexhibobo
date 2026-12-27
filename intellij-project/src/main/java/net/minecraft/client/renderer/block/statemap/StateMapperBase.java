package net.minecraft.client.renderer.block.statemap;

import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.model.ModelResourceLocation;

public abstract class StateMapperBase implements IStateMapper {
   public Map mapStateModelLocations = Maps.newLinkedHashMap();
   public static final String b = "normal";

   public String getPropertyString(Map var1) {
      StringBuilder var3 = new StringBuilder();

      for(Map.Entry var5 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (var3.length() != 0) {
            var3.append(",");
         }

         IProperty var6 = (IProperty)var5.getKey();
         Comparable var7 = (Comparable)var5.getValue();
         var3.append(var6.getName());
         var3.append("=");
         var3.append(var6.getName(var7));
      }

      if (var3.length() == 0) {
         var3.append("normal");
      }

      return var3.toString();
   }

   public Map putStateModelLocations(Block var1) {
      UnmodifiableIterator var3 = var1.getBlockState().getValidStates().iterator();

      while(var3.hasNext()) {
         IBlockState var4 = (IBlockState)var3.next();
         this.mapStateModelLocations.put(var4, this.getModelResourceLocation(var4));
      }

      return this.mapStateModelLocations;
   }

   public abstract ModelResourceLocation getModelResourceLocation(IBlockState var1);
}
