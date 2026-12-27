package client.module.player;

import client.event.BlockDamageEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity$Action;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class AutoToolLegacy extends Module {
   public boolean isToolSelected;
   public BlockPos blockPos;
   public EnumFacing facing;
   public int bestSlot;
   public ItemStack itemStack;
   public float currentBlockSpeed;
   public float bestToolSpeed;
   public float miningProgress;
   public static Entity entity;

   public AutoToolLegacy(ModuleInfo var1) {
      super(var1);
   }

   public int getIntForBlock(Block var1) {
      int var3 = 9;
      float var4 = 0.0F;

      for(int var5 = 9; var5 <= 35; ++var5) {
         if (mc.thePlayer.inventoryContainer.getSlot(var5).getHasStack()) {
            ItemStack var6 = mc.thePlayer.inventoryContainer.getSlot(var5).getStack();
            float var7 = var6.getStrVsBlock(var1);
            if (var7 >= var4) {
               var4 = var7;
               var3 = var5;
            }
         }
      }

      return var3;
   }

   public float getFloatForBlock(Block var1) {
      ItemStack var3 = mc.thePlayer.inventoryContainer.getSlot(this.getIntForBlock(mc.theWorld.getBlockState(this.blockPos).getBlock())).getStack();
      float var4 = var3.getStrVsBlock(mc.theWorld.getBlockState(this.blockPos).getBlock());
      if (var4 > 1.0F) {
         int var5 = EnchantmentHelper.a(mc.thePlayer);
         if (var5 > 0 && var3 != null) {
            var4 += (float)(var5 * var5 + 1);
         }
      }

      if (mc.thePlayer.isPotionActive(Potion.digSpeed)) {
         var4 *= 1.0F + (float)(mc.thePlayer.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (mc.thePlayer.isPotionActive(Potion.digSlowdown)) {
         float var6 = 1.0F;
         switch (mc.thePlayer.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
            case 0 -> var6 = 0.3F;
            case 1 -> var6 = 0.09F;
            case 2 -> var6 = 0.0027F;
            default -> var6 = 8.1E-4F;
         }

         var4 *= var6;
      }

      if (mc.thePlayer.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(mc.thePlayer)) {
         var4 /= 5.0F;
      }

      if (!mc.thePlayer.onGround) {
         var4 /= 5.0F;
      }

      return var4;
   }

   @EventSubscribe(
      x = {PacketEvent.class, BlockDamageEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PacketEvent var2) {
         if (var2.isOutbound() && var2.getPacket() instanceof C02PacketUseEntity) {
            C02PacketUseEntity var3 = (C02PacketUseEntity)var2.getPacket();
            if (var3.getAction() == C02PacketUseEntity$Action.ATTACK) {
               if (entity == null) {
                  entity = var3.getEntityFromWorld(mc.theWorld);
               }

               if (entity != null) {
                  mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, 9, mc.thePlayer.inventory.currentItem, 2, mc.thePlayer);
                  mc.playerController.updateController();
                  PacketUtil.processPacket(new C02PacketUseEntity(entity, C02PacketUseEntity$Action.ATTACK));
                  mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, 9, mc.thePlayer.inventory.currentItem, 2, mc.thePlayer);
                  mc.playerController.updateController();
                  entity = null;
               }
            }
         }
      }

   }
}
