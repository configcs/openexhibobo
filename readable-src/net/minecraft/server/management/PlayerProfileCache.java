package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.IOUtils;

public class PlayerProfileCache {
   public static final SimpleDateFormat dateFormat;
   public final Map usernameToProfileEntryMap = Maps.newHashMap();
   public final Map uuidToProfileEntryMap = Maps.newHashMap();
   public final LinkedList gameProfiles = Lists.newLinkedList();
   public final MinecraftServer mcServer;
   public final Gson gson;
   public final File usercacheFile;
   public static final ParameterizedType TYPE;

   public PlayerProfileCache(MinecraftServer var1, File var2) {
      this.mcServer = var1;
      this.usercacheFile = var2;
      GsonBuilder var3 = new GsonBuilder();
      var3.registerTypeHierarchyAdapter(PlayerProfileCache$ProfileEntry.class, new PlayerProfileCache$Serializer(this));
      this.gson = var3.create();
      this.load();
   }

   public static GameProfile getGameProfile(MinecraftServer var0, String var1) {
      GameProfile[] var2 = new GameProfile[1];
      PlayerProfileCache$1 var3 = new PlayerProfileCache$1(var2);
      var0.getGameProfileRepository().findProfilesByNames(new String[]{var1}, Agent.MINECRAFT, var3);
      if (!var0.isServerInOnlineMode() && var2[0] == null) {
         UUID var4 = EntityPlayer.getUUID(new GameProfile((UUID)null, var1));
         GameProfile var5 = new GameProfile(var4, var1);
         var3.onProfileLookupSucceeded(var5);
      }

      return var2[0];
   }

   public void addEntry(GameProfile var1) {
      this.addEntry(var1, (Date)null);
   }

   public void addEntry(GameProfile var1, Date var2) {
      UUID var3 = var1.getId();
      if (var2 == null) {
         Calendar var4 = Calendar.getInstance();
         var4.setTime(new Date());
         var4.add(2, 1);
         var2 = var4.getTime();
      }

      String var7 = var1.getName().toLowerCase(Locale.ROOT);
      PlayerProfileCache$ProfileEntry var5 = new PlayerProfileCache$ProfileEntry(this, var1, var2);
      if (this.uuidToProfileEntryMap.containsKey(var3)) {
         PlayerProfileCache$ProfileEntry var6 = (PlayerProfileCache$ProfileEntry)this.uuidToProfileEntryMap.get(var3);
         this.usernameToProfileEntryMap.remove(var6.getGameProfile().getName().toLowerCase(Locale.ROOT));
         this.gameProfiles.remove(var1);
      }

      this.usernameToProfileEntryMap.put(var1.getName().toLowerCase(Locale.ROOT), var5);
      this.uuidToProfileEntryMap.put(var3, var5);
      this.gameProfiles.addFirst(var1);
      this.save();
   }

   public GameProfile getGameProfileForUsername(String var1) {
      String var3 = var1.toLowerCase(Locale.ROOT);
      PlayerProfileCache$ProfileEntry var4 = (PlayerProfileCache$ProfileEntry)this.usernameToProfileEntryMap.get(var3);
      if (var4 != null && (new Date()).getTime() >= var4.expirationDate.getTime()) {
         this.uuidToProfileEntryMap.remove(var4.getGameProfile().getId());
         this.usernameToProfileEntryMap.remove(var4.getGameProfile().getName().toLowerCase(Locale.ROOT));
         this.gameProfiles.remove(var4.getGameProfile());
         var4 = null;
      }

      if (var4 != null) {
         GameProfile var5 = var4.getGameProfile();
         this.gameProfiles.remove(var5);
         this.gameProfiles.addFirst(var5);
      } else {
         GameProfile var6 = getGameProfile(this.mcServer, var3);
         if (var6 != null) {
            this.addEntry(var6);
            var4 = (PlayerProfileCache$ProfileEntry)this.usernameToProfileEntryMap.get(var3);
         }
      }

      this.save();
      return var4 == null ? null : var4.getGameProfile();
   }

   public String[] getUsernames() {
      ArrayList var1 = Lists.newArrayList(this.usernameToProfileEntryMap.keySet());
      return (String[])var1.toArray(new String[var1.size()]);
   }

   public GameProfile getProfileByUUID(UUID var1) {
      PlayerProfileCache$ProfileEntry var2 = (PlayerProfileCache$ProfileEntry)this.uuidToProfileEntryMap.get(var1);
      return var2 == null ? null : var2.getGameProfile();
   }

   public PlayerProfileCache$ProfileEntry getByUUID(UUID var1) {
      PlayerProfileCache$ProfileEntry var2 = (PlayerProfileCache$ProfileEntry)this.uuidToProfileEntryMap.get(var1);
      if (var2 != null) {
         GameProfile var3 = var2.getGameProfile();
         this.gameProfiles.remove(var3);
         this.gameProfiles.addFirst(var3);
      }

      return var2;
   }

   public void load() {
      BufferedReader var2 = null;

      try {
         var2 = Files.newReader(this.usercacheFile, Charsets.UTF_8);
         List var3 = (List)this.gson.fromJson(var2, TYPE);
         this.usernameToProfileEntryMap.clear();
         this.uuidToProfileEntryMap.clear();
         this.gameProfiles.clear();

         for(PlayerProfileCache$ProfileEntry var5 : client.util.DecompilerRuntime.<PlayerProfileCache$ProfileEntry>asIterable(Lists.reverse(var3))) {
            if (var5 != null) {
               this.addEntry(var5.getGameProfile(), var5.getExpirationDate());
            }
         }
      } catch (FileNotFoundException var10) {
      } catch (JsonParseException var11) {
      } finally {
         IOUtils.closeQuietly(var2);
      }

   }

   public void save() {
      String var1 = this.gson.toJson(this.getEntriesWithLimit(1000));
      BufferedWriter var2 = null;

      try {
         var2 = Files.newWriter(this.usercacheFile, Charsets.UTF_8);
         var2.write(var1);
         return;
      } catch (FileNotFoundException var8) {
      } catch (IOException var9) {
         return;
      } finally {
         IOUtils.closeQuietly(var2);
      }

   }

   public List getEntriesWithLimit(int var1) {
      ArrayList var3 = Lists.newArrayList();

      for(GameProfile var5 : client.util.DecompilerRuntime.<GameProfile>asIterable(Lists.newArrayList(Iterators.limit(this.gameProfiles.iterator(), var1)))) {
         PlayerProfileCache$ProfileEntry var6 = this.getByUUID(var5.getId());
         if (var6 != null) {
            var3.add(var6);
         }
      }

      return var3;
   }

   static {
      String var0 = "yyyy-MM-dd HH:mm:ss Z";
      dateFormat = new SimpleDateFormat(var0);
      TYPE = new PlayerProfileCache$2();
   }
}
