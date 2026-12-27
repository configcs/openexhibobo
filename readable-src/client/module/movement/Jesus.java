package client.module.movement;

import client.event.BlockCollisionEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.CombatUtil;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0BPacketEntityAction$Action;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;

public class Jesus extends Module {
   int sprintStopState;

   public Jesus(ModuleInfo var1) {
      super(var1);
   }

   public void onEnable() {
      super.onEnable();
      this.sprintStopState = 0;
   }

   public void onDisable() {
      super.onDisable();
      this.sprintStopState = 0;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, PacketEvent.class, BlockCollisionEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var2 = (PlayerMotionEvent)var1.getEvent();
            if (var2.isPre() && CombatUtil.isStandingInLiquid() && !CombatUtil.isFeetInLiquid() && !mc.thePlayer.isSneaking() && !mc.gameSettings.keyBindJump.L()) {
               if (this.sprintStopState == 0 && CombatUtil.isStandingInLiquid() && CombatUtil.isMoving() && mc.thePlayer.isSprinting()) {
                  PacketUtil.processPacket_2(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction$Action.STOP_SPRINTING));
                  mc.thePlayer.setSprinting(false);
                  this.sprintStopState = 1;
               }

               if (mc.thePlayer.fallDistance == 0.0F) {
                  var2.computePlayerMotionEvent(var2.getVal() + (mc.thePlayer.ticksExisted % 2 == 0 ? 9.7687094449782E-13 : -9.7687094449782E-13));
               }
            }

            if (mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - (double)1.0F, mc.thePlayer.posZ)).getBlock() == Blocks.lava) {
               var2.computePlayerMotionEvent_3(mc.thePlayer.ticksExisted % 2 != 0);
            }

            if (!this.canWalkOnWater() && CombatUtil.isFeetInLiquid()) {
               mc.thePlayer.fallDistance = 0.0F;
               mc.thePlayer.motionY = mc.thePlayer.isSneaking() ? -0.13 : 0.10009909384578543;
            }

            if (this.sprintStopState == 1 && !CombatUtil.isStandingInLiquid() && !CombatUtil.isFeetInLiquid()) {
               this.sprintStopState = 0;
            }

            if (CombatUtil.isStandingInLiquid() && mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.1, mc.thePlayer.posZ)).getBlock() == Blocks.lava && !CombatUtil.isMoving()) {
               var2.setCancelled(true);
            }
         }

         if (var1 instanceof BlockCollisionEvent) {
            BlockCollisionEvent var3 = (BlockCollisionEvent)var1.getEvent();
            if ((double)var3.getBlockPos().getY() + 0.9 < mc.thePlayer.boundingBox.minY) {
               var3.setBoundingBox(new AxisAlignedBB((double)var3.getBlockPos().getX(), (double)var3.getBlockPos().getY(), (double)var3.getBlockPos().getZ(), (double)(var3.getBlockPos().getX() + 1), (double)(var3.getBlockPos().getY() + 1), (double)(var3.getBlockPos().getZ() + 1)));
               var3.setCancelled(this.canWalkOnWater());
            }
         }

      }
   }

   public boolean canWalkOnWater() {
      return !mc.thePlayer.isSneaking() && mc.thePlayer.fallDistance < 4.0F && !CombatUtil.isFeetInLiquid();
   }
}
