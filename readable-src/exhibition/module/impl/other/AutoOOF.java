package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.management.NotificationType;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.WaterHop;
import client.util.ChatUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AntiVelocity;
import exhibition.module.impl.movement.Fly;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import exhibition.util.HypixelUtil;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;

public class AutoOOF extends Module {
   public final exhibition.util.Timer timer = new exhibition.util.Timer();
   public final Setting panicOnly = new Setting("PANIC-ONLY", false, "Disables modules only.");
   public static final long COOLDOWN_MS = 5000L;

   public AutoOOF(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.panicOnly);
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1.getEvent();
            Packet var4 = var3.getPacket();
            if (var4 instanceof S02PacketChat) {
               if (!HypixelUtil.isScoreboardTitleContaining("HYPIXEL PIT")) {
                  return;
               }

               double var5 = mc.thePlayer.posX;
               double var7 = mc.thePlayer.posY;
               double var9 = mc.thePlayer.posZ;
               if (var7 > Client.INSTANCE.pitSpawnY && var5 < (double)30.0F && var5 > (double)-30.0F && var9 < (double)30.0F && var9 > (double)-30.0F) {
                  return;
               }

               S02PacketChat var11 = (S02PacketChat)var4;
               String var12 = var11.getChatComponent().getUnformattedText();
               if (var12.contains("A player has been removed")) {
                  NotificationManager.getInstance().postNotification("Staff Ban Detected", "Disabled some modules and /oof'd", COOLDOWN_MS, NotificationType.notificationType_2);
                  boolean var13 = HypixelUtil.isScoreboardLineContaining("Status: Idling") || HypixelUtil.isScoreboardLineContaining("Status: Bountied");
                  if (!var13 && !(Boolean)this.panicOnly.getValue()) {
                     ChatUtil.sendChatPacket("/oof");
                  }

                  if (var13) {
                     ChatUtil.sendChatPacket("/spawn");
                  }

                  Class[] var14 = new Class[]{KillAura.class, AntiVelocity.class, Speed.class, Fly.class, LongJump.class, client.module.player.BedFucker.class, WaterHop.class};

                  for(Class var18 : var14) {
                     Module var19 = (Module)Client.getModuleManager().getObjectForClass(var18);
                     if (var19.isEnabled()) {
                        ((Module)Client.getModuleManager().getObjectForClass(var18)).toggle();
                     }
                  }
               }
            }
         }

      }
   }
}
