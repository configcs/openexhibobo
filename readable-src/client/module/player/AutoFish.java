package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import exhibition.Client;
import exhibition.util.Timer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S14PacketEntity$S16PacketEntityLook;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;

public class AutoFish extends Module {
   public boolean biteDetected;
   public Timer timer = new Timer();
   public static final long REEL_DELAY = 1000L;

   public AutoFish(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class, PacketEvent.class, PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
            if (var3.isPre() && mc.thePlayer.fishEntity != null && mc.thePlayer.ticksExisted % 3 == 0) {
               var3.computePlayerMotionEvent_2(mc.thePlayer.rotationYaw + (float)(mc.thePlayer.ticksExisted % 2 == 0 ? 1 : -1));
               float var4 = (float)(mc.thePlayer.ticksExisted % 2 == 0 ? 1 : -1);
               var3.computePlayerMotionEvent(MathHelper.clamp_float((float)((double)mc.thePlayer.rotationPitch - (double)var4 * 0.15), -90.0F, 90.0F));
            }
         } else if (var1 instanceof PlayerTickEvent) {
            if (this.timer.matches(REEL_DELAY) && mc.thePlayer.fishEntity == null) {
               if (mc.thePlayer.getCurrentEquippedItem() != null && mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemFishingRod) {
                  ItemStack var11 = mc.thePlayer.getCurrentEquippedItem();
                  if (var11 != null && mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, var11)) {
                     mc.entityRenderer.itemRenderer.q();
                  }

                  this.biteDetected = false;
                  this.timer.reset();
               } else {
                  for(int var10 = 36; var10 < 45; ++var10) {
                     if (mc.thePlayer.inventoryContainer.getSlot(var10).getHasStack()) {
                        Item var14 = mc.thePlayer.inventoryContainer.getSlot(var10).getStack().getItem();
                        if (var14 instanceof ItemFishingRod && KillAura.getEntityLivingBase_2() == null && ((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).targetList.isEmpty()) {
                           mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var10 - 36));
                           mc.playerController.updateController();
                           return;
                        }
                     }
                  }
               }
            }

            if (mc.thePlayer.fishEntity != null && (mc.thePlayer.fishEntity.caughtEntity != null || mc.thePlayer.fishEntity.inGround)) {
               ItemStack var12 = mc.thePlayer.getCurrentEquippedItem();
               if (var12 != null && mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, var12)) {
                  mc.entityRenderer.itemRenderer.q();
               }

               this.biteDetected = false;
               this.timer.reset();
            }
         } else if (var1 instanceof PacketEvent) {
            PacketEvent var13 = (PacketEvent)var1.getEvent();
            Packet var15 = var13.getPacket();
            if (var15 instanceof S12PacketEntityVelocity && mc.thePlayer.getCurrentEquippedItem() != null && mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemFishingRod && mc.thePlayer.fishEntity != null) {
               S12PacketEntityVelocity var5 = (S12PacketEntityVelocity)var15;
               if (var5.getEntityID() == mc.thePlayer.fishEntity.getEntityId()) {
                  int var6 = var5.getMotionX();
                  int var7 = var5.getMotionY();
                  int var8 = var5.getMotionZ();
                  if (var6 == 0 && var7 < 0 && var8 == 0 && this.biteDetected) {
                     ItemStack var9 = mc.thePlayer.getCurrentEquippedItem();
                     if (var9 != null && mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, var9)) {
                        mc.entityRenderer.itemRenderer.q();
                     }

                     this.biteDetected = false;
                     this.timer.reset();
                  }
               }
            }

            if (var15 instanceof S14PacketEntity && !(var15 instanceof S14PacketEntity$S16PacketEntityLook)) {
               S14PacketEntity var16 = (S14PacketEntity)var15;
               Entity var18 = var16.getEntity(mc.theWorld);
               if (var18 != null && var18 == mc.thePlayer.fishEntity) {
                  double var20 = (double)var18.serverPosY / (double)32.0F;
                  if (var20 < var18.posY - 0.141 && this.biteDetected) {
                     ItemStack var21 = mc.thePlayer.getCurrentEquippedItem();
                     if (var21 != null && mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, var21)) {
                        mc.entityRenderer.itemRenderer.q();
                     }

                     this.biteDetected = false;
                     this.timer.reset();
                  }
               }
            }

            if (var15 instanceof S2APacketParticles) {
               S2APacketParticles var17 = (S2APacketParticles)var15;
               if (var17.getParticleType() == EnumParticleTypes.WATER_WAKE && mc.thePlayer.fishEntity != null && !this.biteDetected) {
                  EntityFishHook var19 = mc.thePlayer.fishEntity;
                  if (var19.getDistance(var17.getXCoordinate(), var17.getYCoordinate(), var17.getZCoordinate()) < (double)1.0F) {
                     this.biteDetected = true;
                  }
               }
            }
         }

      }
   }
}
