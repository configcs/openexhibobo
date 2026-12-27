package net.minecraft.entity;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SharedMonsterAttributes {
   public static final Logger logger = LogManager.getLogger();
   public static final IAttribute maxHealth = (new RangedAttribute((IAttribute)null, "generic.maxHealth", (double)20.0F, (double)0.0F, (double)1024.0F)).setDescription("Max Health").setShouldWatch(true);
   public static final IAttribute followRange = (new RangedAttribute((IAttribute)null, "generic.followRange", (double)32.0F, (double)0.0F, (double)2048.0F)).setDescription("Follow Range");
   public static final IAttribute knockbackResistance = (new RangedAttribute((IAttribute)null, "generic.knockbackResistance", (double)0.0F, (double)0.0F, (double)1.0F)).setDescription("Knockback Resistance");
   public static final IAttribute movementSpeed = (new RangedAttribute((IAttribute)null, "generic.movementSpeed", (double)0.7F, (double)0.0F, (double)1024.0F)).setDescription("Movement Speed").setShouldWatch(true);
   public static final IAttribute attackDamage = new RangedAttribute((IAttribute)null, "generic.attackDamage", (double)2.0F, (double)0.0F, (double)2048.0F);

   public static NBTTagList writeBaseAttributeMapToNBT(BaseAttributeMap var0) {
      NBTTagList var2 = new NBTTagList();

      for(IAttributeInstance var4 : client.util.DecompilerRuntime.<IAttributeInstance>asIterable(var0.getAllAttributes())) {
         var2.appendTag(writeAttributeInstanceToNBT(var4));
      }

      return var2;
   }

   public static NBTTagCompound writeAttributeInstanceToNBT(IAttributeInstance var0) {
      NBTTagCompound var2 = new NBTTagCompound();
      IAttribute var3 = var0.getAttribute();
      var2.setString("Name", var3.getAttributeUnlocalizedName());
      var2.setDouble("Base", var0.getBaseValue());
      Collection var4 = var0.J();
      if (var4 != null && !var4.isEmpty()) {
         NBTTagList var5 = new NBTTagList();

         for(AttributeModifier var7 : client.util.DecompilerRuntime.<AttributeModifier>asIterable(var4)) {
            if (var7.isSaved()) {
               var5.appendTag(writeAttributeModifierToNBT(var7));
            }
         }

         var2.setTag("Modifiers", var5);
      }

      return var2;
   }

   public static NBTTagCompound writeAttributeModifierToNBT(AttributeModifier var0) {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setString("Name", var0.getName());
      var1.setDouble("Amount", var0.getAmount());
      var1.setInteger("Operation", var0.getOperation());
      var1.setLong("UUIDMost", var0.getID().getMostSignificantBits());
      var1.setLong("UUIDLeast", var0.getID().getLeastSignificantBits());
      return var1;
   }

   public static void setAttributeModifiers(BaseAttributeMap var0, NBTTagList var1) {
      for(int var3 = 0; var3 < var1.tagCount(); ++var3) {
         NBTTagCompound var4 = var1.getCompoundTagAt(var3);
         IAttributeInstance var5 = var0.getAttributeInstanceByName(var4.getString("Name"));
         if (var5 != null) {
            applyModifiersToAttributeInstance(var5, var4);
         } else {
            logger.warn("Ignoring unknown attribute '" + var4.getString("Name") + "'");
         }
      }

   }

   public static void applyModifiersToAttributeInstance(IAttributeInstance var0, NBTTagCompound var1) {
      var0.setBaseValue(var1.getDouble("Base"));
      if (var1.hasKey("Modifiers", 9)) {
         NBTTagList var3 = var1.getTagList("Modifiers", 10);

         for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
            AttributeModifier var5 = readAttributeModifierFromNBT(var3.getCompoundTagAt(var4));
            if (var5 != null) {
               AttributeModifier var6 = var0.getModifier(var5.getID());
               if (var6 != null) {
                  var0.removeModifier(var6);
               }

               var0.applyModifier(var5);
            }
         }
      }

   }

   public static AttributeModifier readAttributeModifierFromNBT(NBTTagCompound var0) {
      UUID var1 = new UUID(var0.getLong("UUIDMost"), var0.getLong("UUIDLeast"));

      try {
         return new AttributeModifier(var1, var0.getString("Name"), var0.getDouble("Amount"), var0.getInteger("Operation"));
      } catch (Exception var3) {
         logger.warn("Unable to create attribute: " + var3.getMessage());
         return null;
      }
   }
}
