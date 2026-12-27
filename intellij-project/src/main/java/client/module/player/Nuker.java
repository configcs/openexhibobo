package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.management.notifications.NotificationManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;

public class Nuker extends Module {
   public final ModeSetting breakMode = new ModeSetting("Mode", "All", new String[]{"All", "Flat"});
   public final ModeSetting registration = new ModeSetting("Registration", "Secure", new String[]{"Fast", "Secure"});
   public final Setting range = new Setting("Range", (double)4.0F, "Break radius", (double)0.5F, (double)1.0F, (double)6.0F);
   public final Setting packetsPerTick = new Setting("Packets Per Tick", 1, "Rotation+break pairs per tick", (double)1.0F, (double)1.0F, (double)20.0F);
   public final Setting fovPriority = new Setting("FOV Priority", true, "Prioritize blocks in view");
   public final Setting disableOnKick = new Setting("Disable on Kick", true, "Auto-disable on disconnect");
   public final Setting onHold = new Setting("On Hold", false, "Active only while holding key");
   public float targetYaw;
   public float targetPitch;
   public boolean hasRotation;
   public List targetBlocks = new ArrayList();
   public static final long NOTIFICATION_DURATION = 3000L;

   public Nuker(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{new Setting("MODE", this.breakMode, "What to break"), new Setting("REGISTRATION", this.registration, "Packet Logic"), this.range, this.packetsPerTick, this.fovPriority, this.disableOnKick, this.onHold});
   }

   public void onEnable() {
      if (mc.thePlayer == null) {
         this.setEnabled(false);
      } else if (!mc.thePlayer.capabilities.isCreativeMode) {
         NotificationManager.getInstance().postNotification("Nuker", "Creative mode required.", NOTIFICATION_DURATION, NotificationType.notificationType_2);
         this.setEnabled(false);
      } else {
         this.hasRotation = false;
         this.targetBlocks.clear();
      }
   }

   public void onDisable() {
      this.hasRotation = false;
      this.targetBlocks.clear();
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         if (var3.isPre()) {
            if (mc.thePlayer == null || mc.theWorld == null) {
               return;
            }

            if (mc.playerController != null) {
               mc.playerController.blockHitDelay = 0;
            }

            if ((Boolean)this.onHold.getValue() && this.isEnabled() && !Keyboard.isKeyDown(this.getKeybind().getKeyCode())) {
               this.setEnabled(false);
               return;
            }

            this.hasRotation = false;
            this.targetBlocks.clear();
            List var4 = this.findBlocks();
            if (var4.isEmpty()) {
               return;
            }

            int var5 = ((Number)this.packetsPerTick.getValue()).intValue();

            for(int var6 = 0; var6 < Math.min(var5, var4.size()); ++var6) {
               this.targetBlocks.add((BlockPos)var4.get(var6));
            }

            BlockPos var12 = (BlockPos)this.targetBlocks.get(0);
            EnumFacing var7 = this.getEnumFacingForBlockPos(var12);
            float[] var8 = this.computeAmountArray(var12, var7);
            this.targetYaw = var8[0];
            this.targetPitch = var8[1];
            this.hasRotation = true;
            var3.computePlayerMotionEvent_2(this.targetYaw);
            var3.computePlayerMotionEvent(this.targetPitch);
         } else if (var3.isPost()) {
            if (mc.thePlayer == null || mc.theWorld == null) {
               return;
            }

            if (!this.hasRotation || this.targetBlocks.isEmpty()) {
               return;
            }

            boolean var10 = this.registration.getText_2().equalsIgnoreCase("Secure");
            boolean var11 = true;

            for(BlockPos var14 : client.util.DecompilerRuntime.<BlockPos>asIterable(this.targetBlocks)) {
               EnumFacing var15 = this.getEnumFacingForBlockPos(var14);
               float[] var9 = this.computeAmountArray(var14, var15);
               if (!var11) {
                  PacketUtil.processPacket(new C03PacketPlayer$C05PacketPlayerLook(var9[0], var9[1], mc.thePlayer.onGround));
               }

               var11 = false;
               PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.START_DESTROY_BLOCK, var14, var15));
               if (var10) {
                  PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.STOP_DESTROY_BLOCK, var14, var15));
               }

               mc.theWorld.setBlockToAir(var14);
               mc.thePlayer.swingItem();
            }

            this.targetBlocks.clear();
            this.hasRotation = false;
         }
      }

   }

   public List findBlocks() {
      ArrayList var2 = new ArrayList();
      int var3 = (int)Math.ceil(((Number)this.range.getValue()).doubleValue());
      BlockPos var4 = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);

      for(int var5 = -var3; var5 <= var3; ++var5) {
         for(int var6 = -var3; var6 <= var3; ++var6) {
            for(int var7 = var3; var7 >= -var3; --var7) {
               BlockPos var8 = var4.add(var5, var7, var6);
               if (this.isBlockPos(var8)) {
                  double var9 = mc.thePlayer.getDistance((double)var8.getX() + (double)0.5F, (double)var8.getY() + (double)0.5F, (double)var8.getZ() + (double)0.5F);
                  if (!(var9 > ((Number)this.range.getValue()).doubleValue()) && (!this.breakMode.getText_2().equalsIgnoreCase("Flat") || !((double)var8.getY() < Math.floor(mc.thePlayer.posY)))) {
                     var2.add(var8);
                  }
               }
            }
         }
      }

      if (var2.isEmpty()) {
         return var2;
      } else {
         if ((Boolean)this.fovPriority.getValue()) {
            float var11 = mc.thePlayer.rotationYaw;
            float var12 = mc.thePlayer.rotationPitch;
            var2.sort(Comparator.comparingDouble((java.lang.Object p0) -> Nuker.lambda$findBlocks$0(0, 0, ((net.minecraft.util.BlockPos) p0))));
         } else {
            var2.sort(Comparator.comparingDouble(Nuker::lambda$findBlocks$1));
         }

         return var2;
      }
   }

   public boolean isBlockPos(BlockPos var1) {
      Block var2 = mc.theWorld.getBlockState(var1).getBlock();
      return var2 != Blocks.air && !var2.getMaterial().isLiquid() && var2 != Blocks.fire;
   }

   public float[] computeAmountArray(BlockPos var1, EnumFacing var2) {
      double var3 = (double)var1.getX() + (double)0.5F + (double)var2.G() * (double)0.5F;
      double var5 = (double)var1.getY() + (double)0.5F + (double)var2.W() * (double)0.5F;
      double var7 = (double)var1.getZ() + (double)0.5F + (double)var2.m() * (double)0.5F;
      if (var2.getAxis() == EnumFacing$Axis.X) {
         var3 -= (double)var2.G() * 0.1;
      }

      if (var2.getAxis() == EnumFacing$Axis.Y) {
         var5 -= (double)var2.W() * 0.1;
      }

      if (var2.getAxis() == EnumFacing$Axis.Z) {
         var7 -= (double)var2.m() * 0.1;
      }

      double var9 = var3 - mc.thePlayer.posX;
      double var11 = var5 - (mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight());
      double var13 = var7 - mc.thePlayer.posZ;
      double var15 = Math.sqrt(var9 * var9 + var13 * var13);
      float var17 = (float)(Math.atan2(var13, var9) * (double)180.0F / Math.PI) - 90.0F;
      float var18 = (float)(-(Math.atan2(var11, var15) * (double)180.0F / Math.PI));
      return new float[]{var17, MathHelper.clamp_float(var18, -90.0F, 90.0F)};
   }

   public EnumFacing getEnumFacingForBlockPos(BlockPos var1) {
      Vec3 var2 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);
      Vec3 var3 = new Vec3((double)var1.getX() + (double)0.5F, (double)var1.getY() + (double)0.5F, (double)var1.getZ() + (double)0.5F);
      Vec3 var4 = var2.subtract(var3);
      double var5 = Math.abs(var4.xCoord);
      double var7 = Math.abs(var4.yCoord);
      double var9 = Math.abs(var4.zCoord);
      if (var7 >= var5 && var7 >= var9) {
         return var4.yCoord > (double)0.0F ? EnumFacing.UP : EnumFacing.DOWN;
      } else if (var5 >= var9) {
         return var4.xCoord > (double)0.0F ? EnumFacing.EAST : EnumFacing.WEST;
      } else {
         return var4.zCoord > (double)0.0F ? EnumFacing.SOUTH : EnumFacing.NORTH;
      }
   }

   public static double lambda$findBlocks$1(BlockPos var0) {
      return mc.thePlayer.getDistanceSqToCenter(var0);
   }

   public static double lambda$findBlocks$0(float var0, float var1, BlockPos var2) {
      double var3 = (double)var2.getX() + (double)0.5F - mc.thePlayer.posX;
      double var5 = (double)var2.getY() + (double)0.5F - (mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight());
      double var7 = (double)var2.getZ() + (double)0.5F - mc.thePlayer.posZ;
      double var9 = Math.sqrt(var3 * var3 + var7 * var7);
      float var11 = (float)(Math.atan2(var7, var3) * (double)180.0F / Math.PI) - 90.0F;
      float var12 = (float)(-(Math.atan2(var5, var9) * (double)180.0F / Math.PI));
      float var13 = MathHelper.wrapAngleTo180_float(var11 - var0);
      float var14 = var12 - var1;
      return (double)(var13 * var13 + var14 * var14);
   }
}
