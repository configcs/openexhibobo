package exhibition.module.impl.movement;

import client.event.BooleanEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.MoveEvent;
import client.event.PacketEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.render.Freecam;
import exhibition.util.Timer;
import net.minecraft.block.BlockAir;
import net.minecraft.init.Blocks;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.BlockPos;

public class AntiFall extends Module {
   public Timer timer = new Timer();
   public boolean caught;
   public String voidKey = "VOID";
   public String distKey = "DIST";

   public AntiFall(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.voidKey, new Setting(this.voidKey, true, "Only catch when falling into void."));
      this.settingMap.put(this.distKey, new Setting(this.distKey, 2, "The fall distance needed to catch.", 0.1, (double)2.0F, (double)10.0F));
   }

   public boolean isCaught() {
      return this.isEnabled() && !this.timer.matches(600L);
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {MoveEvent.class, PacketEvent.class, BooleanEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (!mc.thePlayer.capabilities.allowFlying) {
            if (var1 instanceof MoveEvent) {
               MoveEvent var2 = (MoveEvent)var1.getEvent();
               if (this.hasGroundBelow() && !this.caught && ((client.module.movement.Fly)Client.getModuleManager().getObjectForClass(client.module.movement.Fly.class)).isEnabled() || mc.thePlayer.capabilities.isFlying) {
                  return;
               }

               if (mc.thePlayer.isCollidedVertically) {
                  this.caught = false;
                  return;
               }

               double var3 = ((Number)((Setting)this.settingMap.get(this.distKey)).getValue()).doubleValue();
               if ((double)mc.thePlayer.fallDistance >= var3 && !Client.getModuleManager().isClass(Fly.class) && !Client.getModuleManager().isClass(LongJump.class) && !Client.getModuleManager().isClass(Freecam.class) && mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - (double)0.5F, mc.thePlayer.posZ)).getBlock() == Blocks.air && !this.hasGroundBelow()) {
                  var2.computeMoveEvent(mc.thePlayer.motionX = (double)0.0F);
                  var2.computeMoveEvent_2(mc.thePlayer.motionY = (double)0.0F);
                  var2.computeMoveEvent_3(mc.thePlayer.motionZ = (double)0.0F);
                  this.caught = true;
                  this.timer.reset();
               }
            }

            if (var1 instanceof PacketEvent) {
               PacketEvent var5 = (PacketEvent)var1;
               Packet var7 = var5.getPacket();
               if (this.caught && var7 instanceof C03PacketPlayer) {
                  var5.setPacket(new C03PacketPlayer(false));
                  this.timer.reset();
               }

               if (var7 instanceof S08PacketPlayerPosLook) {
                  if (mc.thePlayer.fallDistance > 0.0F) {
                     mc.thePlayer.fallDistance = 0.0F;
                  }

                  mc.thePlayer.motionX = mc.thePlayer.motionZ = (double)0.0F;
                  this.caught = false;
               }
            }

            if (var1 instanceof BooleanEvent) {
               BooleanEvent var6 = (BooleanEvent)var1;
               if (this.isEnabled() && !this.timer.matches(600L)) {
                  var6.setValue(true);
               }
            }

         }
      }
   }

   public boolean hasGroundBelow() {
      if (!(Boolean)((Setting)this.settingMap.get(this.voidKey)).getValue()) {
         return false;
      } else {
         for(int var2 = (int)mc.thePlayer.posY; var2 >= 0; --var2) {
            double[][] var3 = new double[][]{{(double)0.0F, (double)0.0F}, {-0.35, -0.35}, {-0.35, 0.35}, {0.35, 0.35}, {0.35, -0.35}};

            for(double[] var7 : var3) {
               double var8 = var7[0];
               double var10 = var7[1];
               double var12 = var8 + mc.thePlayer.posX;
               double var14 = (double)var2;
               double var16 = var10 + mc.thePlayer.posZ;
               BlockPos var18 = new BlockPos(var12, var14, var16);
               if (!(mc.theWorld.getBlockState(var18).getBlock() instanceof BlockAir)) {
                  return true;
               }
            }
         }

         return false;
      }
   }
}
