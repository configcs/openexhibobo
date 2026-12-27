package exhibition.module.impl.movement;

import client.event.BlockBoundsEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.MovementEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PreLivingUpdateEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.CombatUtil;
import client.util.ModeSetting;
import client.util.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockHopper;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class Phase extends Module {
   public int packetCounter;
   public Vec3 vec3;
   public String phaseModeKey = "PHASEMODE";
   public Setting dist = new Setting("DIST", (double)0.5F, "Distance for HCF phase.", 0.1, 0.1, (double)2.0F);
   public Setting toggle = new Setting("TOGGLE", false, "Automatically disable when you move 5 blocks away.");
   public Setting step = new Setting("STEP", false, "Disables Step when Phase is Enabled");

   public Phase(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.phaseModeKey, new Setting(this.phaseModeKey, new ModeSetting("Phase Mode", "Normal", new String[]{"Spider", "Skip", "Normal", "FullBlock", "Silent", "HCF", "Hypixel"}), "Phase exploit method."));
      this.settingMap.put("DIST", this.dist);
      this.settingMap.put("STEP", this.step);
      this.isSetting(this.toggle);
   }

   public void onEnable() {
      if (mc.thePlayer != null) {
         this.vec3 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
      }

   }

   public void onDisable() {
      this.vec3 = null;
   }

   @EventSubscribe(
      x = {BlockBoundsEvent.class, PlayerMotionEvent.class, PreLivingUpdateEvent.class, PacketEvent.class, MovementEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent && (Boolean)this.toggle.getValue() && !this.isCollidingWithBlock() && mc.thePlayer.getDistance(this.vec3.xCoord, this.vec3.yCoord, this.vec3.zCoord) > (double)5.0F) {
            this.toggle();
         } else {
            String var3 = ((ModeSetting)((Setting)this.settingMap.get(this.phaseModeKey)).getValue()).getText_2();
            this.setText(var3);
            if (var3.equalsIgnoreCase("Hypixel") && mc.getIntegratedServer() == null) {
               if (var1 instanceof PlayerMotionEvent) {
                  double var25 = 0.162905382 + 9.4385093485943E-13 * Math.random();
                  double var29 = Math.cos(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                  double var8 = Math.sin(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                  double var10 = (double)mc.thePlayer.movementInput.moveForward * var25 * var29 + (double)mc.thePlayer.movementInput.moveStrafe * var25 * var8;
                  double var12 = (double)mc.thePlayer.movementInput.moveForward * var25 * var8 - (double)mc.thePlayer.movementInput.moveStrafe * var25 * var29;
                  if (mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder()) {
                     PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX + var10, mc.thePlayer.posY + 1.94385093485943E-5 * Math.random(), mc.thePlayer.posZ + var12, false));
                     PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - (0.48209538902354 + 9.4385093485943E-13 * Math.random()), mc.thePlayer.posZ, false));
                  }
               }

            } else {
               if (var1 instanceof PreLivingUpdateEvent) {
                  var1.setCancelled(true);
               }

               if (var1 instanceof MovementEvent) {
                  MovementEvent var4 = (MovementEvent)var1.getEvent();
                  if (var4.isPreMove() && (Boolean)this.step.getValue()) {
                     var1.setCancelled(true);
                     var4.setModified(false);
                  }
               }

               if (var1 instanceof PacketEvent && !var3.equalsIgnoreCase("HCF")) {
                  PacketEvent var22 = (PacketEvent)var1;
                  Packet var5 = var22.getPacket();
                  if (this.isCollidingWithBlock()) {
                     return;
                  }

                  if (mc.thePlayer.isCollidedHorizontally && var5 instanceof C03PacketPlayer) {
                     ++this.packetCounter;
                     if (this.packetCounter >= 5) {
                        C03PacketPlayer var6 = (C03PacketPlayer)var5;
                        double var7 = 0.2;
                        double var9 = Math.cos(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                        double var11 = Math.sin(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                        double var13 = (double)mc.thePlayer.movementInput.moveForward * 0.2 * var9 + (double)mc.thePlayer.movementInput.moveStrafe * 0.2 * var11;
                        double var15 = (double)mc.thePlayer.movementInput.moveForward * 0.2 * var11 - (double)mc.thePlayer.movementInput.moveStrafe * 0.2 * var9;
                        var6.E += var13;
                        var6.a += var15;
                        --var6.O;
                        this.packetCounter = 0;
                     }
                  }
               }

               if (var1 instanceof BlockBoundsEvent) {
                  BlockBoundsEvent var23 = (BlockBoundsEvent)var1;
                  if (mc.thePlayer == null || mc.theWorld == null) {
                     return;
                  }

                  try {
                     if (var23.getBoundingBox() != null && mc.thePlayer.boundingBox != null && var23.getBoundingBox().maxY > mc.thePlayer.boundingBox.minY && (mc.thePlayer.isSneaking() || this.isCollidingWithBlock())) {
                        var23.setBoundingBox((AxisAlignedBB)null);
                        return;
                     }

                     if (var3.equalsIgnoreCase("HCF")) {
                        return;
                     }
                  } catch (Exception var21) {
                  }

                  mc.thePlayer.noClip = true;
                  if ((double)var23.getBlockPos().getY() > mc.thePlayer.posY + (double)(this.isCollidingWithBlock() ? 0 : 1)) {
                     var23.setBoundingBox((AxisAlignedBB)null);
                  }

                  if (mc.thePlayer.isCollidedHorizontally && (double)var23.getBlockPos().getY() > mc.thePlayer.boundingBox.minY - 0.4) {
                     var23.setBoundingBox((AxisAlignedBB)null);
                  }
               }

               if (var1 instanceof PlayerMotionEvent) {
                  PlayerMotionEvent var24 = (PlayerMotionEvent)var1;
                  if (var24.isPre() && (var3.equalsIgnoreCase("HCF") || var3.equalsIgnoreCase("Hypixel")) && this.isCollidingWithBlock() && mc.thePlayer.isSneaking() && mc.thePlayer.boundingBox != null) {
                     float var26 = mc.thePlayer.rotationYaw;
                     double var28 = ((Number)this.dist.getValue()).doubleValue();
                     mc.thePlayer.boundingBox = mc.thePlayer.boundingBox.offset(var28 * Math.cos(Math.toRadians((double)(var26 + 90.0F))), (double)0.0F, var28 * Math.sin(Math.toRadians((double)(var26 + 90.0F))));
                  }

                  if (var24.isPost()) {
                     double var27 = 0.3;
                     double var30 = Math.cos(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                     double var31 = Math.sin(Math.toRadians((double)(mc.thePlayer.rotationYaw + 90.0F)));
                     if (var3.equals("FullBlock")) {
                        var27 = 0.31;
                     }

                     double var32 = (double)mc.thePlayer.movementInput.moveForward * var27 * var30 + (double)mc.thePlayer.movementInput.moveStrafe * var27 * var31;
                     double var33 = (double)mc.thePlayer.movementInput.moveForward * var27 * var31 - (double)mc.thePlayer.movementInput.moveStrafe * var27 * var30;
                     switch (var3) {
                        case "FullBlock":
                           if (mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder() && !this.isCollidingWithBlock()) {
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33, false));

                              for(int var36 = 1; var36 < 11; ++var36) {
                                 PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, Double.MAX_VALUE * (double)var36, mc.thePlayer.posZ, false));
                              }

                              double var37 = mc.thePlayer.posX;
                              double var38 = mc.thePlayer.posY;
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(var37, var38 - (CombatUtil.isStandingInLiquid() ? (double)9000.0F : 0.1), mc.thePlayer.posZ, false));
                              mc.thePlayer.setPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33);
                           }
                           break;
                        case "Normal":
                           if (mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder() && !this.isCollidingWithBlock()) {
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33, false));
                              double var35 = mc.thePlayer.posX;
                              double var19 = mc.thePlayer.posY;
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(var35, var19 - (CombatUtil.isStandingInLiquid() ? (double)9000.0F : 0.09), mc.thePlayer.posZ, false));
                              mc.thePlayer.setPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33);
                           }
                           break;
                        case "Silent":
                           if (mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder() && !this.isCollidingWithBlock()) {
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33, false));

                              for(int var34 = 1; var34 < 10; ++var34) {
                                 PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, 8.988465674311579E307, mc.thePlayer.posZ, false));
                              }

                              mc.thePlayer.setPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33);
                           }
                           break;
                        case "Skip":
                           if (mc.thePlayer.isCollidedHorizontally) {
                              EntityPlayerSP var39 = mc.thePlayer;
                              var39.motionX *= (double)0.5F;
                              var39 = mc.thePlayer;
                              var39.motionZ *= (double)0.5F;
                              double[] var17 = new double[]{(double)-0.025F, -0.028571428997176036, -0.033333333830038704, -0.04000000059604645, (double)-0.05F, -0.06666666766007741, (double)-0.1F, (double)0.0F, (double)-0.2F, -0.04000000059604645, -0.033333333830038704, -0.028571428997176036, (double)-0.025F};

                              for(int var18 = 0; var18 < var17.length; ++var18) {
                                 PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + var17[var18], mc.thePlayer.posZ, false));
                                 PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX + var32 * (double)var18, mc.thePlayer.boundingBox.minY, mc.thePlayer.posZ + var33 * (double)var18, false));
                              }

                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
                              mc.thePlayer.setPosition(mc.thePlayer.posX + var32, mc.thePlayer.posY, mc.thePlayer.posZ + var33);
                              PacketUtil.processPacket_2(new C03PacketPlayer$C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.boundingBox.minY, mc.thePlayer.posZ, false));
                           }
                           break;
                        case "Spider":
                           if (this.isCollidingWithBlock()) {
                              EntityPlayerSP var10000 = mc.thePlayer;
                              var10000.posY += 0.1;
                              mc.thePlayer.motionY = 0.065;
                              mc.thePlayer.resetHeight();
                           }
                     }
                  }
               }

            }
         }
      }
   }

   public boolean isCollidingWithBlock() {
      for(int var2 = MathHelper.floorDouble(mc.thePlayer.boundingBox.minX); var2 < MathHelper.floorDouble(mc.thePlayer.boundingBox.maxX) + 1; ++var2) {
         for(int var3 = MathHelper.floorDouble(mc.thePlayer.boundingBox.minY); var3 < MathHelper.floorDouble(mc.thePlayer.boundingBox.maxY) + 1; ++var3) {
            for(int var4 = MathHelper.floorDouble(mc.thePlayer.boundingBox.minZ); var4 < MathHelper.floorDouble(mc.thePlayer.boundingBox.maxZ) + 1; ++var4) {
               Block var5 = mc.thePlayer.getEntityWorld().getBlockState(new BlockPos(var2, var3, var4)).getBlock();
               if (var5 != null && !(var5 instanceof BlockAir)) {
                  AxisAlignedBB var6 = var5.getCollisionBoundingBox(mc.theWorld, new BlockPos(var2, var3, var4), mc.theWorld.getBlockState(new BlockPos(var2, var3, var4)));
                  if (var5 instanceof BlockHopper) {
                     var6 = new AxisAlignedBB((double)var2, (double)var3, (double)var4, (double)(var2 + 1), (double)(var3 + 1), (double)(var4 + 1));
                  }

                  if (var6 != null && mc.thePlayer.boundingBox.intersectsWith(var6)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }
}
