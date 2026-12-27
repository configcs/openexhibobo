package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MovementInputEvent;
import client.event.PlayerMotionEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class FastWeb extends Module {
   public ModeSetting modeSetting = new ModeSetting("Mode", "None", new String[]{"None", "OldIntave", "OldGrim"});
   public Setting forwardSpeed = new Setting("Forward Speed", 0.2, "Fov Check", 0.1, 0.1, (double)1.0F);
   public Setting forwardSpeed_2 = new Setting("Forward Speed", 0.2, "Fov Check", 0.1, 0.1, (double)1.0F);
   public static boolean bypassWebSlowdown = false;
   public int unusedIntA = 0;
   public int unusedIntB = 0;

   public FastWeb(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("MODE", this.modeSetting, "Select your FastWeb mode"));
      this.registerSettings(new Setting[]{this.forwardSpeed, this.forwardSpeed_2});
   }

   public Category getCategory() {
      return Category.category_8;
   }

   public void onEnable() {
      bypassWebSlowdown = false;
   }

   public void onDisable() {
      bypassWebSlowdown = false;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, MovementInputEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null) {
         switch (this.modeSetting.getText_2()) {
            case "None":
               bypassWebSlowdown = true;
               break;
            case "OldIntave":
               if (!mc.thePlayer.isInWeb) {
                  return;
               }

               if (mc.thePlayer.moveStrafing == 0.0F && mc.gameSettings.keyBindForward.isKeyDown() && mc.thePlayer.isCollidedVertically) {
                  mc.thePlayer.jumpMovementFactor = ((Number)this.forwardSpeed.getValue()).floatValue();
               } else {
                  mc.thePlayer.jumpMovementFactor = ((Number)this.forwardSpeed_2.getValue()).floatValue();
                  mc.thePlayer.onGround = true;
               }
               break;
            case "OldGrim":
               if (var1 instanceof PlayerMotionEvent && ((PlayerMotionEvent)var1).isPre() && mc.thePlayer.ticksExisted > 50) {
                  bypassWebSlowdown = false;

                  for(int var5 = -1; var5 <= 1; ++var5) {
                     for(int var6 = -1; var6 <= 2; ++var6) {
                        for(int var7 = -1; var7 <= 1; ++var7) {
                           BlockPos var8 = new BlockPos(mc.thePlayer.posX + (double)var5, mc.thePlayer.posY + (double)var6, mc.thePlayer.posZ + (double)var7);
                           if (mc.theWorld.getBlockState(var8).getBlock() == Blocks.web) {
                              bypassWebSlowdown = true;
                              mc.getNetHandler().getNetworkManager().P(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.ABORT_DESTROY_BLOCK, var8, EnumFacing.UP));
                              mc.getNetHandler().getNetworkManager().P(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.STOP_DESTROY_BLOCK, var8, EnumFacing.UP));
                           }
                        }
                     }
                  }
               }
         }

      }
   }
}
