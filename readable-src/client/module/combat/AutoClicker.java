package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.UpdateEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ItemUtil;
import client.util.KeyboardUtil;
import client.util.RandomUtil;
import client.util.Setting;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.world.WorldSettings$GameType;

public class AutoClicker extends Module {
   public Setting mincps = new Setting("MINCPS", 8, "Minimum clicks per second.", (double)1.0F, (double)1.0F, (double)20.0F);
   public Setting maxcps = new Setting("MAXCPS", 12, "Maximum clicks per second.", (double)1.0F, (double)1.0F, (double)20.0F);
   public Setting blockhit = new Setting("BLOCKHIT", false, "auto block sword.");
   public Setting blockhitTick = new Setting("BLOCKHIT-TICK", 1.5F, "auto block delay ticks.", (double)0.5F, (double)1.0F, (double)20.0F);
   public Setting weaponsOnly = new Setting("WEAPONS-ONLY", false, "Only when holding swords.");
   public Setting allowTools = new Setting("ALLOW-TOOLS", false, "Allow Autoclick when holding tools.");
   public Setting breakBlocks = new Setting("BREAK-BLOCKS", false, "Stop when is breaking blocks.");
   public boolean leftClickActive = false;
   public long leftClickTimer = 0L;
   public boolean rightClickActive = false;
   public long rightClickTimer = 0L;

   public AutoClicker(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.mincps, this.maxcps, this.blockhit, this.blockhitTick, this.weaponsOnly, this.allowTools, this.breakBlocks});
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class, UpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (((Number)this.mincps.getValue()).intValue() > ((Number)this.maxcps.getValue()).intValue()) {
         this.maxcps.setValue((Number)this.mincps.getValue());
      }

      if (((Number)this.mincps.getValue()).intValue() > ((Number)this.maxcps.getValue()).intValue()) {
         this.mincps.setValue((Number)this.maxcps.getValue());
      }

      int var10001 = ((Number)this.mincps.getValue()).intValue();
      this.setText(var10001 + "-" + ((Number)this.maxcps.getValue()).intValue());
      if (mc.thePlayer != null || mc.theWorld != null) {
         if (var1 instanceof MotionUpdateEvent) {
            MotionUpdateEvent var3 = (MotionUpdateEvent)var1;
            if (var3.isPre()) {
               if (this.leftClickTimer > 0L) {
                  this.leftClickTimer -= 50L;
               }

               if (this.rightClickTimer > 0L) {
                  this.rightClickTimer -= 50L;
               }

               if (mc.currentScreen != null) {
                  this.leftClickActive = false;
                  this.rightClickActive = false;
               } else {
                  if (this.leftClickActive) {
                     this.leftClickActive = false;
                     KeyboardUtil.updateKeyState(mc.gameSettings.keyBindAttack.getKeyCode());
                  }

                  if (this.rightClickActive) {
                     this.rightClickActive = false;
                     KeyboardUtil.updateKeyState(mc.gameSettings.keyBindUseItem.getKeyCode());
                  }

                  if (this.isEnabled() && this.canAutoClick() && mc.gameSettings.keyBindAttack.isKeyDown()) {
                     if (!mc.thePlayer.isUsingItem()) {
                        while(this.leftClickTimer <= 0L) {
                           this.leftClickActive = true;
                           this.leftClickTimer += this.computeLeftClickDelay();
                           KeyboardUtil.setKeyState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
                           KeyboardUtil.pressKey(mc.gameSettings.keyBindAttack.getKeyCode());
                        }
                     }

                     if ((Boolean)this.blockhit.getValue() && this.rightClickTimer <= 0L && mc.gameSettings.keyBindUseItem.isKeyDown() && ItemUtil.isHoldingSword()) {
                        this.rightClickActive = true;
                        KeyboardUtil.setKeyState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
                        if (!mc.thePlayer.isUsingItem()) {
                           this.rightClickTimer += this.computeRightClickDelay();
                           KeyboardUtil.pressKey(mc.gameSettings.keyBindUseItem.getKeyCode());
                        }
                     }
                  }
               }
            }
         }

         if (var1 instanceof UpdateEvent && !var1.isCancelled() && !this.leftClickActive) {
            this.leftClickTimer += this.computeLeftClickDelay();
         }

      }
   }

   public void onEnable() {
      this.leftClickTimer = 0L;
      this.rightClickTimer = 0L;
   }

   public long computeLeftClickDelay() {
      return 1000L / RandomUtil.randomLong((long)((Number)this.mincps.getValue()).intValue(), (long)((Number)this.maxcps.getValue()).intValue());
   }

   public long computeRightClickDelay() {
      return (long)(50.0F * ((Number)this.blockhitTick.getValue()).floatValue());
   }

   public boolean isLookingAtBlock() {
      return mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK;
   }

   public boolean canAutoClick() {
      if (!(Boolean)this.weaponsOnly.getValue() || ItemUtil.isHoldingWeapon() || (Boolean)this.allowTools.getValue() && ItemUtil.isHoldingTool()) {
         if ((Boolean)this.breakBlocks.getValue() && this.isLookingAtBlock()) {
            WorldSettings$GameType var1 = mc.playerController.getCurrentGameType();
            return var1 != WorldSettings$GameType.SURVIVAL && var1 != WorldSettings$GameType.CREATIVE;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }
}
