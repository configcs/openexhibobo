package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C09PacketHeldItemChange;

public class AutoPaper extends Module {
   public final Timer timer = new Timer();
   public boolean paperClicked = false;
   public static final String SKYWARS = "SKYWARS";
   public static final long REFILL_DELAY_MS = 2000L;

   public AutoPaper(ModuleInfo var1) {
      super(var1);
   }

   public void onWorldJoin() {
      this.paperClicked = false;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (!this.paperClicked) {
         if (var1 instanceof RenderGuiEvent && HypixelUtil.isOnHypixel() && HypixelUtil.isScoreboardTitleContaining("SKYWARS") && HypixelUtil.isGameStarting()) {
            if (mc.currentScreen instanceof GuiChest) {
               GuiChest var3 = (GuiChest)mc.currentScreen;
               ItemStack var4 = var3.lowerChestInventory.getStackInSlot(7);
               if (var4 != null && var4.getItem() == Items.paper) {
                  if (!this.paperClicked) {
                     Slot var5 = (Slot)var3.inventorySlots.inventorySlots.get(7);
                     var3.handleMouseClick(var5, var5.slotNumber, 0, 0);
                     this.timer.reset();
                     this.paperClicked = true;
                  }

                  mc.thePlayer.closeScreen();
               }
            } else {
               byte var6 = 7;
               if (this.timer.matches(REFILL_DELAY_MS) && mc.thePlayer.inventoryContainer.getSlot(36 + var6).getHasStack()) {
                  Item var7 = mc.thePlayer.inventoryContainer.getSlot(36 + var6).getStack().getItem();
                  if (var7 == Items.blaze_powder) {
                     int var8 = mc.thePlayer.inventory.currentItem;
                     PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var6));
                     if (mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem())) {
                        mc.entityRenderer.itemRenderer.q();
                     }

                     PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var8));
                     this.timer.reset();
                  }
               }
            }
         }

      }
   }
}
