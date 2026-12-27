package client.gui;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.hud.HUD;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.ScaledResolution;

public class HudArrayList implements HudElement {
   public float hue = 0.0F;

   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      ScaledResolution var5 = var3.scaledResolution;
      if (var3.showArrayList) {
         TTFFontRenderer var6 = Client.tTFFontRenderer_10;
         this.hue += (float)var3.colorSpeed / 5.0F;
         if (this.hue > 255.0F) {
            this.hue = 0.0F;
         }

         float var7 = this.hue;
         var6.drawStringWithShadow("§lE", (double)3.0F, (double)3.0F, var3.accentColor);
         String var8 = Client.getAuthenticatedUser().getForumUsername();
         String var9 = "xhibition";
         SimpleDateFormat var10 = new SimpleDateFormat("hh:mm a");
         Date var11 = new Date();
         String var12 = var10.format(var11);
         String var13 = var8.equalsIgnoreCase("Neohack") ? " - Brain Dead Edition" : "";
         var6.drawStringWithShadow(var9 + (var3.showTime ? " §7[§r" + var12 + "§7]§f" : "") + var13, (double)(1.5F + var6.getStringWidth("§lE")), (double)3.0F, ColorUtil.grayscale(255, 220));
         int var14 = 1;
         CopyOnWriteArrayList var15 = new CopyOnWriteArrayList();

         for(Module var19 : (Module[])Client.getModuleManager().getObjArray()) {
            if (var19.isEnabled() && !var1.isModule(var19)) {
               var15.add(var19);
            } else {
               var19.smoothValue.transitionTo((double)var19.smoothValue.getPrimaryValue(), (double)var19.smoothValue.getSecondaryValue(), 0.35F);
            }
         }

         var15.sort(Comparator.comparingDouble((java.lang.Object p0) -> HudArrayList.lambda$render$0((exhibition.management.font.TTFFontRenderer)null, ((client.module.Module) p0))));
         int var22 = 0;

         for(Module var24 : client.util.DecompilerRuntime.<Module>asIterable(var15)) {
            if (var7 > 255.0F) {
               var7 = 0.0F;
            }

            String var25 = var24.getText() != null ? " §7" + var24.getText() : "";
            float var10000 = (float)var5.getScaledWidth();
            String var10002 = var24.getMain();
            float var20 = var10000 - var6.getStringWidth(var10002 + var25) - 1.0F;
            var24.smoothValue.transitionTo((double)0.0F, (double)var14, 0.35F);
            int var21 = ThemeColors.getThemeColor(var3.colorMode, var7, var14, var3.colorSpeed, false, var22);
            var6.drawStringWithShadow(var24.getMain() + var25, (double)var20, (double)var24.smoothValue.getSecondaryValue(), var21);
            var7 += 9.0F;
            var14 += 9;
            ++var22;
         }

      }
   }

   public static double lambda$render$0(TTFFontRenderer var0, Module var1) {
      return -MathUtil.roundToMultiple((double)var0.getStringWidth(var1.getText() != null ? var1.getMain() + " " + var1.getText() : var1.getMain()), (double)0.5F);
   }
}
