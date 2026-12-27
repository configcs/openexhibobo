package client.minecraft;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class ReflectorForge {
   public static Object ALLOW;
   public static Object DENY;
   public static Object DEFAULT;

   public static void trackBrokenTexture(ResourceLocation var0, String var1) {
      if (!Reflector.reflectorMethod_10.exists()) {
         Object var2 = Reflector.invokeStaticObject(Reflector.reflectorMethod_7, new Object[0]);
         Reflector.invokeObject(var2, Reflector.reflectorMethod_10, new Object[]{var0, var1});
      }

   }

   public static void processResourceLocation(ResourceLocation var0) {
      if (!Reflector.reflectorMethod_11.exists()) {
         Object var1 = Reflector.invokeStaticObject(Reflector.reflectorMethod_7, new Object[0]);
         Reflector.invokeObject(var1, Reflector.reflectorMethod_11, new Object[]{var0});
      }

   }

   public static void setLaunchBlackboard(String var0, Object var1) {
      Map var2 = (Map)Reflector.getObjectForReflectorField(Reflector.reflectorField_14);
      if (var2 != null) {
         var2.put(var0, var1);
      }

   }

   public static boolean isRenderGlobal(RenderGlobal var0, float var1, int var2) {
      return Reflector.reflectorMethod_70.exists() && Reflector.isReflectorMethod(Reflector.reflectorMethod_70, new Object[]{var0, var1, var2});
   }

   public static InputStream computeInputStream(String var0) {
      if (!Reflector.reflectorField_59.exists()) {
         return null;
      } else {
         Object var1 = Reflector.getObjectForReflectorField(Reflector.reflectorField_59);
         if (var1 == null) {
            return null;
         } else {
            if (var0.startsWith("/")) {
               var0 = var0.substring(1);
            }

            byte[] var2 = (byte[])Reflector.invokeObject(var1, Reflector.reflectorMethod_107, new Object[]{var0});
            if (var2 == null) {
               return null;
            } else {
               ByteArrayInputStream var3 = new ByteArrayInputStream(var2);
               return var3;
            }
         }
      }
   }

   public static boolean isIBlockState(IBlockState var0) {
      Block var1 = var0.getBlock();
      return !Reflector.reflectorMethod_28.exists() ? var1.F() : Reflector.invokeBoolean(var1, Reflector.reflectorMethod_28, new Object[]{var0});
   }

   public static boolean isItemStack(ItemStack var0) {
      return !Reflector.reflectorMethod_79.exists() ? var0.isItemDamaged() : Reflector.invokeBoolean(var0.getItem(), Reflector.reflectorMethod_79, new Object[]{var0});
   }

   public static boolean isItemArmor(ItemArmor var0, ItemStack var1) {
      int var2 = var0.getColor(var1);
      return var2 != -1;
   }

   public static MapData computeMapData(ItemMap var0, ItemStack var1, World var2) {
      return Reflector.reflectorClass_22.exists() ? ((ItemMap)var1.getItem()).getMapData(var1, var2) : var0.getMapData(var1, var2);
   }

   public static String[] getTextArray() {
      if (!Reflector.reflectorClass_38.exists()) {
         return new String[0];
      } else {
         Object var1 = Reflector.invokeStaticObject(Reflector.reflectorMethod_99, new Object[0]);
         List var2 = (List)Reflector.invokeObject(var1, Reflector.reflectorMethod_98, new Object[0]);
         if (var2 == null) {
            return new String[0];
         } else {
            ArrayList var3 = new ArrayList();

            for(Object var5 : var2) {
               if (Reflector.reflectorClass_41.isInstance(var5)) {
                  String var6 = Reflector.invokeString(var5, Reflector.reflectorMethod_102, new Object[0]);
                  if (var6 != null) {
                     var3.add(var6);
                  }
               }
            }

            String[] var7 = (String[])var3.toArray(new String[var3.size()]);
            return var7;
         }
      }
   }

   public static boolean isEntityLiving(EntityLiving var0, World var1, float var2, float var3, float var4) {
      Object var6 = Reflector.invokeStaticObject(Reflector.reflectorMethod_38, new Object[]{var0, var1, var2, var3, var4});
      return var6 == ALLOW || var6 == DEFAULT && var0.getCanSpawnHere() && var0.isNotColliding();
   }

   public static boolean isEntityLiving(EntityLiving var0, World var1, float var2, int var3, float var4) {
      return Reflector.reflectorMethod_39.exists() && Reflector.isReflectorMethod(Reflector.reflectorMethod_39, new Object[]{var0, var1, var2, var3, var4});
   }

   static {
      ALLOW = Reflector.getObjectForReflectorField(Reflector.reflectorField_8);
      DENY = Reflector.getObjectForReflectorField(Reflector.reflectorField_7);
      DEFAULT = Reflector.getObjectForReflectorField(Reflector.reflectorField_9);
   }
}
