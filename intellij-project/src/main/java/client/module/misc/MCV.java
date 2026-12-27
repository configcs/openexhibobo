package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MouseButtonEvent;
import client.management.FriendManager;
import client.management.TargetManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

public class MCV extends Module {
   public MCV(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {MouseButtonEvent.class}
   )
   public void onEvent(Event var1) {
      MouseButtonEvent var3 = (MouseButtonEvent)var1;
      if (var3.getButton() == 2 && Mouse.getEventButtonState()) {
         boolean var4 = mc.thePlayer.isSneaking();
         if (mc.objectMouseOver.entityHit instanceof EntityPlayer) {
            EntityPlayer var5 = (EntityPlayer)mc.objectMouseOver.entityHit;
            if (var4) {
               if (TargetManager.isEntityPlayer(var5)) {
                  TargetManager.processEntityPlayer_2(var5);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var5.getName() + "§7 is no longer prioritized.");
               } else {
                  TargetManager.processEntityPlayer(var5);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var5.getName() + "§7 has been §cprioritized.");
               }
            } else if (FriendManager.isFriend(var5.getName())) {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 §b" + var5.getName() + "§7 has been §cunfriended.");
               FriendManager.removeFriend(var5.getName());
            } else {
               ChatUtil.sendChatMessage(".view " + var5.getName());
            }
         } else {
            double var22 = (double)150.0F;
            EntityPlayer var7 = null;
            Vec3 var8 = mc.getRenderViewEntity().getPositionEyes(mc.timer.renderPartialTicks);
            Vec3 var9 = mc.getRenderViewEntity().getLook(mc.timer.renderPartialTicks);
            Vec3 var10 = var8.addVector(var9.xCoord * var22, var9.yCoord * var22, var9.zCoord * var22);
            float var11 = 1.0F;
            List var12 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var9.xCoord * var22, var9.yCoord * var22, var9.zCoord * var22).p((double)1.0F, (double)1.0F, (double)1.0F));
            double var13 = var22;

            for(Entity var16 : client.util.DecompilerRuntime.<Entity>asIterable(var12)) {
               if (var16.canBeCollidedWith() && var16 instanceof EntityPlayer) {
                  float var17 = var16.getCollisionBorderSize();
                  AxisAlignedBB var18 = var16.getEntityBoundingBox().p((double)var17, (double)var17, (double)var17);
                  MovingObjectPosition var19 = var18.calculateIntercept(var8, var10);
                  if (var18.g(var8)) {
                     if ((double)0.0F < var13 || var13 == (double)0.0F) {
                        var7 = (EntityPlayer)var16;
                        var13 = (double)0.0F;
                     }
                  } else if (var19 != null) {
                     double var20 = var8.distanceTo(var19.hitVec);
                     if (var20 < var13 || var13 == (double)0.0F) {
                        if (var16 == mc.getRenderViewEntity().ridingEntity) {
                           if (var13 == (double)0.0F) {
                              var7 = (EntityPlayer)var16;
                           }
                        } else {
                           var7 = (EntityPlayer)var16;
                           var13 = var20;
                        }
                     }
                  }
               }
            }

            if (var7 != null && var13 < var22) {
               ChatUtil.sendChatMessage(".view " + var7.getName());
            }
         }
      }

   }
}
