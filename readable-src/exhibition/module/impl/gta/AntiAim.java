package exhibition.module.impl.gta;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.Timer;
import net.minecraft.util.MathHelper;

public class AntiAim extends Module {
   public String yawSettingKey = "AAYAW";
   public String pitchSettingKey = "AAPITCH";
   public String antiUntrustedSettingKey = "ANTI-UNTRUSTED";
   public Setting matchOnly = new Setting("MATCH-ONLY", false, "Cops n Crims only spin when in match.");
   float[] amountArray;
   public boolean pitchFlip;
   public boolean fakeYawPositive;
   Timer timer = new Timer();

   public AntiAim(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.yawSettingKey, new Setting(this.yawSettingKey, new ModeSetting("AA Yaw", "FakeJitter", new String[]{"Legit", "Reverse", "Jitter", "Lisp", "SpinSlow", "SpinFast", "Sideways", "FakeJitter", "FakeHead", "Freestanding", "180樹屋"}), "AA Yaw."));
      this.settingMap.put(this.pitchSettingKey, new Setting(this.pitchSettingKey, new ModeSetting("AA Pitch", "HalfDown", new String[]{"Normal", "HalfDown", "Zero", "Up", "Stutter", "Reverse", "Meme"}), "AA Pitch."));
      this.settingMap.put(this.antiUntrustedSettingKey, new Setting(this.antiUntrustedSettingKey, true, "So you don't get watchdog banned like a retard."));
      this.isSetting(this.matchOnly);
   }

   public void onDisable() {
      this.fakeYawPositive = true;
      this.amountArray = null;
   }

   public void onEnable() {
      this.fakeYawPositive = true;
      this.amountArray = null;
   }

   public Category getCategory() {
      return Category.category_2;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         if ((Boolean)this.matchOnly.getValue()) {
            Module var3 = (Module)Client.getModuleManager().getObjectForClass(Aimbot.class);
            if (var3 != null && var3.isEnabled()) {
               Aimbot var4 = (Aimbot)var3;
               if (!mc.thePlayer.isAllowEdit() || mc.thePlayer.capabilities.getWalkSpeed() == 0.0F || !var4.isHoldingWeapon()) {
                  return;
               }
            }
         }

         PlayerMotionEvent var15 = (PlayerMotionEvent)var1;
         KillAura var16 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
         if (var15.isPre() && (!var16.isEnabled() || KillAura.getEntityLivingBase_2() == null || ((Number)var16.computeSetting("ANGLESTEP").getValue()).intValue() <= 0)) {
            if (this.amountArray == null) {
               this.amountArray = new float[]{mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch};
            }

            this.pitchFlip = !this.pitchFlip;
            switch (((ModeSetting)((Setting)this.settingMap.get(this.yawSettingKey)).getValue()).getText_2()) {
               case "Legit":
               default:
                  break;
               case "Jitter":
                  var15.computePlayerMotionEvent_2(var15.getAmount() + (float)(mc.thePlayer.ticksExisted % 2 == 0 ? -45 : 135));
                  this.amountArray = new float[]{var15.getAmount(), this.amountArray[1]};
                  break;
               case "Lisp":
                  float var7 = this.amountArray[0] + 150000.0F;
                  this.amountArray = new float[]{var7, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var7);
                  break;
               case "Reverse":
                  float var8 = mc.thePlayer.rotationYaw + 178.9F;
                  this.amountArray = new float[]{var8, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var8);
                  break;
               case "Sideways":
                  float var9 = mc.thePlayer.rotationYaw + -90.0F;
                  this.amountArray = new float[]{var9, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var9);
                  break;
               case "FakeJitter":
                  if (this.timer.matches(350L)) {
                     this.fakeYawPositive = !this.fakeYawPositive;
                     this.timer.reset();
                  }

                  float var10 = mc.thePlayer.rotationYaw + (this.fakeYawPositive ? 89.9F : -89.9F);
                  this.amountArray = new float[]{var10, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var10);
                  break;
               case "FakeHead":
                  if (this.timer.matches(1100L)) {
                     this.fakeYawPositive = !this.fakeYawPositive;
                     this.timer.reset();
                  }

                  float var11 = mc.thePlayer.rotationYaw + (this.fakeYawPositive ? 89.9F : -89.9F);
                  if (this.fakeYawPositive) {
                     this.fakeYawPositive = false;
                  }

                  this.amountArray = new float[]{var11, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var11);
                  break;
               case "Freestanding":
                  float var12 = (float)((double)(mc.thePlayer.rotationYaw + 5.0F) + Math.random() * (double)175.0F);
                  this.amountArray = new float[]{var12, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var12);
                  break;
               case "SpinFast":
                  float var13 = this.amountArray[0] + 45.0F;
                  this.amountArray = new float[]{var13, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var13);
                  break;
               case "SpinSlow":
                  float var14 = this.amountArray[0] + 10.0F;
                  this.amountArray = new float[]{var14, this.amountArray[1]};
                  var15.computePlayerMotionEvent_2(var14);
            }

            switch (((ModeSetting)((Setting)this.settingMap.get(this.pitchSettingKey)).getValue()).getText_2()) {
               case "Normal":
               default:
                  break;
               case "HalfDown":
                  float var19 = 89.9F;
                  this.amountArray = new float[]{this.amountArray[0], var19};
                  var15.computePlayerMotionEvent(var19);
                  break;
               case "Meme":
                  float var20 = this.amountArray[1];
                  var20 += 10.0F;
                  if (var20 > 90.0F) {
                     var20 = -90.0F;
                  }

                  this.amountArray = new float[]{this.amountArray[0], var20};
                  var15.computePlayerMotionEvent(var20);
                  break;
               case "Reverse":
                  float var22 = mc.thePlayer.rotationPitch + 180.0F;
                  this.amountArray = new float[]{this.amountArray[0], var22};
                  var15.computePlayerMotionEvent(var22);
                  break;
               case "Stutter":
                  float var23;
                  if (this.pitchFlip) {
                     var23 = 89.9F;
                     var15.computePlayerMotionEvent(var23);
                  } else {
                     var23 = -45.3F;
                     var15.computePlayerMotionEvent(var23);
                  }

                  this.amountArray = new float[]{this.amountArray[0], var23};
                  break;
               case "Up":
                  this.amountArray = new float[]{this.amountArray[0], -89.9F};
                  var15.computePlayerMotionEvent(-89.9F);
                  break;
               case "Zero":
                  this.amountArray = new float[]{this.amountArray[0], -179.0F};
                  var15.computePlayerMotionEvent(-180.0F);
            }

            if ((Boolean)((Setting)this.settingMap.get(this.antiUntrustedSettingKey)).getValue()) {
               var15.computePlayerMotionEvent(MathHelper.clamp_float(var15.getAmount_2(), -90.0F, 90.0F));
            }
         }
      }

   }
}
