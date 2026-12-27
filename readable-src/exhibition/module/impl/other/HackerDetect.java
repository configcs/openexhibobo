package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.event.SpawnEntityEvent;
import client.management.FriendManager;
import client.management.NotificationType;
import client.management.SettingGroup;
import client.management.TargetManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.TeamUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class HackerDetect extends Module {
   public Setting aura = new Setting("AURA", false);
   public Setting autoblock = new Setting("AUTOBLOCK", true);
   public Setting bhop = new Setting("BHOP", true);
   public Setting cleaner = new Setting("CLEANER", false);
   public Setting blinkFly = new Setting("BLINK-FLY", false);
   public Setting setting = new Setting("FLY/SCAFFOLD", true);
   public Setting cagePhase = new Setting("CAGE PHASE", true);
   public Setting debugPhase = new Setting("DEBUG PHASE", false);
   public Setting chatBypass = new Setting("CHAT BYPASS", true);
   public SettingGroup settingGroup;
   public Setting teams;
   public boolean cageBaselineFromStart;
   public boolean awaitingCageBaseline;
   public double cageBaseY;
   public Pattern pattern;

   public HackerDetect(ModuleInfo var1) {
      super(var1);
      this.settingGroup = new SettingGroup("Checks", new Setting[]{this.chatBypass, this.aura, this.autoblock, this.bhop, this.cleaner, this.blinkFly, this.setting, this.cagePhase, this.debugPhase});
      this.teams = new Setting("TEAMS", false, "Doesn't report teammates.");
      this.cageBaseY = (double)-1.0F;
      this.pattern = Pattern.compile("[A-Za-z0-9_]+");
      this.settingMap.put("REPORT", new Setting("REPORT", false, "Automatically report players who are suspicious."));
      this.settingMap.put("CHECKS", new Setting("CHECKS", this.settingGroup, "Which checks HackerDetect should use."));
      this.isSetting(this.teams);
   }

   public double getDoubleForEntityPlayer(EntityPlayer var1) {
      double var2 = 0.27999999999999997;
      if (var1.isPotionActive(Potion.moveSpeed)) {
         int var4 = var1.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
         var2 *= (double)1.0F + 0.2 * (double)(var4 + 1);
      }

      return var2;
   }

   public void resetCageTracking() {
      this.cageBaseY = (double)-1.0F;
      this.awaitingCageBaseline = false;
      this.cageBaselineFromStart = false;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, SpawnEntityEvent.class, PacketEvent.class, PlayerTickEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null && mc.thePlayer.isAllowEdit()) {
         if (var1 instanceof Render3DEvent) {
            Render3DEvent var3 = (Render3DEvent)var1.getEvent();
            if (!(Boolean)this.debugPhase.getValue()) {
               return;
            }

            if (this.cageBaseY != (double)-1.0F && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && (HypixelUtil.isGameStarting() || HypixelUtil.isScoreboardLineContaining("start 0:0"))) {
               GL11.glPushMatrix();
               RenderUtil.begin3D();
               mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
               double var4 = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * (double)var3.partialTicks - RenderManager.P;
               double var6 = this.cageBaseY - RenderManager.g;
               double var8 = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * (double)var3.partialTicks - RenderManager.m;
               GlStateManager.translate(var4, var6, var8);
               AxisAlignedBB var10 = mc.thePlayer.getEntityBoundingBox().p((double)2.0F, (double)0.0F, (double)2.0F);
               AxisAlignedBB var11 = new AxisAlignedBB(var10.minX - mc.thePlayer.posX, var10.minY - 0.01 - mc.thePlayer.posY, var10.minZ - mc.thePlayer.posZ, var10.maxX - mc.thePlayer.posX, var10.minY + 0.01 - mc.thePlayer.posY, var10.maxZ - mc.thePlayer.posZ);
               RenderUtil.applyColor(ColorUtil.grayscale(255, 75));
               RenderUtil.drawFilledBox(var11);
               GL11.glLineWidth(2.0F);
               RenderUtil.applyColor(ColorUtil.grayscale(255, 255));
               RenderUtil.drawBoundingBoxOutline(var11);
               RenderUtil.end3D();
               GL11.glPopMatrix();
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var25 = (PacketEvent)var1.getEvent();
            Packet var29 = var25.getPacket();
            if (var29 instanceof S08PacketPlayerPosLook) {
               S08PacketPlayerPosLook var35 = (S08PacketPlayerPosLook)var29;
               if (mc.thePlayer.ticksExisted <= 10) {
                  this.resetCageTracking();
               }

               if (var29 instanceof S02PacketChat && (Boolean)this.chatBypass.getValue()) {
                  S02PacketChat var40 = (S02PacketChat)var29;
                  String var43 = var40.getChatComponent().getUnformattedText();
                  if (var43.contains(": ")) {
                     for(Entity var55 : client.util.DecompilerRuntime.<Entity>asIterable((List)(new ArrayList(mc.theWorld.getLoadedEntityList())).stream().filter((java.lang.Object p0) -> HackerDetect.lambda$onEvent$0(((net.minecraft.entity.Entity) p0))).collect(Collectors.toList()))) {
                        EntityPlayer var56 = (EntityPlayer)var55;
                        if (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityLivingBase(mc.thePlayer, var56)) {
                           int var61 = 0;

                           try {
                              String var62 = var43.split(": ")[1];
                              boolean var66 = this.pattern.matcher(var62).matches();
                              if (!var66) {
                                 for(int var67 = 0; var67 < var62.length(); ++var67) {
                                    char var70 = var62.charAt(var67);
                                    if (!Character.isAlphabetic(var70) && mc.fontRendererObj.getStringWidthCached("" + var70) == 0) {
                                       ++var61;
                                       if (var61 > 2 && var43.contains(var56.getName()) && !TargetManager.isEntityPlayer(var56)) {
                                          NotificationManager var73 = NotificationManager.getInstance();
                                          String var74 = var56.getName();
                                          var73.postNotification("Hacker Detected", var74 + " may be using " + (var70 == 1532 ? "Novoline (CB)." : "Chat Bypass."), 7500L, NotificationType.notificationType_2);
                                          TargetManager.processEntityPlayer(var56);
                                          if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                                             ChatUtil.sendChatPacket("/wdr " + var56.getName() + " bhop");
                                          }
                                          break;
                                       }
                                    }
                                 }
                              }
                           } catch (Exception var24) {
                           }
                        }
                     }
                  }
               }

               return;
            }
         }

         if (var1 instanceof SpawnEntityEvent && (Boolean)this.cleaner.getValue()) {
            SpawnEntityEvent var28 = (SpawnEntityEvent)var1.getEvent();
            Entity var32 = var28.getEntity();
            if (var32 instanceof EntityItem) {
               for(Entity var39 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                  if (var39 != mc.thePlayer && var39 instanceof EntityPlayer && var39.getDistanceToEntity(var32) < 2.0F && !FriendManager.isFriend(var39.getName())) {
                     EntityPlayer var42 = (EntityPlayer)var39;
                     if (!TargetManager.isEntityPlayer(var42) && (!(Boolean)((Setting)this.settingMap.get("TEAMS")).getValue() || !TeamUtils.isEntityLivingBase(mc.thePlayer, var42))) {
                        double var46 = Math.abs(var42.posX - var42.lastTickPosX);
                        double var54 = Math.abs(var42.posZ - var42.lastTickPosZ);
                        boolean var60 = var32.posY > var42.posY + (double)1.0F;
                        double var13 = MathUtil.round(Math.sqrt(Math.pow(var46, (double)2.0F) + Math.pow(var54, (double)2.0F)), 3);
                        boolean var15 = var42.getHeldItem() == null || var42.getHeldItem().getItem() == null || !(var42.getHeldItem().getItem() instanceof ItemFishingRod);
                        if (var60 && var13 >= 0.2 && (var42.lastCleanerDetectTick == -1 || var42.ticksExisted - var42.lastCleanerDetectTick < 10) && var42.lastCleanerDetectTick != var42.ticksExisted && var15) {
                           ++var42.e7;
                           if (var42.e7 > 10) {
                              NotificationManager.getInstance().postNotification("Hacker Detected", var42.getName() + " may be using InventoryCleaner.", 7500L, NotificationType.notificationType_2);
                              if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                                 ChatUtil.sendChatPacket("/wdr " + var39.getName() + " bhop");
                              }

                              TargetManager.processEntityPlayer(var42);
                           }

                           var42.lastCleanerDetectTick = var42.ticksExisted;
                        }
                     }
                  }
               }
            }

         } else {
            if (var1 instanceof PlayerMotionEvent) {
               PlayerMotionEvent var26 = (PlayerMotionEvent)var1.getEvent();
               if (!var26.isPre()) {
                  return;
               }

               Setting[] var30 = new Setting[]{this.aura, this.autoblock, this.bhop, this.cleaner, this.blinkFly, this.setting};
               boolean var5 = false;

               for(Setting var9 : var30) {
                  if ((Boolean)var9.getValue()) {
                     var5 = true;
                     break;
                  }
               }

               if (!var5) {
                  return;
               }

               for(Entity var45 : client.util.DecompilerRuntime.<Entity>asIterable((List)mc.theWorld.T().stream().filter((java.lang.Object p0) -> HackerDetect.lambda$onEvent$1(((net.minecraft.entity.player.EntityPlayer) p0))).collect(Collectors.toList()))) {
                  EntityPlayer var48 = (EntityPlayer)var45;
                  if (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityLivingBase(mc.thePlayer, var48)) {
                     if ((Boolean)this.cleaner.getValue() && var48.ticksExisted - var48.lastCleanerDetectTick > 40) {
                        var48.lastCleanerDetectTick = -1;
                     }

                     if ((Boolean)this.autoblock.getValue() && !var48.isRiding()) {
                        double var50 = Math.abs(var48.posX - var48.lastTickPosX);
                        double var12 = Math.abs(var48.posZ - var48.lastTickPosZ);
                        double var14 = MathUtil.round(Math.hypot(var50, var12), 2);
                        boolean var16 = mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - (double)0.5F, var48.posZ)).getBlock().getMaterial() != Material.air || mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - (double)1.0F, var48.posZ)).getBlock().getMaterial() != Material.air || mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - (double)1.5F, var48.posZ)).getBlock().getMaterial() != Material.air;
                        if (var16 && (var48.isBlocking() || var48.isUsingItem() && var48.getItemInUseDuration() > 5 && var48.isSprinting()) && var14 > 0.4 && var14 < (double)7.0F && !TargetManager.isEntityPlayer(var48)) {
                           var48.speedViolationScore = (int)((double)var48.speedViolationScore + (var14 > 0.45 ? var14 / 0.4 * (double)3.0F : (double)1.0F));
                           if (var48.speedViolationScore > 25) {
                              NotificationManager var10000 = NotificationManager.getInstance();
                              String var10002 = var48.getName();
                              var10000.postNotification("Hacker Detected", var10002 + " may be using " + (var48.isBlocking() ? "AutoBlock!" : "NoSlowdown!"), 7500L, NotificationType.notificationType_2);
                              if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                                 ChatUtil.sendChatPacket("/wdr " + var48.getName() + " bhop");
                              }

                              TargetManager.processEntityPlayer(var48);
                           }
                        }
                     }

                     if ((Boolean)this.blinkFly.getValue()) {
                        if (var48.hurtTime == 9 && var48.getDistance(var48.lastTickPosX, var48.posY, var48.lastTickPosZ) < (double)1.0F) {
                           var48.lastBlinkTick = var48.ticksExisted;
                        }

                        if (var48.lastBlinkTick != -1 && var48.ticksExisted - var48.lastBlinkTick > 5 && !TargetManager.isEntityPlayer(var48) && var48.hurtTime <= 1 && var48.getDistance(var48.lastTickPosX, var48.posY, var48.lastTickPosZ) > (double)5.0F && var48.getDistance(var48.posX, var48.lastTickPosY, var48.posZ) < (double)2.0F && var48.ticksExisted - var48.lastBlinkTick > 20) {
                           NotificationManager.getInstance().postNotification("Hacker Detected", var48.getName() + " has irregular movements (Blink Fly).", 7500L, NotificationType.notificationType_2);
                           if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                              ChatUtil.sendChatPacket("/wdr " + var48.getName() + " bhop");
                           }

                           TargetManager.processEntityPlayer(var48);
                        }
                     }

                     if ((Boolean)this.setting.getValue()) {
                        double var51 = Math.abs(var48.posX - var48.lastTickPosX);
                        double var57 = Math.abs(var48.posZ - var48.lastTickPosZ);
                        double var63 = Math.abs(var48.posY - var48.lastTickPosY);
                        if (Math.sqrt(var51 * var51 + var57 * var57) > 0.23 && var63 <= 0.005 && !var48.isInvisible() && !var48.isRiding() && !var48.isSneaking()) {
                           if (mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - 0.45, var48.posZ)).getBlock() == Blocks.air && mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - 1.35, var48.posZ)).getBlock() == Blocks.air) {
                              var48.suspicionScore += var48.onGround ? 4 : 1;
                              if (Math.sqrt(var51 * var51 + var57 * var57) > this.getDoubleForEntityPlayer(var48)) {
                                 var48.suspicionScore = (int)((double)var48.suspicionScore + Math.pow(Math.sqrt(var51 * var51 + var57 * var57), (double)2.0F));
                              }

                              if (var48.suspicionScore >= 35 && !TargetManager.isEntityPlayer(var48)) {
                                 NotificationManager.getInstance().postNotification("Hacker Detected", var48.getName() + " has irregular movements (Fly/Scaffold).", 7500L, NotificationType.notificationType_2);
                                 if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                                    ChatUtil.sendChatPacket("/wdr " + var48.getName() + " bhop");
                                 }

                                 TargetManager.processEntityPlayer(var48);
                              }
                           }

                           if (var48.getHeldItem() != null && var48.getHeldItem().getItem() instanceof ItemBlock && (Math.abs(var48.rotationPitch - 78.0F) <= 1.0F || Math.abs(var48.rotationPitch - 87.0F) <= 1.0F)) {
                              var48.suspicionScore += 5;
                              if (var48.suspicionScore >= 30 && !TargetManager.isEntityPlayer(var48)) {
                                 NotificationManager.getInstance().postNotification("Hacker Detected", var48.getName() + " is using Scaffold (Novoline).", 7500L, NotificationType.notificationType_2);
                                 if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                                    ChatUtil.sendChatPacket("/wdr " + var48.getName() + " bhop");
                                 }

                                 TargetManager.processEntityPlayer(var48);
                              }
                           }
                        }

                        if (!TargetManager.isEntityPlayer(var48) && var48.suspicionScore != 0 && var48.suspicionScore < 10 && var48.lastTickPosY > var48.posY && var48.onGround && mc.theWorld.getBlockState(new BlockPos(var48.posX, var48.posY - (double)0.5F, var48.posZ)).getBlock() != Blocks.air) {
                           var48.suspicionScore = 0;
                        }
                     }

                     if ((Boolean)this.bhop.getValue() && !var48.isRiding()) {
                        double var52 = var48.posX - var48.lastTickPosX;
                        double var58 = var48.posZ - var48.lastTickPosZ;
                        double var64 = var48.posY - var48.lastTickPosY;
                        double var68 = Math.sqrt(var52 * var52 + var58 * var58);
                        boolean var18 = var64 > 0.1 && var64 < (double)0.5F && var48.e3 < 0.1;
                        int var19 = var48.onGround ? 0 : var48.ticksExisted - var48.lastJumpTick;
                        float var20 = var48.lastMoveYaw;
                        int var21 = 0;
                        float var22;
                        if (var58 < (double)0.0F && var52 < (double)0.0F) {
                           var22 = 90.0F + (float)Math.toDegrees(Math.atan(var58 / var52));
                        } else if (var58 < (double)0.0F && var52 > (double)0.0F) {
                           var22 = -90.0F + (float)Math.toDegrees(Math.atan(var58 / var52));
                        } else {
                           var22 = (float)Math.toDegrees(-Math.atan(var52 / var58));
                        }

                        if (Float.isNaN(var22)) {
                           var22 = var48.rotationYaw;
                        }

                        if (var18) {
                           var48.lastJumpTick = var48.ticksExisted;
                           if (Float.isNaN(var22)) {
                              var22 = var48.rotationYaw;
                           }

                           var48.takeoffYaw = var22;
                           var48.lastMoveYaw = var22;
                           float var23 = Math.abs(MathHelper.wrapAngleTo180_float(-(MathHelper.wrapAngleTo180_float(var48.rotationYaw) - MathHelper.wrapAngleTo180_float(var22))));
                           if (MathUtil.round(var68, 1) >= 0.355 && (double)Math.round(var23) > (double)44.5F) {
                              var21 += var23 > 120.0F ? 15 : (var23 > 90.0F ? 7 : 3);
                           }
                        }

                        if (var19 > 0 && var19 < 10) {
                           float var72 = Math.abs(MathHelper.wrapAngleTo180_float(-(MathHelper.wrapAngleTo180_float(var20) - MathHelper.wrapAngleTo180_float(var22))));
                           if (var72 > 60.0F && MathUtil.round(var68, 1) >= 0.36 && var68 < (double)2.0F) {
                              var21 += var72 > 100.0F ? 7 : (var72 > 60.0F ? 5 : 2);
                              var48.e4 = var48.ticksExisted;
                              var48.lastMoveYaw = var22;
                           }
                        }

                        if (var48.isBlocking()) {
                           var21 = (int)((double)var21 * (double)1.5F);
                        }

                        var48.speedViolationScore += var21;
                        var48.e3 = var64;
                        if (var48.onGround && var48.ticksExisted - var48.lastJumpTick > 20 && !TargetManager.isEntityPlayer(var48)) {
                           if (var48.speedViolationScore > 0) {
                              var48.speedViolationScore -= 5;
                           }

                           if (var48.violationCooldown > 0) {
                              --var48.violationCooldown;
                           }
                        }

                        if (var48.speedViolationScore >= 25 && var48.ticksExisted - var48.e4 < 5 && !TargetManager.isEntityPlayer(var48) && this.isEntityPlayer_2(var48)) {
                           NotificationManager.getInstance().postNotification("Hacker Detected", var48.getName() + " may be using Speed.", 7500L, NotificationType.notificationType_2);
                           if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                              ChatUtil.sendChatPacket("/wdr " + var48.getName() + " killaura fly speed scaffold");
                           }

                           TargetManager.processEntityPlayer(var48);
                        }
                     }

                     if ((Boolean)this.aura.getValue()) {
                        double var53 = var48.posX - var48.lastTickPosX;
                        double var59 = var48.posZ - var48.lastTickPosZ;
                        double var65 = var48.posY - var48.lastTickPosY;
                        boolean var69 = false;
                        if (Math.sqrt(var53 * var53 + var59 * var59) > this.getDoubleForEntityPlayer(var48) * (double)1.5F && var65 <= (double)0.0F) {
                           float var17;
                           if (var59 < (double)0.0F && var53 < (double)0.0F) {
                              var17 = 90.0F + (float)Math.toDegrees(Math.atan(var59 / var53));
                           } else if (var59 < (double)0.0F && var53 > (double)0.0F) {
                              var17 = -90.0F + (float)Math.toDegrees(Math.atan(var59 / var53));
                           } else {
                              var17 = (float)Math.toDegrees(-Math.atan(var53 / var59));
                           }

                           if (Float.isNaN(var17)) {
                              var17 = var48.rotationYaw;
                           }

                           float var71 = MathHelper.wrapAngleTo180_float(-(MathHelper.wrapAngleTo180_float(var48.rotationYaw) - MathHelper.wrapAngleTo180_float(var17)));
                           if (Math.abs(var71) > 85.0F) {
                              ++var48.suspicionScore;
                              var69 = true;
                           }
                        }

                        if (var48.suspicionScore >= 30 && !TargetManager.isEntityPlayer(var48) && var69) {
                           NotificationManager.getInstance().postNotification("Hacker Detected", var48.getName() + " has irregular movements (Aura/Hop).", 7500L, NotificationType.notificationType_2);
                           if ((Boolean)((Setting)this.settingMap.get("REPORT")).getValue()) {
                              ChatUtil.sendChatPacket("/wdr " + var48.getName() + " killaura fly speed scaffold");
                           }

                           TargetManager.processEntityPlayer(var48);
                        }
                     }
                  }
               }
            }

            if (var1 instanceof PlayerTickEvent) {
               if (!(Boolean)this.cagePhase.getValue()) {
                  return;
               }

               if (mc.thePlayer.ticksExisted == 30) {
                  if (HypixelUtil.isScoreboardLineContaining("hypixel")) {
                     this.cageBaselineFromStart = false;
                     this.cageBaseY = mc.thePlayer.posY;
                     this.awaitingCageBaseline = false;
                  } else {
                     this.awaitingCageBaseline = true;
                  }
               }

               if (this.awaitingCageBaseline) {
                  if (HypixelUtil.isGameStarting() && HypixelUtil.isScoreboardTitleContaining("SKYWARS")) {
                     this.cageBaselineFromStart = false;
                     this.cageBaseY = mc.thePlayer.posY;
                     this.awaitingCageBaseline = false;
                  } else {
                     this.awaitingCageBaseline = true;
                  }
               }

               if (!HypixelUtil.isGameStarting() && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && this.cageBaseY != (double)-1.0F && !this.cageBaselineFromStart) {
                  this.cageBaseY = (double)-1.0F;
                  this.awaitingCageBaseline = false;
               }

               if (HypixelUtil.isScoreboardLineContaining("start 0:0") && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && HypixelUtil.isScoreboardLineContaining("teams left") && this.cageBaseY == (double)-1.0F) {
                  this.cageBaseY = mc.thePlayer.posY;
                  this.cageBaselineFromStart = true;
               }

               for(Entity var33 : client.util.DecompilerRuntime.<Entity>asIterable((List)mc.theWorld.T().stream().filter((java.lang.Object p0) -> HackerDetect.lambda$onEvent$2(((net.minecraft.entity.player.EntityPlayer) p0))).collect(Collectors.toList()))) {
                  EntityPlayer var38 = (EntityPlayer)var33;
                  if (!var38.isInvisible() && !FriendManager.isFriend(var38.getName()) && (!(Boolean)((Setting)this.settingMap.get("TEAMS")).getValue() || !TeamUtils.isEntityLivingBase(mc.thePlayer, var38))) {
                     if (!TargetManager.isEntityPlayer(var38) && var38.ticksExisted > 40 && HypixelUtil.isScoreboardLineContaining("start") && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && HypixelUtil.isScoreboardLineContaining("teams left") && this.cageBaseY - var38.posY > (double)4.5F) {
                        NotificationManager.getInstance().postNotification("Hacker Detected", var38.getName() + " has phased out of their cage!", 7500L, NotificationType.notificationType_2);
                        TargetManager.processEntityPlayer(var38);
                     }

                     if (!TargetManager.isEntityPlayer(var38) && var38.ticksExisted > 40 && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && !HypixelUtil.isGameScoreboard() && HypixelUtil.isGameStarting() && this.cageBaseY - var38.posY > (double)4.5F) {
                        NotificationManager.getInstance().postNotification("Hacker Detected", var38.getName() + " has phased out of their cage!", 7500L, NotificationType.notificationType_2);
                        TargetManager.processEntityPlayer(var38);
                     }
                  }
               }
            }

         }
      }
   }

   public boolean isEntityPlayer_2(EntityPlayer var1) {
      for(int var3 = (int)var1.posY; var3 >= 0; --var3) {
         BlockPos var4 = new BlockPos(var1.posX, (double)var3, var1.posZ);
         if (!(mc.theWorld.getBlockState(var4).getBlock() instanceof BlockAir)) {
            return true;
         }
      }

      return false;
   }

   public boolean isEntityPlayer(EntityPlayer var1) {
      boolean var3 = false;
      double[][] var4 = new double[][]{{(double)0.0F, (double)0.0F}, {-0.35, -0.35}, {-0.35, 0.35}, {0.35, 0.35}, {0.35, -0.35}};

      for(double[] var8 : var4) {
         double var9 = var8[0];
         double var11 = var8[1];
         double var13 = var9 + var1.posX;
         double var15 = (double)-0.5F + var1.posY;
         double var17 = var11 + var1.posZ;
         double var19 = var9 + var1.lastTickPosX;
         double var21 = (double)-0.5F + var1.lastTickPosY;
         double var23 = var11 + var1.lastTickPosZ;
         if (this.matches(var13, var15, var17) && this.matches(var19, var21, var23)) {
            var3 = true;
            break;
         }
      }

      return var3;
   }

   public boolean matches(double var1, double var3, double var5) {
      boolean var7 = MathUtil.round(var3 - (double)((int)var3), 1) == (double)0.5F;
      Block var8 = mc.theWorld.getBlockState(new BlockPos(var1, var3 - (var7 ? (double)0.0F : 0.1), var5)).getBlock();
      boolean var9 = var7 ? var8.getMaterial() == Material.air : var8 instanceof BlockSlab && !var8.a() || var8.getMaterial() == Material.air;
      return !var9 && !mc.theWorld.getBlockState(new BlockPos(var1, var3 + (double)1.5F, var5)).getBlock().h();
   }

   public static boolean lambda$onEvent$2(EntityPlayer var0) {
      return var0 != mc.thePlayer && !AntiBot.isEntity(var0);
   }

   public static boolean lambda$onEvent$1(EntityPlayer var0) {
      return var0 != mc.thePlayer && !AntiBot.isEntity(var0) && !var0.isInvisible() && !FriendManager.isFriend(var0.getName());
   }

   public static boolean lambda$onEvent$0(Entity var0) {
      return var0 instanceof EntityPlayer && var0 != mc.thePlayer && !AntiBot.isEntity(var0) && !var0.isInvisible() && !FriendManager.isFriend(var0.getName());
   }
}
