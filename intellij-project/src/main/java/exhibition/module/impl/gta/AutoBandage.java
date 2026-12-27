package exhibition.module.impl.gta;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.management.ChatOutput;
import exhibition.util.Timer;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.MathHelper;

public class AutoBandage extends Module {
   public static boolean usingBandage = false;
   public boolean damagePredicted;
   public int holdTicks;
   public float expectedDamage;
   Timer timer = new Timer();
   public List countedEggs = new ArrayList();

   public AutoBandage(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("HEALTH", new Setting("HEALTH", 17, "Thing health", (double)1.0F, (double)1.0F, (double)10.0F));
      this.settingMap.put("DELAY", new Setting("DELAY", 100, "Delay MS", (double)50.0F, (double)0.0F, (double)1000.0F));
      this.settingMap.put("HOLDTICKS", new Setting("HOLDTICKS", 5, "Fake holding ticks.", (double)1.0F, (double)1.0F, (double)20.0F));
   }

   public void onEnable() {
      usingBandage = false;
   }

   public void onDisable() {
      usingBandage = false;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      PlayerMotionEvent var3 = (PlayerMotionEvent)var1;
      int var4 = mc.thePlayer.inventory.currentItem;
      int var5 = ((Number)((Setting)this.settingMap.get("HOLDTICKS")).getValue()).intValue();
      int var6 = ((Number)((Setting)this.settingMap.get("HEALTH")).getValue()).intValue();
      if (!mc.thePlayer.isDead) {
         if (var3.isPre()) {
            int var7 = this.findPaperSlot();
            if (this.getPaperCount() < 8 && this.getPaperCount() != -1) {
               this.mergePaperStacks(var7);
            }

            if (this.damagePredicted && usingBandage) {
               this.expectedDamage = 0.0F;
               this.damagePredicted = false;
            }

            if (this.holdTicks < var5 && this.holdTicks != -1) {
               ++this.holdTicks;
            }

            if (usingBandage && this.holdTicks >= var5 && this.holdTicks != -1) {
               PacketUtil.processPacket_2(new C09PacketHeldItemChange(var4));
               usingBandage = false;
            }

            for(Object var9 : mc.theWorld.getLoadedEntityList()) {
               if (var9 instanceof EntityEgg) {
                  EntityEgg var10 = (EntityEgg)var9;
                  float var11 = (float)(mc.thePlayer.lastTickPosX - var10.posX);
                  float var12 = (float)(mc.thePlayer.lastTickPosY - var10.posY);
                  float var13 = (float)(mc.thePlayer.lastTickPosZ - var10.posZ);
                  float var14 = MathHelper.sqrt_float(var11 * var11 + var12 * var12 + var13 * var13);
                  if ((double)mc.thePlayer.getDistanceToEntity(var10) <= 2.7 && (double)mc.thePlayer.getDistanceToEntity(var10) > (double)0.5F && var10.ticksExisted >= 0 && !this.countedEggs.contains(var10)) {
                     float var15 = RotationUtil.getAngleDifference(Math.abs(MathHelper.wrapAngleTo180_float(Math.abs(var10.rotationYaw))), Math.abs(MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw)));
                     System.out.println("---EGG DATA---\n");
                     PrintStream var10000 = System.out;
                     float var10001 = Math.abs(RotationUtil.getYawDeltaTo(var10.posX, var10.posZ));
                     float var10003 = mc.thePlayer.getDistanceToEntity(var10);
                     float var10005 = Math.abs(var10.rotationYaw);
                     float var10006 = Math.abs(MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw));
                     float var10007 = Math.abs(MathHelper.wrapAngleTo180_float(mc.thePlayer.prevRotationYaw));
                     double var16 = mc.thePlayer.posY - var10.posY;
                     int var18 = var10.ticksExisted;
                     double var19 = var10.motionZ;
                     double var21 = var10.motionX;
                     float var23 = var10007;
                     float var24 = var10006;
                     float var25 = var10005;
                     float var27 = var10003;
                     float var29 = var10001;
                     var10000.println("Rotation to Egg: " + var29 + "\nDistance from Player: " + var14 + " " + var27 + "\nEgg - Player Yaw Delta: " + var15 + "\nEgg Rotation Yaw: " + var25 + "\nPlayer Rotations: " + var24 + " " + var23 + "\nMotions: " + var21 + " " + var19 + "\nTicks Existed: " + var18 + "\nY Positions: " + var16);
                     System.out.println("\n---END DATA---\n");
                     if (var10.rotationYaw == 0.0F && var10.ticksExisted <= 1 && (mc.thePlayer.posY - var10.posY == (double)-1.59375F || mc.thePlayer.posY - var10.posY == (double)-1.53125F) && mc.thePlayer.getDistanceToEntity(var10) <= 2.0F) {
                        ChatOutput.getInstance().print("§4[§cE§4]§7 YChange " + Math.abs(RotationUtil.getYawDeltaTo(var10.posX, var10.posZ)) + " " + mc.thePlayer.getDistanceToEntity(var10));
                     } else if (var15 < 30.0F && Math.abs(RotationUtil.getYawDeltaTo(var10.posX, var10.posZ)) < 50.0F && var10.ticksExisted <= 1) {
                        System.out.println("Ignored due to angle checks.");
                     } else if (mc.thePlayer.posY - var10.posY != (double)-1.59375F && mc.thePlayer.posY - var10.posY != (double)-1.53125F || var10.ticksExisted > 1 || !(mc.thePlayer.getDistanceToEntity(var10) <= 2.0F)) {
                        this.countedEggs.add(var10);
                        this.expectedDamage = (float)((double)this.expectedDamage + (double)0.25F);
                        if (mc.thePlayer.getHealth() - this.expectedDamage * 2.0F <= (float)(var6 * 2)) {
                           this.damagePredicted = true;
                           usingBandage = true;
                           this.holdTicks = var5 == 0 ? -1 : 0;
                        }

                        ChatOutput.getInstance().print("§6§l" + this.expectedDamage + " will be expected. ");
                     }
                  }
               }
            }

            int var30 = ((Number)((Setting)this.settingMap.get("DELAY")).getValue()).intValue();
            if (mc.thePlayer.getHealth() <= (float)(var6 * 2) && var7 != -1 && this.timer.matches((long)var30) && mc.thePlayer.isEntityAlive() && !this.damagePredicted && !usingBandage) {
               this.countedEggs.clear();
               usingBandage = true;
               this.holdTicks = var5 == 0 ? -1 : 0;
            }

            if (usingBandage && this.holdTicks == 0 && var7 != -1) {
               PacketUtil.processPacket_2(new C09PacketHeldItemChange(var7));
               PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
               this.timer.reset();
            } else if (usingBandage && this.holdTicks > 0 && var7 != -1) {
               PacketUtil.processPacket_2(new C09PacketHeldItemChange(var7));
            }
         }

      }
   }

   public void mergePaperStacks(int var1) {
      for(int var3 = 9; var3 <= 36; ++var3) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
         if (var4 != null && Item.getIdFromItem(var4.getItem()) == Item.getIdFromItem(Items.paper) && var4.stackSize > 40) {
            mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var3, var1, 2, mc.thePlayer);
         }
      }

   }

   public int getPaperCount() {
      for(int var2 = 0; var2 <= 8; ++var2) {
         ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
         if (var3 != null && Item.getIdFromItem(var3.getItem()) == Item.getIdFromItem(Items.paper)) {
            return var3.stackSize;
         }
      }

      return -1;
   }

   public int findPaperSlot() {
      for(int var2 = 0; var2 <= 8; ++var2) {
         ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
         if (var3 != null && Item.getIdFromItem(var3.getItem()) == Item.getIdFromItem(Items.paper)) {
            return var2;
         }
      }

      return -1;
   }
}
