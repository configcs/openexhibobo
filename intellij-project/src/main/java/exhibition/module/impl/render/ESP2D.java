package exhibition.module.impl.render;

import client.event.EntityRenderEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.management.NickDetectorManager;
import client.management.SettingGroup;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.ProjectionBuffer;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.TeamUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ESP2D extends Module {
   public static String teamKey = "TEAM";
   public String invisiblesKey = "INVISIBLES";
   public String healthKey = "HEALTH";
   public String armorKey = "ARMOR";
   public String boxKey = "BOX";
   public String nameKey = "NAME";
   public String itemsKey = "ITEMS";
   public String iconsKey = "ICONS";
   public String simsKey = "SIMS";
   public String botsKey = "BOTS";
   public String pingKey = "PING";
   public ModeSetting modeSetting = new ModeSetting("Box Style", "Box", new String[]{"Box", "Corner A", "Corner B", "Split"});
   public Setting pitMode = new Setting("PIT-MODE", true, "Does not render on players in The Pit Spawn.");
   public SettingGroup settingGroup = new SettingGroup("Show ESP", new Setting[]{new Setting("PLAYERS", true), new Setting("MOBS", false), new Setting("PASSIVE", false), new Setting("GOLEMS", false), new Setting("VILLAGERS", false), new Setting("ITEMS", false), new Setting("ALL", false)});
   public Map projections = new HashMap();
   public final ProjectionBuffer projectionBuffer = new ProjectionBuffer(new double[]{(double)-1337.0F, (double)-1337.0F, (double)-1337.0F, (double)-1337.0F});

   public ESP2D(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(teamKey, new Setting(teamKey, false, "Team colors."));
      this.settingMap.put(this.armorKey, new Setting(this.armorKey, true, "Shows what armor a player is wearing."));
      this.settingMap.put(this.invisiblesKey, new Setting(this.invisiblesKey, false, "Show invisibles."));
      this.settingMap.put(this.healthKey, new Setting(this.healthKey, true, "Renders healthbar."));
      this.settingMap.put(this.boxKey, new Setting(this.boxKey, true, "Draw 2D Box."));
      this.settingMap.put(this.itemsKey, new Setting(this.itemsKey, true, "Shows player's current item."));
      this.settingMap.put(this.iconsKey, new Setting(this.iconsKey, true, "Shows player's item as an icon."));
      this.settingMap.put(this.nameKey, new Setting(this.nameKey, true, "Shows the entities name."));
      this.settingMap.put(this.botsKey, new Setting(this.botsKey, true, "Informs you if an entity is considered a bot by AntiBot."));
      this.settingMap.put(this.pingKey, new Setting(this.pingKey, false, "Renders the players ping before their name."));
      this.settingMap.put(this.simsKey, new Setting(this.simsKey, false, "Sims ESP style."));
      this.settingMap.put("MODE", new Setting("MODE", this.modeSetting, "Choose the style of box to render."));
      this.settingMap.put("ENTS", new Setting("ENTS", this.settingGroup, "Choose what entities are rendered by 2D ESP."));
      this.isSetting(this.pitMode);
   }

   public Category getCategory() {
      return Category.category_4;
   }

   @EventSubscribe(
      x = {Render3DEvent.class, RenderGuiEvent.class, EntityRenderEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.theWorld != null && mc.thePlayer != null) {
         boolean var3 = this.settingGroup.isSettingEnabled("VILLAGERS");
         boolean var4 = this.settingGroup.isSettingEnabled("PLAYERS");
         boolean var5 = this.settingGroup.isSettingEnabled("PASSIVE");
         boolean var6 = this.settingGroup.isSettingEnabled("GOLEMS");
         boolean var7 = this.settingGroup.isSettingEnabled("ITEMS");
         boolean var8 = this.settingGroup.isSettingEnabled("MOBS");
         boolean var9 = this.settingGroup.isSettingEnabled("ALL");
         if (var1 instanceof PlayerTickEvent) {
            ArrayList var10 = new ArrayList();

            for(Map.Entry var12 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.projections.entrySet())) {
               Entity var13 = (Entity)var12.getKey();
               boolean var14 = var9 || var13 instanceof EntityPlayer && var4 || (var13 instanceof EntityAnimal || var13 instanceof EntitySnowman || var13 instanceof EntitySquid) && var5 || (var13 instanceof EntityMob || var13 instanceof EntitySlime || var13 instanceof EntityGhast || var13 instanceof EntityDragon) && var8 || var13 instanceof EntityItem && var7 || var13 instanceof EntityVillager && var3 || var13 instanceof EntityGolem && var6;
               if (!var14) {
                  var10.add(var13);
               } else if (!mc.theWorld.getLoadedEntityList().contains(var13)) {
                  var10.add(var13);
               }
            }

            var10.forEach((java.lang.Object p0) -> this.lambda$onEvent$0(((net.minecraft.entity.Entity) p0)));
         }

         if (var1 instanceof EntityRenderEvent) {
            EntityRenderEvent var44 = (EntityRenderEvent)var1.getEvent();
            Entity var46 = var44.getEntity();
            float var48 = mc.timer.renderPartialTicks;
            boolean var50 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT") && (Boolean)this.pitMode.getValue();
            if (var46 instanceof EntityPlayer && var50 && !TargetESP.isEntityPlayer((EntityPlayer)var46) && !FriendManager.isFriend(var46.getName())) {
               double var51 = var46.posX;
               double var16 = var46.posY;
               double var18 = var46.posZ;
               if (var16 > Client.INSTANCE.pitSpawnY && var51 < (double)30.0F && var51 > (double)-30.0F && var18 < (double)30.0F && var18 > (double)-30.0F) {
                  return;
               }
            }

            if ((var9 || var46 instanceof EntityPlayer && var4 || (var46 instanceof EntityAnimal || var46 instanceof EntitySnowman || var46 instanceof EntitySquid) && var5 || (var46 instanceof EntityMob || var46 instanceof EntitySlime || var46 instanceof EntityGhast || var46 instanceof EntityDragon) && var8 || var46 instanceof EntityItem && var7 || var46 instanceof EntityVillager && var3 || var46 instanceof EntityGolem && var6) && var46 != mc.thePlayer) {
               var44.setCancelled(true);
            }
         }

         if (var1 instanceof Render3DEvent) {
            this.updateProjections();
            if ((Boolean)((Setting)this.settingMap.get(this.simsKey)).getValue()) {
               this.renderSimsEsp();
            }
         }

         if (var1 instanceof RenderGuiEvent) {
            RenderGuiEvent var45 = (RenderGuiEvent)var1;
            GlStateManager.pushMatrix();
            ScaledResolution var47 = var45.getScaledResolution();
            double var49 = (double)var47.getScaleFactor() / Math.pow((double)var47.getScaleFactor(), (double)2.0F);
            GlStateManager.scale(var49, var49, var49);

            for(Entity var15 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
               boolean var53 = var9 || var15 instanceof EntityPlayer && var4 || var15 instanceof IAnimals && var5 || var15 instanceof IMob && var8 || var15 instanceof EntityItem && var7 || var15 instanceof EntityVillager && var3 || var15 instanceof EntityGolem && var6;
               if (var53) {
                  double[] var17 = ((ProjectionBuffer)this.projections.getOrDefault(var15, this.projectionBuffer)).valArray;
                  if (var17[0] != (double)-1337.0F && ((Boolean)((Setting)this.settingMap.get(this.invisiblesKey)).getValue() && var15.isInvisible() && !AntiBot.isEntity(var15) || !var15.isInvisible()) && !(var15 instanceof EntityPlayerSP)) {
                     GL11.glEnable(3042);
                     GL11.glDisable(3553);
                     RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ColorUtil.grayscale(0, 0));
                     double var54 = var17[0];
                     double var20 = var17[1];
                     double var22 = var17[2];
                     double var24 = var17[3];
                     int var26 = -1;
                     if (!(var15 instanceof EntityPlayer)) {
                        this.renderBox(var54, var20, var22, var24, var26);
                     }

                     if (var15 instanceof EntityPlayer) {
                        if ((Boolean)((Setting)this.settingMap.get(this.boxKey)).getValue()) {
                           var26 = ColorPalette.getColorRGBA_5().toArgb();
                           if (FriendManager.isFriend(var15.getName())) {
                              var26 = mc.thePlayer.canEntityBeSeen(var15) ? ColorPalette.getColorRGBA_3().toArgb() : ColorPalette.getColorRGBA_4().toArgb();
                           } else if (!mc.thePlayer.canEntityBeSeen(var15)) {
                              var26 = ColorPalette.getColorRGBA_6().toArgb();
                           }

                           if ((Boolean)((Setting)this.settingMap.get(teamKey)).getValue()) {
                              if (TeamUtils.isEntityLivingBase(mc.thePlayer, (EntityPlayer)var15)) {
                                 var26 = ColorPalette.colorRGBA.toArgb();
                              } else {
                                 var26 = ColorPalette.colorRGBA_2.toArgb();
                              }
                           }
                        }

                        if (FriendManager.isFriend(var15.getName())) {
                           var26 = mc.thePlayer.canEntityBeSeen(var15) ? ColorPalette.getColorRGBA_3().toArgb() : ColorPalette.getColorRGBA_4().toArgb();
                        }

                        this.renderBox(var54, var20, var22, var24, var26);
                        if (!((Nametags)Client.getModuleManager().getObjectForClass(Nametags.class)).isEnabled() && (Boolean)((Setting)this.settingMap.get(this.nameKey)).getValue()) {
                           RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ColorUtil.grayscale(0, 0));
                           GlStateManager.pushMatrix();
                           GlStateManager.scale(2.0F, 2.0F, 2.0F);
                           boolean var55 = FriendManager.isFriend(var15.getName());
                           String var60 = var55 ? FriendManager.getFriendAlias(var15.getName()) : ((Boolean)((Setting)this.settingMap.get(this.pingKey)).getValue() ? getIntForEntityPlayer((EntityPlayer)var15) + "ms " : "") + var15.getDisplayName().getFormattedText();
                           if ((Boolean)((Setting)this.settingMap.get(this.botsKey)).getValue() && AntiBot.isEntity(var15)) {
                              boolean var64 = var60.contains("[NPC] ");
                              var60 = var60.replace("[NPC] ", "");
                              var60 = var60 + " §c[§l" + (var64 ? "NPC" : "BOT") + "§c]";
                           }

                           boolean var65 = TargetESP.isEntityPlayer((EntityPlayer)var15);
                           if (var65) {
                              String var89 = (Boolean)((Setting)this.settingMap.get(this.pingKey)).getValue() ? getIntForEntityPlayer((EntityPlayer)var15) + "ms " : "";
                              var60 = var89 + var15.getName() + " [Priority]";
                           }

                           TTFFontRenderer var69 = Client.tTFFontRenderer_5;
                           float var31 = (float)((var22 - var54) / (double)2.0F - (double)var69.getStringWidth(var60));
                           ColorRGBA var32 = ColorPalette.getColorRGBA_3();
                           int var33 = var55 ? ColorUtil.toArgb(var32.red, var32.green, var32.blue) : -1;
                           if (var65) {
                              float var34 = (float)(var54 + (double)var31) / 2.0F;
                              float var35 = (float)(var20 - (double)(var69.getStringHeight(var60) / 1.5F * 2.0F)) / 2.0F - 4.0F;
                              RenderUtil.drawBorderedRect((double)(var34 - 1.0F), (double)(var35 - 1.0F), (double)(var34 + var69.getStringWidth(var60)), (double)(var35 + var69.getStringHeight(var60) + 2.0F), (double)0.5F, ColorUtil.toArgb(255, 0, 0), ColorUtil.grayscale(0));
                           } else if (var55) {
                              float var79 = (float)(var54 + (double)var31) / 2.0F;
                              float var82 = (float)(var20 - (double)(var69.getStringHeight(var60) / 1.5F * 2.0F)) / 2.0F - 4.0F;
                              RenderUtil.drawBorderedRect((double)(var79 - 1.0F), (double)(var82 - 1.0F), (double)(var79 + var69.getStringWidth(var60)), (double)(var82 + var69.getStringHeight(var60) + 2.0F), (double)0.5F, var26, ColorUtil.grayscale(0, 150));
                           }

                           var69.drawStringWithOutline(var60, (double)((float)(var54 + (double)var31) / 2.0F), (double)((float)(var20 - (double)(var69.getStringHeight(var60) / 1.5F * 2.0F)) / 2.0F - 3.5F), var33, ColorUtil.grayscale(0, 190));
                           GlStateManager.popMatrix();
                        }

                        if (((EntityPlayer)var15).getCurrentEquippedItem() != null && ((Boolean)((Setting)this.settingMap.get(this.itemsKey)).getValue() || (Boolean)((Setting)this.settingMap.get(this.iconsKey)).getValue())) {
                           ItemStack var56 = ((EntityPlayer)var15).getCurrentEquippedItem();
                           GlStateManager.pushMatrix();
                           GlStateManager.scale(2.0F, 2.0F, 2.0F);
                           int var62 = 1;
                           if ((Boolean)((Setting)this.settingMap.get(this.itemsKey)).getValue()) {
                              String var66 = var56.getDisplayName();
                              float var70 = (float)((var22 - var54) / (double)2.0F - (double)Client.tTFFontRenderer_8.getStringWidth(var66));
                              Client.tTFFontRenderer_8.drawStringWithOutline(var66, (double)((float)(var54 + (double)var70) / 2.0F), (double)((float)(var24 + (double)(Client.tTFFontRenderer_8.getStringHeight(var66) / 2.0F * 2.0F)) / 2.0F + 1.0F), -1, ColorUtil.grayscale(0, 190));
                              var62 += 5;
                           }

                           if ((Boolean)((Setting)this.settingMap.get(this.iconsKey)).getValue()) {
                              GlStateManager.translate((var54 + (var22 - var54) / (double)2.0F) / (double)2.0F - (double)4.0F, var24 / (double)2.0F + (double)var62, (double)0.0F);
                              GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
                              IBakedModel var67 = mc.getRenderItem().itemModelMesher.getItemModel(var56);
                              if (var67.W()) {
                                 this.renderItemModel(var56, var67, (double)0.0F, (double)0.0F, -1);
                              } else {
                                 this.renderItemModel(var56, var67, (double)-1.0F, (double)0.0F, ColorUtil.grayscale(0, 150));
                                 this.renderItemModel(var56, var67, (double)0.0F, (double)-1.0F, ColorUtil.grayscale(0, 150));
                                 this.renderItemModel(var56, var67, (double)1.0F, (double)0.0F, ColorUtil.grayscale(0, 150));
                                 this.renderItemModel(var56, var67, (double)0.0F, (double)1.0F, ColorUtil.grayscale(0, 150));
                                 this.renderItemModel(var56, var67, (double)0.0F, (double)0.0F, ColorUtil.grayscale(220));
                              }
                           }

                           GlStateManager.popMatrix();
                        }

                        if ((Boolean)((Setting)this.settingMap.get(this.armorKey)).getValue()) {
                           this.renderEquipmentInfo(var15, var47, var54, var20, var22, var24);
                        }
                     } else if ((Boolean)((Setting)this.settingMap.get(this.nameKey)).getValue()) {
                        RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ColorUtil.grayscale(0, 0));
                        GlStateManager.pushMatrix();
                        GlStateManager.scale(2.0F, 2.0F, 2.0F);
                        String var27 = var15.getDisplayName().getUnformattedText();
                        if (var15 instanceof EntityItem) {
                           ItemStack var28 = ((EntityItem)var15).getEntityItem();
                           String var10000 = var28.getDisplayName();
                           var27 = var10000 + (var28.stackSize > 1 ? " x" + var28.stackSize : "");
                        }

                        TTFFontRenderer var59 = Client.tTFFontRenderer_5;
                        float var29 = (float)((var22 - var54) / (double)2.0F - (double)(var59.getStringWidth(var27) / 1.0F));
                        byte var30 = -1;
                        var59.drawStringWithOutline(var27, (double)((float)(var54 + (double)var29) / 2.0F), (double)((float)(var20 - (double)(var59.getStringHeight(var27) / 1.5F * 2.0F)) / 2.0F - 3.0F), var30, ColorUtil.grayscale(0, 150));
                        GlStateManager.popMatrix();
                     }

                     if ((Boolean)((Setting)this.settingMap.get(this.healthKey)).getValue()) {
                        float var57 = -1.0F;
                        float var63 = 1.0F;
                        int var68 = -1;
                        int var71 = -1;
                        if (var15 instanceof EntityLivingBase) {
                           EntityLivingBase var72 = (EntityLivingBase)var15;
                           var57 = var72.getHealth();
                           float var75 = var72.getAbsorptionAmount();
                           var63 = var57 / (var72.getMaxHealth() + var75);
                           float var77 = var57 / var72.getMaxHealth();
                           float[] var80 = new float[]{0.0F, 0.5F, 1.0F};
                           Color[] var83 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
                           Color var36 = var57 >= 0.0F ? computeColor(var80, var83, var77).brighter() : Color.RED;
                           double var37 = var20 - (var24 - (double)0.5F);
                           double var39 = var24 + var37 * (double)var63;
                           RenderUtil.drawBorderedRect(var54 - (double)6.5F, var20 - (double)0.5F, var54 - (double)2.5F, var24 + (double)0.5F, (double)1.0F, ColorUtil.grayscale(0, 150), ColorUtil.grayscale(0, 150));
                           RenderUtil.drawRectImmediate(var54 - (double)5.5F, var39, var54 - (double)3.5F, var24 + var37, ColorUtil.withAlpha(var36.getRGB(), 35));
                           RenderUtil.drawRectImmediate(var54 - (double)5.5F, var24 - (double)0.5F, var54 - (double)3.5F, var39, var36.getRGB());
                           if (var75 > 0.0F) {
                              double var41 = var37 * (double)(var75 / (var72.getMaxHealth() + var75));
                              RenderUtil.drawRectImmediate(var54 - (double)5.5F, var39, var54 - (double)3.5F, var41 + var39, -22016);
                           }

                           if (-var37 > (double)50.0F) {
                              for(int var87 = 1; var87 < 10; ++var87) {
                                 double var42 = var37 / (double)10.0F * (double)var87;
                                 RenderUtil.drawRectImmediate(var54 - (double)6.5F, var24 - (double)0.5F + var42, var54 - (double)2.5F, var24 - (double)0.5F + var42 - (double)1.0F, ColorUtil.grayscale(0));
                              }
                           }

                           if ((double)var77 <= (double)0.5F) {
                              GlStateManager.pushMatrix();
                              GlStateManager.scale(2.0F, 2.0F, 2.0F);
                              String var88 = (int)MathUtil.roundToMultiple((double)(100.0F * var77), (double)1.0F) + "%";
                              Client.tTFFontRenderer_8.drawStringWithShadow(var88, (double)((float)(var54 - (double)9.0F - (double)(Client.tTFFontRenderer_7.getStringWidth(var88) * 2.0F)) / 2.0F), (double)(((float)((int)var39) + Client.tTFFontRenderer_4.getStringHeight(var88) / 2.0F) / 2.0F), -1);
                              GlStateManager.popMatrix();
                           }

                           var57 = -1.0F;
                        } else if (var15 instanceof EntityItem) {
                           ItemStack var73 = ((EntityItem)var15).getEntityItem();
                           if (var73.isItemStackDamageable()) {
                              var57 = (float)(var73.getMaxDamage() - var73.getItemDamage());
                              var63 = var57 / (float)var73.getMaxDamage();
                           } else if (var73.getMaxStackSize() > 1 && var73.stackSize > 1) {
                              var68 = var73.stackSize;
                              var71 = var73.getMaxStackSize();
                              var57 = (float)var68;
                              var63 = var57 / (float)var71;
                           }
                        }

                        if (var57 != -1.0F) {
                           float[] var74 = new float[]{0.0F, 0.5F, 1.0F};
                           Color[] var76 = new Color[]{Color.RED, Color.YELLOW, Color.GREEN};
                           Color var78 = var57 >= 0.0F ? computeColor(var74, var76, var63).brighter() : Color.RED;
                           double var81 = var20 - (var24 - (double)0.5F);
                           double var84 = var24 + var81 * (double)var63;
                           RenderUtil.drawBorderedRect(var54 - (double)6.5F, var20 - (double)0.5F, var54 - (double)2.5F, var24 + (double)0.5F, (double)1.0F, ColorUtil.grayscale(0, 100), ColorUtil.grayscale(0, 150));
                           RenderUtil.drawRectImmediate(var54 - (double)5.5F, var84, var54 - (double)3.5F, var24 + var81, ColorUtil.withAlpha(var78.getRGB(), 35));
                           RenderUtil.drawRectImmediate(var54 - (double)5.5F, var24 - (double)0.5F, var54 - (double)3.5F, var84, var78.getRGB());
                           if (-var81 > (double)50.0F) {
                              for(int var38 = 1; var38 < 10; ++var38) {
                                 double var86 = var81 / (double)10.0F * (double)var38;
                                 RenderUtil.drawRectImmediate(var54 - (double)6.5F, var24 - (double)0.5F + var86, var54 - (double)2.5F, var24 - (double)0.5F + var86 - (double)1.0F, ColorUtil.grayscale(0));
                              }
                           }

                           if ((double)var63 <= (double)0.5F) {
                              GlStateManager.pushMatrix();
                              GlStateManager.scale(2.0F, 2.0F, 2.0F);
                              String var85 = var68 > 0 ? var68 + "/" + var71 : (int)MathUtil.roundToMultiple((double)(100.0F * var63), (double)1.0F) + "%";
                              Client.tTFFontRenderer_8.drawStringWithShadow(var85, (double)((float)(var54 - (double)9.0F - (double)(Client.tTFFontRenderer_7.getStringWidth(var85) * 2.0F)) / 2.0F), (double)(((float)((int)var84) + Client.tTFFontRenderer_4.getStringHeight(var85) / 2.0F) / 2.0F), -1);
                              GlStateManager.popMatrix();
                           }
                        }
                     }

                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  }
               }
            }

            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
            RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, -1);
         }

      }
   }

   public void renderItemModel(ItemStack var1, IBakedModel var2, double var3, double var5, int var7) {
      GlStateManager.pushMatrix();
      GlStateManager.pushMatrix();
      mc.getRenderItem().textureManager.bindTexture(TextureMap.locationBlocksTexture);
      mc.getRenderItem().textureManager.getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.1F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.translate(var3, var5, (double)0.0F);
      GlStateManager.translate(8.0F, 8.0F, 0.0F);
      GlStateManager.scale(1.0F, 1.0F, -1.0F);
      GlStateManager.scale(0.5F, 0.5F, 0.5F);
      boolean var9 = var2.W();
      if (!var9) {
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
      }

      if (var9) {
         GlStateManager.translate(0.0F, 0.0F, 150.0F);
         GlStateManager.scale(40.0F, 40.0F, 40.0F);
         GlStateManager.rotate(210.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
      } else {
         GlStateManager.scale(64.0F, 64.0F, 64.0F);
         GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
      }

      mc.getRenderItem().renderItem(var1, var2);
      GlStateManager.disableAlpha();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
      mc.getRenderItem().textureManager.bindTexture(TextureMap.locationBlocksTexture);
      mc.getRenderItem().textureManager.getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
      if (!var9) {
         ScissorUtil.applyDepthFunc(516);
         RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)16.0F, (double)16.0F, var7);
         ScissorUtil.endScissor();
      } else {
         RenderHelper.disableStandardItemLighting();
      }

      GlStateManager.popMatrix();
   }

   public void renderBox(double var1, double var3, double var5, double var7, int var9) {
      if ((Boolean)((Setting)this.settingMap.get(this.boxKey)).getValue()) {
         double var11 = (var5 - var1) / (double)4.0F;
         double var13 = (var5 - var1) / (double)(this.modeSetting.getText_2().equalsIgnoreCase("Corner B") ? 4 : 3);
         double var15 = this.modeSetting.getText_2().equalsIgnoreCase("Corner B") ? var11 : (var7 - var3) / (double)4.0F;
         switch (this.modeSetting.getText_2()) {
            case "Box":
               RenderUtil.drawBorderedRect(var1 + (double)0.5F, var3 + (double)0.5F, var5 - (double)0.5F, var7 - (double)0.5F, (double)1.0F, ColorUtil.toArgb(0, 0, 0, 0), var9);
               RenderUtil.drawBorderedRect(var1 - (double)0.5F, var3 - (double)0.5F, var5 + (double)0.5F, var7 + (double)0.5F, (double)1.0F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0, 150));
               RenderUtil.drawBorderedRect(var1 + (double)1.5F, var3 + (double)1.5F, var5 - (double)1.5F, var7 - (double)1.5F, (double)1.0F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(0, 150));
               break;
            case "Split":
               RenderUtil.drawRectImmediate(var1 + (double)0.5F, var3 + (double)0.5F, var1 + (double)1.5F, var7 - (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var3 + (double)0.5F, var1 + (double)0.5F, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var3 + (double)2.5F, var1 + (double)2.5F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.0F, var3 + (double)0.5F, var1 + var11, var3 + (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var3 - (double)0.5F, var1 + var11, var3 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var3 + (double)1.5F, var1 + var11, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + var11, var3 - (double)0.5F, var1 + var11 + (double)1.0F, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.0F, var7 - (double)0.5F, var1 + var11, var7 - (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var7 + (double)0.5F, var1 + var11, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var7 - (double)1.5F, var1 + var11, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + var11, var7 + (double)0.5F, var1 + var11 + (double)1.0F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)0.5F, var3 + (double)0.5F, var5 - (double)1.5F, var7 - (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var3 + (double)0.5F, var5 - (double)0.5F, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var3 + (double)2.5F, var5 - (double)2.5F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.0F, var3 + (double)0.5F, var5 - var11, var3 + (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var3 - (double)0.5F, var5 - var11, var3 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var3 + (double)1.5F, var5 - var11, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - var11, var3 - (double)0.5F, var5 - var11 - (double)1.0F, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.0F, var7 - (double)0.5F, var5 - var11, var7 - (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var7 + (double)0.5F, var5 - var11, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var7 - (double)1.5F, var5 - var11, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - var11, var7 + (double)0.5F, var5 - var11 - (double)1.0F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               break;
            case "Corner A":
            case "Corner B":
               RenderUtil.drawRectImmediate(var1 + (double)0.5F, var3 + (double)0.5F, var1 + (double)1.5F, var3 + var15 + (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var1 + (double)0.5F, var7 - (double)0.5F, var1 + (double)1.5F, var7 - var15 - (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var3 + (double)0.5F, var1 + (double)0.5F, var3 + var15 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var3 + (double)2.5F, var1 + (double)2.5F, var3 + var15 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var3 + var15 + (double)0.5F, var1 + (double)2.5F, var3 + var15 + (double)1.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var7 - (double)0.5F, var1 + (double)0.5F, var7 - var15 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var7 - (double)2.5F, var1 + (double)2.5F, var7 - var15 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var7 - var15 - (double)0.5F, var1 + (double)2.5F, var7 - var15 - (double)1.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.0F, var3 + (double)0.5F, var1 + var13, var3 + (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var3 - (double)0.5F, var1 + var13, var3 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var3 + (double)1.5F, var1 + var13, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + var13, var3 - (double)0.5F, var1 + var13 + (double)1.0F, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.0F, var7 - (double)0.5F, var1 + var13, var7 - (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var1 - (double)0.5F, var7 + (double)0.5F, var1 + var13, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + (double)1.5F, var7 - (double)1.5F, var1 + var13, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var1 + var13, var7 + (double)0.5F, var1 + var13 + (double)1.0F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)0.5F, var3 + (double)0.5F, var5 - (double)1.5F, var3 + var15 + (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var5 - (double)0.5F, var7 - (double)0.5F, var5 - (double)1.5F, var7 - var15 - (double)0.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var3 + (double)0.5F, var5 - (double)0.5F, var3 + var15 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var3 + (double)2.5F, var5 - (double)2.5F, var3 + var15 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var3 + var15 + (double)0.5F, var5 - (double)2.5F, var3 + var15 + (double)1.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var7 - (double)0.5F, var5 - (double)0.5F, var7 - var15 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var7 - (double)2.5F, var5 - (double)2.5F, var7 - var15 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var7 - var15 - (double)0.5F, var5 - (double)2.5F, var7 - var15 - (double)1.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.0F, var3 + (double)0.5F, var5 - var13, var3 + (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var3 - (double)0.5F, var5 - var13, var3 + (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var3 + (double)1.5F, var5 - var13, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - var13, var3 - (double)0.5F, var5 - var13 - (double)1.0F, var3 + (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.0F, var7 - (double)0.5F, var5 - var13, var7 - (double)1.5F, var9);
               RenderUtil.drawRectImmediate(var5 + (double)0.5F, var7 + (double)0.5F, var5 - var13, var7 - (double)0.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - (double)1.5F, var7 - (double)1.5F, var5 - var13, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
               RenderUtil.drawRectImmediate(var5 - var13, var7 + (double)0.5F, var5 - var13 - (double)1.0F, var7 - (double)2.5F, ColorUtil.grayscale(0, 150));
         }

      }
   }

   public void renderEquipmentInfo(Entity var1, ScaledResolution var2, double var3, double var5, double var7, double var9) {
      int var12 = var2.getScaledWidth();
      int var13 = var2.getScaledHeight();
      boolean var14 = (double)var12 > var3 - (double)15.0F && (double)var12 < var7 + (double)15.0F && (double)var13 > var5 - (double)15.0F && (double)var13 < var9 + (double)15.0F;
      if ((Boolean)((Setting)this.settingMap.get(this.armorKey)).getValue()) {
         float var15 = (float)((var9 - var5) / (double)4.0F);
         ItemStack var16 = ((EntityPlayer)var1).getEquipmentInSlot(4);
         if (var16 != null) {
            RenderUtil.drawBorderedRect(var7 + (double)1.0F, var5 + (double)1.0F, var7 + (double)5.0F, var5 + (double)var15, (double)1.0F, ColorUtil.toArgb(28, 156, 179, 100), ColorUtil.grayscale(0, 150));
            float var17 = (float)(var5 + (double)var15 - (double)1.0F - (var5 + (double)2.0F));
            double var18 = (double)1.0F - (double)var16.getItemDamage() / (double)var16.getMaxDamage();
            RenderUtil.drawRectImmediate(var7 + (double)2.0F, var5 + (double)var15 - (double)1.0F, var7 + (double)4.0F, var5 + (double)var15 - (double)1.0F - (double)var17 * var18, ColorUtil.toArgb(78, 206, 229));
         }

         ItemStack var34 = ((EntityPlayer)var1).getEquipmentInSlot(3);
         if (var34 != null) {
            RenderUtil.drawBorderedRect(var7 + (double)1.0F, var5 + (double)var15, var7 + (double)5.0F, var5 + (double)(var15 * 2.0F), (double)1.0F, ColorUtil.toArgb(28, 156, 179, 100), ColorUtil.grayscale(0, 150));
            float var35 = (float)(var5 + (double)(var15 * 2.0F) - (var5 + (double)var15 + (double)2.0F));
            double var19 = (double)1.0F - (double)var34.getItemDamage() * (double)1.0F / (double)var34.getMaxDamage();
            RenderUtil.drawRectImmediate(var7 + (double)2.0F, var5 + (double)(var15 * 2.0F), var7 + (double)4.0F, var5 + (double)(var15 * 2.0F) - (double)var35 * var19, ColorUtil.toArgb(78, 206, 229));
         }

         ItemStack var36 = ((EntityPlayer)var1).getEquipmentInSlot(2);
         if (var36 != null) {
            RenderUtil.drawBorderedRect(var7 + (double)1.0F, var5 + (double)(var15 * 2.0F), var7 + (double)5.0F, var5 + (double)(var15 * 3.0F), (double)1.0F, ColorUtil.toArgb(28, 156, 179, 100), ColorUtil.grayscale(0, 150));
            float var37 = (float)(var5 + (double)(var15 * 3.0F) - (var5 + (double)(var15 * 2.0F) + (double)2.0F));
            double var20 = (double)1.0F - (double)var36.getItemDamage() * (double)1.0F / (double)var36.getMaxDamage();
            RenderUtil.drawRectImmediate(var7 + (double)2.0F, var5 + (double)(var15 * 3.0F), var7 + (double)4.0F, var5 + (double)(var15 * 3.0F) - (double)var37 * var20, ColorUtil.toArgb(78, 206, 229));
         }

         ItemStack var38 = ((EntityPlayer)var1).getEquipmentInSlot(1);
         if (var38 != null) {
            RenderUtil.drawBorderedRect(var7 + (double)1.0F, var5 + (double)(var15 * 3.0F), var7 + (double)5.0F, var5 + (double)(var15 * 4.0F), (double)1.0F, ColorUtil.toArgb(28, 156, 179, 100), ColorUtil.grayscale(0, 150));
            float var39 = (float)(var5 + (double)(var15 * 4.0F) - (var5 + (double)(var15 * 3.0F) + (double)2.0F));
            double var21 = (double)1.0F - (double)var38.getItemDamage() * (double)1.0F / (double)var38.getMaxDamage();
            RenderUtil.drawRectImmediate(var7 + (double)2.0F, var5 + (double)(var15 * 4.0F) - (double)1.0F, var7 + (double)4.0F, var5 + (double)(var15 * 4.0F) - (double)var39 * var21, ColorUtil.toArgb(78, 206, 229));
         }

         float var40 = (float)(var5 + (var9 - var5) / (double)2.0F);
         float var41 = var15;
         var15 = Math.max(var15, 15.0F);
         float var22 = -var15 * 2.0F;
         if (var14) {
            for(int var23 = 4; var23 > 0; --var23) {
               ItemStack var24 = ((EntityPlayer)var1).getEquipmentInSlot(var23);
               if (var24 == null) {
                  var22 += var15;
               } else {
                  if (var24.isItemDamaged() && var24.isItemStackDamageable()) {
                     mc.fontRendererObj.drawStringWithShadow("" + (var24.getMaxDamage() - var24.getItemDamage()), (double)((float)var7 + 22.0F), (double)(var40 + var22), -1);
                  }

                  GlStateManager.pushMatrix();
                  GlStateManager.translate(var7 + (double)4.0F, (double)(var40 + var22 + var41 / 4.0F), (double)0.0F);
                  RenderHelper.enableGUIStandardItemLighting();
                  mc.getRenderItem().renderItemAndEffectIntoGUI(var24, 0, 0);
                  mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, var24, 0, 0);
                  RenderHelper.disableStandardItemLighting();
                  int var25 = EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var24);
                  int var26 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var24);
                  int var27 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var24);
                  int var28 = 0;
                  if (var25 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("P" + this.getEnchantmentColor(var25) + var25, (double)40.0F, (double)5.0F, -1);
                     var28 += 15;
                  }

                  if (var26 > 0) {
                     FontRenderer var10000 = mc.fontRendererObj;
                     String var30 = this.getEnchantmentColor(var26);
                     var10000.drawStringWithShadow("Th" + var30 + var26, (double)(40 + var28), (double)5.0F, -1);
                     var28 += 25;
                  }

                  if (var27 > 0) {
                     FontRenderer var42 = mc.fontRendererObj;
                     String var32 = this.getEnchantmentColor(var27);
                     var42.drawStringWithShadow("Unb" + var32 + var27, (double)(40 + var28), (double)5.0F, -1);
                  }

                  GlStateManager.popMatrix();
                  var22 += var15;
               }
            }
         }
      }

   }

   public String getEnchantmentColor(int var1) {
      if (var1 == 2) {
         return "§a";
      } else if (var1 == 3) {
         return "§3";
      } else if (var1 == 4) {
         return "§4";
      } else {
         return var1 >= 5 ? "§6" : "§f";
      }
   }

   public static Color computeColor(float[] var0, Color[] var1, float var2) {
      Color var3 = Color.RED;
      if (var0 != null && var1 != null && var0.length == var1.length) {
         int[] var4 = computeValueArray(var0, var2);
         float[] var5 = new float[]{var0[var4[0]], var0[var4[1]]};
         Color[] var6 = new Color[]{var1[var4[0]], var1[var4[1]]};
         float var7 = var5[1] - var5[0];
         float var8 = var2 - var5[0];
         float var9 = var8 / var7;
         var3 = computeColor(var6[0], var6[1], (double)(1.0F - var9));
      }

      return var3;
   }

   public static int[] computeValueArray(float[] var0, float var1) {
      int[] var3 = new int[2];

      int var4;
      for(var4 = 0; var4 < var0.length && var0[var4] <= var1; ++var4) {
      }

      if (var4 >= var0.length) {
         var4 = var0.length - 1;
      }

      var3[0] = var4 - 1;
      var3[1] = var4;
      return var3;
   }

   public static Color computeColor(Color var0, Color var1, double var2) {
      float var5 = (float)var2;
      float var6 = 1.0F - var5;
      float[] var7 = new float[3];
      float[] var8 = new float[3];
      var0.getColorComponents(var7);
      var1.getColorComponents(var8);
      float var9 = var7[0] * var5 + var8[0] * var6;
      float var10 = var7[1] * var5 + var8[1] * var6;
      float var11 = var7[2] * var5 + var8[2] * var6;
      if (var9 < 0.0F) {
         var9 = 0.0F;
      } else if (var9 > 255.0F) {
         var9 = 255.0F;
      }

      if (var10 < 0.0F) {
         var10 = 0.0F;
      } else if (var10 > 255.0F) {
         var10 = 255.0F;
      }

      if (var11 < 0.0F) {
         var11 = 0.0F;
      } else if (var11 > 255.0F) {
         var11 = 255.0F;
      }

      Color var12 = null;

      try {
         var12 = new Color(var9, var10, var11);
         return var12;
      } catch (IllegalArgumentException var14) {
         return Color.RED;
      }
   }

   public void updateProjections() {
      boolean var2 = this.settingGroup.isSettingEnabled("VILLAGERS");
      boolean var3 = this.settingGroup.isSettingEnabled("PLAYERS");
      boolean var4 = this.settingGroup.isSettingEnabled("PASSIVE");
      boolean var5 = this.settingGroup.isSettingEnabled("GOLEMS");
      boolean var6 = this.settingGroup.isSettingEnabled("ITEMS");
      boolean var7 = this.settingGroup.isSettingEnabled("MOBS");
      boolean var8 = this.settingGroup.isSettingEnabled("ALL");
      float var9 = mc.timer.renderPartialTicks;
      boolean var10 = HypixelUtil.isScoreboardTitleContaining("THE HYPIXEL PIT") && (Boolean)this.pitMode.getValue();

      for(Entity var12 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
         if (var12 instanceof EntityPlayer) {
            boolean var13 = TargetESP.isEntityPlayer((EntityPlayer)var12) || FriendManager.isFriend(var12.getName()) || NickDetectorManager.INSTANCE.isNickname(var12.getName());
            if (var10 && !var13) {
               double var14 = var12.posX;
               double var16 = var12.posY;
               double var18 = var12.posZ;
               if (var16 > Client.INSTANCE.pitSpawnY && var14 < (double)30.0F && var14 > (double)-30.0F && var18 < (double)30.0F && var18 > (double)-30.0F) {
                  this.projections.remove(var12);
                  continue;
               }
            }
         }

         double var23 = var12.lastTickPosX + (var12.posX - var12.lastTickPosX) * (double)var9 - mc.getRenderManager().viewerPosX;
         double var15 = var12.lastTickPosY + (var12.posY - var12.lastTickPosY) * (double)var9 - mc.getRenderManager().viewerPosY;
         double var17 = var12.lastTickPosZ + (var12.posZ - var12.lastTickPosZ) * (double)var9 - mc.getRenderManager().viewerPosZ;
         if ((var8 || var12 instanceof EntityPlayer && var3 || (var12 instanceof EntityAnimal || var12 instanceof EntitySnowman || var12 instanceof EntitySquid) && var4 || (var12 instanceof EntityMob || var12 instanceof EntitySlime || var12 instanceof EntityGhast || var12 instanceof EntityDragon) && var7 || var12 instanceof EntityItem && var6 || var12 instanceof EntityVillager && var2 || var12 instanceof EntityGolem && var5) && var12 != mc.thePlayer) {
            if (var12 instanceof EntityItem) {
               EntityItem var19 = (EntityItem)var12;
               var15 += (double)(MathHelper.sin(((float)var19.getAge() + var9) / 10.0F + var19.hoverStart) * 0.1F + 0.2F);
            }

            float var24 = var12.getCollisionBorderSize();
            AxisAlignedBB var20 = var12.getEntityBoundingBox().p((double)var24, (double)var24, (double)var24);
            AxisAlignedBB var21 = new AxisAlignedBB(var20.minX - var12.posX, var20.minY - var12.posY, var20.minZ - var12.posZ, var20.maxX - var12.posX, var20.maxY - var12.posY, var20.maxZ - var12.posZ);
            ProjectionBuffer var22;
            if (this.projections.containsKey(var12)) {
               var22 = (ProjectionBuffer)this.projections.get(var12);
               RenderUtil.projectBoundingBox(var23, var15, var17, var21, var22);
            } else {
               var22 = new ProjectionBuffer(new double[4]);
               RenderUtil.projectBoundingBox(var23, var15, var17, var21, var22);
               this.projections.put(var12, var22);
            }

            if (var22.valArray[0] == (double)-1337.0F) {
               this.projections.remove(var12);
            }
         }
      }

   }

   public static int getIntForEntityPlayer(EntityPlayer var0) {
      int var2 = 0;
      NetHandlerPlayClient var3 = mc.thePlayer.sendQueue;

      for(NetworkPlayerInfo var6 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(new ArrayList(var3.getPlayerInfoMap()))) {
         if (var6.getGameProfile() != null && (var0.getGameProfile().equals(var6.getGameProfile()) || var0.getName().equals(var6.getGameProfile().getName()))) {
            if (var6.N() > 0) {
               var2 = var6.N();
            }
            break;
         }
      }

      return var2;
   }

   public void renderSimsEsp() {
      for(Entity var3 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.loadedEntityList)) {
         if (var3 instanceof EntityPlayer var4) {
            if ((var4 != mc.thePlayer || mc.gameSettings.thirdPersonView != 0) && !var4.isInvisible()) {
               float var5 = mc.timer.renderPartialTicks;
               double var10000 = var4.prevPosX + (var4.posX - var4.prevPosX) * (double)var5;
               mc.getRenderManager();
               double var6 = var10000 - RenderManager.P;
               var10000 = var4.prevPosY + (var4.posY - var4.prevPosY) * (double)var5;
               mc.getRenderManager();
               double var8 = var10000 - RenderManager.g + (double)0.5F;
               var10000 = var4.prevPosZ + (var4.posZ - var4.prevPosZ) * (double)var5;
               mc.getRenderManager();
               double var10 = var10000 - RenderManager.m;
               double var12 = (double)0.0F;
               double var14 = (double)0.0F;
               double var16 = (double)0.0F;
               GlStateManager.pushMatrix();
               GlStateManager.translate(var6, var8, var10);
               float var18 = ((float)(var4.ticksExisted - 1) + (float)(var4.ticksExisted - (var4.ticksExisted - 1)) * var5) * 5.0F;
               GlStateManager.rotate(var18, 0.0F, 1.0F, 0.0F);
               RenderUtil.begin3D();
               int var19 = ColorUtil.toArgb(50, 255, 50);
               if (FriendManager.isFriend(var4.getName())) {
                  var19 = ColorPalette.getColorRGBA_3().toArgb();
               }

               if ((Boolean)((Setting)this.settingMap.get(teamKey)).getValue()) {
                  if (TeamUtils.isEntityLivingBase(mc.thePlayer, var4)) {
                     var19 = ColorUtil.toArgb(50, 50, 255, 100);
                  } else {
                     var19 = ColorUtil.toArgb(255, 50, 50);
                  }
               }

               if (Client.getModuleManager().isClass(TargetESP.class) && TargetESP.isEntityPlayer(var4)) {
                  var19 = ColorUtil.toArgb(255, 50, 50);
               }

               RenderUtil.applyColor(ColorUtil.withAlpha(var19, 150));
               GL11.glBegin(4);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glEnd();
               RenderUtil.applyColor(ColorUtil.withAlpha(var19, 200));
               GL11.glBegin(2);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glEnd();
               GL11.glBegin(2);
               GL11.glVertex3d(var12, var14 + (double)1.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12, var14 + (double)2.5F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glEnd();
               GL11.glBegin(2);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 + (double)0.25F);
               GL11.glVertex3d(var12 + (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glVertex3d(var12, var14 + (double)2.0F, var16 - (double)0.25F);
               GL11.glVertex3d(var12 - (double)0.25F, var14 + (double)2.0F, var16);
               GL11.glEnd();
               RenderUtil.end3D();
               GlStateManager.popMatrix();
            }
         }
      }

   }

   public void lambda$onEvent$0(Entity var1) {
      this.projections.remove(var1);
   }
}
