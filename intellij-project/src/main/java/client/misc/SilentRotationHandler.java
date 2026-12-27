package client.misc;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.RotationEvent;
import client.event.StrafeEvent;
import client.minecraft.MinecraftHolder;
import client.module.Category;
import client.module.movement.Strafe;
import client.util.CombatUtil;
import client.util.MoveHelperUtil;
import exhibition.Client;
import exhibition.module.impl.movement.TargetStrafe;
import net.minecraft.network.Packet;
import net.minecraft.util.MathHelper;

public class SilentRotationHandler implements EventListener {
   public boolean isActive;
   public static RotationMode rotationMode;
   public float[] amountArray;
   public float[] amountArray_2;
   public float[] amountArray_3;
   public int ticksRemaining;
   public static final long DEFAULT_TICKS = 4266128888414863362L;

   public SilentRotationHandler() {
      this.amountArray = this.amountArray_3 = this.amountArray_2 = new float[]{0.0F, 0.0F};
      EventBus.processEventListener(this);
      this.ticksRemaining = 0;
   }

   public void resetRotation() {
      this.amountArray = new float[]{MinecraftHolder.mc.thePlayer.rotationYaw, MinecraftHolder.mc.thePlayer.rotationPitch};
   }

   public void setRotation(float[] var1) {
      this.amountArray_2 = this.amountArray;
      this.amountArray = var1;
      this.ticksRemaining = (int)DEFAULT_TICKS;
   }

   public void setRotation(float[] var1, int var2) {
      this.amountArray_2 = this.amountArray;
      this.amountArray = var1;
      this.ticksRemaining = var2;
   }

   public static int getForwardInput() {
      int var0 = 0;
      if (MinecraftHolder.mc.gameSettings.keyBindForward.isKeyDown()) {
         ++var0;
      }

      if (MinecraftHolder.mc.gameSettings.keyBindBack.isKeyDown()) {
         --var0;
      }

      return var0;
   }

   public static int getStrafeInput() {
      int var0 = 0;
      if (MinecraftHolder.mc.gameSettings.keyBindLeft.isKeyDown()) {
         ++var0;
      }

      if (MinecraftHolder.mc.gameSettings.keyBindRight.isKeyDown()) {
         --var0;
      }

      return var0;
   }

   public static float computeStrafeYaw(float var0, float var1, float var2) {
      TargetStrafe var3 = (TargetStrafe)((TargetStrafe)Client.getModuleManager().getObjectForClass(TargetStrafe.class)).getModule();
      if (var3.isEnabled() && var3.isFastMovementActive() && !Float.isNaN(var3.getStrafeYaw(MinecraftHolder.mc.thePlayer.rotationYaw, MinecraftHolder.mc.thePlayer.motionY))) {
         return var3.getStrafeYaw(MinecraftHolder.mc.thePlayer.rotationYaw, MinecraftHolder.mc.thePlayer.motionY);
      } else {
         if (var1 < 0.0F) {
            var0 += 180.0F;
         }

         if (var2 != 0.0F) {
            float var4 = var1 == 0.0F ? 1.0F : 0.5F * Math.signum(var1);
            var0 += -90.0F * var4 * Math.signum(var2);
         }

         return MathHelper.wrapAngleTo180_float(var0);
      }
   }

