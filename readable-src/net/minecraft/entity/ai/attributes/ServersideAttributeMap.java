package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.management.LowerStringMap;

public class ServersideAttributeMap extends BaseAttributeMap {
   public final Set attributeInstanceSet = Sets.newHashSet();
   public final Map descriptionToAttributeInstanceMap = new LowerStringMap();

   public ModifiableAttributeInstance getAttributeInstance(IAttribute var1) {
      return (ModifiableAttributeInstance)super.getAttributeInstance(var1);
   }

   public ModifiableAttributeInstance getAttributeInstanceByName(String var1) {
      IAttributeInstance var2 = super.getAttributeInstanceByName(var1);
      if (var2 == null) {
         var2 = (IAttributeInstance)this.descriptionToAttributeInstanceMap.get(var1);
      }

      return (ModifiableAttributeInstance)var2;
   }

   public IAttributeInstance registerAttribute(IAttribute var1) {
      IAttributeInstance var2 = super.registerAttribute(var1);
      if (var1 instanceof RangedAttribute && ((RangedAttribute)var1).getDescription() != null) {
         this.descriptionToAttributeInstanceMap.put(((RangedAttribute)var1).getDescription(), var2);
      }

      return var2;
   }

   public IAttributeInstance f(IAttribute var1) {
      return new ModifiableAttributeInstance(this, var1);
   }

   public void C(IAttributeInstance var1) {
      if (var1.getAttribute().getShouldWatch()) {
         this.attributeInstanceSet.add(var1);
      }

      for(IAttribute var4 : client.util.DecompilerRuntime.<IAttribute>asIterable(this.h.get(var1.getAttribute()))) {
         ModifiableAttributeInstance var5 = this.getAttributeInstance(var4);
         if (var5 != null) {
            var5.flagForUpdate();
         }
      }

   }

   public Set getAttributeInstanceSet() {
      return this.attributeInstanceSet;
   }

   public Collection getWatchedAttributes() {
      HashSet var2 = Sets.newHashSet();

      for(IAttributeInstance var4 : client.util.DecompilerRuntime.<IAttributeInstance>asIterable(this.getAllAttributes())) {
         if (var4.getAttribute().getShouldWatch()) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public IAttributeInstance getAttributeInstanceByName2(String var1) {
      return this.getAttributeInstanceByName(var1);
   }

   public IAttributeInstance getAttributeInstance2(IAttribute var1) {
      return this.getAttributeInstance(var1);
   }
}
