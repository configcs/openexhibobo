package exhibition.util;

import client.minecraft.MinecraftHolder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;

public class TeamUtils {
   public static final Pattern PATTERN = Pattern.compile("§(.).*§r");

   public static boolean isEntityLivingBase(EntityLivingBase var0, EntityLivingBase var1) {
      boolean var2 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
      if (var2) {
         if (!HypixelUtil.isScoreboardLineContaining("event:") || HypixelUtil.isScoreboardLineContaining("SPIRE") || HypixelUtil.isScoreboardLineContaining("ROBBERY") || HypixelUtil.isScoreboardLineContaining("BLOCK") || HypixelUtil.isScoreboardLineContaining("RAFFLE") || HypixelUtil.isScoreboardLineContaining("PIZZA")) {
            return var0 == var1;
         }

         if (HypixelUtil.isScoreboardLineContaining("event:") && HypixelUtil.isScoreboardLineContaining("SQUAD")) {
            String var5 = var0.getDisplayName().getFormattedText();
            String var6 = var1.getDisplayName().getFormattedText();
            return var0 == var1 || var5.substring(0, Math.min(var5.length(), 6)).equals(var6.substring(0, Math.min(var6.length(), 6)));
         }

         if (HypixelUtil.isScoreboardLineContaining("event:") && HypixelUtil.isScoreboardLineContaining("BEAST")) {
            String var3 = var0.getDisplayName().getFormattedText();
            String var4 = var1.getDisplayName().getFormattedText();
            return var0 == var1 || var3.contains("BEAST") && var4.contains("BREACH");
         }
      }

      return var0 == var1 || var0.getDisplayName().getFormattedText().contains("§" + getStringForEntityLivingBase(var0)) && var1.getDisplayName().getFormattedText().contains("§" + getStringForEntityLivingBase(var0));
   }

   public static boolean isEntity(Entity var0) {
      return var0 == null ? false : MinecraftHolder.mc.theWorld.loadedEntityList.contains(var0);
   }

   public static String getStringForEntityLivingBase(EntityLivingBase var0) {
      boolean var1 = HypixelUtil.isScoreboardTitleContaining("HYPIXEL PIT") && HypixelUtil.isScoreboardLineContaining("Event:");
      String var2 = var0.getDisplayName().getFormattedText();
      if (var1 && HypixelUtil.isScoreboardLineContaining("TDM")) {
         if (var2.contains("] ")) {
            var2 = var2.split("] ")[1];
         }

         if (var2.contains("]§7")) {
            var2 = var2.split("]§7")[1];
         }

         if (var2.contains("]")) {
            var2 = var2.split("]")[1];
         }
      }

      Matcher var3 = PATTERN.matcher(var2);
      return var3.find() ? var3.group(1) : "f";
   }

   public static boolean isEntityLivingBase(EntityLivingBase var0) {
      if (var0 == MinecraftHolder.mc.thePlayer) {
         return false;
      } else {
         EntityLivingBase var1 = (EntityLivingBase)MinecraftHolder.mc.theWorld.findNearestEntityWithinAABB(EntityArmorStand.class, var0.getEntityBoundingBox(), var0);
         if (var1 == null) {
            return false;
         } else {
            String var2 = var1.getName();
            if (var2.contains("RIGHT CLICK")) {
               return true;
            } else if (var2.contains("ITEM SHOP")) {
               return true;
            } else if (var2.contains("UPGRADES")) {
               return true;
            } else {
               return var2.contains("BANKER") ? true : var2.contains("STREAK POWERS");
            }
         }
      }
   }

   public static boolean isEntityPlayer(EntityPlayer var0) {
      if (var0 == MinecraftHolder.mc.thePlayer) {
         return false;
      } else {
         NetworkPlayerInfo var1 = MinecraftHolder.mc.getNetHandler().getPlayerInfo(var0.getName());
         if (var1 == null) {
            return true;
         } else if (!HypixelUtil.isHypixelScoreboard()) {
            return false;
         } else if (var0.getName().startsWith("§k")) {
            return var0.isInvisible();
         } else if (var1.N() < 1) {
            return true;
         } else {
            ScorePlayerTeam var2 = var1.getPlayerTeam();
            if (var2 == null) {
               return false;
            } else {
               return !var2.getTeamName().isEmpty() ? false : var2.getColorPrefix().equals("§c");
            }
         }
      }
   }

   public static boolean isEntityPlayer_2(EntityPlayer var0) {
      if (var0 == MinecraftHolder.mc.thePlayer) {
         return true;
      } else {
         NetworkPlayerInfo var1 = MinecraftHolder.mc.getNetHandler().getPlayerInfo(MinecraftHolder.mc.thePlayer.getUniqueID());
         if (var1 == null) {
            return false;
         } else {
            ScorePlayerTeam var2 = var1.getPlayerTeam();
            if (var2 == null) {
               return false;
            } else {
               NetworkPlayerInfo var3 = MinecraftHolder.mc.getNetHandler().getPlayerInfo(var0.getUniqueID());
               if (var3 == null) {
                  return false;
               } else {
                  ScorePlayerTeam var4 = var3.getPlayerTeam();
                  return var4 == null ? false : var2.getColorPrefix().equals(var4.getColorPrefix());
               }
            }
         }
      }
   }

   public static boolean isEntityLivingBase_2(EntityLivingBase var0) {
      if (var0 == MinecraftHolder.mc.thePlayer) {
         return true;
      } else {
         NetworkPlayerInfo var1 = MinecraftHolder.mc.getNetHandler().getPlayerInfo(MinecraftHolder.mc.thePlayer.getUniqueID());
         if (var1 == null) {
            return false;
         } else {
            ScorePlayerTeam var2 = var1.getPlayerTeam();
            if (var2 == null) {
               return false;
            } else if (var2.getColorPrefix().length() < 2) {
               return false;
            } else {
               EntityLivingBase var3 = (EntityLivingBase)MinecraftHolder.mc.theWorld.findNearestEntityWithinAABB(EntityArmorStand.class, var0.getEntityBoundingBox(), var0);
               return var3 != null ? var3.getName().contains(var2.getColorPrefix().substring(0, 2)) : false;
            }
         }
      }
   }

   public static float getFloatForEntityLivingBase(EntityLivingBase var0) {
      return var0.getHealth() * (20.0F / (float)var0.getTotalArmorValue());
   }
}
