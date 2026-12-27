package net.minecraft.server.management;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PreYggdrasilConverter {
   public static final Logger LOGGER = LogManager.getLogger();
   public static final File l = new File("banned-ips.txt");
   public static final File D = new File("banned-players.txt");
   public static final File s = new File("ops.txt");
   public static final File N = new File("white-list.txt");

   public static void lookupNames(MinecraftServer var0, Collection var1, ProfileLookupCallback var2) {
      String[] var4 = (String[])Iterators.toArray(Iterators.filter(var1.iterator(), new PreYggdrasilConverter$1()), String.class);
      if (var0.isServerInOnlineMode()) {
         var0.getGameProfileRepository().findProfilesByNames(var4, Agent.MINECRAFT, var2);
      } else {
         for(String var8 : var4) {
            UUID var9 = EntityPlayer.getUUID(new GameProfile((UUID)null, var8));
            GameProfile var10 = new GameProfile(var9, var8);
            var2.onProfileLookupSucceeded(var10);
         }
      }

   }

   public static String getStringUUIDFromName(String var0) {
      if (!StringUtils.isNullOrEmpty(var0) && var0.length() <= 16) {
         MinecraftServer var1 = MinecraftServer.getServer();
         GameProfile var2 = var1.getPlayerProfileCache().getGameProfileForUsername(var0);
         if (var2 != null && var2.getId() != null) {
            return var2.getId().toString();
         } else if (!var1.isSinglePlayer() && var1.isServerInOnlineMode()) {
            ArrayList var3 = Lists.newArrayList();
            PreYggdrasilConverter$5 var4 = new PreYggdrasilConverter$5(var1, var3);
            lookupNames(var1, Lists.newArrayList(new String[]{var0}), var4);
            return var3.size() > 0 && ((GameProfile)var3.get(0)).getId() != null ? ((GameProfile)var3.get(0)).getId().toString() : "";
         } else {
            return EntityPlayer.getUUID(new GameProfile((UUID)null, var0)).toString();
         }
      } else {
         return var0;
      }
   }
}
