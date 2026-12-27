package exhibition.module.impl.render;

import client.event.EntityRenderEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.HealthUtil;
import client.util.RenderPoint;
import client.util.RenderUtil;
import client.util.Setting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class Tags extends Module {
   public final Setting armor = new Setting("ARMOR", false, "Shows armor.");
   public final Setting scale = new Setting("SCALE", 1, "Scales the tags.", 0.1, (double)0.5F, (double)5.0F);
   public final RenderPoint renderPoint = new RenderPoint(new double[3]);

   public Tags(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.armor, this.scale});
   }

   @EventSubscribe(
      x = {Render3DEvent.class, EntityRenderEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render3DEvent var3) {
         for(EntityPlayer var5 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.T())) {
            if (var5 != mc.thePlayer && var5.canBeCollidedWith() && !var5.isInvisible()) {
               double var6 = var5.lastTickPosX + (var5.posX - var5.lastTickPosX) * (double)var3.partialTicks - RenderManager.P;
               double var8 = var5.lastTickPosY + (var5.posY - var5.lastTickPosY) * (double)var3.partialTicks - RenderManager.g;
               double var10 = var5.lastTickPosZ + (var5.posZ - var5.lastTickPosZ) * (double)var3.partialTicks - RenderManager.m;
               RenderUtil.projectToRenderPoint(var6, var8 + (double)1.35F, var10, this.renderPoint);
               if (!(this.renderPoint.valArray[2] >= (double)1.0F)) {
                  this.renderTag(var5, var6, var8, var10);
               }
            }
         }
      }

      if (var1 instanceof EntityRenderEvent) {
         EntityRenderEvent var12 = (EntityRenderEvent)var1.getEvent();
         if (var12.getEntity() instanceof EntityPlayer) {
            var1.setCancelled(true);
         }
      }

   }

   public void renderTag(EntityPlayer var1, double var2, double var4, double var6) {
      double var9 = var4 + (var1.isSneaking() ? (double)0.5F : 0.7);
      double var11 = (double)this.getFloatForEntityPlayer(var1) * -0.01 * ((Number)this.scale.getValue()).doubleValue();
      GlStateManager.pushMatrix();
      GL11.glEnable(3042);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.translate((float)var2, (float)var9 + 1.35F, (float)var6);
      GL11.glNormal3f(0.0F, 2.0F, 0.0F);
      GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
      float var13 = mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F;
      GlStateManager.rotate(RenderManager.e, var13, 0.0F, 0.0F);
      GL11.glScaled(var11, var11, var11);
      GlStateManager.disableLighting();
      String var14 = var1.getDisplayName().getFormattedText();
      int var15 = 12 + mc.fontRendererObj.FONT_HEIGHT;
      int var16 = mc.fontRendererObj.getStringWidthCached(var14);
      int var17 = Math.max(mc.fontRendererObj.getStringWidthCached(var14), 75);
      RenderUtil.drawRectImmediate((double)((float)(-var17) / 2.0F - 2.0F), (double)(-var15), (double)((float)var17 / 2.0F + 2.0F), (double)0.0F, -1728052224);
      int var18 = -1;
      String var19 = var14;
      if (FriendManager.isFriend(var1.getName()) && !FriendManager.getFriendAlias(var1.getName()).equals("null")) {
         var18 = 6083583;
         var19 = FriendManager.getFriendAlias(var1.getName());
      }

      mc.fontRendererObj.drawStringWithShadow(var19, (double)((float)(-var16) / 2.0F), (double)(-var15 + 2), var18);
      float var20 = Float.isNaN(var1.getHealth()) ? 0.0F : var1.getHealth();
      float var21 = 0.33333334F;
      float var22 = var1.getAbsorptionAmount();
      float var23 = var20 / (HealthUtil.getFloatForEntityLivingBase(var1) + var22);
      float var24 = HealthUtil.getFloatForEntityLivingBase_2(var1);
      int var25 = MathHelper.hsvToRGB(var21 * var24, 0.8F, 1.0F);
      double var26 = (double)((float)(var17 - 2) * var23);
      double var28 = (double)((float)(-var17) / 2.0F);
      RenderUtil.drawBorderedRect(var28, (double)-9.0F, var28 + (double)var17, (double)-2.0F, (double)1.0F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0));
      RenderUtil.drawRectImmediate(var28 + (double)1.0F + var26, (double)-8.0F, var28 + (double)var17 - (double)1.0F, (double)-3.0F, ColorUtil.withAlpha(var25, 35));
      RenderUtil.drawRectImmediate(var28 + (double)1.0F, (double)-8.0F, var28 + (double)1.0F + var26, (double)-3.0F, ColorUtil.withAlpha(var25, 255));
      if (var22 > 0.0F) {
         double var30 = (double)((float)(var17 - 2) * (var22 / (HealthUtil.getFloatForEntityLivingBase(var1) + var22)));
         RenderUtil.drawRectImmediate(var28 + (double)1.0F + var26, (double)-8.0F, var28 + var26 + (double)1.0F + var30, (double)-3.0F, -1912624640);
      }

      for(int var33 = 1; var33 < 10; ++var33) {
         double var31 = (double)((float)var17 / 10.0F * (float)var33);
         RenderUtil.drawRectImmediate(var28 + var31, (double)-9.0F, var28 + var31 + (double)1.0F, (double)-2.0F, ColorUtil.grayscale(0));
      }

      String var34 = "";
      if (var24 <= var21 * 2.0F) {
         var34 = var34 + "§l" + this.getStringForEntityPlayer(var1) + "§c❤";
      }

      if (var22 > 0.0F) {
         var34 = var34 + "§r§l" + (int)(var22 / 2.0F) + "§6❤";
      }

      if (!var34.equals("")) {
         GlStateManager.pushMatrix();
         GlStateManager.translate(var28 + (double)1.0F + var26, (double)-3.0F, (double)0.0F);
         GlStateManager.scale((double)0.75F, (double)0.75F, (double)1.0F);
         RenderUtil.drawOutlinedText(var34, (float)(-mc.fontRendererObj.getStringWidthCached(var34)) / 2.0F, 0.0F, var18);
         GlStateManager.popMatrix();
      }

      GlStateManager.disableBlend();
      if ((Boolean)this.armor.getValue()) {
         this.processEntityPlayer(var1);
      }

      GlStateManager.enableBlend();
      GL11.glColor3d((double)1.0F, (double)1.0F, (double)1.0F);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glPopMatrix();
   }

   public void processEntityPlayer(EntityPlayer var1) {
      int var3 = 0;

      for(ItemStack var7 : var1.inventory.armorInventory) {
         if (var7 != null) {
            var3 -= 8;
         }
      }

      if (var1.getHeldItem() != null) {
         var3 -= 8;
         ItemStack var9 = var1.getHeldItem().copy();
         if (var9.hasEffect() && (var9.getItem() instanceof ItemTool || var9.getItem() instanceof ItemArmor)) {
            var9.stackSize = 1;
         }

         this.renderItem(var9, var3, -37);
         var3 += 16;
      }

      ItemStack[] var10 = var1.inventory.armorInventory;

      for(int var11 = 3; var11 >= 0; --var11) {
         ItemStack var12 = var10[var11];
         if (var12 != null) {
            this.renderItem(var12, var3, -37);
            var3 += 16;
         }
      }

   }

   public String getStringForEntityPlayer(EntityPlayer var1) {
      float var10000 = Float.isNaN(var1.getHealth()) ? 0.0F : var1.getHealth() / 2.0F;
      return "" + (int)var10000;
   }

   public float getFloatForEntityPlayer(EntityPlayer var1) {
      EntityPlayerSP var2 = mc.thePlayer;
      double var3 = (double)(((Entity)var2).getDistanceToEntity(var1) / 5.0F);
      return var3 <= (double)2.0F ? 1.3F : (float)var3;
   }

   public void renderItem(ItemStack var1, int var2, int var3) {
      GlStateManager.pushMatrix();
      GlStateManager.disableAlpha();
      GlStateManager.clear(256);
      mc.getRenderItem().zLevel = -150.0F;
      mc.getRenderItem().renderItemAndEffectIntoGUI(var1, var2, var3);
      mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var1, var2, var3);
      mc.getRenderItem().zLevel = 0.0F;
      GlStateManager.disableBlend();
      GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
      GlStateManager.disableDepth();
      GlStateManager.disableLighting();
      this.renderEnchantments(var1, var2, var3);
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.enableAlpha();
      GlStateManager.popMatrix();
   }

   public void renderEnchantments(ItemStack var1, int var2, int var3) {
      int var4 = var3 - 24;
      if (var1.getEnchantmentTagList() != null && var1.getEnchantmentTagList().tagCount() >= 6) {
         mc.fontRendererObj.drawStringWithShadow("god", (double)(var2 * 2), (double)var4, 16711680);
      } else {
         if (var1.getItem() instanceof ItemArmor) {
            int var5 = EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var1);
            int var6 = EnchantmentHelper.getEnchantmentLevel(Enchantment.c.effectId, var1);
            int var7 = EnchantmentHelper.getEnchantmentLevel(Enchantment.i.effectId, var1);
            int var8 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, var1);
            int var9 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var1);
            int var10 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var1);
            if (var5 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pr" + var5, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var6 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pp" + var6, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var7 > 0) {
               mc.fontRendererObj.drawStringWithShadow("bp" + var7, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var8 > 0) {
               mc.fontRendererObj.drawStringWithShadow("fp" + var8, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var9 > 0) {
               mc.fontRendererObj.drawStringWithShadow("t" + var9, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var10 > 0) {
               mc.fontRendererObj.drawStringWithShadow("u" + var10, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }
         }

         if (var1.getItem() instanceof ItemBow) {
            int var11 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var1);
            int var14 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var1);
            int var17 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var1);
            int var20 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var1);
            if (var11 > 0) {
               mc.fontRendererObj.drawStringWithShadow("po" + var11, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var14 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pu" + var14, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var17 > 0) {
               mc.fontRendererObj.drawStringWithShadow("f" + var17, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var20 > 0) {
               mc.fontRendererObj.drawStringWithShadow("u" + var20, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }
         }

         if (var1.getItem() instanceof ItemSword) {
            int var12 = EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var1);
            int var15 = EnchantmentHelper.getEnchantmentLevel(Enchantment.H.effectId, var1);
            int var18 = EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var1);
            int var21 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var1);
            if (var12 > 0) {
               mc.fontRendererObj.drawStringWithShadow("sh" + var12, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var15 > 0) {
               mc.fontRendererObj.drawStringWithShadow("kn" + var15, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var18 > 0) {
               mc.fontRendererObj.drawStringWithShadow("f" + var18, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var21 > 0) {
               mc.fontRendererObj.drawStringWithShadow("ub" + var21, (double)(var2 * 2), (double)var4, -1052689);
            }
         }

         if (var1.getItem() instanceof ItemTool) {
            int var13 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var1);
            int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.X.effectId, var1);
            int var19 = EnchantmentHelper.getEnchantmentLevel(Enchantment.q.effectId, var1);
            int var22 = EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, var1);
            if (var16 > 0) {
               mc.fontRendererObj.drawStringWithShadow("eff" + var16, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var19 > 0) {
               mc.fontRendererObj.drawStringWithShadow("fo" + var19, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var22 > 0) {
               mc.fontRendererObj.drawStringWithShadow("st" + var22, (double)(var2 * 2), (double)var4, -1052689);
               var4 += 8;
            }

            if (var13 > 0) {
               mc.fontRendererObj.drawStringWithShadow("ub" + var13, (double)(var2 * 2), (double)var4, -1052689);
            }
         }

         if (var1.getItem() == Items.golden_apple && var1.hasEffect()) {
            mc.fontRendererObj.drawStringWithShadow("god", (double)(var2 * 2), (double)var4, -1052689);
         }

      }
   }
}
