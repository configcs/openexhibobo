package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.ItemRenderEvent;
import client.event.PacketEvent;
import client.minecraft.ServerStateCache;
import client.minecraft.ViaLoadingBase;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.PlayerUtil;
import client.util.ProtocolVersionUtil;
import client.util.Setting;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.net.URI;
import java.util.ArrayList;
import lombok.Generated;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.client.C19PacketResourcePackStatus$Action;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import tech.skidonion.obfuscator.annotations.NativeObfuscation;
import tech.skidonion.obfuscator.annotations.NativeObfuscation.VirtualMachine;

@NativeObfuscation(
   virtualize = VirtualMachine.TIGER_BLACK
)
public class ViaVersionFix extends Module {
   public Setting prediction = new Setting("PREDICTION", true, "Enable prediction engine.");
   public Setting interactEntity = new Setting("INTERACT_ENTITY", false, "Fix 1.8+ entity interaction.");
   public Setting itemDamage = new Setting("ITEM_DAMAGE", true, "Fix item damage values.");
   public Setting resourcePack = new Setting("RESOURCE_PACK", true, "Auto reject resource packs.");
   public static ViaVersionFix INSTANCE;
   public static boolean crouching = false;
   public static boolean swimming = false;
   public static double lavaDepth = (double)0.0F;
   public static double waterDepth = (double)0.0F;
   public static boolean collisionAligned = false;
   public static boolean collisionCache = false;
   public final ArrayList arrayList;
   public static final float[] amountArray = new float[]{6.0F, 8.0F, 8.0F, 8.0F, 6.0F};

   public ViaVersionFix(ModuleInfo var1) {
      super(var1);
      INSTANCE = this;
      this.arrayList = getArrayList();
      this.settingMap.put("PREDICTION", this.prediction);
      this.settingMap.put("INTERACT_ENTITY", this.interactEntity);
      this.settingMap.put("ITEM_DAMAGE", this.itemDamage);
      this.settingMap.put("RESOURCE_PACK", this.resourcePack);
      this.isSetting(this.prediction);
      this.isSetting(this.interactEntity);
      this.isSetting(this.itemDamage);
      this.isSetting(this.resourcePack);
   }

   public static int getServerStateId() {
      try (ServerStateCache var0 = mc.theWorld.Y().getServerStateCache()) {
         return var0.getSequence();
      }
   }

