package client.minecraft;

import client.util.RandomEntityRule;
import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class RandomEntityProperties {
   public String name = null;
   public String basePath = null;
   public ResourceLocation[] resourceArray = null;
   public RandomEntityRule[] randomEntityRuleArray = null;

   public RandomEntityProperties(String var1, ResourceLocation[] var2) {
      ConnectedParser var3 = new ConnectedParser("RandomEntities");
      this.name = var3.getBaseName(var1);
      this.basePath = var3.getDirectory(var1);
      this.resourceArray = var2;
   }

   public RandomEntityProperties(Properties var1, String var2, ResourceLocation var3) {
      ConnectedParser var4 = new ConnectedParser("RandomEntities");
      this.name = var4.getBaseName(var2);
      this.basePath = var4.getDirectory(var2);
      this.randomEntityRuleArray = this.computeRandomEntityRuleArray(var1, var2, var3, var4);
   }

   public ResourceLocation computeResourceLocation(ResourceLocation var1, IRandomEntity var2) {
      if (this.randomEntityRuleArray != null) {
         for(int var4 = 0; var4 < this.randomEntityRuleArray.length; ++var4) {
            RandomEntityRule var5 = this.randomEntityRuleArray[var4];
            if (var5.isIRandomEntity(var2)) {
               return var5.computeResourceLocation(var1, var2.getSeed());
            }
         }
      }

      if (this.resourceArray != null) {
         int var6 = var2.getSeed();
         int var7 = var6 % this.resourceArray.length;
         return this.resourceArray[var7];
      } else {
         return var1;
      }
   }

   public RandomEntityRule[] computeRandomEntityRuleArray(Properties var1, String var2, ResourceLocation var3, ConnectedParser var4) {
      ArrayList var6 = new ArrayList();
      int var7 = var1.size();

      for(int var8 = 0; var8 < var7; ++var8) {
         int var9 = var8 + 1;
         String var10 = var1.getProperty("textures." + var9);
         if (var10 == null) {
            var10 = var1.getProperty("skins." + var9);
         }

         if (var10 != null) {
            RandomEntityRule var11 = new RandomEntityRule(var1, var2, var3, var9, var10, var4);
            if (var11.isValid(var2)) {
               var6.add(var11);
            }
         }
      }

      RandomEntityRule[] var12 = (RandomEntityRule[])var6.toArray(new RandomEntityRule[var6.size()]);
      return var12;
   }

   public boolean isValid(String var1) {
      if (this.resourceArray == null && this.randomEntityRuleArray == null) {
         Config.warn("No skins specified: " + var1);
         return false;
      } else {
         if (this.randomEntityRuleArray != null) {
            int var3 = 0;
            if (var3 < this.randomEntityRuleArray.length) {
               RandomEntityRule var4 = this.randomEntityRuleArray[var3];
               if (!var4.isValid(var1)) {
                  return false;
               }

               ++var3;
            }
         }

         if (this.resourceArray != null) {
            int var6 = 0;
            if (var6 < this.resourceArray.length) {
               ResourceLocation var8 = this.resourceArray[var6];
               if (!Config.hasResource(var8)) {
                  Config.warn("Texture not found: " + var8.getResourcePath());
                  return false;
               }

               ++var6;
            }
         }

         return true;
      }
   }

   public boolean isEmpty() {
      return this.randomEntityRuleArray == null && this.resourceArray == null;
   }
}
