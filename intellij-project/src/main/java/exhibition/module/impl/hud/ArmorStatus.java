package exhibition.module.impl.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class ArmorStatus extends Module {
   public ArmorStatus(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      RenderGuiEvent var3 = (RenderGuiEvent)var1.getEvent();
      GL11.glPushMatrix();
      boolean var4 = Client.getModuleManager().isClass(BetterHotbar.class);
      byte var5 = 65;
      if (var4) {
         GlStateManager.translate(0.0F, (float)(-var5), 0.0F);
      }

      ArrayList var6 = new ArrayList();
      boolean var7 = mc.thePlayer.isEntityAlive() && mc.thePlayer.isInsideOfMaterial(Material.water);
      int var8 = -3;

      for(int var9 = 3; var9 >= 0; --var9) {
         ItemStack var10 = mc.thePlayer.inventory.armorInventory[var9];
         if (var10 != null) {
            var6.add(var10);
         }
      }

      int var30 = mc.thePlayer.capabilities.isCreativeMode ? 39 : (var7 ? 65 : 55);
      if (mc.thePlayer.getCurrentEquippedItem() != null) {
         var6.add(mc.thePlayer.getCurrentEquippedItem());
      }

      RenderHelper.enableGUIStandardItemLighting();

      for(ItemStack var11 : client.util.DecompilerRuntime.<ItemStack>asIterable(var6)) {
         if (mc.theWorld != null) {
            var8 += 16;
         }

         GlStateManager.pushMatrix();
         GlStateManager.disableAlpha();
         GlStateManager.clear(256);
         mc.getRenderItem().zLevel = -150.0F;
         mc.getRenderItem().renderItemAndEffectIntoGUI(var11, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var3.getScaledResolution().getScaledHeight() - var30);
         mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var11, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var3.getScaledResolution().getScaledHeight() - var30);
         mc.getRenderItem().zLevel = 0.0F;
         int var12 = var3.getScaledResolution().getScaledHeight() - var30;
         if (var11.getItem() instanceof ItemSword) {
            int var13 = EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var11);
            int var14 = EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var11);
            int var15 = EnchantmentHelper.getEnchantmentLevel(Enchantment.H.effectId, var11);
            int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var11);
            if (var13 > 0) {
               renderEnchantmentText("S" + getEnchantmentColor(var13) + var13, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var14 > 0) {
               renderEnchantmentText("F" + getEnchantmentColor(var14) + var14, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var15 > 0) {
               renderEnchantmentText("K" + getEnchantmentColor(var15) + var15, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var16 > 0) {
               renderEnchantmentText("U" + getEnchantmentColor(var16) + var16, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }
         } else if (var11.getItem() instanceof ItemArmor) {
            int var32 = EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var11);
            int var35 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var11);
            int var38 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var11);
            if (var32 > 0) {
               renderEnchantmentText("P" + getEnchantmentColor(var32) + var32, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var35 > 0) {
               renderEnchantmentText("T" + getEnchantmentColor(var35) + var35, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var38 > 0) {
               renderEnchantmentText("U" + getEnchantmentColor(var38) + var38, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
            }
         } else if (var11.getItem() instanceof ItemBow) {
            int var33 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var11);
            int var36 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var11);
            int var39 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var11);
            if (var33 > 0) {
               String var27 = getEnchantmentColor(var33);
               renderEnchantmentText("Pow" + var27 + var33, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var36 > 0) {
               String var29 = getEnchantmentColor(var36);
               renderEnchantmentText("Pun" + var29 + var36, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
               var12 = (int)((float)var12 + 4.5F);
            }

            if (var39 > 0) {
               renderEnchantmentText("F" + getEnchantmentColor(var39) + var39, var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
            }
         } else if (var11.getRarity() == EnumRarity.EPIC) {
            renderEnchantmentText("§6§lGod", var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4, var12);
         }

         boolean var34 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
         if (var34 && HypixelUtil.isItemStack(var11)) {
            List var37 = HypixelUtil.getListForItemStack(var11);
            ArrayList var40 = new ArrayList();
            int var41 = 0;

            for(String var18 : client.util.DecompilerRuntime.<String>asIterable(var37)) {
               boolean var19 = var18.contains("Mind Assault") || var18.contains("Retro") || var18.contains("Stun") || var18.contains("Funky") || var18.contains("Protection III") || var18.contains("Wrath I") || var18.contains("Duelist I") || var18.contains("Bruiser") || var18.contains("David") || var18.contains("Somber") || var18.contains("Billionaire I") || var18.contains("Hemorrhage") || var18.contains("Mirror") || var18.contains("Evil Within") || var18.contains("Venom") || var18.contains("Gamble") || var18.contains("Crush") || var18.contains("Solitude") || var18.contains("Peroxide") || var18.contains("Diamond Allergy") || var18.contains("Hunt the Hunter") || var18.contains("Regularity");
               int var20 = 1;
               if (var18.length() > 1) {
                  StringBuilder var21 = new StringBuilder();

                  for(String var25 : StringUtils.j(var18).replace("§f§7§9", "").replace("“", "").replace("”", "").replace("\"", "").replace("(", "").split(" ")) {
                     if (!var25.contains("RARE") && var25.length() >= 1) {
                        if (!var25.startsWith("II")) {
                           var21.append(var25.charAt(0));
                        } else {
                           var20 += var25.equals("II") ? 1 : 2;
                        }
                     }
                  }

                  if (!var21.toString().equals("")) {
                     var40.add((var19 ? "§c§l" : "§e§l") + String.valueOf(var21) + getEnchantmentColor(var20) + "§l" + var20);
                  }
               }
            }

            var40.sort(Comparator.comparingInt(String::length));

            for(String var43 : client.util.DecompilerRuntime.<String>asIterable(var40)) {
               GlStateManager.pushMatrix();
               GlStateManager.disableDepth();
               Client.tTFFontRenderer_9.drawStringWithOutline(var43, (double)(var8 + var3.getScaledResolution().getScaledWidth() / 2 - 4), (double)(var12 + var41), -1, ColorUtil.grayscale(0, 255));
               GlStateManager.enableDepth();
               GlStateManager.popMatrix();
               var41 += 5;
            }
         }

         GlStateManager.disableBlend();
         GlStateManager.disableLighting();
         GlStateManager.enableAlpha();
         GlStateManager.popMatrix();
      }

      RenderHelper.disableStandardItemLighting();
      if (var4) {
         GlStateManager.translate(0.0F, 90.0F, 0.0F);
      }

      GL11.glPopMatrix();
   }

   public static String getEnchantmentColor(int var0) {
      switch (var0) {
         case 1 -> {
            return "§f";
         }
         case 2 -> {
            return "§a";
         }
         case 3 -> {
            return "§3";
         }
         case 4 -> {
            return "§4";
         }
         case 5 -> {
            return "§6";
         }
         default -> {
            return "§f";
         }
      }
   }

   public static void renderEnchantmentText(String var0, int var1, int var2) {
      GlStateManager.pushMatrix();
      GlStateManager.disableDepth();
      Client.tTFFontRendererArray[2].drawStringWithOutline(var0, (double)var1, (double)var2, -1, ColorUtil.grayscale(0, 200));
      GlStateManager.enableDepth();
      GlStateManager.popMatrix();
   }
}
