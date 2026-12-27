package exhibition.module.impl.combat;

import client.event.BlockPlaceEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.MovementInputEvent;
import client.event.PlayerMotionEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.MathUtil;
import client.util.PositionSampleBuffer;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.TeamUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class Killaura extends Module {
   public final Setting range = new Setting("RANGE", (double)8.0F, "Maximum throw range.", (double)0.5F, (double)3.0F, (double)20.0F);
   public final Setting smartDelay = new Setting("SMART-DELAY", false, "Adjust throw delay based on distance.");
   public final Setting throwDelay = new Setting("THROW-DELAY", 3, "Delay between throws in ticks.", (double)1.0F, (double)1.0F, (double)15.0F);
   public final Setting prediction = new Setting("PREDICTION", true, "Predicts where the player will be on server side.");
   public final Setting pticks = new Setting("PTICKS", 3, "The amount of ticks to predict.", (double)1.0F, (double)1.0F, (double)10.0F);
   public final Setting pscale = new Setting("PSCALE", (double)1.0F, "The scale of how much prediction is applied.", 0.05, (double)0.0F, (double)2.0F);
   public final Setting teams = new Setting("TEAMS", true, "Ignore teammates.");
   public final Setting invCheck = new Setting("INV-CHECK", true, "Pause while inventory is open.");
   public final Setting bot = new Setting("BOT", true, "Ignore bots.");
   public final Setting aura = new Setting("AURA", true, "Pause while aura has target and in block range.");
   public EntityLivingBase entityLivingBase;
   public int savedSlot = -1;
   public long lastThrowTime;
   public int attackStage;
   public boolean rotationApplied;
   public float[] amountArray;
   public final HashMap hashMap = new HashMap();
   public static final double[] valArray = new double[]{(double)0.0F, (double)0.0F, (double)0.0F};
   public static final long TICK_MS = 50L;

   public Killaura(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.smartDelay, this.throwDelay, this.prediction, this.pticks, this.pscale, this.teams, this.invCheck, this.bot, this.aura});
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class, PlayerMotionEvent.class, MovementInputEvent.class, BlockPlaceEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof MotionUpdateEvent) {
            MotionUpdateEvent var3 = (MotionUpdateEvent)var1;
            if (var3.isPre()) {
               Iterator var4 = mc.theWorld.loadedEntityList.iterator();
               if (var4.hasNext()) {
                  Object var5 = var4.next();
                  if (!(var5 instanceof EntityPlayer)) {
                  }

                  EntityPlayer var6 = (EntityPlayer)var5;
                  if (var6 == mc.thePlayer || !this.isEntityPlayer(var6)) {
                     this.hashMap.remove(var6);
                  }

                  double var7 = var6.posX - var6.lastTickPosX;
                  double var9 = var6.posZ - var6.lastTickPosZ;
                  if (this.hashMap.containsKey(var6)) {
                     ((PositionSampleBuffer)this.hashMap.get(var6)).addSample(var7, var9, mc.thePlayer.ticksExisted);
                  }

                  this.hashMap.put(var6, new PositionSampleBuffer(var7, var9));
               }

               this.hashMap.keySet().removeIf((java.lang.Object p0) -> Killaura.lambda$onEvent$0(((net.minecraft.entity.EntityLivingBase) p0)));
               if ((Boolean)this.invCheck.getValue() && (mc.currentScreen instanceof GuiContainer || mc.thePlayer.openContainer != mc.thePlayer.inventoryContainer)) {
                  this.resetAttack(true);
                  return;
               }

               if (!this.hasProjectile()) {
                  this.resetAttack(true);
                  return;
               }

               KillAura var11 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
               EntityLivingBase var12 = KillAura.getEntityLivingBase_2();
               if (var12 != null && (Boolean)this.aura.getValue()) {
                  double var13 = ((Number)var11.blockRange.getValue()).doubleValue();
                  if (RotationUtil.getDoubleForEntity(var12) <= var13) {
                     this.resetAttack(true);
                     return;
                  }
               }

               switch (this.attackStage) {
                  case 0:
                     if (System.currentTimeMillis() - this.lastThrowTime < (long)this.getThrowDelay() * TICK_MS) {
                        return;
                     }

                     this.entityLivingBase = this.getEntityLivingBase();
                     if (this.entityLivingBase == null) {
                        return;
                     }

                     this.attackStage = 1;
                  case 1:
                     this.equipProjectile();
                     this.attackStage = 2;
                  case 2:
                     this.amountArray = this.getAmountArrayForEntityLivingBase(this.entityLivingBase);
                     if (this.amountArray != null) {
                        Client.silentRotationHandler.setRotation(this.amountArray, 2);
                        this.rotationApplied = true;
                        this.attackStage = 3;
                     }

                     this.attackStage = 4;
                  case 3:
                     this.throwProjectile();
                     this.lastThrowTime = System.currentTimeMillis();
                     this.attackStage = 4;
                  case 4:
                     this.restoreSlot();
                     this.entityLivingBase = null;
                     this.rotationApplied = false;
                     this.amountArray = null;
                     this.attackStage = 0;
                  default:
                     if (this.rotationApplied && this.amountArray != null) {
                        Client.silentRotationHandler.setRotation(this.amountArray, 1);
                     }
               }
            }
         }

      }
   }

   public void resetAttack(boolean var1) {
      if (var1) {
         this.restoreSlot();
      }

      this.entityLivingBase = null;
      this.rotationApplied = false;
      this.amountArray = null;
      this.attackStage = 0;
   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      if (var1 != mc.thePlayer && var1.deathTime <= 0 && var1.isEntityAlive()) {
         if (!(var1 instanceof EntityOtherPlayerMP)) {
            return false;
         } else if (RotationUtil.getDoubleForEntity(var1) > ((Number)this.range.getValue()).doubleValue()) {
            return false;
         } else if (!this.isEntityLivingBase_2(var1)) {
            return false;
         } else {
            EntityPlayer var2 = (EntityPlayer)var1;
            if (FriendManager.isFriend(var2.getName())) {
               return false;
            } else if ((Boolean)this.teams.getValue() && TeamUtils.isEntityPlayer_2(var2)) {
               return false;
            } else {
               return !(Boolean)this.bot.getValue() || !AntiBot.isEntity(var1);
            }
         }
      } else {
         return false;
      }
   }

   public boolean isEntityPlayer(EntityPlayer var1) {
      return var1.ticksExisted > 5 && !FriendManager.isFriend(var1.getName()) && !var1.isInvisible() && (!(Boolean)this.teams.getValue() || !TeamUtils.isEntityPlayer_2(var1)) && (!(Boolean)this.bot.getValue() || !AntiBot.isEntity(var1));
   }

   public boolean isEntityLivingBase_2(EntityLivingBase var1) {
      Vec3 var2 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var3 = new Vec3(var1.posX, var1.posY + (double)var1.height, var1.posZ);
      Vec3 var4 = new Vec3(var1.posX, var1.posY, var1.posZ);
      return mc.theWorld.rayTraceBlocks(var2, var3) == null || mc.theWorld.rayTraceBlocks(var2, var4) == null;
   }

   public EntityLivingBase getEntityLivingBase() {
      ArrayList var2 = new ArrayList();

      for(Object var4 : mc.theWorld.loadedEntityList) {
         if (var4 instanceof EntityLivingBase var5) {
            if (this.isEntityLivingBase(var5)) {
               var2.add(var5);
            }
         }
      }

      if (var2.isEmpty()) {
         return null;
      } else {
         var2.sort(Comparator.comparingDouble(RotationUtil::getDoubleForEntity));
         return (EntityLivingBase)var2.get(0);
      }
   }

   public int getThrowDelay() {
      if (!(Boolean)this.smartDelay.getValue()) {
         return ((Number)this.throwDelay.getValue()).intValue();
      } else if (mc.gameSettings.keyBindBack.isKeyDown()) {
         return 1;
      } else {
         EntityLivingBase var1 = this.entityLivingBase != null ? this.entityLivingBase : this.getEntityLivingBase();
         if (var1 == null) {
            return 1;
         } else {
            double var2 = RotationUtil.getDoubleForEntity(var1);
            if (var2 <= (double)4.5F) {
               return 1;
            } else if (var2 <= (double)6.0F) {
               return 2;
            } else if (var2 <= (double)8.0F) {
               return 3;
            } else if (var2 <= (double)9.0F) {
               return 5;
            } else {
               return var2 <= (double)15.0F ? 8 : 20;
            }
         }
      }
   }

   public boolean hasProjectile() {
      for(int var2 = 0; var2 < 9; ++var2) {
         if (this.isItemStack(mc.thePlayer.inventory.getStackInSlot(var2))) {
            return true;
         }
      }

      return false;
   }

   public boolean isItemStack(ItemStack var1) {
      if (var1 == null) {
         return false;
      } else {
         Item var2 = var1.getItem();
         return var2 instanceof ItemSnowball || var2 instanceof ItemEgg;
      }
   }

   public int findProjectileSlot() {
      for(int var2 = 0; var2 < 9; ++var2) {
         if (this.isItemStack(mc.thePlayer.inventory.getStackInSlot(var2))) {
            return var2;
         }
      }

      return -1;
   }

   public float[] getAmountArrayForEntityLivingBase(EntityLivingBase var1) {
      int var3 = this.getIntForEntityLivingBase(var1);
      double[] var4 = this.computeValArray(var1, var3, ((Number)this.pscale.getValue()).doubleValue());
      double var5 = var1.posX + var4[0];
      double var7 = var1.posY + var4[1];
      double var9 = var1.posZ + var4[2];
      double var11 = var5 - mc.thePlayer.posX;
      double var13 = var9 - mc.thePlayer.posZ;
      double var15 = var7 + (double)var1.getEyeHeight() * 0.7 - (mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight());
      float var17 = (float)(Math.atan2(var13, var11) * (double)180.0F / Math.PI) - 90.0F;
      double var18 = Math.sqrt(var11 * var11 + var13 * var13);
      float var20 = 0.0F;
      double var21 = Double.MAX_VALUE;
      boolean var23 = false;
      float var24 = -90.0F;
      if (var24 < 90.0F) {
         double var25 = this.simulateProjectileDrop(var18, var24);
         double var27 = Math.abs(var25 - var15);
         if (var27 < var21) {
            var20 = var24;
            var23 = true;
         }

         var24 += 0.5F;
      }

      if (!var23) {
         return null;
      } else {
         MovingObjectPosition var30 = mc.theWorld.rayTraceBlocks(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), new Vec3(var5, var7 + (double)var1.getEyeHeight(), var9), false, true, false);
         return var30 != null && var30.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK ? null : new float[]{var17, var20};
      }
   }

   public int getIntForEntityLivingBase(EntityLivingBase var1) {
      if (!(Boolean)this.prediction.getValue()) {
         return 0;
      } else {
         int var2 = ((Number)this.pticks.getValue()).intValue();
         double var3 = RotationUtil.getDoubleForEntity(var1);
         int var5 = (int)Math.ceil(var3 / (double)1.5F);
         int var6 = 0;

         try {
            if (mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null) {
               var6 = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).N() / 50;
            }
         } catch (Exception var8) {
         }

         return Math.max(var2, var5 + var6 + 1);
      }
   }

   public double simulateProjectileDrop(double var1, float var3) {
      double var5 = (double)1.5F;
      double var7 = -Math.sin(Math.toRadians((double)var3)) * var5;
      double var9 = Math.cos(Math.toRadians((double)var3)) * var5;
      double var11 = (double)0.0F;
      double var13 = (double)0.0F;

      for(int var15 = 0; var15 < 100; ++var15) {
         var11 += var9;
         var13 += var7;
         var9 *= 0.99;
         var7 *= 0.99;
         var7 -= 0.03;
         if (var11 >= var1) {
            return var13;
         }
      }

      return var13;
   }

   public void equipProjectile() {
      int var1 = this.findProjectileSlot();
      if (var1 != -1) {
         this.savedSlot = mc.thePlayer.inventory.currentItem;
         if (this.savedSlot != var1) {
            mc.thePlayer.inventory.currentItem = var1;
            PacketUtil.processPacket_2(new C09PacketHeldItemChange(var1));
         }
      }

   }

   public void restoreSlot() {
      if (this.savedSlot != -1) {
         mc.thePlayer.inventory.currentItem = this.savedSlot;
         PacketUtil.processPacket_2(new C09PacketHeldItemChange(this.savedSlot));
         this.savedSlot = -1;
      }

   }

   public void throwProjectile() {
      int var1 = this.findProjectileSlot();
      if (var1 != -1) {
         ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
         if (this.isItemStack(var2)) {
            PacketUtil.processPacket_2(new C08PacketPlayerBlockPlacement(var2));
         }

      }
   }

   public double[] computeValArray(EntityLivingBase var1, int var2, double var3) {
      if ((Boolean)this.prediction.getValue() && this.hashMap.containsKey(var1)) {
         PositionSampleBuffer var6 = (PositionSampleBuffer)this.hashMap.get(var1);
         double[] var7 = var6.getValArray();
         double var8 = var1.posY - var1.lastTickPosY;
         if (MathUtil.round(var8, 1) != (double)0.0F || !var1.onGround) {
            var8 -= 0.08;
            var8 *= (double)0.98F;
         }

         if (var8 >= (double)0.5F) {
            var8 = (double)0.0F;
         }

         double var12 = (double)0.0F;
         double var14 = (double)0.0F;
         double var16 = (double)0.0F;
         double var18 = (double)0.0F;
         int var20 = 0;
         if (var20 < var2) {
            double var21 = var7[0] * (double)var20;
            double var23 = var7[1] * (double)var20;
            double var25 = var8;
            AxisAlignedBB var27 = var1.getEntityBoundingBox();
            AxisAlignedBB var28 = (new AxisAlignedBB(var27.minX, var27.minY, var27.minZ, var27.maxX, var27.maxY, var27.maxZ)).offset(var21, var12, var23);
            List var29 = mc.theWorld.getCollidingBoundingBoxes(var1, var28.addCoord((double)0.0F, var8, (double)0.0F));
            Iterator var30 = var29.iterator();
            if (var30.hasNext()) {
               AxisAlignedBB var31 = (AxisAlignedBB)var30.next();
               var25 = var31.X(var28, var8);
            }

            double var10000 = var12 + var25;
            var14 = var21;
            var16 = var25;
            var18 = var23;
            var25 -= 0.08;
            var25 *= (double)0.98F;
            ++var20;
         }

         return new double[]{var14 * var3, var16 * var3, var18 * var3};
      } else {
         return valArray;
      }
   }

   public void onEnable() {
      this.resetAttack(true);
      this.lastThrowTime = 0L;
      this.hashMap.clear();
   }

   public void onDisable() {
      this.resetAttack(true);
      this.hashMap.clear();
   }

   public static boolean lambda$onEvent$0(EntityLivingBase var0) {
      return !mc.theWorld.loadedEntityList.contains(var0);
   }
}
