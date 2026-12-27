package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.management.FriendManager;
import client.management.SettingGroup;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.potion.Potion;

public class MysticSwap extends Module {
   public Timer timer = new Timer();
   public boolean inventoryOpened;
   public static boolean swapActive = false;
   public ItemStack itemStack;
   public Setting mirrors = new Setting("MIRRORS", true);
   public Setting diaLegs = new Setting("DIA LEGS", true);
   public Setting pebble = new Setting("PEBBLE", true);
   public Setting darks = new Setting("DARKS", true);
   public final List metadataItems = new CopyOnWriteArrayList();
   public final List goldIngots = new CopyOnWriteArrayList();
   public static final long DARK_LEATHER_COLOR = 5645798686260723712L;

   public MysticSwap(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("SWAP", new SettingGroup("Swap", new Setting[]{this.mirrors, this.diaLegs, this.pebble, this.darks})));
   }

   public Category getCategory() {
      return Category.category;
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null) {
         boolean var3 = false;
         boolean var4 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
         double var5 = mc.thePlayer.posX;
         double var7 = mc.thePlayer.posY;
         double var9 = mc.thePlayer.posZ;
         if (!var4 || var7 > Client.INSTANCE.pitSpawnY && var5 < (double)30.0F && var5 > (double)-30.0F && var9 < (double)30.0F && var9 > (double)-30.0F) {
            var3 = true;
         }

         if (var1 instanceof PlayerTickEvent) {
            int var11 = -1;
            boolean var12 = false;
            if ((Boolean)this.mirrors.getValue() || (Boolean)this.darks.getValue() || (Boolean)this.diaLegs.getValue()) {
               if ((Boolean)this.diaLegs.getValue() && mc.thePlayer.isPotionActive(Potion.poison)) {
                  boolean var13 = false;
                  ItemStack var14 = mc.thePlayer.getEquipmentInSlot(2);
                  if (var14 != null && var14.getItem() == Items.diamond_leggings) {
                     var13 = true;
                  }

                  var12 = true;
                  if (!var13) {
                     var11 = this.getIntForItem(Items.diamond_leggings);
                  }
               }

               if (var11 == -1) {
                  for(EntityPlayer var30 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.playerEntities)) {
                     double var15 = mc.thePlayer.getDistance(var30.posX, mc.thePlayer.posY, var30.posZ);
                     if (var30.canBeCollidedWith() && var15 <= (double)10.0F && !AntiBot.isEntity(var30) && !FriendManager.isFriend(var30.getName())) {
                        if ((Boolean)this.mirrors.getValue()) {
                           ItemStack var17 = var30.getHeldItem();
                           if (var17 != null && this.isItemStack(var17, new String[]{"Gamble III", "Perun"})) {
                              if (!this.hasLeggingsEnchant("Mirror")) {
                                 var11 = this.findEnchantSlot("Mirror");
                              }

                              var12 = true;
                           }
                        }

                        if (var11 != -1) {
                           break;
                        }

                        if ((Boolean)this.darks.getValue() || (Boolean)this.diaLegs.getValue()) {
                           ItemStack var37 = var30.getEquipmentInSlot(2);
                           if (var37 != null && var37.getItem() instanceof ItemArmor) {
                              ItemArmor var18 = (ItemArmor)var37.getItem();
                              if (var18.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER) {
                                 boolean var19 = false;
                                 ItemStack var20 = var30.getEquipmentInSlot(1);
                                 if (var20 != null && var20.getItem() instanceof ItemArmor) {
                                    ItemArmor var21 = (ItemArmor)var20.getItem();
                                    if (var21.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER && var21.hasColor(var20)) {
                                       int var22 = var21.getColor(var20);
                                       if (var22 == (int)DARK_LEATHER_COLOR) {
                                          var19 = true;
                                       }
                                    }
                                 }

                                 if ((Boolean)this.darks.getValue() && !var19 && this.isItemStack(var37, new String[]{"Regularity"})) {
                                    if (!this.hasLeggingsEnchant("Somber")) {
                                       var11 = this.findEnchantSlot("Somber");
                                    }

                                    var12 = true;
                                    if (var11 != -1) {
                                       break;
                                    }
                                 }

                                 if ((Boolean)this.diaLegs.getValue() && this.isItemStack(var37, new String[]{"Somber"})) {
                                    boolean var38 = false;
                                    ItemStack var39 = mc.thePlayer.getEquipmentInSlot(2);
                                    if (var39 != null && var39.getItem() == Items.diamond_leggings) {
                                       var38 = true;
                                    }

                                    if (!var38) {
                                       var11 = this.getIntForItem(Items.diamond_leggings);
                                    }

                                    var12 = true;
                                    if (var11 != -1) {
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            if ((Boolean)this.pebble.getValue()) {
               if (var11 == -1) {
                  if (mc.thePlayer.ticksExisted % 100 == 0) {
                     for(Entity var31 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                        if (var31 instanceof EntityItem) {
                           EntityItem var35 = (EntityItem)var31;
                           if (var35.getEntityItem() != null && var35.getEntityItem().getItem() == Items.gold_ingot && !this.goldIngots.contains(var35)) {
                              this.metadataItems.remove(var35);
                              this.goldIngots.add(var35);
                           }
                        }
                     }
                  }

                  this.goldIngots.removeIf((java.lang.Object p0) -> MysticSwap.lambda$onEvent$0(((net.minecraft.entity.item.EntityItem) p0)));

                  for(EntityItem var32 : client.util.DecompilerRuntime.<EntityItem>asIterable(new ArrayList(this.metadataItems))) {
                     if (mc.theWorld.getLoadedEntityList().contains(var32)) {
                        ItemStack var36 = var32.getEntityItem();
                        if (var36 != null && var36.getItem() == Items.gold_ingot) {
                           this.goldIngots.add(var32);
                        }
                     }

                     this.metadataItems.remove(var32);
                  }

                  for(EntityItem var33 : client.util.DecompilerRuntime.<EntityItem>asIterable(this.goldIngots)) {
                     if (mc.thePlayer.getDistanceToEntity(var33) <= 5.0F) {
                        if (!this.hasLeggingsEnchant("Pebble")) {
                           var11 = this.findEnchantSlot("Pebble");
                        }

                        var12 = true;
                        if (var11 != -1) {
                           break;
                        }
                     }
                  }
               }
            } else {
               this.goldIngots.clear();
               this.metadataItems.clear();
            }

            if (var11 == -1 && !var12 && this.itemStack != null) {
               var11 = this.getIntForItemStack(this.itemStack);
            }

            if (!var12 || !var3) {
               if (mc.thePlayer != null && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat || mc.currentScreen instanceof GuiInventory)) {
                  if (var11 != -1) {
                     swapActive = true;
                     if (this.timer.matches((long)((double)50.0F + Math.random() * (double)200.0F))) {
                        if (!this.inventoryOpened && !(mc.currentScreen instanceof GuiInventory)) {
                           PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                           this.inventoryOpened = true;
                        }

                        if (var12) {
                           if (this.itemStack == null) {
                              this.itemStack = (ItemStack)mc.thePlayer.inventoryContainer.getInventory().get(7);
                           }
                        } else {
                           this.itemStack = null;
                        }

                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, 7, 0, 1, mc.thePlayer);
                        this.timer.resetWithDelay(-100L);
                        mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var11, 0, 1, mc.thePlayer);
                        this.timer.reset();
                     }
                  } else {
                     if (this.inventoryOpened && !(mc.currentScreen instanceof GuiInventory)) {
                        PacketUtil.processPacket_2(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
                        this.inventoryOpened = false;
                     }

                     this.timer.reset();
                     swapActive = false;
                  }
               } else {
                  swapActive = false;
                  this.timer.reset();
               }
            }

            if (!var12 && var11 == -1 && this.timer.matches(500L)) {
               this.itemStack = null;
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var23 = (PacketEvent)var1.getEvent();
            if (mc.thePlayer == null || mc.theWorld == null || !(Boolean)this.pebble.getValue()) {
               return;
            }

            Packet var24 = var23.getPacket();
            if (var24 instanceof S1CPacketEntityMetadata) {
               S1CPacketEntityMetadata var29 = (S1CPacketEntityMetadata)var24;
               Entity var34 = mc.theWorld.getEntityByID(var29.getEntityId());
               if (var34 instanceof EntityItem && !this.metadataItems.contains(var34)) {
                  this.metadataItems.add((EntityItem)var34);
               }
            }
         }
      }

   }

   public int findEnchantSlot(String var1) {
      for(int var3 = 9; var3 < 45; ++var3) {
         ItemStack var4 = mc.thePlayer.inventoryContainer.getSlot(var3).getStack();
         if (var4 != null && this.isItemStack(var4, new String[]{var1})) {
            return var3;
         }
      }

      return -1;
   }

   public int getIntForItemStack(ItemStack var1) {
      for(int var3 = 9; var3 < 45; ++var3) {
         ItemStack var4 = mc.thePlayer.inventoryContainer.getSlot(var3).getStack();
         if (var4 != null && var4.getIsItemStackEqual(var1)) {
            return var3;
         }
      }

      return -1;
   }

   public int getIntForItem(Item var1) {
      for(int var3 = 9; var3 < 45; ++var3) {
         ItemStack var4 = mc.thePlayer.inventoryContainer.getSlot(var3).getStack();
         if (var4 != null && var4.getItem().equals(var1)) {
            return var3;
         }
      }

      return -1;
   }

   public boolean isItemStack(ItemStack var1, String[] var2) {
      if (var1 != null) {
         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(HypixelUtil.getListForItemStack(var1))) {
            for(String var9 : var2) {
               if (var5.toLowerCase().contains(var9.toLowerCase())) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean hasLeggingsEnchant(String var1) {
      ItemStack var2 = mc.thePlayer.getEquipmentInSlot(2);
      return var2 != null && (var2.getItem() instanceof ItemArmor || var2.getItem() instanceof ItemSword) ? this.isItemStack(var2, new String[]{var1}) : false;
   }

   public static boolean lambda$onEvent$0(EntityItem var0) {
      return !mc.theWorld.getLoadedEntityList().contains(var0);
   }
}
