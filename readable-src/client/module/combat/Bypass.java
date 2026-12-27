package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PlayerTickEvent;
import client.event.RenderGuiEvent;
import client.event.ScreenOpenEvent;
import client.management.NotificationType;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.movement.Scaffold;
import client.module.player.InventoryCleaner;
import client.network.PacketCondition;
import client.network.PacketDirection;
import client.network.PacketQueueGate;
import client.network.PacketUtil;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.ModuleTimerTask;
import client.util.MoveHelperUtil;
import client.util.RandomUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.movement.Speed;
import exhibition.module.impl.other.ChestStealer;
import exhibition.util.HypixelUtil;
import java.util.Queue;
import java.util.Timer;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.util.StringUtils;

public class Bypass extends Module {
   public Setting ping = new Setting("PING", false, "Automatically detects optimal delay value. (Hypixel Compass)");
   public Setting adaptive = new Setting("ADAPTIVE", true, "Disables invmove in Bedwars non-inventory containers.");
   public static ModeSetting modeSetting = new ModeSetting("Mode", "Watchdog Off", new String[]{"Watchdog Off", "Inventory", "GrimPost", "Sentinel"});
   public long pingStartTime = -1L;
   public int pingStage = 0;
   public Queue queue = new ConcurrentLinkedQueue();
   public long lastSentinelFlushTime = 0L;
   public int sentinelFlushIntervalMs = 25000;
   public int sentinelTickCounter = 0;
   public Timer timer;
   public boolean inventoryOpen;
   public boolean packetQueueActive;
   public boolean inBedwars;
   public PacketQueueGate packetQueueGate;

