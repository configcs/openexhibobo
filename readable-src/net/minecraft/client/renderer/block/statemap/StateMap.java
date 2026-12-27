package net.minecraft.client.renderer.block.statemap;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;

public class StateMap extends StateMapperBase {
   public final IProperty name;
   public final String suffix;
   public final List ignored;

   public StateMap(IProperty var1, String var2, List var3) {
      this.name = var1;
      this.suffix = var2;
      this.ignored = var3;
   }

   public ModelResourceLocation getModelResourceLocation(IBlockState var1) {
      LinkedHashMap var3 = Maps.newLinkedHashMap(var1.getProperties());
      String var4;
      if (this.name == null) {
         var4 = ((ResourceLocation)Block.blockRegistry.getNameForObject(var1.getBlock())).toString();
      } else {
         var4 = this.name.getName((Comparable)var3.remove(this.name));
      }

      if (this.suffix != null) {
         var4 = var4 + this.suffix;
      }

      for(IProperty var6 : client.util.DecompilerRuntime.<IProperty>asIterable(this.ignored)) {
         var3.remove(var6);
      }

      return new ModelResourceLocation(var4, this.getPropertyString(var3));
   }
}
