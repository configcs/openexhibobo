package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class MovementDelayDebug extends Module {
   public int lastHurtTick = -1;
   public static final String MESSAGE_PREFIX = "Delay between movement ";

   public MovementDelayDebug(ModuleInfo var1) {
      super(var1);
   }

   public void onEnable() {
      this.lastHurtTick = -1;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      Iterator var3 = mc.theWorld.getLoadedEntityList().iterator();
      if (var3.hasNext()) {
         Entity var4 = (Entity)var3.next();
         if (var4 instanceof EntityPlayer) {
            EntityPlayer var5 = (EntityPlayer)var4;
            if (var5.hurtTime == 9) {
               this.lastHurtTick = var5.ticksExisted;
               return;
            }

            if (this.lastHurtTick != -1 && var5.ticksExisted - this.lastHurtTick > 5 && var5.getDistance(var5.lastTickPosX, var5.lastTickPosY, var5.lastTickPosZ) > (double)1.0F) {
               int var10000 = var5.ticksExisted - this.lastHurtTick;
               double var6 = var5.getDistance(var5.lastTickPosX, var5.lastTickPosY, var5.lastTickPosZ);
               int var8 = var10000;
               ChatUtil.logMessage("Delay between movement " + var8 + " " + var6);
               this.lastHurtTick = var5.ticksExisted;
            }
         }
      }

   }
}
