package client.minecraft;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.src.Config;

public class EntityRegistryMap {
   public static final Map classToId = new HashMap();
   public static final Map nameToId = new HashMap();
   public static final Map nameToClass = new HashMap();

   public static int getIntForEntity(Entity var0) {
      return var0 == null ? -1 : getIntForClass(var0.getClass());
   }

   public static int getIntForClass(Class var0) {
      Integer var1 = (Integer)classToId.get(var0);
      return var1 == null ? -1 : var1;
   }

   public static int getIdForName(String var0) {
      Integer var1 = (Integer)nameToId.get(var0);
      return var1 == null ? -1 : var1;
   }

   public static Class computeClass(String var0) {
      Class var1 = (Class)nameToClass.get(var0);
      return var1;
   }

   static {
      for(int var6 = 0; var6 < 1000; ++var6) {
         Class var7 = EntityList.getClassFromID(var6);
         if (var7 != null) {
            String var8 = EntityList.getStringFromID(var6);
            if (var8 != null) {
               if (classToId.containsKey(var7)) {
                  String var10000 = String.valueOf(var7);
                  String var10 = String.valueOf(classToId.get(var7));
                  String var11 = var10000;
                  Config.warn("Duplicate entity class: " + var11 + ", id1: " + var10 + ", id2: " + var6);
               }

               if (nameToId.containsKey(var8)) {
                  String var13 = String.valueOf(nameToId.get(var8));
                  Config.warn("Duplicate entity name: " + var8 + ", id1: " + var13 + ", id2: " + var6);
               }

               if (nameToClass.containsKey(var8)) {
                  String var10001 = String.valueOf(nameToClass.get(var8));
                  String var15 = String.valueOf(var7);
                  String var16 = var10001;
                  Config.warn("Duplicate entity name: " + var8 + ", class1: " + var16 + ", class2: " + var15);
               }

               classToId.put(var7, var6);
               nameToId.put(var8, var6);
               nameToClass.put(var8, var7);
            }
         }
      }

   }
}
