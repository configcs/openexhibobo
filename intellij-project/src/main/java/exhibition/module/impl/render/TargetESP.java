package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.management.TargetManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.regex.Pattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor$ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringUtils;

public class TargetESP extends Module {
   public Setting x;
   public Setting y;
   public Setting showList;
   public final Setting preMega = new Setting("PRE-MEGA", false, "Shows players who are pre mega.");
   public static final Pattern PATTERN = Pattern.compile("§l[\\d]+g");
   public static TargetESP INSTANCE;

   public TargetESP(ModuleInfo var1) {
      super(var1);
      Dimension var2 = Toolkit.getDefaultToolkit().getScreenSize();
      this.showList = new Setting("SHOW-LIST", false, "Show target list.");
      this.x = new Setting("X", var2.getWidth() / (double)2.0F, "X Position", (double)1.0F, (double)0.0F, var2.getWidth());
      this.y = new Setting("Y", 20, "Y Position", (double)1.0F, (double)0.0F, var2.getHeight());
      this.registerSettings(new Setting[]{this.x, this.y, this.showList, this.preMega});
   }

   public Category getCategory() {
      return Category.category_7;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if ((Boolean)this.showList.getValue()) {
         RenderGuiEvent var3 = (RenderGuiEvent)var1.getEvent();
         double var4 = (double)75.0F;
         ArrayList var6 = new ArrayList();

         for(Entity var8 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
            if (var8 instanceof EntityPlayer) {
               EntityPlayer var9 = (EntityPlayer)var8;
               if (var9 != mc.thePlayer && isEntityPlayer(var9) && !FriendManager.isFriend(var9.getName())) {
                  var6.add(var9);
                  var4 = Math.max((double)Client.tTFFontRenderer_4.getStringWidth(var9.getDisplayName().getFormattedText()), var4);
               }
            }
         }

         double var19 = ((Number)this.x.getValue()).doubleValue() / (double)var3.getScaledResolution().getScaleFactor() - (double)37.5F;
         double var20 = ((Number)this.y.getValue()).doubleValue() / (double)var3.getScaledResolution().getScaleFactor();
         double var13 = (double)(10 + (var6.size() == 0 ? 0 : 1 + var6.size() * 8));
         String var15 = "Target List [" + var6.size() + "]";
         ScissorUtil.clearDepthIfEmpty();
         ScissorUtil.beginScissor();
         RenderUtil.drawRectImmediate(var19 + (double)1.5F, var20 + (double)3.0F, var19 + (double)Client.tTFFontRenderer_4.getStringWidth(var15) + (double)2.0F, var20 + (double)3.5F, -1);
         RenderUtil.drawRectImmediate(var19 + (double)2.0F, var20 + (double)3.5F, var19 + (double)Client.tTFFontRenderer_4.getStringWidth(var15) + (double)1.5F, var20 + (double)4.0F, -1);
         ScissorUtil.applyDepthFunc(513);
         RenderUtil.drawBorderedRect(var19, var20 + (double)3.0F, var19 + var4, var20 + var13, (double)0.5F, ColorUtil.grayscale(0, 0), ColorUtil.grayscale(10));
         RenderUtil.drawBorderedRect(var19 + (double)0.5F, var20 + (double)3.5F, var19 + var4 - (double)0.5F, var20 + var13 - (double)0.5F, (double)0.5F, ColorUtil.grayscale(17), ColorUtil.grayscale(48));
         ScissorUtil.endScissor();
         RenderUtil.drawRectImmediate(var19 + (double)3.0F, var20 + (double)9.0F, var19 + var4 - (double)3.0F, var20 + (double)9.5F, ColorUtil.grayscale(48));
         Client.tTFFontRenderer_4.drawStringWithShadow(var15, (double)((float)var19 + 2.0F), (double)((float)var20 + 2.5F), -1);
         float var16 = 1.0F;

         for(EntityPlayer var18 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(var6)) {
            var16 += 8.0F;
            Client.tTFFontRenderer_4.drawStringWithShadow(var18.getDisplayName().getFormattedText(), (double)((float)var19 + 2.0F), (double)((float)var20 + 2.5F + var16), -1);
         }

         RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, -1);
      }
   }

   public static boolean isEntityPlayer(EntityPlayer var0) {
      if (TargetManager.isEntityPlayer(var0)) {
         return true;
      } else {
         if (INSTANCE == null) {
            INSTANCE = (TargetESP)Client.getModuleManager().getObjectForClass(TargetESP.class);
         }

         if ((Boolean)INSTANCE.preMega.getValue()) {
            double var12 = var0.posX;
            double var13 = var0.posY;
            double var15 = var0.posZ;
            if (var13 > Client.INSTANCE.pitSpawnY && var12 < (double)30.0F && var12 > (double)-30.0F && var15 < (double)30.0F && var15 > (double)-30.0F) {
               return false;
            } else {
               for(Slot var21 : client.util.DecompilerRuntime.<Slot>asIterable(var0.inventoryContainer.inventorySlots)) {
                  if (var21.getHasStack() && HypixelUtil.isItemStack(var21.getStack()) && HypixelUtil.getListForItemStack(var21.getStack()).size() > 0 && var0.getDisplayName().getFormattedText().contains("[")) {
                     return true;
                  }
               }

               return false;
            }
         } else {
            if (HypixelUtil.scoreboardLines != null && Client.getModuleManager().isClass(TargetESP.class)) {
               boolean var2 = false;
               boolean var3 = false;
               boolean var4 = false;
               boolean var5 = false;

               for(String var7 : client.util.DecompilerRuntime.<String>asIterable(HypixelUtil.scoreboardLines)) {
                  if (var7 != null && !var7.equals("")) {
                     if (var7.toLowerCase().contains("RAGE".toLowerCase())) {
                        var5 = true;
                        var3 = true;
                     } else {
                        if (var7.toLowerCase().contains("PIZZA".toLowerCase())) {
                           var4 = true;
                           var3 = true;
                           break;
                        }

                        if (var7.toLowerCase().contains("ROBBERY".toLowerCase())) {
                           var2 = true;
                           var3 = true;
                           break;
                        }

                        if (var7.toLowerCase().contains("Event".toLowerCase())) {
                           var3 = true;
                        }
                     }
                  }
               }

               String var14 = var0.getDisplayName().getFormattedText();
               if (!var2 && PATTERN.matcher(var14).find() && !var14.contains("§l100g")) {
                  return true;
               }

               if (var4) {
                  String var17 = StringUtils.stripControlCodes(var0.getDisplayName().getUnformattedText());
                  if (var17.contains("/$") && var17.split("/\\$").length > 1) {
                     String var18 = var17.split("/\\$")[1];

                     try {
                        double var20 = Double.parseDouble(var18.trim());
                        if (var20 > (double)100.0F) {
                           return true;
                        }
                     } catch (Exception var11) {
                     }
                  }

                  return false;
               }

               if (var5) {
                  ItemStack var16 = var0.getEquipmentInSlot(2);
                  if (HypixelUtil.isItemStack(var16) && var16.getItem() instanceof ItemArmor) {
                     ItemArmor var8 = (ItemArmor)var16.getItem();
                     if (var8.getArmorMaterial() == ItemArmor$ArmorMaterial.LEATHER) {
                        for(String var10 : client.util.DecompilerRuntime.<String>asIterable(HypixelUtil.getListForItemStack(var16))) {
                           if (var10.contains("Mind")) {
                              return true;
                           }
                        }
                     }
                  }
               }

               if (var3 && (var14.contains("HELD") || var14.contains("BEAST") && !mc.thePlayer.getDisplayName().getFormattedText().contains("§lBEAST"))) {
                  return true;
               }
            }

            return false;
         }
      }
   }
}
