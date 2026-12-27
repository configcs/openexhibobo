package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import org.lwjgl.input.Mouse;

public class MiddleClick extends Module {
   public boolean isClickReady = true;
   public boolean needsSlotRestore = false;

   public MiddleClick(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick()) {
               if (this.needsSlotRestore) {
                  if (this.findEnderPearlSlot() != mc.thePlayer.inventory.currentItem) {
                     PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
                  }

                  this.needsSlotRestore = false;
                  return;
               }

               if (Mouse.isButtonDown(2)) {
                  if (this.isClickReady) {
                     if ((mc.objectMouseOver.entityHit == null || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) && this.findEnderPearlSlot() != -1) {
                        this.sendSlotChange(this.findEnderPearlSlot());
                        PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getStackInSlot(this.findEnderPearlSlot())));
                        this.needsSlotRestore = true;
                     }

                     this.isClickReady = false;
                  }
               } else {
                  this.isClickReady = true;
               }
            }
         }

      }
   }

   public void onEnable() {
      if (this.needsSlotRestore) {
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
      }

      this.needsSlotRestore = false;
   }

   public void onDisable() {
      if (this.needsSlotRestore) {
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
      }

      this.needsSlotRestore = false;
   }

   public void sendSlotChange(int var1) {
      if (mc.thePlayer.inventory.currentItem != var1) {
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(var1));
      }

   }

   public int findEnderPearlSlot() {
      return mc.thePlayer.R(Items.ender_pearl);
   }
}
