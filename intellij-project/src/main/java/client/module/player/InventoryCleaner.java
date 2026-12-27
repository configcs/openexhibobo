package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.PacketEvent;
import client.event.WorldLoadEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.Scaffold;
import client.network.PacketUtil;
import client.util.BlockUtils;
import client.util.ItemUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.module.impl.other.ChestStealer;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.world.WorldSettings$GameType;

public class InventoryCleaner extends Module {
   public Setting delay = new Setting("DELAY", 1, "Ticks to wait between each inventory action. 0 = Instant mode.", (double)1.0F, (double)0.0F, (double)20.0F);
   public Setting startDelay = new Setting("START-DELAY", 1, "How much ticks to wait when opening inventory.", (double)1.0F, (double)0.0F, (double)20.0F);
   public Setting autoClose = new Setting("AUTO-CLOSE", false, "Close inventory when sorting is complete.");
   public Setting autoArmor = new Setting("AUTO-ARMOR", true, "Auto switch and drop armor.");
   public Setting dropTrash = new Setting("DROP-TRASH", true, "Auto drop trash items.");
   public Setting keepOre = new Setting("KEEP-ORE", true, "Keep ores and ingots.");
   public Setting keepBucket = new Setting("KEEP-BUCKET", true, "Keep water buckets.");
   public Setting keepBow = new Setting("KEEP-BOW", true, "Keep bow and arrows.");
   public Setting silent = new Setting("SILENT", true, "Sort inventory without opening the GUI.");
   public Setting lobbyCheck = new Setting("LOBBY-CHECK", true, "Check if its hypixel lobby or not.");
   public Setting swordSlot = new Setting("SWORD-SLOT", 1, "Which slot should your sword at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting pickaxeSlot = new Setting("PICKAXE-SLOT", 3, "Which slot should your pickaxe at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting shovelSlot = new Setting("SHOVEL-SLOT", 4, "Which slot should your shovel at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting axeSlot = new Setting("AXE-SLOT", 5, "Which slot should your axe at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting blocksSlot = new Setting("BLOCKS-SLOT", 2, "Which slot should your blocks at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting blocks = new Setting("BLOCKS", 256, "How many blocks should keep in your inventory.", (double)64.0F, (double)64.0F, (double)1920.0F);
   public Setting bowSlot = new Setting("BOW-SLOT", 8, "Which slot should your bow at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting throwSlot = new Setting("THROW-SLOT", 6, "Which slot should your throwables at.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting gappleSlot = new Setting("GAPPLE-SLOT", 7, "Which slot should your golden apples be in.", (double)1.0F, (double)0.0F, (double)9.0F);
   public Setting throwables = new Setting("THROWABLES", 64, "How many throwables to keep in your inventory.", (double)16.0F, (double)16.0F, (double)320.0F);
   public Setting arrows = new Setting("ARROWS", 64, "How many arrows to keep when bow protection is off.", (double)16.0F, (double)0.0F, (double)256.0F);
   public int actionCooldown = 0;
   public int startDelayCounter = 0;
   public boolean isSorting = false;
   public boolean silentInventoryOpen = false;
   public boolean openWaitTick = false;
   public boolean sortRequired = false;
   public boolean playerAlive = true;

   public InventoryCleaner(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.delay, this.startDelay, this.autoClose, this.lobbyCheck, this.silent, this.autoArmor, this.dropTrash, this.keepOre, this.keepBucket, this.keepBow, this.swordSlot, this.pickaxeSlot, this.shovelSlot, this.axeSlot, this.blocksSlot, this.bowSlot, this.throwSlot, this.gappleSlot, this.blocks, this.throwables, this.arrows});
   }

   public Category getCategory() {
      return Category.category_5;
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class, PacketEvent.class, WorldLoadEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null || mc.theWorld != null) {
         if (var1 instanceof MotionUpdateEvent) {
            MotionUpdateEvent var3 = (MotionUpdateEvent)var1;
            if ((Boolean)this.lobbyCheck.getValue() && (HypixelUtil.isHypixelScoreboard() && !Client.sessionActive || !this.playerAlive)) {
               return;
            }

            if (var3.isPre()) {
               if ((Boolean)this.silent.getValue()) {
                  if (mc.currentScreen instanceof GuiChest || ChestStealer.missRoll) {
                     return;
                  }

                  if (mc.currentScreen instanceof GuiInventory) {
                     if (this.silentInventoryOpen) {
                        this.silentInventoryOpen = false;
                        this.sortRequired = false;
                     }

                     return;
                  }

                  if (!this.silentInventoryOpen && !this.sortRequired) {
                     this.sortRequired = this.needsSorting();
                  }

                  if (!this.silentInventoryOpen && this.sortRequired) {
                     if (this.openWaitTick) {
                        this.openWaitTick = false;
                        return;
                     }

                     PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                     ChatOutput.getInstance().print("open");
                     this.silentInventoryOpen = true;
                     this.openWaitTick = true;
                     this.startDelayCounter = ((Number)this.startDelay.getValue()).intValue() + 1;
                     return;
                  }
               }

               if (this.actionCooldown > 0) {
                  --this.actionCooldown;
               }

               if (this.startDelayCounter > 0) {
                  --this.startDelayCounter;
               }

               boolean var4 = mc.currentScreen instanceof GuiInventory || (Boolean)this.silent.getValue() && this.silentInventoryOpen;
               if (!var4) {
                  this.isSorting = false;
               } else if (!(Boolean)this.silent.getValue() && mc.currentScreen instanceof GuiInventory && !(((GuiInventory)mc.currentScreen).inventorySlots instanceof ContainerPlayer)) {
                  this.isSorting = false;
               } else {
                  if (!this.isSorting) {
                     this.isSorting = true;
                     this.startDelayCounter = ((Number)this.startDelay.getValue()).intValue() + 1;
                  }

                  if (this.startDelayCounter <= 0 && (this.hasNoDelay() || this.actionCooldown <= 0) && this.isValidGameMode()) {
                     if ((Boolean)this.silent.getValue()) {
                        KillAura var5 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
                        if (var5 != null && var5.isEnabled() && KillAura.getEntityLivingBase_2() != null) {
                           return;
                        }

                        Scaffold var6 = (Scaffold)((Scaffold)Client.getModuleManager().getObjectForClass(Scaffold.class)).getModule();
                        if (var6 != null && var6.isEnabled()) {
                           return;
                        }
                     }

                     ArrayList var38 = new ArrayList(Arrays.asList(-1, -1, -1, -1));
                     ArrayList var40 = new ArrayList(Arrays.asList(-1, -1, -1, -1));

                     for(int var7 = 0; var7 < 4; ++var7) {
                        var38.set(var7, ItemUtil.findBestArmor(var7, true));
                        var40.set(var7, ItemUtil.findBestArmor(var7, false));
                     }

                     int var41 = ((Number)this.swordSlot.getValue()).intValue() - 1;
                     int var8 = ItemUtil.findBestSword(var41, true);
                     int var9 = ItemUtil.findBestSword(var41, false);
                     int var10 = ((Number)this.pickaxeSlot.getValue()).intValue() - 1;
                     int var11 = ItemUtil.findBestPickaxe(var10, true);
                     int var12 = ItemUtil.findBestPickaxe(var10, false);
                     int var13 = ((Number)this.shovelSlot.getValue()).intValue() - 1;
                     int var14 = ItemUtil.findBestShovel(var13, true);
                     int var15 = ItemUtil.findBestShovel(var13, false);
                     int var16 = ((Number)this.axeSlot.getValue()).intValue() - 1;
                     int var17 = ItemUtil.findBestAxe(var16, true);
                     int var18 = ItemUtil.findBestAxe(var16, false);
                     int var19 = ((Number)this.gappleSlot.getValue()).intValue() - 1;
                     int var20 = this.findGoldenAppleSlot(var19, true);
                     int var21 = this.findGoldenAppleSlot(var19, false);
                     int var22 = ((Number)this.blocksSlot.getValue()).intValue() - 1;
                     int var23 = ItemUtil.findBestPlaceableSlot(var22);
                     int var24 = ((Number)this.bowSlot.getValue()).intValue() - 1;
                     int var25 = this.findBowSlot(var24, true);
                     int var26 = this.findBowSlot(var24, false);
                     int var27 = ((Number)this.throwSlot.getValue()).intValue() - 1;
                     int var28 = this.findThrowableSlot(var27, true);
                     int var29 = this.findThrowableSlot(var27, false);
                     int var30 = this.findArrowSlot();
                     if (this.hasNoDelay()) {
                        this.sortInventory(var38, var40, var41, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var22, var23, var24, var25, var26, var27, var28, var29, var19, var20, var21, var30);
                     } else {
                        if ((Boolean)this.autoArmor.getValue()) {
                           for(int var31 = 0; var31 < 4; ++var31) {
                              int var32 = (Integer)var38.get(var31);
                              int var33 = (Integer)var40.get(var31);
                              if (var32 != -1 || var33 != -1) {
                                 int var34 = 39 - var31;
                                 if (var32 != var34 && var33 != var34) {
                                    if (mc.thePlayer.inventory.getStackInSlot(var34) != null) {
                                       if (mc.thePlayer.inventory.getFirstEmptyStack() != -1) {
                                          this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var34), 0, 1);
                                       } else {
                                          this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var34), 1, 4);
                                       }
                                    } else {
                                       int var35 = var32 != -1 ? var32 : var33;
                                       this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var35), 0, 1);
                                    }

                                    return;
                                 }
                              }
                           }
                        }

                        LinkedHashSet var42 = new LinkedHashSet();
                        if (this.matches(var41, var8, var9, var42)) {
                           return;
                        }

                        if (this.matches(var10, var11, var12, var42)) {
                           return;
                        }

                        if (this.matches(var13, var14, var15, var42)) {
                           return;
                        }

                        if (this.matches(var16, var17, var18, var42)) {
                           return;
                        }

                        if (var22 >= 0 && var22 <= 8 && !var42.contains(var22) && var23 != -1) {
                           var42.add(var22);
                           if (var23 != var22) {
                              this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var23), var22, 2);
                              return;
                           }
                        }

