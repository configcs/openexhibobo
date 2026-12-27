package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import org.lwjgl.input.Keyboard;

public class AutoToolModule extends Module {
   public Setting delay = new Setting("DELAY", 0, "Switch delay.", (double)1.0F, (double)0.0F, (double)5.0F);
   public Setting switchBack = new Setting("SWITCH-BACK", true, "Switch back the original slot when finish");
   public Setting sneakOnly = new Setting("SNEAK-ONLY", true, "Only Switch when is sneaking");
   public int currentToolSlot = -1;
   public int previousSlot = -1;
   public int heldTicks = 0;

   public AutoToolModule(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.delay, this.switchBack, this.sneakOnly});
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var3 = (GameTickEvent)var1;
            if (var3.isPreTick()) {
               if (this.currentToolSlot != -1 && this.currentToolSlot != mc.thePlayer.inventory.currentItem) {
                  this.currentToolSlot = -1;
                  this.previousSlot = -1;
               }

               if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.thePlayer.isUsingItem()) {
                  if (this.heldTicks >= ((Number)this.delay.getValue()).intValue() && (!(Boolean)this.sneakOnly.getValue() || Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode()))) {
                     int var4 = findBestToolSlot(mc.thePlayer.inventory.currentItem, mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock());
                     if (mc.thePlayer.inventory.currentItem != var4) {
                        if (this.previousSlot == -1) {
                           this.previousSlot = mc.thePlayer.inventory.currentItem;
                        }

                        mc.thePlayer.inventory.currentItem = this.currentToolSlot = var4;
                     }
                  }

                  ++this.heldTicks;
               } else {
                  if ((Boolean)this.switchBack.getValue() && this.previousSlot != -1) {
                     mc.thePlayer.inventory.currentItem = this.previousSlot;
                  }

                  this.currentToolSlot = -1;
                  this.previousSlot = -1;
                  this.heldTicks = 0;
               }
            }
         }

      }
   }

   public static int findBestToolSlot(int var0, Block var1) {
      ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var0);
      int var4 = var0;
      float var5 = var3 != null ? var3.getStrVsBlock(var1) : 1.0F;

      for(int var6 = 0; var6 < 9; ++var6) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (var7 != null) {
            float var8 = var7.getStrVsBlock(var1);
            if (var8 > var5) {
               var4 = var6;
               var5 = var8;
            }
         }
      }

      return var4;
   }

   public void onDisable() {
      this.currentToolSlot = -1;
      this.previousSlot = -1;
      this.heldTicks = 0;
   }
}
