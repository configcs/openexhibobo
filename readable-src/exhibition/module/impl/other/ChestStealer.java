package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiOverlayEvent;
import client.event.ScreenOpenEvent;
import client.event.TickEvent;
import client.misc.InventoryItemScores;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.player.InventoryCleaner;
import client.network.PacketUtil;
import client.util.ItemUtil;
import client.util.ModeSetting;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class ChestStealer extends Module {
   public static final String DELAY = "DELAY";
   public static final String CLOSE = "CLOSE";
   public static final String CHESTAURA = "CHESTAURA";
   public static final String IGNORE = "IGNORE";
   public static final String TRASH = "TRASH";
   public final ModeSetting modeSetting = new ModeSetting("Mode", "Normal", new String[]{"Silent", "Render", "Normal"});
   public final Setting modeOption;
   public final Setting miss;
   public final Setting raytrace;
   public final Setting tools;
   public final Setting pitMode;
   public final exhibition.util.Timer timer;
   public final exhibition.util.Timer timer_2;
   public final Random random;
   public static boolean missRoll;
   public boolean chestProcessed;
   public boolean chestAuraActive;
   public List chestSlots;
   public TileEntityChest tileEntityChest;
   public GuiChest guiChest;
   static final boolean ASSERTIONS_ENABLED = !ChestStealer.class.desiredAssertionStatus();

   public ChestStealer(ModuleInfo var1) {
      super(var1);
      this.modeOption = new Setting("MODE", this.modeSetting, "Chest stealer mode.");
      this.miss = new Setting("MISS", false, "Randomly miss clicks.");
      this.raytrace = new Setting("RAYTRACE", false, "Visible check for target.");
      this.tools = new Setting("TOOLS", false, "Takes better tools from chests.");
      this.pitMode = new Setting("PIT-MODE", false, "Ignores Gold in chests. Prioritizes Fresh pants over anything.");
      this.timer = new exhibition.util.Timer();
      this.timer_2 = new exhibition.util.Timer();
      this.random = new Random();
      this.chestSlots = new ArrayList();
      this.settingMap.put("DELAY", new Setting("DELAY", 2, "Tick delay before grabbing next item. 0 = instant.", (double)1.0F, (double)0.0F, (double)5.0F));
      this.settingMap.put("CLOSE", new Setting("CLOSE", true, "Auto closes chests when done."));
      this.settingMap.put("CHESTAURA", new Setting("CHESTAURA", false, "Auto opens chests near you."));
      this.settingMap.put("IGNORE", new Setting("IGNORE", true, "Ignores chests that are not loot. (Menus)"));
      this.settingMap.put("TRASH", new Setting("TRASH", true, "Ignores trash items in minigame servers."));
      this.isSetting(this.tools);
      this.isSetting(this.modeOption);
      this.isSetting(this.raytrace);
      this.isSetting(this.miss);
      this.isSetting(this.pitMode);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, ScreenOpenEvent.class, RenderGuiOverlayEvent.class, TickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof RenderGuiOverlayEvent && ((ModeSetting)this.modeOption.getValue()).getText_2().equals("Render") && mc.currentScreen == null && this.guiChest != null) {
         this.guiChest.drawScreen(0, 0, mc.timer.renderPartialTicks);
      }

      if (var1 instanceof ScreenOpenEvent var3) {
         if (var3.getScreen() instanceof GuiChest) {
            GuiChest var4 = (GuiChest)var3.getScreen();
            if (this.isGuiChest_2(var4)) {
               return;
            }

            this.guiChest = var4;
            if (!((ModeSetting)this.modeOption.getValue()).getText_2().equals("Normal")) {
               ScaledResolution var5 = new ScaledResolution(mc);
               this.guiChest.setWorldAndResolution(mc, var5.getScaledWidth(), var5.getScaledHeight());
               mc.thePlayer.openContainer = this.guiChest.inventorySlots;
               var1.setCancelled(true);
            }
         } else if (var3.getScreen() == null) {
            this.guiChest = null;
            this.chestAuraActive = false;
         }
      }

      if (var1 instanceof TickEvent) {
         if (!mc.thePlayer.capabilities.allowEdit || mc.theWorld == null) {
            return;
         }

         if ((Boolean)((Setting)this.settingMap.get("CHESTAURA")).getValue()) {
            KillAura var12 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);

            for(Object var16 : mc.theWorld.c) {
               if (var16 instanceof TileEntityChest) {
                  TileEntityChest var6 = (TileEntityChest)var16;
                  float var7 = (float)var6.getPos().getX();
                  float var8 = (float)var6.getPos().getY();
                  float var9 = (float)var6.getPos().getZ();
                  if (var12.targetList.isEmpty() && !(var6.lidAngle >= 1.0F) && !(Math.abs(RotationUtil.getYawDeltaTo((double)var7 + (double)0.5F, (double)var9 + (double)0.5F)) >= 90.0F) && KillAura.entitySnapshot == null && (!(Boolean)this.raytrace.getValue() || mc.theWorld.rayTraceBlocks(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), new Vec3((double)var7 + (double)0.5F, (double)var8 + 0.9, (double)var9 + (double)0.5F)) == null)) {
                     InventoryCleaner var10 = (InventoryCleaner)((InventoryCleaner)Client.getModuleManager().getObjectForClass(InventoryCleaner.class)).getModule();
                     if (!missRoll && !var6.G && mc.thePlayer.getDistance((double)var7, (double)var8, (double)var9) < (double)4.0F && this.timer_2.matches(1000L) && mc.currentScreen == null && !var10.silentInventoryOpen) {
                        this.tileEntityChest = var6;
                        missRoll = true;
                        var6.G = true;
                        this.timer_2.reset();
                        float[] var11 = RotationUtil.computeAmountArray_2((double)var7, (double)var8 + (double)0.5F, (double)var9);
                        Client.silentRotationHandler.setRotation(var11);
                        break;
                     }
                  }
               }
            }

            if (mc.currentScreen == null && !missRoll && var12.targetList.isEmpty() && KillAura.getEntityLivingBase_2() == null && (!HypixelUtil.isScoreboardTitleContaining("SKYWARS") || HypixelUtil.isGameScoreboard())) {
               if (this.timer_2.matches(2000L) && missRoll) {
                  this.timer_2.reset();
                  missRoll = false;
               }

               if (this.tileEntityChest != null) {
                  MovingObjectPosition var15 = this.getMovingObjectPositionForBlockPos(this.tileEntityChest.getPos());
                  if (var15 != null && mc.playerController.processRightClickBlockMainHand(mc.thePlayer, mc.theWorld, mc.thePlayer.getCurrentEquippedItem(), this.tileEntityChest.getPos(), var15.sideHit, var15.hitVec)) {
                     PacketUtil.processPacket(new C0APacketAnimation());
                  }

                  this.tileEntityChest = null;
               }
            }
         }

         if (this.guiChest == null) {
            this.timer.resetWithDelay(50L);
            missRoll = false;
            this.chestAuraActive = false;
            return;
         }

         GuiChest var13 = this.guiChest;
         if (this.isGuiChest_2(var13)) {
            return;
         }

         if (!missRoll) {
            this.chestProcessed = this.random.nextBoolean();
         }

         missRoll = true;
         if (this.isInstantMode()) {
            if (!this.chestAuraActive) {
               this.processGuiChest(var13);
            }

            return;
         }

         this.processGuiChest_3(var13);
         this.processGuiChest_2(var13);
      }

   }

   public boolean isInstantMode() {
      return ((Number)((Setting)this.settingMap.get("DELAY")).getValue()).intValue() == 0;
   }

   public void processGuiChest(GuiChest var1) {
      if (this.isInventoryFull()) {
         this.closeChest();
         this.chestAuraActive = true;
         missRoll = false;
      } else {
         List var3 = this.getListForGuiChest(var1);
         boolean var4 = false;

         for(int var6 : client.util.DecompilerRuntime.<Integer>asIterable(var3)) {
            if (this.isInventoryFull()) {
               var4 = true;
               break;
            }

            this.shiftClickSlot(var1, var6);
         }

         this.chestAuraActive = true;
         if (var4) {
            this.closeChest();
            missRoll = false;
         } else {
            if ((Boolean)((Setting)this.settingMap.get("CLOSE")).getValue() && this.isGuiChest(var1)) {
               this.closeChest();
               missRoll = false;
            }

         }
      }
   }

   public List getListForGuiChest(GuiChest var1) {
      ArrayList var3 = new ArrayList();
      HashSet var4 = new HashSet();
      IInventory var5 = var1.lowerChestInventory;
      int var6 = var5.getSizeInventory();
      boolean var7 = (Boolean)((Setting)this.settingMap.get("TRASH")).getValue();
      if (var7) {
         InventoryItemScores var8 = this.computeInventoryItemScores(var1, var6);
         this.addBetterGearSlots(var3, var4, var8);

         for(int var9 = 0; var9 < var6; ++var9) {
            if (!var4.contains(var9)) {
               ItemStack var10 = var5.getStackInSlot(var9);
               if (var10 != null && !this.isItemStack(var10)) {
                  var3.add(var9);
                  var4.add(var9);
               }
            }
         }
      } else {
         for(int var11 = 0; var11 < var6; ++var11) {
            if (var5.getStackInSlot(var11) != null) {
               var3.add(var11);
            }
         }
      }

      return var3;
   }

   public void addBetterGearSlots(List var1, Set var2, InventoryItemScores var3) {
      int var5 = ItemUtil.findBestSword(0, true);
      double var6 = var5 != -1 ? ItemUtil.getDoubleForItemStack(mc.thePlayer.inventory.getStackInSlot(var5)) : (double)0.0F;
      if (var3.swordScore > var6 && !var2.contains(var3.bestSwordSlot)) {
         var1.add(var3.bestSwordSlot);
         var2.add(var3.bestSwordSlot);
      }

      for(int var8 = 0; var8 < 4; ++var8) {
         int var9 = ItemUtil.findBestArmor(var8, true);
         double var10 = var9 != -1 ? ItemUtil.getDoubleForItemStack_2(mc.thePlayer.inventory.getStackInSlot(var9)) : (double)0.0F;
         int var12 = var3.valueArray[var8];
         if (var3.valArray[var8] > var10 && !var2.contains(var12)) {
            var1.add(var12);
            var2.add(var12);
         }
      }

      if ((Boolean)this.tools.getValue()) {
         this.addBetterToolSlot(var1, var2, var3.bestPickaxeSlot, var3.pickaxeScore, ItemUtil.findBestPickaxe(0, true));
         this.addBetterToolSlot(var1, var2, var3.bestSpadeSlot, var3.spadeScore, ItemUtil.findBestShovel(0, true));
         this.addBetterToolSlot(var1, var2, var3.bestAxeSlot, var3.axeScore, ItemUtil.findBestAxe(0, true));
      }

   }

   public void addBetterToolSlot(List var1, Set var2, int var3, float var4, int var5) {
      float var6 = var5 != -1 ? this.getFloatForItemStack(mc.thePlayer.inventory.getStackInSlot(var5)) : 1.0F;
      if (var4 > var6 && !var2.contains(var3)) {
         var1.add(var3);
         var2.add(var3);
      }

   }

   public InventoryItemScores computeInventoryItemScores(GuiChest var1, int var2) {
      InventoryItemScores var4 = new InventoryItemScores();
      IInventory var5 = var1.lowerChestInventory;

      for(int var6 = 0; var6 < var2; ++var6) {
         ItemStack var7 = var5.getStackInSlot(var6);
         if (var7 != null) {
            Item var8 = var7.getItem();
            if (var8 instanceof ItemSword) {
               double var9 = ItemUtil.getDoubleForItemStack(var7);
               if (var4.bestSwordSlot == -1 || var9 > var4.swordScore) {
                  var4.bestSwordSlot = var6;
                  var4.swordScore = var9;
               }
            } else if (var8 instanceof ItemArmor) {
               int var12 = ((ItemArmor)var8).armorType;
               double var10 = ItemUtil.getDoubleForItemStack_2(var7);
               if (var4.valueArray[var12] == -1 || var10 > var4.valArray[var12]) {
                  var4.valueArray[var12] = var6;
                  var4.valArray[var12] = var10;
               }
            } else if (var8 instanceof ItemPickaxe) {
               float var13 = this.getFloatForItemStack(var7);
               if (var4.bestPickaxeSlot == -1 || var13 > var4.pickaxeScore) {
                  var4.bestPickaxeSlot = var6;
                  var4.pickaxeScore = var13;
               }
            } else if (var8 instanceof ItemSpade) {
               float var14 = this.getFloatForItemStack(var7);
               if (var4.bestSpadeSlot == -1 || var14 > var4.spadeScore) {
                  var4.bestSpadeSlot = var6;
                  var4.spadeScore = var14;
               }
            } else if (var8 instanceof ItemAxe) {
               float var15 = this.getFloatForItemStack(var7);
               if (var4.bestAxeSlot == -1 || var15 > var4.axeScore) {
                  var4.bestAxeSlot = var6;
                  var4.axeScore = var15;
               }
            }
         }
      }

      return var4;
   }

   public void processGuiChest_2(GuiChest var1) {
      if (this.isInventoryFull()) {
         if ((Boolean)((Setting)this.settingMap.get("CLOSE")).getValue() && this.timer.matches(100L)) {
            this.closeChest();
            missRoll = false;
         }

      } else {
         boolean var3 = false;

         for(int var5 : client.util.DecompilerRuntime.<Integer>asIterable(this.chestSlots)) {
            ItemStack var6 = var1.lowerChestInventory.getStackInSlot(var5);
            if (var6 != null && !this.isItemStack(var6)) {
               var3 = true;
               break;
            }
         }

         if (!var3) {
            if ((Boolean)((Setting)this.settingMap.get("CLOSE")).getValue() && this.timer.matches(100L)) {
               this.closeChest();
               missRoll = false;
            }

         } else {
            int var9 = 25 * ((Number)((Setting)this.settingMap.get("DELAY")).getValue()).intValue() + this.random.nextInt(2);
            int var10 = -1337;

            for(int var7 : client.util.DecompilerRuntime.<Integer>asIterable(this.chestSlots)) {
               ItemStack var8 = var1.lowerChestInventory.getStackInSlot(var7);
               if (!this.timer.matches((long)var9)) {
                  break;
               }

               if (var8 != null && !this.isItemStack(var8)) {
                  this.timer.reset();
                  this.shiftClickSlot(var1, var7);
                  if (Client.INSTANCE.checkFlag()) {
                     var10 = var7;
                  }
                  break;
               }
            }

            if (var10 != -1337) {
               this.chestSlots.remove(var10);
            }

         }
      }
   }

   public void processGuiChest_3(GuiChest var1) {
      boolean var3 = (Boolean)this.pitMode.getValue();
      if (var3 || !Client.INSTANCE.checkFlag() || !missRoll) {
         this.chestSlots = new ArrayList();

         for(int var4 = 0; var4 < var1.lowerChestInventory.getSizeInventory(); ++var4) {
            ItemStack var5 = var1.lowerChestInventory.getStackInSlot(var4);
            if (var5 != null) {
               this.chestSlots.add(var4);
               this.chestProcessed = this.random.nextBoolean();
            } else if (!var3 && (Boolean)this.miss.getValue() && this.chestProcessed && Math.random() > 0.95) {
               this.chestProcessed = false;
               this.chestSlots.add(var4);
            }
         }

         Collections.shuffle(this.chestSlots);
         if (var3) {
            this.chestSlots.sort(Comparator.comparingDouble((java.lang.Object p0) -> ChestStealer.lambda$rebuildNormalSlotList$0((net.minecraft.client.gui.inventory.GuiChest)null, ((java.lang.Integer) p0))));
         }

      }
   }

   public void shiftClickSlot(GuiChest var1, int var2) {
      Slot var3 = (Slot)var1.inventorySlots.inventorySlots.get(var2);
      var1.handleMouseClick(var3, var3.slotNumber, 0, 1);
   }

   public boolean isInventoryFull() {
      for(ItemStack var5 : mc.thePlayer.inventory.mainInventory) {
         if (var5 == null) {
            return false;
         }
      }

      return true;
   }

   public boolean isGuiChest(GuiChest var1) {
      IInventory var3 = var1.lowerChestInventory;
      boolean var4 = (Boolean)((Setting)this.settingMap.get("TRASH")).getValue();

      for(int var5 = 0; var5 < var3.getSizeInventory(); ++var5) {
         ItemStack var6 = var3.getStackInSlot(var5);
         if (var6 != null && (!var4 || !this.isItemStack(var6))) {
            return false;
         }
      }

      return true;
   }

   public void closeChest() {
      if (mc.currentScreen == this.guiChest) {
         mc.thePlayer.closeScreen();
         this.guiChest = null;
      } else if (this.guiChest != null) {
         mc.thePlayer.sendQueue.addToSendQueue(new C0DPacketCloseWindow(this.guiChest.inventorySlots.windowId));
         mc.thePlayer.inventory.setItemStack((ItemStack)null);
         mc.thePlayer.openContainer = mc.thePlayer.inventoryContainer;
         this.guiChest = null;
      }

      this.chestAuraActive = false;
   }

   public boolean isGuiChest_2(GuiChest var1) {
      if (!(Boolean)((Setting)this.settingMap.get("IGNORE")).getValue()) {
         return false;
      } else {
         IInventory var2 = var1.lowerChestInventory;
         String var3 = var2.getDisplayName().getFormattedText().toLowerCase();
         boolean var4 = !var2.hasCustomName() || var3.equalsIgnoreCase((new ChatComponentTranslation("container.chest", new Object[0])).getFormattedText().toLowerCase().trim()) || var3.equalsIgnoreCase("low") || var3.equalsIgnoreCase("chest") || var2.getName().isEmpty() || var3.equals("chest§r");
         return !var4;
      }
   }

   public MovingObjectPosition getMovingObjectPositionForBlockPos(BlockPos var1) {
      IBlockState var2 = mc.theWorld.getBlockState(var1);
      Block var3 = var2.getBlock();
      double var4 = var3.getBlockBoundsMinX() + (var3.getBlockBoundsMaxX() - var3.getBlockBoundsMinX()) / (double)2.0F;
      double var6 = var3.getBlockBoundsMinY() + (var3.getBlockBoundsMaxY() - var3.getBlockBoundsMinY()) / (double)2.0F;
      double var8 = var3.getBlockBoundsMinZ() + (var3.getBlockBoundsMaxZ() - var3.getBlockBoundsMinZ()) / (double)2.0F;
      return mc.theWorld.L(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), new Vec3((double)var1.getX() + var4, (double)var1.getY() + var6, (double)var1.getZ() + var8), var1);
   }

   public boolean isItemStack(ItemStack var1) {
      if (!(Boolean)((Setting)this.settingMap.get("TRASH")).getValue()) {
         return false;
      } else if (var1 == null) {
         return true;
      } else if (var1.getItem() instanceof ItemSword) {
         return this.getFloatForItemStack_2(var1) <= this.getBestSwordDamage();
      } else if (var1.getItem() instanceof ItemArmor) {
         return !this.isItemStack_4(var1) && (!this.isItemStack_3(var1) || this.isItemStack_4(var1));
      } else if (var1.getItem() instanceof ItemTool) {
         return !(Boolean)this.tools.getValue() || this.isItemStack_2(var1);
      } else {
         return !(var1.getItem() instanceof ItemArmor) && (var1.getItem().getUnlocalizedName().contains("tnt") || var1.getItem().getUnlocalizedName().contains("stick") || var1.getItem().getUnlocalizedName().contains("string") || var1.getItem().getUnlocalizedName().contains("flint") || var1.getItem().getUnlocalizedName().contains("compass") || var1.getItem().getUnlocalizedName().contains("feather") || var1.getItem().getUnlocalizedName().contains("bucket") || var1.getItem().getUnlocalizedName().contains("chest") && !var1.getDisplayName().toLowerCase().contains("collect") || var1.getItem().getUnlocalizedName().contains("rod") || var1.getItem().getUnlocalizedName().contains("enchant") || var1.getItem().getUnlocalizedName().contains("exp") || var1.getItem().getUnlocalizedName().contains("shears") || var1.getItem().getUnlocalizedName().contains("anvil") || var1.getItem().getUnlocalizedName().contains("torch") || var1.getItem().getUnlocalizedName().contains("seeds") || var1.getItem().getUnlocalizedName().contains("leather") || var1.getItem() instanceof ItemGlassBottle || var1.getItem().getUnlocalizedName().contains("piston") || var1.getItem().getUnlocalizedName().contains("potion") && this.isItemStack_5(var1));
      }
   }

   public boolean isItemStack_2(ItemStack var1) {
      ArrayList var3 = new ArrayList();
      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();

      for(int var6 = 9; var6 < 45; ++var6) {
         if (mc.thePlayer.inventoryContainer.getSlot(var6).getHasStack()) {
            ItemStack var7 = mc.thePlayer.inventoryContainer.getSlot(var6).getStack();
            if (var7.getItem() instanceof ItemTool) {
               ItemTool var8 = (ItemTool)var7.getItem();
               if (var8 instanceof ItemPickaxe && var1.getItem() instanceof ItemPickaxe) {
                  var4.add((ItemPickaxe)var8);
               } else if (var8 instanceof ItemAxe && var1.getItem() instanceof ItemAxe) {
                  var3.add((ItemAxe)var8);
               } else if (var8 instanceof ItemSpade && var1.getItem() instanceof ItemSpade) {
                  var5.add((ItemSpade)var8);
               }
            }
         }
      }

      if (var4.size() > 1 && var1.getItem() instanceof ItemPickaxe) {
         return this.isItemStack(var1, ItemPickaxe.class);
      } else if (var3.size() > 1 && var1.getItem() instanceof ItemAxe) {
         return this.isItemStack(var1, ItemAxe.class);
      } else if (var5.size() > 1 && var1.getItem() instanceof ItemSpade) {
         return this.isItemStack(var1, ItemSpade.class);
      } else {
         return false;
      }
   }

   public boolean isItemStack(ItemStack var1, Class var2) {
      ItemStack var4 = null;
      float var5 = this.getFloatForItemStack(var1);
      float var6 = -1.0F;

      for(int var7 = 9; var7 < 45; ++var7) {
         if (mc.thePlayer.inventoryContainer.getSlot(var7).getHasStack()) {
            ItemStack var8 = mc.thePlayer.inventoryContainer.getSlot(var7).getStack();
            if (var2.isInstance(var8.getItem())) {
               float var9 = this.getFloatForItemStack(var8);
               if (var9 >= var6) {
                  var6 = var9;
                  var4 = var8;
               }
            }
         }
      }

      return var5 < var6 || var5 == var6 && !var1.equals(var4);
   }

   public double getDoubleForItemStack(ItemStack var1) {
      return var1.getItem() instanceof ItemArmor ? (double)((ItemArmor)var1.getItem()).damageReduceAmount + (double)((100 - ((ItemArmor)var1.getItem()).damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var1)) * 0.0075 : (double)0.0F;
   }

   public float getFloatForItemStack(ItemStack var1) {
      float var2 = ((ItemTool)var1.getItem()).efficiencyOnProperMaterial;
      if (var2 > 1.0F) {
         var2 += (float)(EnchantmentHelper.getEnchantmentLevel(Enchantment.X.effectId, var1) * EnchantmentHelper.getEnchantmentLevel(Enchantment.X.effectId, var1) + 1);
      }

      return var2;
   }

   public boolean isItemStack_3(ItemStack var1) {
      try {
         if (var1.getItem() instanceof ItemArmor) {
            if (mc.thePlayer.getEquipmentInSlot(1) != null && var1.getUnlocalizedName().contains("boots")) {
               if (!ASSERTIONS_ENABLED && !(mc.thePlayer.getEquipmentInSlot(1).getItem() instanceof ItemArmor)) {
                  throw new AssertionError();
               }

               if (this.getDoubleForItemStack(var1) + (double)((ItemArmor)var1.getItem()).damageReduceAmount > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(1)) + (double)((ItemArmor)mc.thePlayer.getEquipmentInSlot(1).getItem()).damageReduceAmount) {
                  return true;
               }
            }

            if (mc.thePlayer.getEquipmentInSlot(2) != null && var1.getUnlocalizedName().contains("leggings")) {
               if (!ASSERTIONS_ENABLED && !(mc.thePlayer.getEquipmentInSlot(2).getItem() instanceof ItemArmor)) {
                  throw new AssertionError();
               }

               if (this.getDoubleForItemStack(var1) + (double)((ItemArmor)var1.getItem()).damageReduceAmount > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(2)) + (double)((ItemArmor)mc.thePlayer.getEquipmentInSlot(2).getItem()).damageReduceAmount) {
                  return true;
               }
            }

            if (mc.thePlayer.getEquipmentInSlot(3) != null && var1.getUnlocalizedName().contains("chestplate")) {
               if (!ASSERTIONS_ENABLED && !(mc.thePlayer.getEquipmentInSlot(3).getItem() instanceof ItemArmor)) {
                  throw new AssertionError();
               }

               if (this.getDoubleForItemStack(var1) + (double)((ItemArmor)var1.getItem()).damageReduceAmount > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(3)) + (double)((ItemArmor)mc.thePlayer.getEquipmentInSlot(3).getItem()).damageReduceAmount) {
                  return true;
               }
            }

            if (mc.thePlayer.getEquipmentInSlot(4) != null && var1.getUnlocalizedName().contains("helmet")) {
               if (!ASSERTIONS_ENABLED && !(mc.thePlayer.getEquipmentInSlot(4).getItem() instanceof ItemArmor)) {
                  throw new AssertionError();
               }

               if (this.getDoubleForItemStack(var1) + (double)((ItemArmor)var1.getItem()).damageReduceAmount > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(4)) + (double)((ItemArmor)mc.thePlayer.getEquipmentInSlot(4).getItem()).damageReduceAmount) {
                  return true;
               }
            }
         }

         return false;
      } catch (Exception var3) {
         return false;
      }
   }

   public float getBestSwordDamage() {
      float var2 = -1.0F;

      for(int var3 = 9; var3 < 45; ++var3) {
         if (mc.thePlayer.inventoryContainer.getSlot(var3).getHasStack()) {
            ItemStack var4 = mc.thePlayer.inventoryContainer.getSlot(var3).getStack();
            if (var4.getItem() instanceof ItemSword && this.getFloatForItemStack_2(var4) > var2) {
               var2 = this.getFloatForItemStack_2(var4);
            }
         }
      }

      return var2;
   }

   public boolean isItemStack_4(ItemStack var1) {
      if (!ASSERTIONS_ENABLED && !(var1.getItem() instanceof ItemArmor)) {
         throw new AssertionError();
      } else {
         return mc.thePlayer.getEquipmentInSlot(1) == null && var1.getUnlocalizedName().contains("boots") || mc.thePlayer.getEquipmentInSlot(2) == null && var1.getUnlocalizedName().contains("leggings") || mc.thePlayer.getEquipmentInSlot(3) == null && var1.getUnlocalizedName().contains("chestplate") || mc.thePlayer.getEquipmentInSlot(4) == null && var1.getUnlocalizedName().contains("helmet");
      }
   }

   public boolean isItemStack_5(ItemStack var1) {
      if (var1 != null && var1.getItem() instanceof ItemPotion) {
         ItemPotion var3 = (ItemPotion)var1.getItem();
         if (ItemPotion.isSplash(var1.getItemDamage())) {
            for(Object var5 : var3.getEffects(var1)) {
               PotionEffect var6 = (PotionEffect)var5;
               if (var6.getPotionID() == Potion.poison.getId() || var6.getPotionID() == Potion.harm.getId() || var6.getPotionID() == Potion.moveSlowdown.getId() || var6.getPotionID() == Potion.weakness.getId()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public float getFloatForItemStack_2(ItemStack var1) {
      return var1 != null && var1.getItem() instanceof ItemSword ? (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var1) * 1.25F + ((ItemSword)var1.getItem()).getDamageVsEntity() + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var1) * 0.01F : 0.0F;
   }

   public static double lambda$rebuildNormalSlotList$0(GuiChest var0, Integer var1) {
      double var2 = (double)0.0F;
      ItemStack var4 = var0.lowerChestInventory.getStackInSlot(var1);
      if (var4 != null) {
         Item var5 = var4.getItem();
         if (var5 instanceof ItemArmor) {
            ItemArmor var6 = (ItemArmor)var5;
            var2 -= var6.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER ? (double)10.0F : (double)3.0F;
         }

         if (var5 instanceof ItemSword) {
            var2 -= (double)2.0F;
         }

         if (var5 instanceof ItemBow) {
            --var2;
         }
      }

      return var2;
   }
}
