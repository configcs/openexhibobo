package client.module.movement;

import client.event.AttackEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import exhibition.module.impl.combat.AntiBot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class SprintReset extends Module {
   public final Setting chance = new Setting("CHANCE", 100, "Chance to reset sprint on hit (%).", (double)1.0F, (double)0.0F, (double)100.0F);
   public final Setting between = new Setting("BETWEEN", 300, "Minimum delay between sprint resets (ms).", (double)10.0F, (double)0.0F, (double)1000.0F);
   public final Setting until = new Setting("UNTIL", 150, "Delay after hit before sprint reset (ms).", (double)10.0F, (double)0.0F, (double)1000.0F);
   public final Setting players = new Setting("PLAYERS", true, "Only reset sprint when hitting players.");
   public long resetAt;
   public long lastSprintResume;
   public boolean awaitingSprintRestart;
   public boolean wasSprinting;
   public static boolean shouldResetSprint = false;

   public SprintReset(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.chance, this.between, this.until, this.players});
   }

   public void onEnable() {
      this.resetAt = 0L;
      this.lastSprintResume = 0L;
      this.awaitingSprintRestart = false;
      this.wasSprinting = false;
      shouldResetSprint = false;
   }

   public void onDisable() {
      this.resetAt = 0L;
      this.lastSprintResume = 0L;
      this.awaitingSprintRestart = false;
      this.wasSprinting = false;
      shouldResetSprint = false;
   }

   @EventSubscribe(
      x = {GameTickEvent.class, AttackEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null && !mc.thePlayer.isDead) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var10 = (GameTickEvent)var1;
            if (var10.isPreTick()) {
               long var11 = System.currentTimeMillis();
               boolean var5 = mc.thePlayer.isSprinting();
               if (this.awaitingSprintRestart && var5 && !this.wasSprinting) {
                  this.lastSprintResume = var11;
                  this.awaitingSprintRestart = false;
               }

               if (this.resetAt > 0L && var11 >= this.resetAt) {
                  shouldResetSprint = true;
                  this.resetAt = 0L;
                  this.awaitingSprintRestart = true;
               }

               this.wasSprinting = var5;
            }
         } else {
            if (var1 instanceof AttackEvent) {
               AttackEvent var2 = (AttackEvent)var1;
               if (!var2.isPreAttack() || !mc.thePlayer.isSprinting()) {
                  return;
               }

               if (((Number)this.chance.getValue()).doubleValue() == (double)0.0F) {
                  return;
               }

               EntityLivingBase var3 = var2.getEntity() instanceof EntityLivingBase ? (EntityLivingBase)var2.getEntity() : null;
               if (var3 == null) {
                  return;
               }

               if ((Boolean)this.players.getValue()) {
                  if (!(var3 instanceof EntityPlayer)) {
                     return;
                  }

                  if (AntiBot.isEntity(var3)) {
                     return;
                  }
               } else if (!(var3 instanceof EntityLivingBase)) {
                  return;
               }

               if (var3.deathTime != 0) {
                  return;
               }

               if (this.resetAt > 0L) {
                  return;
               }

               long var4 = System.currentTimeMillis();
               long var6 = ((Number)this.between.getValue()).longValue();
               if (this.lastSprintResume > 0L && var4 - this.lastSprintResume < var6) {
                  return;
               }

               double var8 = ((Number)this.chance.getValue()).doubleValue();
               if (var8 != (double)100.0F && Math.random() * (double)100.0F >= var8) {
                  return;
               }

               this.resetAt = var4 + ((Number)this.until.getValue()).longValue();
            }

         }
      } else {
         this.resetAt = 0L;
         this.awaitingSprintRestart = false;
         this.wasSprinting = false;
         shouldResetSprint = false;
      }
   }
}
