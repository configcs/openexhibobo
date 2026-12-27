package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.event.TickEvent;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.Setting;
import exhibition.Client;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;

public class InventoryWalk extends Module {
   public String carryKey = "CARRY";
   public Setting autocraft = new Setting("AUTOCRAFT", false, "Automatically crafts logs into planks.");
   public Setting chest = new Setting("CHEST", false, "Allow walks in chests.");

   public InventoryWalk(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.autocraft.getText(), this.autocraft);
      this.isSetting(this.chest);
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, TickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         boolean var3 = false;

         for(CategoryButton var5 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
            for(StringSettingField var7 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var5.categoryPanel.arrayList_8)) {
               if (var7.isTyping || var7.isFocused) {
                  var3 = true;
               }
            }
         }

         if (!(mc.currentScreen instanceof GuiChat) && !var3) {
            if (var1 instanceof PlayerTickEvent && (Boolean)this.autocraft.getValue()) {
               boolean var11 = true;

               ItemStack[] var12;
               for(ItemStack var8 : var12 = mc.thePlayer.inventory.mainInventory) {
                  if (var8 == null) {
                     var11 = false;
                     break;
                  }
               }

               if (!var11) {
                  for(int var15 = 9; var15 < 45; ++var15) {
                     if (mc.thePlayer.inventoryContainer.getSlot(var15).getHasStack()) {
                        ItemStack var16 = mc.thePlayer.inventoryContainer.getSlot(var15).getStack();
                        if (var16.getItem() != null && var16.getItem() instanceof ItemBlock) {
                           ItemBlock var9 = (ItemBlock)var16.getItem();
                           if (var9.getBlock() == Blocks.log || var9.getBlock() == Blocks.log2) {
                              PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                              mc.playerController.windowClick(0, var15, 0, 0, mc.thePlayer);
                              byte var10 = 4;
                              mc.playerController.windowClick(0, var10, 0, 0, mc.thePlayer);
                              mc.playerController.windowClick(0, 0, 0, 1, mc.thePlayer);
                              PacketUtil.processPacket_2(new C0DPacketCloseWindow(0));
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
}
