package net.minecraft.entity.ai.attributes;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import net.minecraft.server.management.LowerStringMap;

public abstract class BaseAttributeMap {
   public final Map attributes = Maps.newHashMap();
   public final Map attributesByName = new LowerStringMap();
   public final Multimap h = HashMultimap.create();
   public static final String a = "Attribute is already registered!";

   public IAttributeInstance getAttributeInstance(IAttribute var1) {
      return (IAttributeInstance)this.attributes.get(var1);
   }

   public IAttributeInstance getAttributeInstanceByName(String var1) {
      return (IAttributeInstance)this.attributesByName.get(var1);
   }

   public IAttributeInstance registerAttribute(IAttribute var1) {
      if (this.attributesByName.containsKey(var1.getAttributeUnlocalizedName())) {
         throw new IllegalArgumentException("Attribute is already registered!");
      } else {
         IAttributeInstance var3 = this.f(var1);
         this.attributesByName.put(var1.getAttributeUnlocalizedName(), var3);
         this.attributes.put(var1, var3);

         for(IAttribute var4 = var1.J(); var4 != null; var4 = var4.J()) {
            this.h.put(var4, var1);
         }

         return var3;
      }
   }

   public abstract IAttributeInstance f(IAttribute var1);

   public Collection getAllAttributes() {
      return this.attributesByName.values();
   }

   public void C(IAttributeInstance var1) {
   }

   public void h(Multimap var1) {
      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entries())) {
         IAttributeInstance var5 = this.getAttributeInstanceByName((String)var4.getKey());
         if (var5 != null) {
            var5.removeModifier((AttributeModifier)var4.getValue());
         }
      }

   }

   public void applyAttributeModifiers(Multimap var1) {
      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entries())) {
         IAttributeInstance var5 = this.getAttributeInstanceByName((String)var4.getKey());
         if (var5 != null) {
            var5.removeModifier((AttributeModifier)var4.getValue());
            var5.applyModifier((AttributeModifier)var4.getValue());
         }
      }

   }
}
