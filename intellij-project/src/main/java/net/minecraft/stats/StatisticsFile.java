package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatisticsFile extends StatFileWriter {
   public static final Logger logger = LogManager.getLogger();
   public final MinecraftServer mcServer;
   public final File statsFile;
   public final Set w = Sets.newHashSet();
   public int l;
   public boolean V;
   public static final long b = -824893012302627116L;

   public StatisticsFile(MinecraftServer var1, File var2) {
      this.l = (int)b;
      this.V = false;
      this.mcServer = var1;
      this.statsFile = var2;
   }

   public void readStatFile() {
      if (this.statsFile.isFile()) {
         try {
            this.statsData.clear();
            this.statsData.putAll(this.parseJson(FileUtils.readFileToString(this.statsFile)));
         } catch (IOException var2) {
            logger.error("Couldn't read statistics file " + String.valueOf(this.statsFile), var2);
         } catch (JsonParseException var3) {
            logger.error("Couldn't parse statistics file " + String.valueOf(this.statsFile), var3);
         }
      }

   }

   public void saveStatFile() {
      try {
         FileUtils.writeStringToFile(this.statsFile, dumpJson(this.statsData));
      } catch (IOException var2) {
         logger.error("Couldn't save stats", var2);
      }

   }

   public void unlockAchievement(EntityPlayer var1, StatBase var2, int var3) {
      int var5 = var2.isAchievement() ? this.readStat(var2) : 0;
      super.unlockAchievement(var1, var2, var3);
      this.w.add(var2);
      if (var2.isAchievement() && var5 == 0 && var3 > 0) {
         this.V = true;
         if (this.mcServer.isAnnouncingPlayerAchievements()) {
            this.mcServer.getConfigurationManager().sendChatMsg(new ChatComponentTranslation("chat.type.achievement", new Object[]{var1.getDisplayName(), var2.createChatComponent()}));
         }
      }

      if (var2.isAchievement() && var5 > 0 && var3 == 0) {
         this.V = true;
         if (this.mcServer.isAnnouncingPlayerAchievements()) {
            this.mcServer.getConfigurationManager().sendChatMsg(new ChatComponentTranslation("chat.type.achievement.taken", new Object[]{var1.getDisplayName(), var2.createChatComponent()}));
         }
      }

   }

   public Set u() {
      HashSet var1 = Sets.newHashSet(this.w);
      this.w.clear();
      this.V = false;
      return var1;
   }

   public Map parseJson(String var1) {
      JsonElement var3 = (new JsonParser()).parse(var1);
      if (!var3.isJsonObject()) {
         return Maps.newHashMap();
      } else {
         JsonObject var4 = var3.getAsJsonObject();
         HashMap var5 = Maps.newHashMap();
         Iterator var6 = var4.entrySet().iterator();
         if (var6.hasNext()) {
            Map.Entry var7 = (Map.Entry)var6.next();
            StatBase var8 = StatList.getOneShotStat((String)var7.getKey());
            if (var8 != null) {
               TupleIntJsonSerializable var9 = new TupleIntJsonSerializable();
               if (((JsonElement)var7.getValue()).isJsonPrimitive() && ((JsonElement)var7.getValue()).getAsJsonPrimitive().isNumber()) {
                  var9.setIntegerValue(((JsonElement)var7.getValue()).getAsInt());
               }

               if (((JsonElement)var7.getValue()).isJsonObject()) {
                  JsonObject var10 = ((JsonElement)var7.getValue()).getAsJsonObject();
                  if (var10.has("value") && var10.get("value").isJsonPrimitive() && var10.get("value").getAsJsonPrimitive().isNumber()) {
                     var9.setIntegerValue(var10.getAsJsonPrimitive("value").getAsInt());
                  }

                  if (var10.has("progress") && var8.x() != null) {
                     try {
                        Constructor var11 = var8.x().getConstructor();
                        IJsonSerializable var12 = (IJsonSerializable)var11.newInstance();
                        var12.fromJson(var10.get("progress"));
                        var9.setJsonSerializableValue(var12);
                     } catch (Throwable var13) {
                        logger.warn("Invalid statistic progress in " + String.valueOf(this.statsFile), var13);
                     }
                  }
               }

               var5.put(var8, var9);
            }

            logger.warn("Invalid statistic in " + String.valueOf(this.statsFile) + ": Don't know what " + (String)var7.getKey() + " is");
         }

         return var5;
      }
   }

   public static String dumpJson(Map var0) {
      JsonObject var2 = new JsonObject();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var0.entrySet())) {
         if (((TupleIntJsonSerializable)var4.getValue()).getJsonSerializableValue() != null) {
            JsonObject var5 = new JsonObject();
            var5.addProperty("value", ((TupleIntJsonSerializable)var4.getValue()).getIntegerValue());

            try {
               var5.add("progress", ((TupleIntJsonSerializable)var4.getValue()).getJsonSerializableValue().getSerializableElement());
            } catch (Throwable var7) {
               logger.warn("Couldn't save statistic " + String.valueOf(((StatBase)var4.getKey()).getStatName()) + ": error serializing progress", var7);
            }

            var2.add(((StatBase)var4.getKey()).statId, var5);
         } else {
            var2.addProperty(((StatBase)var4.getKey()).statId, ((TupleIntJsonSerializable)var4.getValue()).getIntegerValue());
         }
      }

      return var2.toString();
   }

   public void w() {
      Iterator var2 = this.statsData.keySet().iterator();
      if (var2.hasNext()) {
         StatBase var3 = (StatBase)var2.next();
         this.w.add(var3);
      }

   }

   public void s(EntityPlayerMP var1) {
      int var3 = this.mcServer.getTickCounter();
      HashMap var4 = Maps.newHashMap();
      if (this.V || var3 - this.l > 300) {
         this.l = var3;

         for(StatBase var6 : client.util.DecompilerRuntime.<StatBase>asIterable(this.u())) {
            var4.put(var6, this.readStat(var6));
         }
      }

      var1.playerNetServerHandler.sendPacket(new S37PacketStatistics(var4));
   }

   public void sendAchievements(EntityPlayerMP var1) {
      HashMap var3 = Maps.newHashMap();
      Iterator var4 = AchievementList.achievementList.iterator();
      if (var4.hasNext()) {
         Achievement var5 = (Achievement)var4.next();
         if (this.hasAchievementUnlocked(var5)) {
            var3.put(var5, this.readStat(var5));
            this.w.remove(var5);
         }
      }

      var1.playerNetServerHandler.sendPacket(new S37PacketStatistics(var3));
   }

   public boolean M() {
      return this.V;
   }
}
