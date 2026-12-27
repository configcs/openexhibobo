package exhibition.util;

import client.minecraft.MinecraftHolder;
import client.util.ScoreboardLinePredicate;
import client.util.ScoreboardObjectiveFilter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.StringUtils;

public class HypixelUtil {
   public static boolean onHypixel = false;
   public static boolean verified = false;
   public static List scoreboardLines;

   public static boolean isOnHypixel() {
      return true;
   }

   public static void setVerified(boolean var0) {
      verified = var0;
   }

   public static boolean isItemStack(ItemStack var0) {
      if (var0 == null) {
         return false;
      } else if (var0.hasTagCompound() && var0.getTagCompound().hasKey("ExtraAttributes", 10)) {
         NBTTagCompound var1 = var0.getTagCompound().getCompoundTag("ExtraAttributes");
         return var1.hasKey("Nonce", 3);
      } else {
         return false;
      }
   }

   public static List getListForItemStack(ItemStack var0) {
      ArrayList var2 = new ArrayList();
      if (var0.hasTagCompound() && var0.getTagCompound().hasKey("display", 10)) {
         NBTTagCompound var3 = var0.getTagCompound().getCompoundTag("display");
         if (var3.getTagId("Lore") == 9) {
            NBTTagList var4 = var3.getTagList("Lore", 8);
            if (var4.tagCount() > 0) {
               for(int var5 = 0; var5 < var4.tagCount(); ++var5) {
                  String var6 = var4.getStringTagAt(var5);
                  if (!var6.equals("§f§7") && !var6.equals("§7") && (var6.startsWith("§f§7§9") || var6.startsWith("§9") || var6.contains("RARE")) && !var6.replaceFirst("§7", "").contains("§7") && !var6.endsWith("Attack Damage") && !var6.endsWith("Unbreakable") && !var6.toLowerCase().contains("fashion") && !var6.toLowerCase().contains("mystic") && !var6.contains("As strong") && !var6.contains("Gotta go") && !var6.contains("Purple Gold")) {
                     var2.add(StringUtils.stripControlCodes(var6));
                  }
               }
            }
         }
      }

      return var2;
   }

   public static ArrayList getArrayList() {
      if (MinecraftHolder.mc.theWorld == null) {
         return new ArrayList();
      } else {
         Scoreboard var0 = MinecraftHolder.mc.theWorld.getScoreboard();
         if (var0 == null) {
            return new ArrayList();
         } else {
            ScoreObjective var1 = var0.getObjectiveInDisplaySlot(1);
            return var1 == null ? new ArrayList() : (ArrayList)var0.getSortedScores(var1).stream().map((java.lang.Object p0) -> HypixelUtil.lambda$getScoreboardLines$0((net.minecraft.scoreboard.Scoreboard)null, ((net.minecraft.scoreboard.Score) p0))).collect(Collectors.toList());
         }
      }
   }

   public static boolean isHypixelScoreboard() {
      ArrayList var0 = getArrayList();
      if (var0.isEmpty()) {
         return false;
      } else {
         return ((String)var0.get(0)).equals("§ewww.hypixel.ne\ud83c\udf82§et") ? true : ((String)var0.get(0)).equals("§ewww.hypixel.ne§g§et");
      }
   }

