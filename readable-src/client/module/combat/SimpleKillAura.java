package client.module.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.CombatUtil;
import client.util.ItemUtil;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.TeamUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.network.play.client.C0APacketAnimation;

public class SimpleKillAura extends Module {
   public Setting range = new Setting("Range", 4.2, "Maximum targeting range.", 0.1, (double)1.0F, (double)8.0F);
   public Setting fov = new Setting("FOV", 85, "Field of view for targeting.", (double)1.0F, (double)10.0F, (double)360.0F);
   public Setting rotation = new Setting("ROTATION", true, "rotate to target.");
   public Setting swing = new Setting("SWING", true, "show swing animations.");
   public final ArrayList arrayList = new ArrayList();
   public final ArrayList arrayList_2 = new ArrayList();
   public EntityFireball entityFireball = null;

   public SimpleKillAura(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.range, this.fov, this.rotation, this.swing});
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {GameTickEvent.class, MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var3) {
         if (var3.isPreTick()) {
            List var4 = (List)mc.theWorld.loadedEntityList.stream().filter((java.lang.Object p0) -> SimpleKillAura.lambda$onEvent$0(((net.minecraft.entity.Entity) p0))).map((java.lang.Object p0) -> SimpleKillAura.lambda$onEvent$1(((net.minecraft.entity.Entity) p0))).collect(Collectors.toList());
            this.arrayList.removeIf((java.lang.Object p0) -> SimpleKillAura.lambda$onEvent$2((java.util.List)null, ((net.minecraft.entity.projectile.EntityFireball) p0)));
            this.arrayList_2.removeIf((java.lang.Object p0) -> SimpleKillAura.lambda$onEvent$3((java.util.List)null, ((net.minecraft.entity.projectile.EntityFireball) p0)));

            for(EntityFireball var6 : client.util.DecompilerRuntime.<EntityFireball>asIterable(var4)) {
               if (!this.arrayList.contains(var6) && !this.arrayList_2.contains(var6)) {
                  if (RotationUtil.getDoubleForEntity(var6) > (double)3.0F) {
                     this.arrayList.add(var6);
                  } else {
                     this.arrayList_2.add(var6);
                  }
               }
            }

            if (mc.thePlayer.capabilities.allowFlying) {
               this.entityFireball = null;
            } else {
               this.entityFireball = (EntityFireball)this.arrayList.stream().filter((java.lang.Object p0) -> this.isEntityFireball(((net.minecraft.entity.projectile.EntityFireball) p0))).min(Comparator.comparingDouble((java.lang.Object p0) -> RotationUtil.getDoubleForEntity(((net.minecraft.entity.Entity) p0)))).orElse((Object)null);
            }
         }
      }

      if (var1 instanceof MotionUpdateEvent var7) {
         if (var7.isPre()) {
            EntityFireball var8 = this.entityFireball;
            if (TeamUtils.isEntity(var8)) {
               float[] var9 = RotationUtil.computeAmountArray(this.entityFireball.getEntityBoundingBox(), Client.silentRotationHandler.amountArray[0], Client.silentRotationHandler.amountArray[1], 180.0F, 0.0F);
               if ((Boolean)this.rotation.getValue() && !ItemUtil.isHoldingBlock() && !ItemUtil.isHoldingBow() && !ItemUtil.isHoldingFireball()) {
                  Client.silentRotationHandler.setRotation(var9);
               }

               if (!Client.packetActionTracker.usedEntity && !Client.packetActionTracker.diggingBlock && !Client.packetActionTracker.placedBlock) {
                  this.performSwing();
                  if (RotationUtil.getDoubleForEntity(this.entityFireball) <= (double)((Number)this.range.getValue()).floatValue()) {
                     PacketUtil.processPacket_2(new C02PacketUseEntity(this.entityFireball, C02PacketUseEntity$Action.ATTACK));
                     CombatUtil.processEntity(this.entityFireball);
                  }
               }
            }
         }
      }

   }

   public boolean isEntityFireball(EntityFireball var1) {
      return !var1.getEntityBoundingBox().hasNaN() && RotationUtil.getDoubleForEntity(var1) <= ((Number)this.range.getValue()).doubleValue() + (double)3.0F && RotationUtil.getFloatForEntity(var1) <= ((Number)this.fov.getValue()).floatValue();
   }

   public void performSwing() {
      if ((Boolean)this.swing.getValue()) {
         mc.thePlayer.swingItem();
      } else {
         PacketUtil.processPacket_2(new C0APacketAnimation());
      }

   }

   public static boolean lambda$onEvent$3(List var0, EntityFireball var1) {
      return !var0.contains(var1);
   }

   public static boolean lambda$onEvent$2(List var0, EntityFireball var1) {
      return !var0.contains(var1);
   }

   public static EntityFireball lambda$onEvent$1(Entity var0) {
      return (EntityFireball)var0;
   }

   public static boolean lambda$onEvent$0(Entity var0) {
      return var0 instanceof EntityFireball;
   }
}
