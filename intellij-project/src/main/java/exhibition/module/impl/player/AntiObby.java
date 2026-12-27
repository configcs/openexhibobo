package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.Client;
import exhibition.module.impl.movement.Phase;
import exhibition.module.impl.render.Freecam;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class AntiObby extends Module {
   public AntiObby(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
      if (mc.thePlayer.isAllowEdit() && !Client.getModuleManager().isClass(Phase.class) && !Client.getModuleManager().isClass(Freecam.class)) {
         IBlockState var4 = mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ));
         if (var4.getBlock() instanceof BlockObsidian) {
            double[][] var5 = new double[][]{{(double)0.0F, (double)0.0F}, {-0.35, -0.35}, {-0.35, 0.35}, {0.35, 0.35}, {0.35, -0.35}};

            for(double[] var9 : var5) {
               BlockPos var10 = new BlockPos(mc.thePlayer.posX + var9[0], mc.thePlayer.posY - 0.1, mc.thePlayer.posZ + var9[1]);
               if (var4.getBlock() != Blocks.air && mc.theWorld.getBlockState(var10).getBlock() != Blocks.air && var4.getBlock().h()) {
                  if (var3.isPre()) {
                     var3.computePlayerMotionEvent(89.5F);
                  } else {
                     mc.playerController.onPlayerDamageBlock(var10, EnumFacing.UP);
                  }
                  break;
               }
            }
         }

      }
   }
}
