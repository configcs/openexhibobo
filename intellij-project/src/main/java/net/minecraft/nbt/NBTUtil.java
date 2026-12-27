package net.minecraft.nbt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.util.StringUtils;

public final class NBTUtil {
   public static GameProfile readGameProfileFromNBT(NBTTagCompound var0) {
      String var2 = null;
      String var3 = null;
      if (var0.hasKey("Name", 8)) {
         var2 = var0.getString("Name");
      }

      if (var0.hasKey("Id", 8)) {
         var3 = var0.getString("Id");
      }

      if (StringUtils.isNullOrEmpty(var2) && StringUtils.isNullOrEmpty(var3)) {
         return null;
      } else {
         UUID var4;
         try {
            var4 = UUID.fromString(var3);
         } catch (Throwable var13) {
            var4 = null;
         }

         GameProfile var5 = new GameProfile(var4, var2);
         if (var0.hasKey("Properties", 10)) {
            NBTTagCompound var6 = var0.getCompoundTag("Properties");
            Iterator var7 = var6.getKeySet().iterator();
            if (var7.hasNext()) {
               String var8 = (String)var7.next();
               NBTTagList var9 = var6.getTagList(var8, 10);
               int var10 = 0;
               if (var10 < var9.tagCount()) {
                  NBTTagCompound var11 = var9.getCompoundTagAt(var10);
                  String var12 = var11.getString("Value");
                  if (var11.hasKey("Signature", 8)) {
                     var5.getProperties().put(var8, new Property(var8, var12, var11.getString("Signature")));
                  }

                  var5.getProperties().put(var8, new Property(var8, var12));
                  ++var10;
               }
            }
         }

         return var5;
      }
   }

   public static NBTTagCompound writeGameProfile(NBTTagCompound var0, GameProfile var1) {
      if (!StringUtils.isNullOrEmpty(var1.getName())) {
         var0.setString("Name", var1.getName());
      }

      if (var1.getId() != null) {
         var0.setString("Id", var1.getId().toString());
      }

      if (!var1.getProperties().isEmpty()) {
         NBTTagCompound var3 = new NBTTagCompound();
         Iterator var4 = var1.getProperties().keySet().iterator();
         if (var4.hasNext()) {
            String var5 = (String)var4.next();
            NBTTagList var6 = new NBTTagList();
            Iterator var7 = var1.getProperties().get(var5).iterator();
            if (var7.hasNext()) {
               Property var8 = (Property)var7.next();
               NBTTagCompound var9 = new NBTTagCompound();
               var9.setString("Value", var8.getValue());
               if (var8.hasSignature()) {
                  var9.setString("Signature", var8.getSignature());
               }

               var6.appendTag(var9);
            }

            var3.setTag(var5, var6);
         }

         var0.setTag("Properties", var3);
      }

      return var0;
   }

   public static boolean W(NBTBase var0, NBTBase var1, boolean var2) {
      if (var0 == var1) {
         return true;
      } else if (var0 == null) {
         return true;
      } else if (var1 == null) {
         return false;
      } else if (!var0.getClass().equals(var1.getClass())) {
         return false;
      } else if (var0 instanceof NBTTagCompound) {
         NBTTagCompound var10 = (NBTTagCompound)var0;
         NBTTagCompound var11 = (NBTTagCompound)var1;

         for(String var13 : client.util.DecompilerRuntime.<String>asIterable(var10.getKeySet())) {
            NBTBase var14 = var10.getTag(var13);
            if (!W(var14, var11.getTag(var13), var2)) {
               return false;
            }
         }

         return true;
      } else if (var0 instanceof NBTTagList && var2) {
         NBTTagList var4 = (NBTTagList)var0;
         NBTTagList var5 = (NBTTagList)var1;
         if (var4.tagCount() == 0) {
            return var5.tagCount() == 0;
         } else {
            for(int var6 = 0; var6 < var4.tagCount(); ++var6) {
               NBTBase var7 = var4.get(var6);
               boolean var8 = false;

               for(int var9 = 0; var9 < var5.tagCount(); ++var9) {
                  if (W(var7, var5.get(var9), var2)) {
                     var8 = true;
                     break;
                  }
               }

               if (!var8) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return var0.equals(var1);
      }
   }
}