   public static ArrayList getArrayList() {
      ArrayList var1 = new ArrayList();

      for(Item var3 : client.util.DecompilerRuntime.<Item>asIterable(Item.itemRegistry)) {
         if (var3 != null) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public static boolean isCrouching() {
      return getCrouching();
   }

   public static boolean isSwimming() {
      return swimming;
   }

   public static boolean isWaterPrediction() {
      return !getCrouching() && PlayerUtil.isSwimming() && !PlayerUtil.isSprintingInWater();
   }

   public static boolean hasClearance18() {
      AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox();
      AxisAlignedBB var1 = (new AxisAlignedBB(var0.minX, var0.minY, var0.minZ, var0.maxX, var0.minY + 1.8, var0.maxZ)).D(1.0E-7, 1.0E-7, 1.0E-7);
      return mc.theWorld.getCollisionBoxes(var1).isEmpty();
   }

   public static boolean hasClearance15() {
      AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox();
      AxisAlignedBB var1 = (new AxisAlignedBB(var0.minX, var0.minY, var0.minZ, var0.maxX, var0.minY + (double)1.5F, var0.maxZ)).D(1.0E-7, 1.0E-7, 1.0E-7);
      return mc.theWorld.getCollisionBoxes(var1).isEmpty();
   }

   public static boolean hasLimitedClearance() {
      AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox();
      AxisAlignedBB var1 = (new AxisAlignedBB(var0.minX, var0.minY, var0.minZ, var0.maxX, var0.minY + 0.6, var0.maxZ)).D(1.0E-7, 1.0E-7, 1.0E-7);
      AxisAlignedBB var2 = (new AxisAlignedBB(var0.minX, var0.minY, var0.minZ, var0.maxX, var0.minY + (double)1.5F, var0.maxZ)).D(1.0E-7, 1.0E-7, 1.0E-7);
      if (mc.theWorld.getCollisionBoxes(var1).isEmpty()) {
         return !mc.theWorld.getCollisionBoxes(var2).isEmpty();
      } else {
         return false;
      }
   }

   @EventSubscribe(
      x = {GameTickEvent.class, PacketEvent.class, ItemRenderEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null) {
         if (var1 instanceof GameTickEvent) {
            if ((Boolean)this.itemDamage.getValue()) {
               for(Item var6 : client.util.DecompilerRuntime.<Item>asIterable(this.arrayList)) {
                  if (var6 instanceof ItemSword) {
                     ItemSword var7 = (ItemSword)var6;
                     var7.attackDamage = 3.0F + var7.material.Q();
                  }

                  if (var6 instanceof ItemAxe) {
                     ItemAxe var19 = (ItemAxe)var6;
                     var19.damageVsEntity = amountArray[var19.getToolMaterial().ordinal()];
                  }
               }
            } else {
               for(Item var15 : client.util.DecompilerRuntime.<Item>asIterable(this.arrayList)) {
                  if (var15 instanceof ItemSword) {
                     ItemSword var20 = (ItemSword)var15;
                     var20.attackDamage = 4.0F + var20.material.Q();
                  }

                  if (var15 instanceof ItemAxe) {
                     ItemAxe var21 = (ItemAxe)var15;
                     var21.damageVsEntity = 3.0F + var21.getToolMaterial().Q();
                  }
               }
            }
         } else if (var1 instanceof ItemRenderEvent) {
            ItemRenderEvent var3 = (ItemRenderEvent)var1;
            ItemStack var12 = mc.thePlayer.getHeldItem();
            if (ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_9) && var12 != null && var12.getDisplayName().contains("1.9 Shield")) {
            }
         } else if (var1 instanceof PacketEvent) {
            PacketEvent var4 = (PacketEvent)var1;
            if ((Boolean)this.interactEntity.getValue() && !var4.isCancelled() && ProtocolVersionUtil.isNewerThan1_8()) {
               Packet var16 = var4.getPacket();
               if (var16 instanceof C02PacketUseEntity) {
                  C02PacketUseEntity var13 = (C02PacketUseEntity)var16;
                  if (var13.getAction() != C02PacketUseEntity$Action.ATTACK) {
                     var4.setCancelled(true);
                  }
               }
            }

            if ((Boolean)this.resourcePack.getValue()) {
               Packet var17 = var4.getPacket();
               if (var17 instanceof S48PacketResourcePackSend) {
                  S48PacketResourcePackSend var14 = (S48PacketResourcePackSend)var17;
                  String var18 = var14.getURL();
                  String var22 = var14.getHash();

                  try {
                     String var8 = (new URI(var18)).getScheme();
                     boolean var9 = "level".equals(var8);
                     if (!"http".equals(var8) && !"https".equals(var8) && !var9) {
                        EntityPlayerSP var23 = mc.thePlayer;
                        String var25 = String.valueOf(EnumChatFormatting.RED);
                        var23.addChatMessage(new ChatComponentText(var25 + "Detected invalid resource protocol from server. It is a serverside issue!"));
                     }

                     if (var9 && (var18.contains("..") || !var18.endsWith("/resources.zip"))) {
                        EntityPlayerSP var24 = mc.thePlayer;
                        String var26 = String.valueOf(EnumChatFormatting.RED);
                        var24.addChatMessage(new ChatComponentText(var26 + "Resources not found. It is a serverside issue!"));
                     }

                     PacketUtil.processPacket_2(new C19PacketResourcePackStatus(var22, C19PacketResourcePackStatus$Action.ACCEPTED));
                     PacketUtil.processPacket_2(new C19PacketResourcePackStatus(var22, C19PacketResourcePackStatus$Action.SUCCESSFULLY_LOADED));
                  } catch (Exception var10) {
                     EntityPlayerSP var10000 = mc.thePlayer;
                     String var10003 = String.valueOf(EnumChatFormatting.RED);
                     var10000.addChatMessage(new ChatComponentText(var10003 + "Failed to download resource pack. You may be kicked out from server!"));
                     PacketUtil.processPacket_2(new C19PacketResourcePackStatus(var22, C19PacketResourcePackStatus$Action.FAILED_DOWNLOAD));
                  }

                  var4.setCancelled(true);
               }
            }
         }

      }
   }

   @Generated
   public static boolean getCrouching() {
      return crouching;
   }

   @Generated
   public static void setCrouching(boolean var0) {
      crouching = var0;
   }

   @Generated
   public static boolean isFlag_2_2() {
      return swimming;
   }

   @Generated
   public static void setSwimming(boolean var0) {
      swimming = var0;
   }

   @Generated
   public static double getVal() {
      return lavaDepth;
   }

   @Generated
   public static void setVal(double var0) {
      lavaDepth = var0;
   }

   @Generated
   public static double getVal_2() {
      return waterDepth;
   }

   @Generated
   public static void setVal_2(double var0) {
      waterDepth = var0;
   }

   @Generated
   public static boolean isCollisionAligned() {
      return collisionAligned;
   }

   @Generated
   public static void setCollisionAligned(boolean var0) {
      collisionAligned = var0;
   }

   @Generated
   public static boolean getCollisionCache() {
      return collisionCache;
   }
}
