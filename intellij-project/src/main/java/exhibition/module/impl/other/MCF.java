package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MouseButtonEvent;
import client.management.FriendManager;
import client.management.TargetManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import exhibition.gui.screen.GuiView;
import exhibition.util.HypixelUtil;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;

public class MCF extends Module {
   public MCF(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {MouseButtonEvent.class}
   )
   public void onEvent(Event var1) {
      MouseButtonEvent var3 = (MouseButtonEvent)var1;
      if (HypixelUtil.isScoreboardTitleContaining("PIT") && (var3.getButton() == 0 || var3.getButton() == 1) && Mouse.getEventButtonState() && mc.thePlayer.isSneaking()) {
         boolean var4 = var3.getButton() == 1;
         if (mc.objectMouseOver.entityHit instanceof EntityPlayer && !var4) {
            EntityPlayer var23 = (EntityPlayer)mc.objectMouseOver.entityHit;
            mc.displayGuiScreen(new GuiView(var23));
         } else {
            double var5 = (double)150.0F;
            EntityPlayer var7 = null;
            Vec3 var8 = mc.getRenderViewEntity().getPositionEyes(mc.timer.renderPartialTicks);
            Vec3 var9 = mc.getRenderViewEntity().getLook(mc.timer.renderPartialTicks);
            Vec3 var10 = var8.addVector(var9.xCoord * var5, var9.yCoord * var5, var9.zCoord * var5);
            float var11 = 1.0F;
            List var12 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var9.xCoord * var5, var9.yCoord * var5, var9.zCoord * var5).p((double)1.0F, (double)1.0F, (double)1.0F));
            double var13 = var5;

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

            if (var7 != null && var13 < var5) {
               if (var4) {
                  ChatUtil.sendChatMessage("/view " + var7.getName());
               } else {
                  mc.displayGuiScreen(new GuiView(var7));
               }
            }
         }
      }

      if (var3.getButton() == 2 && Mouse.getEventButtonState()) {
         boolean var22 = mc.thePlayer.isSneaking();
         if (mc.objectMouseOver.entityHit instanceof EntityPlayer) {
            EntityPlayer var24 = (EntityPlayer)mc.objectMouseOver.entityHit;
            if (var22) {
               if (TargetManager.isEntityPlayer(var24)) {
                  TargetManager.processEntityPlayer_2(var24);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var24.getName() + "§7 is no longer prioritized.");
               } else {
                  TargetManager.processEntityPlayer(var24);
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var24.getName() + "§7 has been §cprioritized.");
               }
            } else if (FriendManager.isFriend(var24.getName())) {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 §b" + var24.getName() + "§7 has been §cunfriended.");
               FriendManager.removeFriend(var24.getName());
            } else {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 §b" + var24.getName() + "§7 has been §afriended.");
               FriendManager.addFriend(var24.getName(), var24.getName());
            }
         } else {
            double var25 = (double)150.0F;
            EntityPlayer var26 = null;
            Vec3 var27 = mc.getRenderViewEntity().getPositionEyes(mc.timer.renderPartialTicks);
            Vec3 var28 = mc.getRenderViewEntity().getLook(mc.timer.renderPartialTicks);
            Vec3 var29 = var27.addVector(var28.xCoord * var25, var28.yCoord * var25, var28.zCoord * var25);
            float var30 = 1.0F;
            List var31 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var28.xCoord * var25, var28.yCoord * var25, var28.zCoord * var25).p((double)1.0F, (double)1.0F, (double)1.0F));
            double var32 = var25;

            for(Entity var34 : client.util.DecompilerRuntime.<Entity>asIterable(var31)) {
               if (var34.canBeCollidedWith() && var34 instanceof EntityPlayer) {
                  float var35 = var34.getCollisionBorderSize();
                  AxisAlignedBB var36 = var34.getEntityBoundingBox().p((double)var35, (double)var35, (double)var35);
                  MovingObjectPosition var37 = var36.calculateIntercept(var27, var29);
                  if (var36.g(var27)) {
                     if ((double)0.0F < var32 || var32 == (double)0.0F) {
                        var26 = (EntityPlayer)var34;
                        var32 = (double)0.0F;
                     }
                  } else if (var37 != null) {
                     double var38 = var27.distanceTo(var37.hitVec);
                     if (var38 < var32 || var32 == (double)0.0F) {
                        if (var34 == mc.getRenderViewEntity().ridingEntity) {
                           if (var32 == (double)0.0F) {
                              var26 = (EntityPlayer)var34;
                           }
                        } else {
                           var26 = (EntityPlayer)var34;
                           var32 = var38;
                        }
                     }
                  }
               }
            }

            if (var26 != null && var32 < var25) {
               if (var22) {
                  if (TargetManager.isEntityPlayer(var26)) {
                     TargetManager.processEntityPlayer_2(var26);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var26.getName() + "§7 is no longer prioritized.");
                  } else {
                     TargetManager.processEntityPlayer(var26);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §c" + var26.getName() + "§7 has been §cprioritized.");
                  }
               } else if (FriendManager.isFriend(var26.getName())) {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §b" + var26.getName() + "§7 has been §cunfriended.");
                  FriendManager.removeFriend(var26.getName());
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §b" + var26.getName() + "§7 has been §afriended.");
                  FriendManager.addFriend(var26.getName(), var26.getName());
               }
            }
         }
      }

   }
}
