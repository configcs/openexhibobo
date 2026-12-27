package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ModeSetting;
import client.util.ProtocolVersionUtil;
import client.util.Setting;
import exhibition.util.HypixelUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class FastUse extends Module {
   public boolean fastUseActive = false;
   public String modeKey = "MODE";
   public String bowKey = "BOW";
   public String ticksKey = "TICKS";

   public FastUse(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.modeKey, new Setting(this.modeKey, new ModeSetting("Use Mode", "Packet", new String[]{"Vanilla", "Packet", "Timer"}), "Fast Use method."));
      this.settingMap.put(this.bowKey, new Setting(this.bowKey, false, "Fast Use with Bows."));
      this.settingMap.put(this.ticksKey, new Setting(this.ticksKey, 12, "Ticks reached to Fast Use.", (double)1.0F, (double)1.0F, (double)20.0F));
   }

   public void onEnable() {
      super.onEnable();
      mc.timer.timerSpeed = 1.0F;
   }

   public void onDisable() {
      mc.timer.timerSpeed = 1.0F;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         if (var3.isPre()) {
            String var4 = ((ModeSetting)((Setting)this.settingMap.get(this.modeKey)).getValue()).getText_2();
            this.setText(var4);
            switch (var4) {
               case "Vanilla":
                  if (mc.thePlayer.isEating()) {
                     for(int var8 = 0; var8 < 30; ++var8) {
                        mc.getNetHandler().addToSendQueue(new C03PacketPlayer(mc.thePlayer.onGround));
                     }
                  }
                  break;
               case "Timer":
                  if (mc.thePlayer.getItemInUseDuration() > 13 && this.isItem(mc.thePlayer.getItemInUse().getItem())) {
                     mc.timer.timerSpeed = 1.3F;
                  } else if (mc.timer.timerSpeed == 1.3F) {
                     mc.timer.timerSpeed = 1.0F;
                  }
                  break;
               case "Packet":
                  if (mc.thePlayer.getItemInUseDuration() >= ((Number)((Setting)this.settingMap.get(this.ticksKey)).getValue()).intValue() && this.isItem(mc.thePlayer.getItemInUse().getItem())) {
                     if (ProtocolVersionUtil.isProtocolAbove47() && HypixelUtil.isOnHypixel()) {
                        PacketUtil.processPacket(new C09PacketHeldItemChange((mc.thePlayer.inventory.currentItem + 1) % 9));
                        PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
                        PacketUtil.processPacket(new C03PacketPlayer(var3.isOnGround()));
                        PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                        mc.thePlayer.stopUsingItem();
                     } else {
                        if (HypixelUtil.isOnHypixel()) {
                           return;
                        }

                        if (mc.thePlayer.ticksExisted % 2 == 0) {
                           for(int var7 = 0; var7 < 8; ++var7) {
                              PacketUtil.processPacket(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 1.0E-9, mc.thePlayer.posZ, false));
                           }
                        }
                     }
                  }
            }
         }
      }

   }

   public boolean isItem(Item var1) {
      return !(var1 instanceof ItemSword) && (!(var1 instanceof ItemBow) || (Boolean)((Setting)this.settingMap.get(this.bowKey)).getValue() && !ProtocolVersionUtil.isProtocolAbove47());
   }
}
