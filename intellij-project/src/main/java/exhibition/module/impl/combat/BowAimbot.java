package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.RotationUtil;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;

public class BowAimbot extends Module {
   public BowAimbot(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var2 = (PlayerMotionEvent)var1;
            if (var2.isPre() && mc.thePlayer.isUsingItem() && mc.thePlayer.inventory.getCurrentItem().getItem() instanceof ItemBow) {
               EntityLivingBase var3 = this.getEntityLivingBase();
               if (var3 != mc.thePlayer && var3 != null) {
                  float[] var4 = RotationUtil.getAmountArrayForEntity(var3);
                  var2.computePlayerMotionEvent_2(var4[0]);
                  var2.computePlayerMotionEvent(var4[1]);
               }
            }
         }

      }
   }

   public EntityLivingBase getEntityLivingBase() {
      ArrayList var2 = new ArrayList();
      Iterator var3 = mc.theWorld.getLoadedEntityList().iterator();
      if (var3.hasNext()) {
         Object var4 = var3.next();
         if (var4 instanceof EntityLivingBase) {
            EntityLivingBase var5 = (EntityLivingBase)var4;
            if (var5 instanceof EntityPlayer && mc.thePlayer.canEntityBeSeen(var5) && !FriendManager.isFriend(var5.getName()) && var5.isEntityAlive()) {
               var2.add(var5);
            }
         }
      }

      if (var2.isEmpty()) {
         return null;
      } else {
         EntityLivingBase var6 = (EntityLivingBase)var2.get(0);
         return var6;
      }
   }
}
