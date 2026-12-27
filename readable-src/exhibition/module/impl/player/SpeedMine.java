package exhibition.module.impl.player;

import client.event.BlockDamageEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class SpeedMine extends Module {
   boolean hasteActive;
   public ModeSetting mineMode = new ModeSetting("Mode", "Haste", new String[]{"Haste", "Progress"});
   public Setting speed = new Setting("SPEED", (double)1.0F, "How fast to set the progress.", 0.1, (double)0.0F, (double)2.0F);

   public SpeedMine(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.speed);
      this.isSetting(new Setting("MODE", this.mineMode, "SpeedMine method."));
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class, BlockDamageEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerTickEvent) {
         if (this.mineMode.getText_2().equals("Haste")) {
            if (mc.thePlayer.getHeldItem() != null) {
               if (!(mc.thePlayer.getHeldItem().getItem() instanceof ItemPickaxe)) {
                  if (this.hasteActive && mc.thePlayer.isPotionActive(Potion.digSpeed)) {
                     mc.thePlayer.removePotionEffect(Potion.digSpeed.getId());
                  }

                  return;
               }

               mc.thePlayer.addPotionEffect(new PotionEffect(Potion.digSpeed.getId(), 100, 1));
               this.hasteActive = true;
            } else if (this.hasteActive && mc.thePlayer.isPotionActive(Potion.digSpeed)) {
               mc.thePlayer.removePotionEffect(Potion.digSpeed.getId());
            }
         }
      } else {
         BlockDamageEvent var3 = (BlockDamageEvent)var1.getEvent();
         IBlockState var4 = mc.theWorld.getBlockState(var3.getBlockPos());
         if (var4.O() != Material.air) {
            var3.setAmount(var3.getAmount() + var4.F(mc.thePlayer, mc.theWorld, var3.getBlockPos()) * ((Number)this.speed.getValue()).floatValue());
         }
      }

   }

   public void onDisable() {
      if (this.hasteActive && mc.thePlayer.isPotionActive(Potion.digSpeed)) {
         mc.thePlayer.removePotionEffect(Potion.digSpeed.getId());
      }

      this.hasteActive = false;
   }
}
