package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.management.FriendManager;
import client.management.SettingGroup;
import client.management.TargetManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.ModeSetting;
import client.util.ProtocolVersionUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import java.util.List;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class AutoPot extends Module {
   public String delaySettingKey = "DELAY";
   public String healthSettingKey = "HEALTH";
   public ModeSetting modeSetting = new ModeSetting("Pot Mode", "Jump", new String[]{"Floor", "Jump", "Jump Only"});
   public Setting smartPot = new Setting("SMART-POT", false, "Avoids using potions around players. Splashes during your hurt time.");
   public SettingGroup settingGroup;
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   public boolean isSplashPotion;
   public int savedSlot = 1;
   public static boolean jumping = false;
   public static int jumpTicks = 0;
   public static boolean splashing = false;
   public double splashX;
   public double splashY;
   public double splashZ;
   public static final long JUMP_TICKS = -9135762074180255739L;

   public AutoPot(ModuleInfo var1) {
      super(var1);
      jumpTicks = -1;
      this.settingMap.put(this.healthSettingKey, new Setting(this.healthSettingKey, 5, "Maximum health before healing.", (double)0.5F, (double)0.5F, (double)10.0F));
      this.settingMap.put(this.delaySettingKey, new Setting(this.delaySettingKey, 350, "Delay before healing again.", (double)50.0F, (double)100.0F, (double)1000.0F));
      this.settingMap.put("MODE", new Setting("MODE", this.modeSetting, "AutoPot splash mode."));
      Setting[] var2 = new Setting[]{new Setting("Speed", true), new Setting("JumpBoost", false), new Setting("Healing", true), new Setting("Regeneration", true), new Setting("FireResistance", true), new Setting("Strength", true)};
      this.settingMap.put("OPTIONS", new Setting("OPTIONS", this.settingGroup = new SettingGroup("Potions", var2), "Potions to AutoPot"));
      this.isSetting(this.smartPot);
   }

   public Category getCategory() {
      return Category.category_2;
   }

   public void resetJumpTimer() {
      this.timer_2.reset();
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         long var4 = (long)((Number)((Setting)this.settingMap.get(this.delaySettingKey)).getValue()).intValue();
         if (!var3.isPre()) {
            if (splashing && this.timer.matches(var4) && jumpTicks <= -1) {
               if (this.isSplashPotion && !this.modeSetting.getText_2().equals("Jump Only")) {
                  if (mc.thePlayer.isBlocking()) {
                     PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                  }

                  int var21 = mc.thePlayer.inventory.currentItem;
                  PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = 6));
                  if (mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem())) {
                     mc.entityRenderer.itemRenderer.q();
                  }

                  PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var21));
                  if (mc.thePlayer.isBlocking()) {
                     PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.getCurrentEquippedItem()));
                  }
               }

               this.timer.reset();
            }
         } else {
            if (Client.INSTANCE.isLagging() || HypixelUtil.isScoreboardLineContaining("Game ended")) {
               this.timer.reset();
            }

            this.setText(this.modeSetting.getText_2());
            if (!mc.thePlayer.capabilities.allowEdit || AutoSoup.consuming || jumpTicks < 0 && mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer || Client.getModuleManager().isClass(LongJump.class)) {
               splashing = false;
               jumpTicks = -1;
               jumping = false;
               return;
            }

            if (splashing && jumpTicks < 0) {
               splashing = false;
            }

            int var6 = mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer ? -1 : this.findPotionSlot();
            boolean var7 = this.isLowHealth() || (Boolean)this.smartPot.getValue() && this.hasEnemyApproaching();
            boolean var8 = (!mc.thePlayer.isPotionActive(Potion.fireResistance) || mc.thePlayer.getActivePotionEffect(Potion.fireResistance).getDuration() < 200 || !mc.thePlayer.isPotionActive(Potion.moveSpeed) || mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() < 200 || var7) && (mc.thePlayer.onGround || mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - (double)0.5F, mc.thePlayer.posZ)).getBlock() != Blocks.air);
            if (var6 != -1 && mc.thePlayer.openContainer == mc.thePlayer.inventoryContainer) {
               ItemStack var9 = mc.thePlayer.inventoryContainer.getSlot(var6).getStack();
               Item var10 = var9.getItem();
               if (var10 instanceof ItemPotion) {
                  ItemPotion var11 = (ItemPotion)var10;
                  if (var11.getEffects(var9) != null) {
                     for(Object var13 : var11.getEffects(var9)) {
                        PotionEffect var14 = (PotionEffect)var13;
                        if (var14.getPotionID() == Potion.moveSpeed.id && this.settingGroup.isSettingEnabled("Speed") && !mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
                           var8 = true;
                        }
                     }
                  }
               }
            }

            boolean var22 = !(Boolean)this.smartPot.getValue() || var8 && !var7 ? KillAura.getEntityLivingBase_2() == null || mc.thePlayer.hurtResistantTime <= 3 : KillAura.getEntityLivingBase_2() == null || KillAura.getEntityLivingBase_2().hurtTime > 5 || KillAura.getEntityLivingBase_2().q6 >= 5;
            if (var8 && var6 != -1 && (this.timer.matches(var4) || !this.isSplashPotion) && var22) {
               boolean var23 = false;
               Module[] var24 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(Fly.class), (Module)Client.getModuleManager().getObjectForClass(Speed.class), (Module)Client.getModuleManager().getObjectForClass(LongJump.class)};

               for(Module var15 : var24) {
                  if (var15.isEnabled() && (var15 != Client.getModuleManager().getObjectForClass(Speed.class) || !this.modeSetting.getText_2().equals("Jump Only"))) {
                     var23 = true;
                     break;
                  }
               }

               if (!this.isSplashPotion) {
                  if (ProtocolVersionUtil.isProtocolAbove47() && HypixelUtil.isOnHypixel()) {
                     int var27 = 6;
                     if (var6 >= 36) {
                        var27 = var6 - 36;
                     } else {
                        this.clickSlot(var6, 6);
                     }

                     if (mc.thePlayer.inventory.currentItem != var27) {
                        mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(var27));
                     }

                     mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getStackInSlot(var27)));
                     mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(var3.isOnGround()));
                     mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange((var27 + 1) % 9));
                     mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(var27));
                     mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(var3.isOnGround()));
                     mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                     mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getStackInSlot(var27)));
                     mc.thePlayer.sendQueue.addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
                  }
               } else if (!this.modeSetting.value.equals("Floor") && !mc.thePlayer.isPotionActive(Potion.jump)) {
                  if (this.modeSetting.getText_2().equals("Jump Only") && this.timer_2.matches(2500L)) {
                     jumping = true;
                  }

                  if (this.timer_2.matches(2500L) && !mc.thePlayer.isOnLadder() && mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically && !var23 && !this.isHeadBlocked() && jumpTicks < 0) {
                     jumpTicks = (int)JUMP_TICKS;
                     if (this.isSplashPotion) {
                        var3.computePlayerMotionEvent(-88.9F);
                     }

                     float var26 = var3.getAmount();
                     if (this.isSplashPotion) {
                        PacketUtil.processPacket(new C03PacketPlayer$C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, var26, -89.9F, true));
                     }

                     var3.computePlayerMotionEvent_2(var26);
                     int var29 = 6;
                     if (var6 >= 36) {
                        var29 = var6 - 36;
                     } else {
                        this.clickSlot(var6, 6);
                     }

                     int var31 = mc.thePlayer.inventory.currentItem;
                     if (mc.thePlayer.isBlocking()) {
                        PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                     }

                     PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var29));
                     if (mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem())) {
                        mc.entityRenderer.itemRenderer.q();
                     }

                     PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var31));
                     if (mc.thePlayer.isBlocking()) {
                        PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.getCurrentEquippedItem()));
                     }

                     double[] var32 = new double[]{(double)0.42F, 0.7531999805212024, 1.0013359791121417, 1.1661092609382138, 1.2491870787446828};

                     for(double var19 : var32) {
                        PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var19, mc.thePlayer.posZ, false));
                     }

                     this.splashX = mc.thePlayer.posX;
                     this.splashY = mc.thePlayer.posY + 1.2491870787446828;
                     this.splashZ = mc.thePlayer.posZ;
                     this.timer.reset();
                     splashing = true;
                     jumping = false;
                  } else if (!this.modeSetting.value.equals("Jump Only")) {
                     jumpTicks = -1;
                     this.clickSlot(var6, 6);
                     var3.computePlayerMotionEvent(88.9F);
                     splashing = true;
                  }
               } else {
                  jumpTicks = -1;
                  this.clickSlot(var6, 6);
                  var3.computePlayerMotionEvent(88.9F);
                  splashing = true;
               }
            } else {
               jumping = false;
            }

            if (jumpTicks >= 0 && splashing) {
               var1.setCancelled(true);
            }

            if (jumpTicks == 0 && splashing) {
               jumping = false;
               mc.thePlayer.onGround = false;
               if (this.isSplashPotion) {
                  mc.thePlayer.motionX = mc.thePlayer.motionZ = (double)0.0F;
               }

               if (this.isSplashPotion) {
                  mc.thePlayer.setPositionAndUpdate(this.splashX, this.splashY, this.splashZ);
               }

               if (this.isSplashPotion) {
                  mc.thePlayer.motionY = -0.0784000015258789;
               }

               var3.computePlayerMotionEvent(true);
               var3.computePlayerMotionEvent_2(true);
               var3.computePlayerMotionEvent_3(false);
               splashing = false;
            }

            --jumpTicks;
         }
      }

   }

   public boolean isHeadBlocked() {
      List var1 = mc.theWorld.t(mc.thePlayer, mc.thePlayer.boundingBox.offset((double)0.0F, 1.15, (double)0.0F));
      return var1.size() > 0;
   }

   public static boolean matches(int var0) {
      return true;
   }

   public boolean isEntityPlayer(EntityPlayer var1) {
      ItemStack var2 = var1.inventory.armorInventory[0];
      ItemStack var3 = var1.inventory.armorInventory[1];
      ItemStack var4 = var1.inventory.armorInventory[2];
      ItemStack var5 = var1.inventory.armorInventory[3];
      return var2 != null || var3 != null || var4 != null || var5 != null;
   }

   public void clickSlot(int var1, int var2) {
      mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var1, var2, 2, mc.thePlayer);
   }

   public boolean isLowHealth() {
      float var1 = ((Number)((Setting)this.settingMap.get(this.healthSettingKey)).getValue()).floatValue() * 2.0F;
      return mc.thePlayer.getMaxHealth() == 20.0F ? mc.thePlayer.getHealth() <= var1 : mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() <= var1 / 10.0F;
   }

   public boolean hasEnemyApproaching() {
      for(EntityPlayer var3 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
         if (!(var3 instanceof EntityPlayerSP)) {
            double var4 = mc.thePlayer.getDistance(var3.posX, mc.thePlayer.posY, var3.posZ);
            if (TargetManager.isEntityPlayer(var3) && var4 <= (double)15.0F) {
               double var6 = mc.thePlayer.getDistance(var3.lastTickPosX, mc.thePlayer.posY, var3.lastTickPosZ);
               if (var4 != var6 && var6 > var4 && var4 <= (double)15.0F) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean isLateGame() {
      return HypixelUtil.isOnHypixel() && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && HypixelUtil.isGameScoreboard() && (HypixelUtil.isScoreboardLineContaining("players left: 2") || HypixelUtil.isScoreboardLineContaining("teams left: 2"));
   }

   public int findPotionSlot() {
      this.isSplashPotion = true;
      int var2 = -1;
      boolean var3 = this.settingGroup.isSettingEnabled("JumpBoost");
      byte var4 = 0;
      int var5 = -1;
      boolean var6 = true;
      boolean var7 = this.hasEnemyApproaching();
      boolean var8 = this.isLowHealth() || (Boolean)this.smartPot.getValue() && var7;

      for(int var9 = 9; var9 < 45; ++var9) {
         if (mc.thePlayer.inventoryContainer.getSlot(var9).getHasStack()) {
            ItemStack var10 = mc.thePlayer.inventoryContainer.getSlot(var9).getStack();
            Item var11 = var10.getItem();
            if (var11 instanceof ItemPotion) {
               ItemPotion var12 = (ItemPotion)var11;
               if (ItemPotion.isSplash(var10.getItemDamage())) {
                  if (var12.getEffects(var10) != null && (!var10.getDisplayName().toLowerCase().contains("frog") || var3)) {
                     for(Object var19 : var12.getEffects(var10)) {
                        PotionEffect var20 = (PotionEffect)var19;
                        if (var2 != -1 && var4 == 0 && var20.getPotionID() == Potion.jump.id && !var3 && var2 == var9) {
                           var2 = -1;
                           this.isSplashPotion = true;
                        } else if (var20.getPotionID() == Potion.heal.id && var8 && (!(Boolean)this.smartPot.getValue() || !var7) && this.settingGroup.isSettingEnabled("Healing")) {
                           var4 = 2;
                           var2 = var9;
                           this.isSplashPotion = true;
                        } else if (var4 < 2 && var20.getPotionID() == Potion.regeneration.id && this.settingGroup.isSettingEnabled("Regeneration") && (!mc.thePlayer.isPotionActive(Potion.regeneration) || mc.thePlayer.getActivePotionEffect(Potion.regeneration).getAmplifier() < var20.getAmplifier()) && var8) {
                           var4 = 1;
                           if (var20.getAmplifier() >= var5) {
                              var5 = var20.getAmplifier();
                              var2 = var9;
                              this.isSplashPotion = true;
                           }
                        } else {
                           if (var4 == 0 && var20.getPotionID() == Potion.moveSpeed.id && this.settingGroup.isSettingEnabled("Speed")) {
                              if (var6) {
                                 for(Entity var30 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                                    if (var30 instanceof EntityPlayer && !(var30 instanceof EntityPlayerSP) && !AntiBot.isEntity(var30) && !FriendManager.isFriend(var30.getName()) && mc.thePlayer.getDistanceToEntity(var30) <= 15.0F) {
                                       var6 = false;
                                       break;
                                    }
                                 }
                              }

                              boolean var26 = (Boolean)this.smartPot.getValue() && var6 && mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() < 200;
                              if (!mc.thePlayer.isPotionActive(Potion.moveSpeed) || var26) {
                                 var2 = var9;
                                 this.isSplashPotion = true;
                              }
                           }

                           if (var4 == 0 && var20.getPotionID() == Potion.damageBoost.id && this.settingGroup.isSettingEnabled("Strength")) {
                              if (var6) {
                                 for(Entity var31 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                                    if (var31 instanceof EntityPlayer && !(var31 instanceof EntityPlayerSP) && !AntiBot.isEntity(var31) && !FriendManager.isFriend(var31.getName()) && mc.thePlayer.getDistanceToEntity(var31) <= 15.0F) {
                                       var6 = false;
                                       break;
                                    }
                                 }
                              }

                              if (!mc.thePlayer.isPotionActive(Potion.damageBoost) && (var7 || this.isLateGame() && !var6)) {
                                 var2 = var9;
                                 this.isSplashPotion = false;
                              }
                           }
                        }
                     }
                  }
               } else if (ProtocolVersionUtil.isProtocolAbove47()) {
                  for(Object var14 : var12.getEffects(var10)) {
                     PotionEffect var15 = (PotionEffect)var14;
                     if (var2 != -1 && var4 == 0 && var15.getPotionID() == Potion.jump.id && !var3 && var2 == var9) {
                        var2 = -1;
                        this.isSplashPotion = false;
                     } else {
                        if (var4 == 0 && var15.getPotionID() == Potion.fireResistance.id && this.settingGroup.isSettingEnabled("FireResistance")) {
                           if (var6) {
                              for(Entity var17 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                                 if (var17 instanceof EntityPlayer && !(var17 instanceof EntityPlayerSP) && !AntiBot.isEntity(var17) && !FriendManager.isFriend(var17.getName()) && mc.thePlayer.getDistanceToEntity(var17) <= 15.0F) {
                                    var6 = false;
                                    break;
                                 }
                              }
                           }

                           boolean var21 = (Boolean)this.smartPot.getValue() && var6 && mc.thePlayer.isPotionActive(Potion.fireResistance) && mc.thePlayer.getActivePotionEffect(Potion.fireResistance).getDuration() < 200;
                           if (!mc.thePlayer.isPotionActive(Potion.fireResistance) || var21) {
                              var2 = var9;
                              this.isSplashPotion = false;
                           }
                        }

                        if (var4 == 0 && var15.getPotionID() == Potion.moveSpeed.id && this.settingGroup.isSettingEnabled("Speed")) {
                           if (var6) {
                              for(Entity var28 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                                 if (var28 instanceof EntityPlayer && !(var28 instanceof EntityPlayerSP) && !AntiBot.isEntity(var28) && !FriendManager.isFriend(var28.getName()) && mc.thePlayer.getDistanceToEntity(var28) <= 15.0F) {
                                    var6 = false;
                                    break;
                                 }
                              }
                           }

                           boolean var23 = (Boolean)this.smartPot.getValue() && var6 && mc.thePlayer.isPotionActive(Potion.moveSpeed) && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getDuration() < 200;
                           if (!mc.thePlayer.isPotionActive(Potion.moveSpeed) || var23) {
                              var2 = var9;
                              this.isSplashPotion = false;
                           }
                        }

                        if (var4 == 0 && var15.getPotionID() == Potion.damageBoost.id && this.settingGroup.isSettingEnabled("Strength")) {
                           if (var6) {
                              for(Entity var29 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                                 if (var29 instanceof EntityPlayer && !(var29 instanceof EntityPlayerSP) && !AntiBot.isEntity(var29) && !FriendManager.isFriend(var29.getName()) && mc.thePlayer.getDistanceToEntity(var29) <= 15.0F) {
                                    var6 = false;
                                    break;
                                 }
                              }
                           }

                           if (!mc.thePlayer.isPotionActive(Potion.damageBoost) && (var7 || this.isLateGame() && !var6)) {
                              var2 = var9;
                              this.isSplashPotion = false;
                           }
                        }

                        if (var15.getPotionID() == Potion.heal.id && var8 && (!(Boolean)this.smartPot.getValue() || !var7) && this.settingGroup.isSettingEnabled("Healing")) {
                           var4 = 2;
                           var2 = var9;
                           this.isSplashPotion = false;
                        } else if (var4 < 2 && var15.getPotionID() == Potion.regeneration.id && this.settingGroup.isSettingEnabled("Regeneration") && (!mc.thePlayer.isPotionActive(Potion.regeneration) || mc.thePlayer.getActivePotionEffect(Potion.regeneration).getAmplifier() < var15.getAmplifier()) && var8) {
                           var4 = 1;
                           if (var15.getAmplifier() >= var5) {
                              var5 = var15.getAmplifier();
                              var2 = var9;
                              this.isSplashPotion = false;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var2;
   }
}