                        if ((Boolean)this.keepBow.getValue()) {
                           if (this.matches(var24, var25, var26, var42)) {
                              return;
                           }
                        } else if (var24 >= 0 && var24 <= 8 && !var42.contains(var24) && var26 != -1) {
                           var42.add(var24);
                           if (var26 != var24) {
                              this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var26), var24, 2);
                              return;
                           }
                        }

                        if (this.matches(var27, var28, var29, var42)) {
                           return;
                        }

                        if (this.matches(var19, var20, var21, var42)) {
                           return;
                        }

                        if ((Boolean)this.dropTrash.getValue() && this.isArrayList(var38, var40, var8, var9, var11, var12, var14, var15, var17, var18, var23, var25, var26, var28, var29, var30, var20, var21)) {
                           return;
                        }
                     }

                     if ((Boolean)this.autoClose.getValue() && this.isSortingComplete()) {
                        this.closeInventory();
                     } else if ((Boolean)this.silent.getValue() && this.silentInventoryOpen && !this.needsSorting()) {
                        this.closeInventory();
                     }
                  }
               }
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var36 = (PacketEvent)var1;
            Packet var39 = var36.getPacket();
            if (var39 instanceof S02PacketChat) {
               S02PacketChat var37 = (S02PacketChat)var39;
               if (var37.getChatComponent().getUnformattedText().contains("You died!")) {
                  this.playerAlive = false;
               }
            }

            if (var36.getPacket() instanceof S07PacketRespawn) {
               this.playerAlive = true;
            }
         }

         if (var1 instanceof WorldLoadEvent) {
            this.playerAlive = true;
         }

      }
   }

   public void onEnable() {
   }

   public void onDisable() {
      if (this.silentInventoryOpen) {
         PacketUtil.processPacket_2(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
         this.silentInventoryOpen = false;
         ChatOutput.getInstance().print("close");
      }

      this.sortRequired = false;
      this.playerAlive = true;
   }

   public boolean isValidGameMode() {
      WorldSettings$GameType var1 = mc.playerController.getCurrentGameType();
      return var1 == WorldSettings$GameType.SURVIVAL || var1 == WorldSettings$GameType.ADVENTURE;
   }

   public int toContainerSlot(int var1) {
      if (var1 >= 36) {
         return 8 - (var1 - 36);
      } else {
         return var1 <= 8 ? var1 + 36 : var1;
      }
   }

   public void clickSlot(int var1, int var2, int var3, int var4) {
      mc.playerController.windowClick(var1, var2, var3, var4, mc.thePlayer);
      if (this.hasNoDelay()) {
         this.actionCooldown = 0;
      } else {
         int var6 = ((Number)this.delay.getValue()).intValue();
         this.actionCooldown = var6 == 0 ? 0 : var6 + 1;
      }

   }

   public boolean hasNoDelay() {
      return ((Number)this.delay.getValue()).intValue() == 0;
   }

   public void closeInventory() {
      if ((Boolean)this.silent.getValue() && this.silentInventoryOpen) {
         PacketUtil.processPacket_2(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
         ChatOutput.getInstance().print("close");
         this.silentInventoryOpen = false;
         this.sortRequired = false;
      } else if (mc.currentScreen instanceof GuiInventory) {
         mc.thePlayer.closeScreen();
      }

   }

   public boolean matches(int var1, int var2, int var3, LinkedHashSet var4) {
      if (var1 >= 0 && var1 <= 8 && !var4.contains(var1) && (var2 != -1 || var3 != -1)) {
         var4.add(var1);
         if (var2 != var1 && var3 != var1) {
            int var5 = var2 != -1 ? var2 : var3;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var5), var1, 2);
            return true;
         }
      }

      return false;
   }

   public boolean matches(int var1, ArrayList var2, ArrayList var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12, int var13, int var14, int var15, int var16, int var17, int var18, int var19) {
      return var2.contains(var1) || var3.contains(var1) || var4 == var1 || var5 == var1 || var6 == var1 || var7 == var1 || var8 == var1 || var9 == var1 || var10 == var1 || var11 == var1 || var12 == var1 || var13 == var1 || var14 == var1 || var15 == var1 || var16 == var1 || var17 == var1 || var18 == var1 || var19 == var1;
   }

   public boolean isItemStack(ItemStack var1, int var2, int var3, int var4, int var5) {
      if (var1 == null) {
         return false;
      } else {
         boolean var6 = BlockUtils.isItemStack(var1);
         boolean var7 = this.isItemStack_2(var1);
         boolean var8 = this.isItemStack(var1);
         boolean var9 = this.isItemStack_5(var1);
         boolean var10 = (Boolean)this.keepBucket.getValue() && this.isItemStack_6(var1);
         boolean var11 = (Boolean)this.keepBow.getValue() && this.isItemStack_7(var1);
         boolean var12 = this.isItemStack_3(var1);
         boolean var13 = this.isItemStack_4(var1);
         if (!(Boolean)this.keepOre.getValue() && var9) {
            return true;
         } else if (!var10 && !var11 && !var8) {
            if (var7 && var3 > ((Number)this.throwables.getValue()).intValue()) {
               return true;
            } else {
               if (!(Boolean)this.keepBow.getValue()) {
                  if (var12 && var4 >= ((Number)this.arrows.getValue()).intValue()) {
                     return true;
                  }

                  if (var13 && var5 != -1) {
                     return true;
                  }
               }

               return ItemUtil.isItemStack(var1) || var6 && var2 >= ((Number)this.blocks.getValue()).intValue();
            }
         } else {
            return false;
         }
      }
   }

   public ArrayList computeArrayList(ArrayList var1, ArrayList var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12, int var13, int var14, int var15, int var16, int var17, int var18) {
      ArrayList var20 = new ArrayList();
      int var21 = this.getStackSize(var11);
      int var22 = this.countThrowables();
      int var23 = this.countArrows();
      if (var22 > ((Number)this.throwables.getValue()).intValue()) {
         for(int var24 = 35; var24 >= 0; --var24) {
            if (!this.matches(var24, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18)) {
               ItemStack var25 = mc.thePlayer.inventory.getStackInSlot(var24);
               if (this.isItemStack_2(var25)) {
                  var20.add(var24);
               }
            }
         }
      }

      for(int var26 = 0; var26 < 36; ++var26) {
         if (!this.matches(var26, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18) && !var20.contains(var26)) {
            ItemStack var27 = mc.thePlayer.inventory.getStackInSlot(var26);
            if (this.isItemStack(var27, var21, var22, var23, var13)) {
               var20.add(var26);
            }

            if (var27 != null && BlockUtils.isItemStack(var27)) {
               var21 += var27.stackSize;
            }
         }
      }

      return var20;
   }

   public boolean isArrayList(ArrayList var1, ArrayList var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12, int var13, int var14, int var15, int var16, int var17, int var18) {
      ArrayList var19 = this.computeArrayList(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18);
      if (!var19.isEmpty()) {
         this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot((Integer)var19.get(0)), 1, 4);
         return true;
      } else {
         return false;
      }
   }

   public void sortInventory(ArrayList var1, ArrayList var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12, int var13, int var14, int var15, int var16, int var17, int var18, int var19, int var20, int var21, int var22, int var23, int var24, int var25, int var26) {
      if ((Boolean)this.autoArmor.getValue()) {
         for(int var28 = 0; var28 < 4; ++var28) {
            int var29 = (Integer)var1.get(var28);
            int var30 = (Integer)var2.get(var28);
            if (var29 != -1 || var30 != -1) {
               int var31 = 39 - var28;
               if (var29 != var31 && var30 != var31) {
                  if (mc.thePlayer.inventory.getStackInSlot(var31) != null) {
                     if (mc.thePlayer.inventory.getFirstEmptyStack() != -1) {
                        this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var31), 0, 1);
                     } else {
                        this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var31), 1, 4);
                     }
                  } else {
                     int var32 = var29 != -1 ? var29 : var30;
                     this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var32), 0, 1);
                  }
               }
            }
         }
      }

      if ((Boolean)this.dropTrash.getValue()) {
         for(int var43 : client.util.DecompilerRuntime.<Integer>asIterable(this.computeArrayList(var1, var2, var4, var5, var7, var8, var10, var11, var13, var14, var16, var18, var19, var21, var22, var26, var24, var25))) {
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var43), 1, 4);
         }
      }

      LinkedHashSet var34 = new LinkedHashSet();
      if (var3 >= 0 && var3 <= 8 && (var4 != -1 || var5 != -1)) {
         var34.add(var3);
         if (var4 != var3 && var5 != var3) {
            int var36 = var4 != -1 ? var4 : var5;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var36), var3, 2);
         }
      }

      if (var6 >= 0 && var6 <= 8 && !var34.contains(var6) && (var7 != -1 || var8 != -1)) {
         var34.add(var6);
         if (var7 != var6 && var8 != var6) {
            int var37 = var7 != -1 ? var7 : var8;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var37), var6, 2);
         }
      }

      if (var9 >= 0 && var9 <= 8 && !var34.contains(var9) && (var10 != -1 || var11 != -1)) {
         var34.add(var9);
         if (var10 != var9 && var11 != var9) {
            int var38 = var10 != -1 ? var10 : var11;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var38), var9, 2);
         }
      }

      if (var12 >= 0 && var12 <= 8 && !var34.contains(var12) && (var13 != -1 || var14 != -1)) {
         var34.add(var12);
         if (var13 != var12 && var14 != var12) {
            int var39 = var13 != -1 ? var13 : var14;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var39), var12, 2);
         }
      }

      if (var15 >= 0 && var15 <= 8 && !var34.contains(var15) && var16 != -1) {
         var34.add(var15);
         if (var16 != var15) {
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var16), var15, 2);
         }
      }

      if (var20 >= 0 && var20 <= 8 && !var34.contains(var20) && (var21 != -1 || var22 != -1)) {
         var34.add(var20);
         if (var21 != var20 && var22 != var20) {
            int var40 = var21 != -1 ? var21 : var22;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var40), var20, 2);
         }
      }

      if (var23 >= 0 && var23 <= 8 && !var34.contains(var23) && (var24 != -1 || var25 != -1)) {
         var34.add(var23);
         if (var24 != var23 && var25 != var23) {
            int var41 = var24 != -1 ? var24 : var25;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var41), var23, 2);
         }
      }

      if ((Boolean)this.keepBow.getValue() && var17 >= 0 && var17 <= 8 && !var34.contains(var17) && (var18 != -1 || var19 != -1)) {
         var34.add(var17);
         if (var18 != var17 && var19 != var17) {
            int var42 = var18 != -1 ? var18 : var19;
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var42), var17, 2);
         }
      } else if (!(Boolean)this.keepBow.getValue() && var17 >= 0 && var17 <= 8 && !var34.contains(var17) && var19 != -1) {
         var34.add(var17);
         if (var19 != var17) {
            this.clickSlot(mc.thePlayer.inventoryContainer.windowId, this.toContainerSlot(var19), var17, 2);
         }
      }

   }

   public int getStackSize(int var1) {
      if (var1 == -1) {
         return 0;
      } else {
         ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
         return var2 != null ? var2.stackSize : 0;
      }
   }

   public int findThrowableSlot(int var1, boolean var2) {
      if (var1 >= 0 && var1 <= 8) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var1);
         if (this.isItemStack_2(var4)) {
            return var1;
         }
      }

      int var10 = -1;
      int var5 = 0;
      int var6 = var2 ? 0 : 9;
      int var7 = var2 ? 9 : 36;

      for(int var8 = var6; var8 < var7; ++var8) {
         ItemStack var9 = mc.thePlayer.inventory.getStackInSlot(var8);
         if (var9 != null && this.isItemStack_2(var9) && var5 < var9.stackSize) {
            var10 = var8;
            var5 = var9.stackSize;
         }
      }

      return var10;
   }

   public boolean isItemStack(ItemStack var1) {
      return var1 == null ? false : var1.getItem() instanceof ItemAppleGold;
   }

   public int findGoldenAppleSlot(int var1, boolean var2) {
      if (var1 >= 0 && var1 <= 8) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var1);
         if (this.isItemStack(var4)) {
            return var1;
         }
      }

      int var8 = var2 ? 0 : 9;
      int var5 = var2 ? 9 : 36;

      for(int var6 = var8; var6 < var5; ++var6) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (this.isItemStack(var7)) {
            return var6;
         }
      }

      return -1;
   }

   public boolean isItemStack_2(ItemStack var1) {
      if (var1 == null) {
         return false;
      } else {
         Item var2 = var1.getItem();
         return var2 instanceof ItemSnowball || var2 instanceof ItemEgg || var2 instanceof ItemEnderPearl || var2 instanceof ItemFireball || var2 == Items.fire_charge;
      }
   }

   public boolean isItemStack_3(ItemStack var1) {
      if (var1 == null) {
         return false;
      } else {
         return var1.getItem() == Items.arrow;
      }
   }

   public int findBowSlot(int var1, boolean var2) {
      if (var1 >= 0 && var1 <= 8) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var1);
         if (this.isItemStack_4(var4)) {
            return var1;
         }
      }

      int var8 = var2 ? 0 : 9;
      int var5 = var2 ? 9 : 36;

      for(int var6 = var8; var6 < var5; ++var6) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (var7 != null && this.isItemStack_4(var7)) {
            return var6;
         }
      }

      return -1;
   }

   public boolean isItemStack_4(ItemStack var1) {
      return var1 == null ? false : var1.getItem() instanceof ItemBow;
   }

   public int findArrowSlot() {
      int var2 = -1;
      int var3 = 0;

      for(int var4 = 9; var4 < 36; ++var4) {
         ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
         if (var5 != null && this.isItemStack_3(var5) && var3 < var5.stackSize) {
            var2 = var4;
            var3 = var5.stackSize;
         }
      }

      return var2;
   }

   public int countThrowables() {
      int var2 = 0;

      for(int var3 = 0; var3 < 36; ++var3) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
         if (this.isItemStack_2(var4)) {
            var2 += var4.stackSize;
         }
      }

      return var2;
   }

   public boolean isItemStack_5(ItemStack var1) {
      if (var1 == null) {
         return false;
      } else {
         Item var2 = var1.getItem();
         if (var2 instanceof ItemBlock) {
            Block var3 = ((ItemBlock)var2).getBlock();
            if (var3 instanceof BlockOre) {
               return true;
            }
         }

         return var2 == Items.diamond || var2 == Items.emerald || var2 == Items.iron_ingot || var2 == Items.gold_ingot || var2 == Items.coal || var2 == Items.quartz || var2 == Items.redstone;
      }
   }

   public boolean isItemStack_6(ItemStack var1) {
      return var1 != null && var1.getItem() == Items.water_bucket;
   }

   public boolean isItemStack_7(ItemStack var1) {
      if (var1 == null) {
         return false;
      } else {
         Item var2 = var1.getItem();
         return var2 instanceof ItemBow || var2 == Items.arrow;
      }
   }

   public boolean isSortingComplete() {
      return !this.needsSorting();
   }

   public int countArrows() {
      int var2 = 0;

      for(int var3 = 9; var3 < 36; ++var3) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
         if (var4 != null && this.isItemStack_3(var4)) {
            var2 += var4.stackSize;
         }
      }

      return var2;
   }

   public boolean needsSorting() {
      if (!this.isValidGameMode()) {
         return false;
      } else {
         if ((Boolean)this.autoArmor.getValue()) {
            ArrayList var2 = new ArrayList(Arrays.asList(-1, -1, -1, -1));
            ArrayList var3 = new ArrayList(Arrays.asList(-1, -1, -1, -1));

            for(int var4 = 0; var4 < 4; ++var4) {
               var2.set(var4, ItemUtil.findBestArmor(var4, true));
               var3.set(var4, ItemUtil.findBestArmor(var4, false));
            }

            for(int var31 = 0; var31 < 4; ++var31) {
               int var5 = (Integer)var2.get(var31);
               int var6 = (Integer)var3.get(var31);
               if (var5 != -1 || var6 != -1) {
                  int var7 = 39 - var31;
                  if (var5 != var7 && var6 != var7) {
                     return true;
                  }
               }
            }
         }

         LinkedHashSet var29 = new LinkedHashSet();
         int var30 = ((Number)this.swordSlot.getValue()).intValue() - 1;
         int var32 = ItemUtil.findBestSword(var30, true);
         int var33 = ItemUtil.findBestSword(var30, false);
         if (var30 >= 0 && var30 <= 8 && (var32 != -1 || var33 != -1)) {
            var29.add(var30);
            if (var32 != var30 && var33 != var30) {
               return true;
            }
         }

         int var34 = ((Number)this.pickaxeSlot.getValue()).intValue() - 1;
         int var35 = ItemUtil.findBestPickaxe(var34, true);
         int var8 = ItemUtil.findBestPickaxe(var34, false);
         if (var34 >= 0 && var34 <= 8 && !var29.contains(var34) && (var35 != -1 || var8 != -1)) {
            var29.add(var34);
            if (var35 != var34 && var8 != var34) {
               return true;
            }
         }

         int var9 = ((Number)this.shovelSlot.getValue()).intValue() - 1;
         int var10 = ItemUtil.findBestShovel(var9, true);
         int var11 = ItemUtil.findBestShovel(var9, false);
         if (var9 >= 0 && var9 <= 8 && !var29.contains(var9) && (var10 != -1 || var11 != -1)) {
            var29.add(var9);
            if (var10 != var9 && var11 != var9) {
               return true;
            }
         }

         int var12 = ((Number)this.axeSlot.getValue()).intValue() - 1;
         int var13 = ItemUtil.findBestAxe(var12, true);
         int var14 = ItemUtil.findBestAxe(var12, false);
         if (var12 >= 0 && var12 <= 8 && !var29.contains(var12) && (var13 != -1 || var14 != -1)) {
            var29.add(var12);
            if (var13 != var12 && var14 != var12) {
               return true;
            }
         }

         int var15 = ((Number)this.blocksSlot.getValue()).intValue() - 1;
         int var16 = ItemUtil.findBestPlaceableSlot(var15);
         if (var15 >= 0 && var15 <= 8 && !var29.contains(var15) && var16 != -1) {
            var29.add(var15);
            if (var16 != var15) {
               return true;
            }
         }

         int var17 = ((Number)this.bowSlot.getValue()).intValue() - 1;
         int var18 = this.findBowSlot(var17, true);
         int var19 = this.findBowSlot(var17, false);
         if ((Boolean)this.keepBow.getValue() && var17 >= 0 && var17 <= 8 && !var29.contains(var17) && (var18 != -1 || var19 != -1)) {
            var29.add(var17);
            if (var18 != var17 && var19 != var17) {
               return true;
            }
         } else if (!(Boolean)this.keepBow.getValue() && var17 >= 0 && var17 <= 8 && !var29.contains(var17) && var19 != -1) {
            var29.add(var17);
            if (var19 != var17) {
               return true;
            }
         }

         int var20 = ((Number)this.throwSlot.getValue()).intValue() - 1;
         int var21 = this.findThrowableSlot(var20, true);
         int var22 = this.findThrowableSlot(var20, false);
         if (var20 >= 0 && var20 <= 8 && !var29.contains(var20) && (var21 != -1 || var22 != -1)) {
            var29.add(var20);
            if (var21 != var20 && var22 != var20) {
               return true;
            }
         }

         int var23 = ((Number)this.gappleSlot.getValue()).intValue() - 1;
         int var24 = this.findGoldenAppleSlot(var23, true);
         int var25 = this.findGoldenAppleSlot(var23, false);
         if (var23 >= 0 && var23 <= 8 && !var29.contains(var23) && (var24 != -1 || var25 != -1)) {
            var29.add(var23);
            if (var24 != var23 && var25 != var23) {
               return true;
            }
         }

         if ((Boolean)this.dropTrash.getValue()) {
            ArrayList var26 = new ArrayList(Arrays.asList(-1, -1, -1, -1));
            ArrayList var27 = new ArrayList(Arrays.asList(-1, -1, -1, -1));

            for(int var28 = 0; var28 < 4; ++var28) {
               var26.set(var28, ItemUtil.findBestArmor(var28, true));
               var27.set(var28, ItemUtil.findBestArmor(var28, false));
            }

            int var36 = this.findArrowSlot();
            if (!this.computeArrayList(var26, var27, var32, var33, var35, var8, var10, var11, var13, var14, var16, var18, var19, var21, var22, var36, var24, var25).isEmpty()) {
               return true;
            }
         }

         return false;
      }
   }
}
