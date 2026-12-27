package client.util;

import client.minecraft.EntityVisibilityCache;
import client.module.misc.Performance;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class EntityVisibilityUtil {
   public static final Map visibilityCache = new HashMap();

   public static void clearCache() {
      visibilityCache.clear();
   }

   public static boolean isEntity(Entity var0, ICamera var1, double var2, double var4, double var6) {
      if (Performance.enabled && (Boolean)Performance.entityculling.getValue()) {
         if ((Boolean)Performance.smartentityculling.getValue() && Config.isShaders()) {
            return true;
         } else {
            Minecraft var8 = Minecraft.getMinecraft();
            if (var0 == var8.thePlayer) {
               return true;
            } else if (var0 instanceof EntityPlayer && (Boolean)Performance.nocullplayer.getValue()) {
               return true;
            } else if (!(var0 instanceof EntityPlayer) && var0.hasCustomName() && (Boolean)Performance.nocullentity.getValue()) {
               return true;
            } else {
               if (var0 instanceof EntityArmorStand) {
                  EntityArmorStand var9 = (EntityArmorStand)var0;
                  if (var9.hasCustomName() && (Boolean)Performance.noarmorstand.getValue()) {
                     return true;
                  }

                  if ((Boolean)Performance.checkrule.getValue() && isEntityArmorStand(var9)) {
                     return true;
                  }
               }

               long var15 = System.currentTimeMillis();
               long var11 = ((Number)Performance.cullinginterval.getValue()).longValue();
               EntityVisibilityCache var13 = (EntityVisibilityCache)visibilityCache.get(var0.getEntityId());
               if (var13 != null && var15 - var13.lastCheckTime < var11) {
                  return var13.visible;
               } else {
                  boolean var14 = isEntity_2(var0, var1, var2, var4, var6);
                  if (var13 == null) {
                     var13 = new EntityVisibilityCache();
                     visibilityCache.put(var0.getEntityId(), var13);
                  }

                  var13.lastCheckTime = var15;
                  var13.visible = var14;
                  return var14;
               }
            }
         }
      } else {
         return true;
      }
   }

   public static boolean isEntity_2(Entity var0, ICamera var1, double var2, double var4, double var6) {
      Minecraft var8 = Minecraft.getMinecraft();
      if (var8.theWorld != null && var8.thePlayer != null) {
         if (!var0.isInRangeToRender3d(var2, var4, var6)) {
            return false;
         } else if (!var0.ignoreFrustumCheck && !var1.isBoundingBoxInFrustum(var0.getEntityBoundingBox()) && var0.riddenByEntity != var8.thePlayer) {
            Vec3 var9 = new Vec3(var2, var4 + (double)var8.thePlayer.getEyeHeight(), var6);
            AxisAlignedBB var10 = var0.getEntityBoundingBox();
            Vec3 var11 = new Vec3(var10.minX + (var10.maxX - var10.minX) * (double)0.5F, var10.minY + (var10.maxY - var10.minY) * 0.9, var10.minZ + (var10.maxZ - var10.minZ) * (double)0.5F);
            MovingObjectPosition var12 = var8.theWorld.rayTraceBlocks(var9, var11, false, true, false);
            return var12 == null || var12.typeOfHit != MovingObjectPosition$MovingObjectType.BLOCK;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean isEntityArmorStand(EntityArmorStand var0) {
      if (!var0.hasCustomName()) {
         return false;
      } else {
         String var1 = var0.getCustomNameTag();
         return var1.startsWith("[NPC]") || var1.contains("Boss") || var1.contains("!IMPORTANT");
      }
   }
}
