package client.management;

import exhibition.util.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.StringUtils;

public class FriendManager {
   public static final File file = FileUtils.computeFile("Friends");
   public static final HashMap hashMap = new HashMap();

   public static void reloadFriends() {
      loadFriendsFromFile();
   }

   public static void addFriend(String var0, String var1) {
      if (!var0.equals("")) {
         if (!isFriend(var0)) {
            hashMap.putIfAbsent(var0, var1);
            saveFriends();
         }

      }
   }

   public static String getFriendAlias(String var0) {
      return (String)hashMap.getOrDefault(StringUtils.stripControlCodes(var0), "null");
   }

   public static void removeFriend(String var0) {
      if (hashMap.remove(var0) != null) {
         saveFriends();
      }

   }

   public static boolean isFriend(String var0) {
      return Minecraft.getMinecraft().thePlayer != null && Minecraft.getMinecraft().thePlayer.getGameProfile() != null && Minecraft.getMinecraft().thePlayer.getGameProfile().getName().equals(var0) ? true : hashMap.containsKey(var0);
   }

   public static boolean isEntityPlayer(EntityPlayer var0) {
      return isFriend(var0.getGameProfile().getName());
   }

   public static void loadFriendsFromFile() {
      hashMap.clear();
      List var1 = FileUtils.getListForFile(file);
      Iterator var2 = var1.iterator();
      if (var2.hasNext()) {
         String var3 = (String)var2.next();

         try {
            String[] var4 = var3.split(":");
            String var5 = var4[0];
            String var6 = var4[1];
            if (!isFriend(var5) && !var5.equals("")) {
               hashMap.putIfAbsent(var5, var6);
            }
         } catch (Exception var7) {
         }
      }

   }

   public static void saveFriends() {
      ArrayList var1 = new ArrayList();
      Iterator var2 = hashMap.entrySet().iterator();
      if (var2.hasNext()) {
         Map.Entry var3 = (Map.Entry)var2.next();
         String var4 = (String)var3.getKey();
         String var5 = (String)var3.getValue();
         var1.add(String.format("%s:%s", var4, var5));
      }

      FileUtils.processFile(file, var1, true);
   }
}
