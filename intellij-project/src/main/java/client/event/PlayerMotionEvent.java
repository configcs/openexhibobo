package client.event;

import net.minecraft.network.play.client.C03PacketPlayer;

public class PlayerMotionEvent extends Event {
   public boolean pre;
   public float yaw;
   public float pitch;
   public double y;
   public boolean onGround;
   public boolean forcePosition;
   public boolean forceUpdate;
   public C03PacketPlayer c03PacketPlayer;

   public void fire(double var1, float var3, float var4, boolean var5) {
      this.pre = true;
      this.yaw = var3;
      this.pitch = var4;
      this.y = var1;
      this.onGround = var5;
      this.forcePosition = false;
      this.forceUpdate = false;
      this.c03PacketPlayer = null;
      super.fire();
   }

   public void fire() {
      this.pre = false;
      super.fire();
   }

   public boolean isPre() {
      return this.pre;
   }

   public boolean isPost() {
      return !this.pre;
   }

   public float getAmount() {
      return this.yaw;
   }

   public float getAmount_2() {
      return this.pitch;
   }

   public double getVal() {
      return this.y;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public boolean isForcePosition() {
      return this.forcePosition;
   }

   public boolean isForceUpdate() {
      return this.forceUpdate;
   }

   public C03PacketPlayer getC03PacketPlayer() {
      return this.c03PacketPlayer;
   }

   public PlayerMotionEvent getPlayerMotionEventForC03PacketPlayer(C03PacketPlayer var1) {
      this.c03PacketPlayer = var1;
      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent_2(boolean var1) {
      this.forceUpdate = var1;
      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent_2(float var1) {
      if (!Float.isNaN(var1)) {
         this.yaw = var1;
      }

      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent(float var1) {
      if (!Float.isNaN(var1)) {
         this.pitch = var1;
      }

      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent(double var1) {
      this.y = var1;
      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent_3(boolean var1) {
      this.onGround = var1;
      return this;
   }

   public PlayerMotionEvent computePlayerMotionEvent(boolean var1) {
      this.forcePosition = var1;
      return this;
   }
}