   public static void applyStrafeInput(MovementInputEvent var0, float var1) {
      float var3 = MathHelper.wrapAngleTo180_float(computeStrafeYaw(MinecraftHolder.mc.thePlayer.rotationYaw, (float)getForwardInput(), (float)getStrafeInput()) - var1 + 22.5F);
      switch ((int)(var3 + 180.0F) / 45 % 8) {
         case 0:
            var0.setAmount(-1.0F);
            var0.setAmount_2(0.0F);
            break;
         case 1:
            var0.setAmount(-1.0F);
            var0.setAmount_2(1.0F);
            break;
         case 2:
            var0.setAmount(0.0F);
            var0.setAmount_2(1.0F);
            break;
         case 3:
            var0.setAmount(1.0F);
            var0.setAmount_2(1.0F);
            break;
         case 4:
            var0.setAmount(1.0F);
            var0.setAmount_2(0.0F);
            break;
         case 5:
            var0.setAmount(1.0F);
            var0.setAmount_2(-1.0F);
            break;
         case 6:
            var0.setAmount(0.0F);
            var0.setAmount_2(-1.0F);
            break;
         case 7:
            var0.setAmount(-1.0F);
            var0.setAmount_2(-1.0F);
      }

      if (MinecraftHolder.mc.thePlayer.movementInput.sneak) {
         var0.setAmount(var0.getAmount() * 0.3F);
         var0.setAmount_2(var0.getAmount_2() * 0.3F);
      }

   }

   public String getMain() {
      return "";
   }

   public Category getCategory() {
      return Category.category;
   }

   @EventSubscribe(
      x = {GameTickEvent.class, StrafeEvent.class, MovementInputEvent.class, RotationEvent.class, MotionUpdateEvent.class, PlayerMotionEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var3) {
         if (MinecraftHolder.mc.thePlayer == null && MinecraftHolder.mc.theWorld == null) {
            return;
         }

         if (!var3.isPreTick()) {
            if (this.ticksRemaining != 0) {
               --this.ticksRemaining;
            }
         } else if (this.ticksRemaining == 0) {
            this.amountArray = new float[]{MinecraftHolder.mc.thePlayer.rotationYaw, MinecraftHolder.mc.thePlayer.rotationPitch};
         }
      }

      if (var1 instanceof StrafeEvent) {
         StrafeEvent var5 = (StrafeEvent)var1.getEvent();
         if (rotationMode != RotationMode.OFF) {
            var5.setAmount_4(this.amountArray[0]);
         }
      }

      if (var1 instanceof MovementInputEvent) {
         MovementInputEvent var6 = (MovementInputEvent)var1.getEvent();
         Strafe var4 = (Strafe)((Strafe)Client.getModuleManager().getObjectForClass(Strafe.class)).getModule();
         if (var4.silentMode.getText_2().equalsIgnoreCase("Normal") && rotationMode == RotationMode.SILENT) {
            MoveHelperUtil.snapMovementInput(var6, this.amountArray[0]);
         }

         if (var4.silentMode.getText_2().equalsIgnoreCase("Myau") && rotationMode == RotationMode.SILENT && this.ticksRemaining != 0 && CombatUtil.isMoving()) {
            applyStrafeInput(var6, this.amountArray[0]);
         }
      }

      if (var1 instanceof RotationEvent) {
         RotationEvent var7 = (RotationEvent)var1.getEvent();
         if (rotationMode != RotationMode.OFF) {
            var7.setAmount_2(this.amountArray[0]);
         }
      }

      if (var1 instanceof MotionUpdateEvent) {
         MotionUpdateEvent var8 = (MotionUpdateEvent)var1.getEvent();
         if (rotationMode == RotationMode.OFF && this.ticksRemaining == 0) {
            this.amountArray = new float[]{MinecraftHolder.mc.thePlayer.rotationYaw, MinecraftHolder.mc.thePlayer.rotationPitch};
         }
      }

      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var9 = (PlayerMotionEvent)var1.getEvent();
         if (this.ticksRemaining == 0) {
            return;
         }

         if (var9.isPre()) {
            var9.computePlayerMotionEvent_2(this.amountArray[0]);
            var9.computePlayerMotionEvent(this.amountArray[1]);
         }
      }

      if (var1 instanceof PacketEvent) {
         PacketEvent var10 = (PacketEvent)var1.getEvent();
         Packet var11 = var10.getPacket();
      }

   }

   static {
      rotationMode = RotationMode.OFF;
   }
}
