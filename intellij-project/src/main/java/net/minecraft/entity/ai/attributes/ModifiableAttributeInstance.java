package net.minecraft.entity.ai.attributes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ModifiableAttributeInstance implements IAttributeInstance {
   public final BaseAttributeMap attributeMap;
   public final IAttribute genericAttribute;
   public final Map mapByOperation = Maps.newHashMap();
   public final Map mapByName = Maps.newHashMap();
   public final Map mapByUUID = Maps.newHashMap();
   public double baseValue;
   public boolean needsUpdate = true;
   public double cachedValue;
   public static final String a = "Modifier is already applied on this attribute!";

   public ModifiableAttributeInstance(BaseAttributeMap var1, IAttribute var2) {
      this.attributeMap = var1;
      this.genericAttribute = var2;
      this.baseValue = var2.getDefaultValue();

      for(int var4 = 0; var4 < 3; ++var4) {
         this.mapByOperation.put(var4, Sets.newHashSet());
      }

   }

   public IAttribute getAttribute() {
      return this.genericAttribute;
   }

   public double getBaseValue() {
      return this.baseValue;
   }

   public void setBaseValue(double var1) {
      if (var1 != this.getBaseValue()) {
         this.baseValue = var1;
         this.flagForUpdate();
      }

   }

   public Collection getModifiersByOperation(int var1) {
      return (Collection)this.mapByOperation.get(var1);
   }

   public Collection J() {
      HashSet var2 = Sets.newHashSet();

      for(int var3 = 0; var3 < 3; ++var3) {
         var2.addAll(this.getModifiersByOperation(var3));
      }

      return var2;
   }

   public AttributeModifier getModifier(UUID var1) {
      return (AttributeModifier)this.mapByUUID.get(var1);
   }

   public boolean hasModifier(AttributeModifier var1) {
      return this.mapByUUID.get(var1.getID()) != null;
   }

   public void applyModifier(AttributeModifier var1) {
      if (this.getModifier(var1.getID()) != null) {
         throw new IllegalArgumentException("Modifier is already applied on this attribute!");
      } else {
         Object var3 = (Set)this.mapByName.get(var1.getName());
         if (var3 == null) {
            var3 = Sets.newHashSet();
            this.mapByName.put(var1.getName(), var3);
         }

         ((Set)this.mapByOperation.get(var1.getOperation())).add(var1);
         ((Set)var3).add(var1);
         this.mapByUUID.put(var1.getID(), var1);
         this.flagForUpdate();
      }
   }

   public void flagForUpdate() {
      this.needsUpdate = true;
      this.attributeMap.C(this);
   }

   public void removeModifier(AttributeModifier var1) {
      for(int var3 = 0; var3 < 3; ++var3) {
         Set var4 = (Set)this.mapByOperation.get(var3);
         var4.remove(var1);
      }

      Set var5 = (Set)this.mapByName.get(var1.getName());
      if (var5 != null) {
         var5.remove(var1);
         if (var5.isEmpty()) {
            this.mapByName.remove(var1.getName());
         }
      }

      this.mapByUUID.remove(var1.getID());
      this.flagForUpdate();
   }

   public void removeAllModifiers() {
      Collection var2 = this.J();
      if (var2 != null) {
         for(AttributeModifier var4 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(Lists.newArrayList(var2))) {
            this.removeModifier(var4);
         }
      }

   }

   public double getAttributeValue() {
      if (this.needsUpdate) {
         this.cachedValue = this.computeValue();
         this.needsUpdate = false;
      }

      return this.cachedValue;
   }

   public double computeValue() {
      double var2 = this.getBaseValue();

      for(AttributeModifier var5 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(this.C(0))) {
         var2 += var5.getAmount();
      }

      double var8 = var2;

      for(AttributeModifier var7 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(this.C(1))) {
         var8 += var2 * var7.getAmount();
      }

      for(AttributeModifier var10 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(this.C(2))) {
         var8 *= (double)1.0F + var10.getAmount();
      }

      return this.genericAttribute.clampValue(var8);
   }

   public Collection C(int var1) {
      HashSet var3 = Sets.newHashSet(this.getModifiersByOperation(var1));

      for(IAttribute var4 = this.genericAttribute.J(); var4 != null; var4 = var4.J()) {
         IAttributeInstance var5 = this.attributeMap.getAttributeInstance(var4);
         if (var5 != null) {
            var3.addAll(var5.getModifiersByOperation(var1));
         }
      }

      return var3;
   }
}
