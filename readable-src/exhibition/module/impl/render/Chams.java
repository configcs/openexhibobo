package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.event.Render3DEvent;
import client.event.RenderEntityEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorRGBA;
import client.util.ColorUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.util.TeamUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class Chams extends Module {
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);

   public Chams(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("COLORED", new Setting("COLORED", false, "Colors the player models."));
      this.settingMap.put("FLAT", new Setting("FLAT", false, "Removes lighting/shading on player models."));
      this.settingMap.put("OUTLINE", new Setting("OUTLINE", false, "Renders an outline around the player. (Requires Colored)"));
      this.settingMap.put("HAND", new Setting("HAND", false, "Colors the players hand in first person. (Requires Colored)"));
      this.settingMap.put("COLOR", new Setting("COLOR", new ModeSetting("Color", "Friend", new String[]{"Friend", "TeamColor", "Team", "Custom", "Rainbow"}), "Sets the color for chams."));
   }

   public void applyColor() {
      ColorRGBA var1 = ColorPalette.getColorRGBA_3();
      int var2 = MathHelper.hsvToRGB(this.smoothTransition.getIntValue() / 255.0F, 0.8F, 1.0F);
      RenderUtil.applyColor(ColorUtil.withAlpha(var2, var1.getAlpha()));
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderEntityEvent.class, PlayerTickEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render3DEvent) {
         this.smoothTransition.update(255.0F, 1);
         if (this.smoothTransition.getIntValue() >= 255.0F) {
            this.smoothTransition.setAmount(this.smoothTransition.getIntValue() - 255.0F);
         }
      }

      if (var1 instanceof RenderEntityEvent var3) {
         boolean var4 = (Boolean)((Setting)this.settingMap.get("COLORED")).getValue();
         if (var3.getEntityLivingBase() instanceof EntityPlayer && var3.isPreRender()) {
            if (var4) {
               var1.setCancelled(true);

               try {
                  Render var5 = mc.getRenderManager().getEntityRenderObject(var3.getEntityLivingBase());
                  if (var5 != null && mc.getRenderManager().renderEngine != null && var5 instanceof RendererLivingEntity) {
                     GL11.glPushMatrix();
                     GL11.glDisable(2929);
                     GlStateManager.disableTexture2D();
                     GlStateManager.enableBlend();
                     GlStateManager.disableAlpha();
                     GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                     GlStateManager.shadeModel(7425);
                     String var6 = ((ModeSetting)((Setting)this.settingMap.get("COLOR")).getValue()).getText_2();
                     boolean var7 = false;
                     if ((Boolean)((Setting)this.settingMap.get("FLAT")).getValue() && GL11.glIsEnabled(2896)) {
                        var7 = true;
                        GL11.glDisable(2896);
                     }

                     switch (var6) {
                        case "Friend":
                           if (FriendManager.isFriend(var3.getEntityLivingBase().getName())) {
                              RenderUtil.applyColor(ColorPalette.getColorRGBA_4().toArgb());
                           } else {
                              RenderUtil.applyColor(ColorPalette.getColorRGBA_6().toArgb());
                           }
                           break;
                        case "TeamColor":
                           String var10 = var3.getEntityLivingBase().getDisplayName().getFormattedText();

                           for(int var22 = 0; var22 < var10.length(); ++var22) {
                              if (var10.charAt(var22) == 167 && var22 + 1 < var10.length()) {
                                 char var27 = Character.toLowerCase(var10.charAt(var22 + 1));
                                 int var31 = "0123456789abcdefklmnorg".indexOf(var27);
                                 if (var31 < 16) {
                                    try {
                                       int var35 = mc.fontRendererObj.colorCode[var31];
                                       RenderUtil.setColorRGBA(255.0F, (int)((double)(var35 >> 16) / (double)1.5F), (int)((double)(var35 >> 8 & 255) / (double)1.5F), (int)((double)(var35 & 255) / (double)1.5F));
                                    } catch (ArrayIndexOutOfBoundsException var16) {
                                    }
                                 }
                              }
                           }
                           break;
                        case "Team":
                           if (var3.getEntityLivingBase() instanceof EntityPlayer) {
                              if (TeamUtils.isEntityLivingBase(mc.thePlayer, (EntityPlayer)var3.getEntityLivingBase())) {
                                 ColorRGBA var20 = ColorPalette.colorRGBA;
                                 RenderUtil.setColorRGBA(1.0F, (int)((double)var20.getRed() / (double)1.5F), (int)((double)var20.getGreen() / (double)1.5F), (int)((double)var20.getBlue() / (double)1.5F));
                              } else {
                                 ColorRGBA var21 = ColorPalette.colorRGBA_2;
                                 RenderUtil.setColorRGBA(1.0F, (int)((double)var21.getRed() / (double)1.5F), (int)((double)var21.getGreen() / (double)1.5F), (int)((double)var21.getBlue() / (double)1.5F));
                              }
                           }
                           break;
                        case "Custom":
                           ColorRGBA var11 = ColorPalette.colorRGBA_11;
                           RenderUtil.applyColor(var11.toArgb());
                           break;
                        case "Rainbow":
                           ColorRGBA var12 = ColorPalette.colorRGBA_11;
                           float var13 = this.smoothTransition.getIntValue() + (float)var3.getEntityLivingBase().getEntityId() / 5.0F + (float)Math.abs(var3.getEntityLivingBase().getName().hashCode()) / 300.0F;
                           var13 %= 255.0F;
                           int var14 = MathHelper.hsvToRGB(var13 / 255.0F % 1.0F, 0.8F, 1.0F);
                           RenderUtil.applyColor(ColorUtil.withAlpha(var14, var12.getAlpha()));
                     }

                     ((RendererLivingEntity)var5).renderModel(var3.getEntityLivingBase(), var3.getAmount(), var3.getAmount_2(), var3.getAmount_3(), var3.getAmount_4(), var3.getAmount_5(), var3.getAmount_7());
                     GL11.glEnable(2929);
                     switch (var6) {
                        case "Friend":
                           if (FriendManager.isFriend(var3.getEntityLivingBase().getName())) {
                              RenderUtil.applyColor(ColorPalette.getColorRGBA_3().toArgb());
                           } else {
                              RenderUtil.applyColor(ColorPalette.getColorRGBA_5().toArgb());
                           }
                           break;
                        case "TeamColor":
                           String var19 = var3.getEntityLivingBase().getDisplayName().getFormattedText();

                           for(int var26 = 0; var26 < var19.length(); ++var26) {
                              if (var19.charAt(var26) == 167 && var26 + 1 < var19.length()) {
                                 char var29 = Character.toLowerCase(var19.charAt(var26 + 1));
                                 int var34 = "0123456789abcdefklmnorg".indexOf(var29);
                                 if (var34 < 16) {
                                    try {
                                       int var37 = mc.fontRendererObj.colorCode[var34];
                                       RenderUtil.setColorRGBA(1.0F, var37 >> 16, var37 >> 8 & 255, var37 & 255);
                                    } catch (ArrayIndexOutOfBoundsException var15) {
                                    }
                                 }
                              }
                           }
                           break;
                        case "Team":
                           if (var3.getEntityLivingBase() instanceof EntityPlayer) {
                              if (TeamUtils.isEntityLivingBase(mc.thePlayer, (EntityPlayer)var3.getEntityLivingBase())) {
                                 ColorRGBA var24 = ColorPalette.colorRGBA;
                                 RenderUtil.setColorRGBA(1.0F, var24.getRed(), var24.getGreen(), var24.getBlue());
                              } else {
                                 ColorRGBA var25 = ColorPalette.colorRGBA_2;
                                 RenderUtil.setColorRGBA(1.0F, var25.getRed(), var25.getGreen(), var25.getBlue());
                              }
                           }
                           break;
                        case "Custom":
                           ColorRGBA var23 = ColorPalette.colorRGBA_10;
                           RenderUtil.applyColor(var23.toArgb());
                           break;
                        case "Rainbow":
                           ColorRGBA var28 = ColorPalette.colorRGBA_10;
                           float var32 = this.smoothTransition.getIntValue() + (float)var3.getEntityLivingBase().getEntityId() / 5.0F + (float)Math.abs(var3.getEntityLivingBase().getName().hashCode()) / 300.0F;
                           var32 %= 255.0F;
                           int var36 = MathHelper.hsvToRGB((1.0F - var32 / 255.0F) % 1.0F, 0.8F, 1.0F);
                           RenderUtil.applyColor(ColorUtil.withAlpha(var36, var28.getAlpha()));
                     }

                     ((RendererLivingEntity)var5).renderModel(var3.getEntityLivingBase(), var3.getAmount(), var3.getAmount_2(), var3.getAmount_3(), var3.getAmount_4(), var3.getAmount_5(), var3.getAmount_7());
                     GlStateManager.shadeModel(7424);
                     GlStateManager.disableBlend();
                     GlStateManager.enableAlpha();
                     GlStateManager.enableTexture2D();
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     if ((Boolean)((Setting)this.settingMap.get("FLAT")).getValue() && var7) {
                        GL11.glEnable(2896);
                     }

                     GL11.glPopMatrix();
                     ((RendererLivingEntity)var5).renderLayers(var3.getEntityLivingBase(), var3.getAmount(), var3.getAmount_2(), mc.timer.renderPartialTicks, var3.getAmount_3(), var3.getAmount_4(), var3.getAmount_5(), var3.getAmount_7());
                     GL11.glPopMatrix();
                  }
               } catch (Exception var17) {
               }
            } else {
               GL11.glEnable(32823);
               GL11.glPolygonOffset(1.0F, -1100000.0F);
            }
         } else if (!var4 && var3.getEntityLivingBase() instanceof EntityPlayer && var3.isPostRender()) {
            GL11.glDisable(32823);
            GL11.glPolygonOffset(1.0F, 1100000.0F);
         }
      }

   }

   public boolean isOutlineEnabled() {
      return this.isEnabled() && (Boolean)((Setting)this.settingMap.get("OUTLINE")).getValue() && (Boolean)((Setting)this.settingMap.get("COLORED")).getValue();
   }

   public boolean isHandRenderEnabled() {
      return this.isEnabled() && (Boolean)((Setting)this.settingMap.get("HAND")).getValue() && (Boolean)((Setting)this.settingMap.get("COLORED")).getValue();
   }
}
