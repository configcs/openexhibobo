package exhibition.module.impl.render;

import client.event.EntityRenderEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.management.NickDetectorManager;
import client.management.TargetManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderPoint;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.TeamUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class Nametags extends Module {
   public List trackedPlayers = new ArrayList();
   public Map renderPoints = new HashMap();
   public String invisiblesKey = "INVISIBLES";
   public String opacityKey = "OPACITY";
   public String botsKey = "BOTS";
   public String modeKey = "MODE";
   public ModeSetting modeSetting = new ModeSetting("Show Armor", "Hover", new String[]{"Never", "Hover", "Always", "Priority Only"});
   public ModeSetting modeSetting_2 = new ModeSetting("Show Health", "Hover", new String[]{"Never", "Hover", "Always", "Priority Only"});
   public ModeSetting renderMode = new ModeSetting("Mode", "2D", new String[]{"2D", "3D"});
   public Setting distance = new Setting("DISTANCE", false, "Show distance before name.");
   public Setting pitMode = new Setting("PIT-MODE", true, "Does not render on players in The Pit Spawn.");
   public Setting priorityOnly = new Setting("PRIORITY-ONLY", false, "Only renders players who are priority.");
   public final RenderPoint renderPoint = new RenderPoint(new double[]{(double)-1337.0F, (double)-1337.0F, (double)-1337.0F, (double)-1337.0F});

   public Nametags(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.pitMode);
      this.settingMap.put("ARMOR", new Setting("ARMOR", this.modeSetting, "Render method for armor."));
      this.settingMap.put("HEALTH", new Setting("HEALTH", this.modeSetting_2, "Render method for health."));
      this.settingMap.put(this.invisiblesKey, new Setting(this.invisiblesKey, false, "Show invisibles."));
      this.settingMap.put(this.opacityKey, new Setting(this.opacityKey, false, "Lowers in opacity the farther away from screen center."));
      this.settingMap.put("DISTANCE", this.distance);
      this.settingMap.put(this.botsKey, new Setting(this.botsKey, true, "Informs you if an entity is considered a bot by AntiBot."));
      this.settingMap.put(this.modeKey, new Setting(this.modeKey, this.renderMode, "Choose between 2D and 3D rendering."));
      this.isSetting(this.priorityOnly);
   }

   public Category getCategory() {
      return Category.category_5;
   }

   @EventSubscribe(
      x = {Render3DEvent.class, RenderGuiEvent.class, EntityRenderEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerTickEvent) {
         this.trackedPlayers.clear();

         for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
            if (var4 instanceof EntityPlayer) {
               this.trackedPlayers.add((EntityPlayer)var4);
            }
         }
      }

      if (var1 instanceof EntityRenderEvent) {
         EntityRenderEvent var98 = (EntityRenderEvent)var1.getEvent();
         if (var98.getEntity() instanceof EntityPlayer) {
            EntityPlayer var100 = (EntityPlayer)var98.getEntity();
            if (this.renderPoints.containsKey(var100)) {
               var1.setCancelled(true);
               return;
            }

            boolean var5 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT") && (Boolean)this.pitMode.getValue();
            boolean var6 = TargetESP.isEntityPlayer(var100) || FriendManager.isFriend(var100.getName()) || NickDetectorManager.INSTANCE.isNickname(var100.getName());
            if (var5 && !var6) {
               double var7 = var100.posX;
               double var9 = var100.posY;
               double var11 = var100.posZ;
               if (var9 > Client.INSTANCE.pitSpawnY && var7 < (double)30.0F && var7 > (double)-30.0F && var11 < (double)30.0F && var11 > (double)-30.0F) {
                  return;
               }
            }

            if ((Boolean)this.priorityOnly.getValue() && !var6) {
               return;
            }

            var1.setCancelled(true);
         }
      }

      if (var1 instanceof Render3DEvent) {
         try {
            if (this.renderMode.getText_2().equals("3D")) {
               this.render3DNametags();
            } else {
               this.update2DProjections();
            }
         } catch (Exception var97) {
         }
      }

      if (var1 instanceof RenderGuiEvent var99) {
         ScaledResolution var101 = new ScaledResolution(mc);
         TTFFontRenderer var102 = Client.tTFFontRendererArray[3];

         for(EntityPlayer var104 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.renderPoints.keySet())) {
            double[] var8 = ((RenderPoint)this.renderPoints.getOrDefault(var104, this.renderPoint)).valArray;
            if (!(var8[2] < (double)0.0F) && !(var8[2] >= (double)1.0F)) {
               boolean var105 = TargetManager.isEntityPlayer(var104);
               boolean var10 = TeamUtils.isEntityLivingBase(mc.thePlayer, var104);
               boolean var106 = var105 || TargetESP.isEntityPlayer(var104) || FriendManager.isFriend(var104.getName());
               boolean var12 = false;
               if (!var106 && NickDetectorManager.INSTANCE.isNickname(var104.getName())) {
                  var12 = true;
                  var106 = true;
               }

               GlStateManager.pushMatrix();
               GlStateManager.translate(var8[0] / (double)var101.getScaleFactor(), var8[1] / (double)var101.getScaleFactor(), (double)0.0F);
               this.applyZoomScale();
               double var13 = var104.lastTickPosX + (var104.posX - var104.lastTickPosX) * (double)mc.timer.renderPartialTicks;
               double var15 = var104.lastTickPosY + (var104.posY - var104.lastTickPosY) * (double)mc.timer.renderPartialTicks;
               double var17 = var104.lastTickPosZ + (var104.posZ - var104.lastTickPosZ) * (double)mc.timer.renderPartialTicks;
               double var19 = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * (double)mc.timer.renderPartialTicks;
               double var21 = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * (double)mc.timer.renderPartialTicks;
               double var23 = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * (double)mc.timer.renderPartialTicks;
               double var25 = var19 - var13;
               double var27 = var21 - var15;
               double var29 = var23 - var17;
               double var31 = (double)MathHelper.sqrt_double(var25 * var25 + var27 * var27 + var29 * var29);
               if (var31 <= (double)4.0F) {
                  double var33 = Math.max(Math.min(((double)4.0F - var31) / (double)2.75F, (double)1.0F), (double)0.0F);
                  GlStateManager.scale((double)1.0F + (double)1.25F * var33, (double)1.0F + (double)1.25F * var33, (double)1.0F + (double)1.25F * var33);
               } else {
                  double var107 = (double)var99.getScaledResolution().getScaledWidth() / (double)2.0F;
                  double var35 = (double)var99.getScaledResolution().getScaledHeight() / (double)2.0F + (double)11.0F;
                  double var37 = var8[0] / (double)var101.getScaleFactor();
                  double var39 = var8[1] / (double)var101.getScaleFactor();
                  double var41 = Math.abs(var107 - var37);
                  double var43 = Math.abs(var35 - var39);
                  double var45 = Math.hypot(var41, var43);
                  if (var45 < (double)20.0F) {
                     double var47 = ((double)20.0F - var45) / (double)15.0F;
                     var47 = Math.max(Math.min(var47, (double)1.0F), (double)0.0F);
                     GlStateManager.scale((double)1.0F + 0.1 * var47, (double)1.0F + 0.1 * var47, (double)1.0F + 0.1 * var47);
                  }
               }

               GlStateManager.translate((double)0.0F, (double)-2.5F, (double)0.0F);
               int var108 = var99.getScaledResolution().getScaledHeight() / 2;
               int var34 = var99.getScaledResolution().getScaledWidth() / 2;
               double var109 = var8[0] / (double)var101.getScaleFactor();
               double var110 = var8[1] / (double)var101.getScaleFactor();
               float var111 = (float)((double)1.0F - ((double)((float)Math.abs((double)var34 - var109)) + Math.abs((double)var108 - var110)) / (double)(var34 + var108) * (double)3.0F);
               if ((double)var111 < 0.2) {
                  var111 = 0.2F;
               }

               boolean var40 = AntiBot.isEntity(var104);
               if (!(Boolean)((Setting)this.settingMap.get(this.opacityKey)).getValue() || var106 || var40) {
                  var111 = 1.0F;
               }

               int var112 = FriendManager.isFriend(var104.getName()) ? ColorUtil.toArgb(52, 229, 235, 200) : (var105 ? ColorUtil.toArgb(255, 0, 0, 200) : ColorUtil.grayscale(35, (int)(200.0F * var111)));
               int var42 = !FriendManager.isFriend(var104.getName()) && !var10 ? (var105 ? ColorUtil.grayscale(255) : (var106 ? ColorUtil.toArgb(255, 178, 0, 200) : ColorUtil.grayscale(28, (int)(200.0F * var111)))) : ColorUtil.toArgb(52, 98, 235);
               if (var12) {
                  var112 = ColorUtil.toArgb(55, 55, 0, (int)(200.0F * var111));
                  var42 = ColorUtil.toArgb(255, 255, 0, (int)(200.0F * var111));
               }

               String var113 = var104.getDisplayName().getFormattedText().replaceAll("[^§^\\x00-\\x7F]", "?");
               String var10000 = (Boolean)this.distance.getValue() ? "§a" + (int)mc.thePlayer.getDistanceToEntity(var104) + "m§r " : "";
               String var44 = var10000 + var113;
               var44 = var44.replace(var113, FriendManager.isFriend(var104.getName()) ? FriendManager.getFriendAlias(var104.getName()) : "§f§l" + var113);
               if ((Boolean)((Setting)this.settingMap.get(this.botsKey)).getValue() && var40) {
                  boolean var117 = var44.contains("[NPC] ");
                  var44 = var44.replace("[NPC] ", "");
                  var44 = var44 + " §c[" + (var117 ? "NPC" : "BOT") + "]";
               }

               var44 = var44.replace("§8", "§f");
               float var118 = var102.getStringWidth(var44);
               RenderUtil.drawBorderedRect((double)(-var118 / 2.0F - 2.0F), (double)-11.0F, (double)(var118 / 2.0F + 2.0F), (double)0.0F, (double)0.5F, var112, var42);
               int var46 = (int)(var8[0] + (double)(-var118 / 2.0F) - (double)3.0F) / 2 - 26;
               int var120 = (int)(var8[0] + (double)(var118 / 2.0F) + (double)3.0F) / 2 + 20;
               int var48 = (int)(var8[1] + (double)-30.0F) / 2;
               int var49 = (int)(var8[1] + (double)11.0F) / 2;
               int var50 = ColorUtil.grayscale(255, (int)(255.0F * var111));
               var102.drawStringWithOutline(var44, (double)(-var118 / 2.0F), (double)-8.5F, var50, ColorUtil.withAlpha(-1, (int)(190.0F * var111)));
               String var51 = this.modeSetting_2.getText_2();
               String var52 = this.modeSetting.getText_2();
               boolean var53 = var46 < var34 && var34 < var120 && var48 < var108 && var108 < var49;
               float var54 = Float.isNaN(var104.getHealth()) ? 0.0F : var104.getHealth();
               float var55 = var54 / var104.getMaxHealth();
               float[] var56 = new float[]{0.0F, 0.5F, 1.0F};
               Color[] var57 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
               Color var58 = var54 >= 0.0F ? ESP2D.computeColor(var56, var57, var55).brighter() : Color.RED;
               if (!var40) {
                  double var59 = (double)(-var118 / 2.0F - 2.0F);
                  float var62 = var104.getAbsorptionAmount();
                  float var61 = var54 / (var104.getMaxHealth() + var62);
                  double var63 = (double)(var118 + 4.0F);
                  double var65 = var59 + (double)((var118 + 4.0F) * var61);
                  RenderUtil.drawRectImmediate(var59, (double)0.0F, var65, (double)1.5F, ColorUtil.withAlpha(var58.getRGB(), (int)(var111 * 255.0F)));
                  RenderUtil.drawRectImmediate(var65, (double)0.0F, var59 + var63, (double)1.5F, ColorUtil.toArgb(160, 0, 0, (int)(var111 * 255.0F)));
                  if (var62 > 0.0F) {
                     double var67 = var63 * (double)(var62 / (var104.getMaxHealth() + var62));
                     RenderUtil.drawRectImmediate(var65, (double)0.0F, var67 + var65, (double)1.5F, ColorUtil.withAlpha(-22016, (int)(var111 * 255.0F)));
                  }

                  RenderUtil.drawRectImmediate(var59, (double)1.0F, var59 + var63, (double)1.5F, ColorUtil.grayscale(0, (int)(var111 * 110.0F)));
               }

               boolean var121 = var51.equals("Always") || var106 && var51.equals("Priority Only");
               if (var121 || var53 && var51.equals("Hover")) {
                  var10000 = String.valueOf(MathUtil.round((double)(var54 / 2.0F), 1)).replaceFirst("\\.0", "");
                  String var60 = var10000 + (var104.getAbsorptionAmount() > 0.0F ? " §6" + String.valueOf((float)((int)var104.getAbsorptionAmount()) / 2.0F).replaceFirst("\\.0", "") : "");
                  float var123 = var102.getStringWidth(var60);
                  double var125 = (double)Math.max(var123 + 2.0F, 11.0F);
                  RenderUtil.drawBorderedRect((double)(var118 / 2.0F + 3.0F), (double)-11.0F, (double)(var118 / 2.0F + 3.0F) + var125, (double)0.0F, (double)0.5F, var112, var42);
                  var102.drawStringWithOutline(var60, (double)(var118 / 2.0F) + (double)3.5F + var125 / (double)2.0F - (double)(var123 / 2.0F), (double)-8.5F, ColorUtil.toArgb(var58.getRed(), var58.getGreen(), var58.getBlue(), (int)(255.0F * var111)), ColorUtil.toArgb(var58.getRed(), var58.getGreen(), var58.getBlue(), (int)(190.0F * var111)));
               }

               boolean var122 = var52.equals("Always") || var106 && var52.equals("Priority Only");
               if (var122 || var53 && var52.equals("Hover") || var106) {
                  ArrayList var124 = new ArrayList();

                  for(int var126 = 0; var126 < 5; ++var126) {
                     ItemStack var129 = var104.getEquipmentInSlot(var126);
                     if (var129 != null) {
                        var124.add(var129);
                     }
                  }

                  int var127 = -5 - var124.size() * 5;

                  for(ItemStack var64 : client.util.DecompilerRuntime.<ItemStack>asIterable(var124)) {
                     boolean var131 = var64.getItemDamage() > 0 && var64.getMaxDamage() - var64.getItemDamage() > 0;
                     int var66 = var131 ? -27 : -24;
                     RenderUtil.drawRectImmediate((double)var127, (double)var66, (double)(var127 + 11), (double)(var66 + 11), var112);
                     RenderHelper.enableGUIStandardItemLighting();
                     GlStateManager.translate((double)var127 - (double)0.5F, (double)var66, (double)0.0F);
                     GlStateManager.scale((double)0.75F, (double)0.75F, (double)0.75F);
                     mc.getRenderItem().renderItemIntoGUI(var64, 0, -1);
                     mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var64, 0, -1);
                     GlStateManager.scale(1.3333333333333333, 1.3333333333333333, 1.3333333333333333);
                     GlStateManager.translate((double)(-var127) + (double)0.5F, (double)(-var66), (double)0.0F);
                     RenderHelper.disableStandardItemLighting();
                     var127 += 3;
                     int var132 = 21;
                     boolean var68 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT");
                     if (var68 && HypixelUtil.isItemStack(var64)) {
                        List var69 = HypixelUtil.getListForItemStack(var64);
                        ArrayList var70 = new ArrayList();
                        int var71 = 0;

                        for(String var73 : client.util.DecompilerRuntime.<String>asIterable(var69)) {
                           boolean var74 = var73.contains("Mind Assault") || var73.contains("Retro") || var73.contains("Stun") || var73.contains("Funky") || var73.contains("Protection III") || var73.contains("Wrath I") || var73.contains("Duelist I") || var73.contains("Bruiser") || var73.contains("David") || var73.contains("Somber") || var73.contains("Billionaire I") || var73.contains("Hemorrhage") || var73.contains("Mirror") || var73.contains("Evil Within") || var73.contains("Venom") || var73.contains("Gamble") || var73.contains("Crush") || var73.contains("Solitude") || var73.contains("Peroxide") || var73.contains("Diamond Allergy") || var73.contains("Hunt the Hunter") || var73.contains("Regularity");
                           int var75 = 1;
                           if (var73.length() > 1) {
                              StringBuilder var76 = new StringBuilder();

                              for(String var80 : StringUtils.j(var73).replace("§f§7§9", "").replace("“", "").replace("”", "").replace("\"", "").replace("(", "").split(" ")) {
                                 if (!var80.contains("RARE") && var80.length() >= 1) {
                                    if (!var80.startsWith("II")) {
                                       var76.append(var80.charAt(0));
                                    } else {
                                       var75 += var80.equals("II") ? 1 : 2;
                                    }
                                 }
                              }

                              if (!var76.toString().equals("")) {
                                 var70.add((var74 ? "§c§l" : "§e§l") + String.valueOf(var76) + this.getEnchantmentColor(var75) + "§l" + var75);
                              }
                           }
                        }

                        var70.sort(Comparator.comparingInt(String::length));

                        for(String var147 : client.util.DecompilerRuntime.<String>asIterable(var70)) {
                           renderEnchantmentText(var147, var127 - 3, var132 + 7 + var71);
                           var71 += 10;
                        }
                     }

                     if (var64.getItem() instanceof ItemSword) {
                        int var133 = EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var64);
                        int var137 = EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var64);
                        int var141 = EnchantmentHelper.getEnchantmentLevel(Enchantment.H.effectId, var64);
                        if (var133 > 0) {
                           String var82 = this.getEnchantmentColor(var133);
                           renderEnchantmentText("Sh" + var82 + var133, var127, var132);
                           var132 -= 9;
                        }

                        if (var137 > 0) {
                           String var84 = this.getEnchantmentColor(var137);
                           renderEnchantmentText("Fir" + var84 + var137, var127, var132);
                           var132 -= 9;
                        }

                        if (var141 > 0) {
                           String var86 = this.getEnchantmentColor(var141);
                           renderEnchantmentText("Kb" + var86 + var141, var127, var132);
                        }
                     } else if (var64.getItem() instanceof ItemArmor) {
                        int var134 = EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var64);
                        int var138 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var64);
                        int var142 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var64);
                        if (var134 > 0) {
                           renderEnchantmentText("P" + this.getEnchantmentColor(var134) + var134, var127, var132);
                           var132 -= 9;
                        }

                        if (var138 > 0) {
                           String var88 = this.getEnchantmentColor(var138);
                           renderEnchantmentText("Th" + var88 + var138, var127, var132);
                           var132 -= 9;
                        }

                        if (var142 > 0) {
                           String var90 = this.getEnchantmentColor(var142);
                           renderEnchantmentText("Unb" + var90 + var142, var127, var132);
                        }
                     } else if (var64.getItem() instanceof ItemBow) {
                        int var135 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var64);
                        int var139 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var64);
                        int var143 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var64);
                        if (var135 > 0) {
                           String var92 = this.getEnchantmentColor(var135);
                           renderEnchantmentText("Pow" + var92 + var135, var127, var132);
                           var132 -= 9;
                        }

                        if (var139 > 0) {
                           String var94 = this.getEnchantmentColor(var139);
                           renderEnchantmentText("Pun" + var94 + var139, var127, var132);
                           var132 -= 9;
                        }

                        if (var143 > 0) {
                           String var96 = this.getEnchantmentColor(var143);
                           renderEnchantmentText("Fir" + var96 + var143, var127, var132);
                        }
                     } else if (var64.getRarity() == EnumRarity.EPIC) {
                        renderEnchantmentText("§6§lGod", var127, var132);
                     }

                     int var136 = (int)Math.round((double)255.0F - (double)var64.getItemDamage() * (double)255.0F / (double)var64.getMaxDamage());
                     int var140 = 255 - var136 << 16 | var136 << 8;
                     Color var144 = (new Color(var140)).brighter();
                     int var146 = var127 * 2;
                     if (var131) {
                        String var148 = "" + (var64.getMaxDamage() - var64.getItemDamage());
                        double var149 = (double)mc.fontRendererObj.getStringWidthCached(var148);
                        GlStateManager.pushMatrix();
                        GlStateManager.disableDepth();
                        GL11.glScalef(0.5F, 0.5F, 0.5F);
                        mc.fontRendererObj.drawStringWithShadow(var148, (double)var146 - var149 / (double)4.0F, (double)(-9 - var132), var144.getRGB());
                        GlStateManager.enableDepth();
                        GlStateManager.popMatrix();
                     }

                     var127 += 10;
                  }
               }

               GlStateManager.popMatrix();
            }
         }

         this.renderPoints.clear();
      }

   }

   public String getEnchantmentColor(int var1) {
      switch (var1) {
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
      var1 = (int)((double)var1 * (double)1.75F);
      var2 -= 4;
      GL11.glScalef(0.57F, 0.57F, 0.57F);
      Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var0, (double)var1, (double)(-30 - var2), ColorUtil.grayscale(255));
      GlStateManager.enableDepth();
      GlStateManager.popMatrix();
   }

   public void applyZoomScale() {
      float var1 = 1.0F;
      var1 = (float)((double)var1 * (mc.currentScreen == null && GameSettings.isKeyDown(mc.gameSettings.O1) ? (double)1.5F : (double)1.0F));
      GlStateManager.scale(var1, var1, var1);
   }

   public void update2DProjections() {
      this.renderPoints.clear();
      float var2 = mc.timer.renderPartialTicks;
      boolean var3 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT") && (Boolean)this.pitMode.getValue();

      for(EntityPlayer var5 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.trackedPlayers)) {
         if (var5 != mc.thePlayer) {
            boolean var6 = TargetESP.isEntityPlayer(var5) || FriendManager.isFriend(var5.getName());
            if (!var6 && NickDetectorManager.INSTANCE.isNickname(var5.getName())) {
               var6 = true;
            }

            if (!(Boolean)this.priorityOnly.getValue() || var6) {
               if (var3 && !var6) {
                  double var7 = var5.posX;
                  double var9 = var5.posY;
                  double var11 = var5.posZ;
                  if (var9 > Client.INSTANCE.pitSpawnY && var7 < (double)30.0F && var7 > (double)-30.0F && var11 < (double)30.0F && var11 > (double)-30.0F) {
                     this.renderPoints.remove(var5);
                     continue;
                  }
               }

               if ((Boolean)((Setting)this.settingMap.get(this.invisiblesKey)).getValue() || !var5.isInvisible()) {
                  double var14 = var5.lastTickPosX + (var5.posX - var5.lastTickPosX) * (double)var2 - mc.getRenderManager().viewerPosX;
                  double var15 = var5.lastTickPosY + (var5.posY - var5.lastTickPosY) * (double)var2 - mc.getRenderManager().viewerPosY;
                  double var17 = var5.lastTickPosZ + (var5.posZ - var5.lastTickPosZ) * (double)var2 - mc.getRenderManager().viewerPosZ;
                  var15 += (double)var5.height + 0.2;
                  RenderPoint var13;
                  if (this.renderPoints.containsKey(var5)) {
                     var13 = (RenderPoint)this.renderPoints.get(var5);
                  } else {
                     var13 = new RenderPoint(new double[4]);
                     this.renderPoints.put(var5, var13);
                  }

                  RenderUtil.projectToRenderPoint(var14, var15, var17, var13);
                  if (var13.valArray[0] == (double)-1337.0F || var13.valArray[2] < (double)0.0F || var13.valArray[2] > (double)1.0F) {
                     this.renderPoints.remove(var5);
                  }
               }
            }
         }
      }

   }

   public void render3DNametags() {
      for(EntityPlayer var3 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(mc.theWorld.T())) {
         if (var3 != mc.thePlayer && var3.canBeCollidedWith() && !var3.isInvisible()) {
            float var4 = mc.timer.renderPartialTicks;
            double var10000 = var3.lastTickPosX + (var3.posX - var3.lastTickPosX) * (double)var4;
            mc.getRenderManager();
            double var5 = var10000 - RenderManager.P;
            var10000 = var3.lastTickPosY + (var3.posY - var3.lastTickPosY) * (double)var4;
            mc.getRenderManager();
            double var7 = var10000 - RenderManager.g;
            var10000 = var3.lastTickPosZ + (var3.posZ - var3.lastTickPosZ) * (double)var4;
            mc.getRenderManager();
            double var9 = var10000 - RenderManager.m;
            this.render3DNametag(var3, var5, var7, var9);
         }
      }

   }

   public void render3DNametag(EntityPlayer var1, double var2, double var4, double var6) {
      double var9 = var4 + (var1.isSneaking() ? (double)0.5F : 0.7);
      double var11 = (double)this.getFloatForEntityPlayer(var1) * -0.01;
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
      float var23 = var20 / (var1.getMaxHealth() + var22);
      float var24 = var20 / var1.getMaxHealth();
      int var25 = MathHelper.hsvToRGB(var21 * var24, 0.8F, 1.0F);
      double var26 = (double)((float)(var17 - 2) * var23);
      double var28 = (double)((float)(-var17) / 2.0F);
      RenderUtil.drawBorderedRect(var28, (double)-9.0F, var28 + (double)var17, (double)-2.0F, (double)1.0F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0));
      RenderUtil.drawRectImmediate(var28 + (double)1.0F + var26, (double)-8.0F, var28 + (double)var17 - (double)1.0F, (double)-3.0F, ColorUtil.withAlpha(var25, 35));
      RenderUtil.drawRectImmediate(var28 + (double)1.0F, (double)-8.0F, var28 + (double)1.0F + var26, (double)-3.0F, ColorUtil.withAlpha(var25, 255));
      if (var22 > 0.0F) {
         double var30 = (double)((float)(var17 - 2) * (var22 / (var1.getMaxHealth() + var22)));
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
      if (this.modeSetting.getText_2().equals("Always") || this.modeSetting.getText_2().equals("Hover")) {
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

   public String getStringForEntityPlayer(EntityPlayer var1) {
      float var10000 = Float.isNaN(var1.getHealth()) ? 0.0F : var1.getHealth() / 2.0F;
      return "" + (int)var10000;
   }

   public float getFloatForEntityPlayer(EntityPlayer var1) {
      EntityPlayerSP var2 = mc.thePlayer;
      double var3 = (double)(((Entity)var2).getDistanceToEntity(var1) / 5.0F);
      return var3 <= (double)2.0F ? 1.3F : (float)var3;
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

         this.renderEquipmentItem(var9, var3, -37);
         var3 += 16;
      }

      ItemStack[] var10 = var1.inventory.armorInventory;

      for(int var11 = 3; var11 >= 0; --var11) {
         ItemStack var12 = var10[var11];
         if (var12 != null) {
            this.renderEquipmentItem(var12, var3, -37);
            var3 += 16;
         }
      }

   }

   public void renderEquipmentItem(ItemStack var1, int var2, int var3) {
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
      this.renderItemEnchantments(var1, var2, var3);
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.enableAlpha();
      GlStateManager.popMatrix();
   }

   public void renderItemEnchantments(ItemStack var1, int var2, int var3) {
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
