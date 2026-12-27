package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;

public class Criticals extends Module {
   public String modeSettingKey = "MODE";
   public String alwaysCritSettingKey = "ALWAYS-CRIT";

   public Criticals(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.modeSettingKey, new Setting(this.modeSettingKey, new ModeSetting("Mode", "Packet", new String[]{"Packet", "Packet2", "PacketOld", "Ground", "GroundOld"}), "Critical attack method."));
      this.settingMap.put(this.alwaysCritSettingKey, new Setting(this.alwaysCritSettingKey, false, "Only attacks when a crit attack is possible. (Killaura Only)"));
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            this.setText(((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2());
         }

         if (!((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("Packet")) {
            if (var1 instanceof PacketEvent) {
               PacketEvent var2 = (PacketEvent)var1.getEvent();
               Packet var3 = var2.getPacket();
               if (var3 instanceof C02PacketUseEntity) {
                  C02PacketUseEntity var4 = (C02PacketUseEntity)var3;
                  if (var4.getAction() == C02PacketUseEntity$Action.ATTACK && mc.thePlayer.isCollidedVertically && KillAura.allowCriticals) {
                     if (Client.getModuleManager().isClass(LongJump.class) || Client.getModuleManager().isClass(Speed.class) || Client.getModuleManager().isClass(Fly.class)) {
                        return;
                     }

                     if (((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("Packet")) {
                        sendCritPackets();
                     }
                  }
               }
            }

         }
      }
   }

   public boolean isPacketMode() {
      return ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().startsWith("Packet") && !this.isPacketOldMode();
   }

   public boolean isPacket2Mode() {
      return ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("Packet2");
   }

   public boolean isPacketOldMode() {
      return ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("PacketOld");
   }

   public boolean isGroundMode() {
      return ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("Ground");
   }

   public boolean isGroundOldMode() {
      return ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2().equals("GroundOld");
   }

   public static void sendCritPackets() {
      if (mc.getCurrentServerData() == null) {
         for(double var4 : new double[]{0.0625101, (double)0.0F, 1.01E-5, (double)0.0F}) {
            PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var4, mc.thePlayer.posZ, false));
         }

      }
   }
}
