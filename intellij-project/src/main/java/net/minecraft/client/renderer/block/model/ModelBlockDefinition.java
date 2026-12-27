package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class ModelBlockDefinition {
   static final Gson GSON = (new GsonBuilder()).registerTypeAdapter(ModelBlockDefinition.class, new ModelBlockDefinition$Deserializer()).registerTypeAdapter(ModelBlockDefinition$Variant.class, new ModelBlockDefinition$Variant$Deserializer()).create();
   public final Map mapVariants = Maps.newHashMap();

   public static ModelBlockDefinition parseFromReader(Reader var0) {
      return (ModelBlockDefinition)GSON.fromJson(var0, ModelBlockDefinition.class);
   }

   public ModelBlockDefinition(Collection var1) {
      for(ModelBlockDefinition$Variants var4 : client.util.DecompilerRuntime.<ModelBlockDefinition$Variants>asIterable(var1)) {
         this.mapVariants.put(var4.name, var4);
      }

   }

   public ModelBlockDefinition(List var1) {
      for(ModelBlockDefinition var4 : client.util.DecompilerRuntime.<ModelBlockDefinition>asIterable(var1)) {
         this.mapVariants.putAll(var4.mapVariants);
      }

   }

   public ModelBlockDefinition$Variants getVariants(String var1) {
      ModelBlockDefinition$Variants var2 = (ModelBlockDefinition$Variants)this.mapVariants.get(var1);
      if (var2 == null) {
         throw new ModelBlockDefinition$MissingVariantException(this);
      } else {
         return var2;
      }
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 instanceof ModelBlockDefinition) {
         ModelBlockDefinition var2 = (ModelBlockDefinition)var1;
         return this.mapVariants.equals(var2.mapVariants);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.mapVariants.hashCode();
   }
}