   public static boolean isScoreboardTitleContaining(String var0) {
      if (Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
         Scoreboard var1 = Minecraft.getMinecraft().theWorld.getScoreboard();
         if (var1 == null) {
            return false;
         } else {
            ScoreObjective var2 = null;
            ScorePlayerTeam var3 = var1.getPlayersTeam(Minecraft.getMinecraft().thePlayer.getName());
            if (var3 != null) {
               int var4 = var3.getChatFormat().getColorIndex();
               if (var4 >= 0) {
                  var2 = var1.getObjectiveInDisplaySlot(3 + var4);
               }
            }

            ScoreObjective var6 = var2 != null ? var2 : var1.getObjectiveInDisplaySlot(1);
            if (var6 != null) {
               String var5 = StringUtils.j(var6.getDisplayName());
               return var5.toLowerCase().contains(var0.toLowerCase());
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean isGameScoreboard() {
      return isScoreboardLineContaining("left:") || isScoreboardLineContaining("next event:");
   }

   public static boolean isGameStarting() {
      return isScoreboardLineContaining("starting in") || isScoreboardLineContaining("waiting..");
   }

   public static String[] computeTextArray(String var0, String var1) {
      if (Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
         Scoreboard var3 = Minecraft.getMinecraft().theWorld.getScoreboard();
         if (var3 == null) {
            return null;
         } else {
            ScoreObjective var4 = null;
            ScorePlayerTeam var5 = var3.getPlayersTeam(Minecraft.getMinecraft().thePlayer.getName());
            if (var5 != null) {
               int var6 = var5.getChatFormat().getColorIndex();
               if (var6 >= 0) {
                  var4 = var3.getObjectiveInDisplaySlot(3 + var6);
               }
            }

            ScoreObjective var17 = var4 != null ? var4 : var3.getObjectiveInDisplaySlot(1);
            if (var17 != null) {
               try {
                  Scoreboard var7 = var17.getScoreboard();
                  Collection var8 = var7.getSortedScores(var17);
                  ArrayList var9 = (ArrayList)var8.stream().filter(new ScoreboardLinePredicate()).collect(Collectors.toCollection(Lists::newArrayList));
                  if (var9.size() > 15) {
                     ArrayList var10 = Lists.newArrayList(Iterables.skip(var9, var8.size() - 15));
                  }

                  Iterator var11 = var9.iterator();
                  if (var11.hasNext()) {
                     Score var12 = (Score)var11.next();
                     ScorePlayerTeam var13 = var3.getPlayersTeam(var12.getPlayerName());
                     String var14 = ScorePlayerTeam.formatPlayerName(var13, var12.getPlayerName()).replace("\ud83d\udc7d", "").replace("\ud83c\udf82", "");
                     String var15 = StringUtils.j(var14);
                     if (var15.toLowerCase().contains(var0.toLowerCase())) {
                        return var15.split(var1);
                     }
                  }
               } catch (Exception var16) {
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean isScoreboardLineContaining(String var0) {
      if (Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
         Scoreboard var2 = Minecraft.getMinecraft().theWorld.getScoreboard();
         if (var2 == null) {
            scoreboardLines = null;
            return false;
         } else {
            if (scoreboardLines != null) {
               try {
                  for(String var4 : client.util.DecompilerRuntime.<String>asIterable(Lists.newArrayList(scoreboardLines))) {
                     if (var4.toLowerCase().contains(var0.toLowerCase())) {
                        return true;
                     }
                  }
               } catch (Exception var16) {
                  scoreboardLines = null;
               }
            }

            ScoreObjective var17 = null;
            ScorePlayerTeam var18 = var2.getPlayersTeam(Minecraft.getMinecraft().thePlayer.getName());
            if (var18 != null) {
               int var5 = var18.getChatFormat().getColorIndex();
               if (var5 >= 0) {
                  var17 = var2.getObjectiveInDisplaySlot(3 + var5);
               }
            }

            ScoreObjective var19 = var17 != null ? var17 : var2.getObjectiveInDisplaySlot(1);
            if (var19 != null) {
               try {
                  Scoreboard var6 = var19.getScoreboard();
                  Collection var7 = var6.getSortedScores(var19);
                  ArrayList var8 = (ArrayList)var7.stream().filter(new ScoreboardObjectiveFilter()).collect(Collectors.toCollection(Lists::newArrayList));
                  ArrayList var9;
                  if (var8.size() > 15) {
                     var9 = Lists.newArrayList(Iterables.skip(var8, var7.size() - 15));
                  } else {
                     var9 = var8;
                  }

                  boolean var10 = false;
                  if (scoreboardLines == null) {
                     scoreboardLines = new ArrayList();

                     for(Score var12 : client.util.DecompilerRuntime.<Score>asIterable(var9)) {
                        ScorePlayerTeam var13 = var2.getPlayersTeam(var12.getPlayerName());
                        String var14 = StringUtils.j(ScorePlayerTeam.formatPlayerName(var13, var12.getPlayerName()).replaceAll("[^§^\\x00-\\x7F]", ""));
                        scoreboardLines.add(var14);
                        if (var14.toLowerCase().contains(var0.toLowerCase())) {
                           var10 = true;
                        }
                     }
                  }

                  return var10;
               } catch (Exception var15) {
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static String lambda$getScoreboardLines$0(Scoreboard var0, Score var1) {
      return ScorePlayerTeam.formatPlayerName(var0.getPlayersTeam(var1.getPlayerName()), var1.getPlayerName());
   }
}