   public Bypass(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.ping);
      this.isSetting(this.adaptive);
      this.isSetting(new Setting("MODE", modeSetting, "Which bypass method should be used. (DETECTED , Watchdog off is now nothing you can just toggle on for stylish)"));
   }

   public Category getCategory() {
      return Category.category_7;
   }

   public void onDisable() {
      this.resetBypassState();
   }

   public void onEnable() {
      this.timer = new Timer();
      this.timer.scheduleAtFixedRate(new ModuleTimerTask(this), 0L, 10L);
      ChatOutput.getInstance().print("scheduled");
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, ScreenOpenEvent.class, RenderGuiEvent.class, PlayerMotionEvent.class, GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         this.setText(modeSetting.getText_2());
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick()) {
               ChestStealer var4 = (ChestStealer)Client.getModuleManager().getObjectForClass(ChestStealer.class);
               if (modeSetting.getText_2().equalsIgnoreCase("Inventory") && mc.currentScreen == null && var4.guiChest == null && !this.isInventoryInteractionActive()) {
                  this.disablePacketGate();
               } else if (!modeSetting.getText_2().equalsIgnoreCase("Inventory") && (this.packetQueueActive || this.packetQueueGate != null)) {
                  this.resetBypassState();
               }
            }
         }

         if (var1 instanceof PlayerTickEvent && (Boolean)this.ping.getValue() && mc.currentScreen == null && mc.thePlayer.ticksExisted > 25 && this.pingStartTime == -1L && this.pingStage == 0 && mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().getItem() != null) {
            Item var10 = mc.thePlayer.inventory.getCurrentItem().getItem();
            if (Item.getIdFromItem(var10) == 345) {
               ItemStack var14 = mc.thePlayer.inventory.getCurrentItem();
               this.pingStartTime = System.currentTimeMillis();
               this.pingStage = 1;
               mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, var14);
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var11 = (PacketEvent)var1;
            Packet var15 = var11.getPacket();
            if (modeSetting.getText_2().equalsIgnoreCase("Inventory")) {
               if (var11.isOutbound()) {
                  if (var15 instanceof C16PacketClientStatus) {
                     C16PacketClientStatus var23 = (C16PacketClientStatus)var15;
                     if (var23.getStatus() == C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
                        this.inventoryOpen = true;
                     }
                  } else if (var15 instanceof C0DPacketCloseWindow) {
                     this.inventoryOpen = false;
                  }

                  if (this.packetQueueActive && (var15 instanceof C00PacketKeepAlive || var15 instanceof C0FPacketConfirmTransaction)) {
                     Client.packetLag.processPacket_2(var15);
                  }

                  if (!this.canBypassInventory()) {
                     ChestStealer var26 = (ChestStealer)Client.getModuleManager().getObjectForClass(ChestStealer.class);
                     if (mc.currentScreen == null && var26.guiChest == null && !this.isInventoryInteractionActive()) {
                        this.disablePacketGate();
                     }

                     return;
                  } else {
                     if (var15 instanceof C0EPacketClickWindow) {
                        C0EPacketClickWindow var24 = (C0EPacketClickWindow)var15;
                        if (this.isC0EPacketClickWindow(var24)) {
                           this.inventoryOpen = false;
                           this.disablePacketGate();
                           PacketUtil.processPacket(new C0DPacketCloseWindow(var24.getWindowId()));
                        } else {
                           this.enablePacketGate();
                        }
                     } else if (var15 instanceof C0DPacketCloseWindow) {
                        this.disablePacketGate();
                     }

                     ChestStealer var25 = (ChestStealer)Client.getModuleManager().getObjectForClass(ChestStealer.class);
                     if (mc.currentScreen == null && var25.guiChest == null && !this.isInventoryInteractionActive()) {
                        this.disablePacketGate();
                     }

                     return;
                  }
               }

               if (var15 instanceof S3DPacketDisplayScoreboard) {
                  S3DPacketDisplayScoreboard var5 = (S3DPacketDisplayScoreboard)var15;
                  if (var5.q() == 1) {
                     String var6 = StringUtils.stripControlCodes(var5.r());
                     if (var6.toLowerCase().contains("bed")) {
                        this.inBedwars = true;
                     }
                  }
               }

               if (var15 instanceof S01PacketJoinGame || var15 instanceof S07PacketRespawn || var15 instanceof S08PacketPlayerPosLook) {
                  this.disablePacketGate();
               }

               if (!(var15 instanceof S07PacketRespawn) && !(var15 instanceof S01PacketJoinGame)) {
                  if (var15 instanceof S2DPacketOpenWindow) {
                     this.inventoryOpen = true;
                  } else if (var15 instanceof S2EPacketCloseWindow) {
                     this.inventoryOpen = false;
                  }
               } else {
                  this.inBedwars = false;
                  this.inventoryOpen = false;
               }
            }

            if (var15 instanceof S30PacketWindowItems && (Boolean)this.ping.getValue() && this.pingStage == 2) {
               this.pingStage = 3;
               var1.setCancelled(true);
            }

            if (var15 instanceof S2DPacketOpenWindow && (Boolean)this.ping.getValue()) {
               S2DPacketOpenWindow var18 = (S2DPacketOpenWindow)var15;
               if (this.pingStage == 1 && var18.getGuiId().contains("chest")) {
                  long var27 = System.currentTimeMillis() - this.pingStartTime;
                  int var8 = 500 - (int)(var27 / 2L);
                  int var9 = Math.max((int)MathUtil.roundToMultiple((double)var8, (double)5.0F), 0);
                  NotificationManager.getInstance().postNotification("Auto Bypass Delay", "Updated bypass MS to §a" + var9 + "ms§f.", 3000L, NotificationType.notificationType_4);
                  this.pingStage = 2;
                  var1.setCancelled(true);
                  PacketUtil.processPacket(new C0DPacketCloseWindow(var18.getWindowId()));
               }
            }

            if (modeSetting.getText_2().equalsIgnoreCase("Sentinel")) {
               if (var15 instanceof C00PacketKeepAlive) {
                  C00PacketKeepAlive var19 = (C00PacketKeepAlive)var15;
               }

               if (var15 instanceof S08PacketPlayerPosLook) {
                  this.sentinelTickCounter = 0;
               }

               if (var15 instanceof C0FPacketConfirmTransaction) {
                  C0FPacketConfirmTransaction var20 = (C0FPacketConfirmTransaction)var15;
                  int var28 = var20.getWindowId();
                  if (this.lastSentinelFlushTime > 0L && var28 > 0) {
                     this.queue.add(var15);
                     var1.setCancelled(true);
                  }
               }

               if (var15 instanceof C03PacketPlayer) {
                  C03PacketPlayer var21 = (C03PacketPlayer)var15;
                  Speed var29 = (Speed)Client.getModuleManager().getObjectForClass(Speed.class);
                  if (mc.thePlayer.getDistance(mc.thePlayer.Tk, mc.thePlayer.TH, mc.thePlayer.To) <= (double)7.0F - MoveHelperUtil.getHorizontalSpeed() - 0.15 && mc.thePlayer.ticksExisted % 2 == 0 && this.sentinelTickCounter > 1) {
                     var1.setCancelled(true);
                     ChatOutput.getInstance().print("hi we cancel");
                  }
               }
            }
         }

         if (var1 instanceof RenderGuiEvent) {
            ScaledResolution var12 = new ScaledResolution(mc);
            if (this.pingStage < 2 && (Boolean)this.ping.getValue()) {
               GlStateManager.pushMatrix();
               float var16 = (float)var12.getScaledWidth_double() / 2.0F;
               float var22 = (float)var12.getScaledHeight_double() / 2.0F;
               boolean var30 = mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().getItem() != null && Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem()) == 345;
               String var7 = this.pingStage == 0 ? (var30 ? "§a§lWaiting to open Game Menu" : "§c§lPlease hold the Compass in your hand") : "§lListening for Game Menu to open";
               float var31 = Client.tTFFontRenderer_7.getStringWidth(var7);
               float var32 = var31 + 10.0F;
               RenderUtil.drawBorderedRect((double)(var16 - var32 / 2.0F), (double)(var22 - 70.0F), (double)(var16 + var32 / 2.0F), (double)(var22 - 50.0F), (double)1.0F, ColorUtil.grayscale(0, 150), ColorUtil.grayscale(0, 100));
               Client.tTFFontRenderer_7.drawString(var7, (double)(var16 - var31 / 2.0F), (double)(var22 - 60.0F - Client.tTFFontRenderer_7.getStringHeight(var7) / 2.0F), -1);
               GlStateManager.popMatrix();
            }
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var13 = (PlayerMotionEvent)var1;
            if (var13.isPre()) {
               if (modeSetting.getText_2().equalsIgnoreCase("Sentinel")) {
                  if (mc.thePlayer.ticksExisted <= 20) {
                     return;
                  }

                  double var17 = roundToGrid(var13.getVal());
                  var13.computePlayerMotionEvent(var17);
               }

               ++this.sentinelTickCounter;
            }
         }

      }
   }

   public boolean isInventoryCleanerCleaning() {
      InventoryCleaner var1 = (InventoryCleaner)Client.getModuleManager().getObjectForClass(InventoryCleaner.class);
      return var1 != null && var1.isEnabled() && var1.silentInventoryOpen;
   }

   public boolean isInventoryGuiOpen() {
      boolean var1 = mc.currentScreen instanceof GuiContainer && !(mc.currentScreen instanceof GuiEnchantment);
      return var1 || this.isInventoryCleanerCleaning();
   }

   public boolean isInventoryInteractionActive() {
      return this.isInventoryGuiOpen() || this.inventoryOpen;
   }

   public boolean canBypassInventory() {
      if (!modeSetting.getText_2().equalsIgnoreCase("Inventory")) {
         return false;
      } else if (!this.isInventoryGuiOpen()) {
         return false;
      } else if ((Boolean)this.adaptive.getValue() && this.inBedwars && !(mc.currentScreen instanceof GuiInventory) && !this.isInventoryCleanerCleaning()) {
         return false;
      } else if (HypixelUtil.isHypixelScoreboard() && !Client.sessionActive) {
         return false;
      } else {
         Scaffold var1 = (Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class);
         return !mc.thePlayer.isUsingItem() && !mc.thePlayer.isBlocking() && KillAura.getEntityLivingBase_2() == null && !mc.isSingleplayer() && (var1 == null || !var1.isEnabled());
      }
   }

   public boolean isC0EPacketClickWindow(C0EPacketClickWindow var1) {
      if (mc.thePlayer != null && mc.thePlayer.inventoryContainer != null) {
         if (var1.getWindowId() != mc.thePlayer.inventoryContainer.windowId) {
            return false;
         } else {
            int var2 = var1.getMode();
            return var2 == 1 || var2 == 2 || var2 == 4;
         }
      } else {
         return false;
      }
   }

   public void enablePacketGate() {
      if (!this.packetQueueActive) {
         this.packetQueueActive = true;
         this.packetQueueGate = new PacketQueueGate(PacketDirection.ONLY_OUTBOUND, new PacketCondition(this));
         Client.packetLag.processPacketQueueGate(this.packetQueueGate);
      }
   }

   public void disablePacketGate() {
      if (this.packetQueueActive) {
         this.packetQueueActive = false;
         if (this.packetQueueGate != null) {
            this.packetQueueGate.getIPacketCondition().force();
            this.packetQueueGate = null;
         }

      }
   }

   public void resetBypassState() {
      this.packetQueueActive = false;
      if (this.packetQueueGate != null) {
         this.packetQueueGate.getIPacketCondition().force();
         this.packetQueueGate = null;
      }

      this.inventoryOpen = false;
      this.inBedwars = false;
   }

   public boolean isGrimPostActive() {
      return mc.thePlayer != null && mc.theWorld != null && modeSetting.getText_2().equalsIgnoreCase("GrimPost") && this.isEnabled() && mc.thePlayer.ticksExisted > 30;
   }

   public static boolean shouldProcessScheduledTasks() {
      return true;
   }

   public static double roundToGrid(double var0) {
      return (double)Math.round(var0 / (double)0.015625F) * (double)0.015625F;
   }

   public void flushSentinelQueue() {
      if (mc.thePlayer.ticksExisted > 40) {
         if (this.lastSentinelFlushTime == 0L) {
            this.lastSentinelFlushTime = System.currentTimeMillis();
         }

         if (System.currentTimeMillis() - this.lastSentinelFlushTime >= (long)this.sentinelFlushIntervalMs) {
            if (this.queue.peek() != null) {
               PacketUtil.processPacket((Packet)this.queue.poll());
            }

            this.queue.clear();
            this.lastSentinelFlushTime = 0L;
            this.sentinelFlushIntervalMs = Math.toIntExact(RandomUtil.randomLong(20000L, 25000L));
         }

      }
   }
}
