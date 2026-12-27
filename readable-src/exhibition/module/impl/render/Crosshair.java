package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import net.minecraft.client.gui.ScaledResolution;

public class Crosshair extends Module {
   public String gapKey = "GAP";
   public String widthKey = "WIDTH";
   public String sizeKey = "SIZE";
   public String dynamicKey = "DYNAMIC";

   public Crosshair(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.dynamicKey, new Setting(this.dynamicKey, true, "Expands when moving."));
      this.settingMap.put(this.gapKey, new Setting(this.gapKey, 5, "Crosshair Gap", (double)0.25F, (double)0.25F, (double)15.0F));
      this.settingMap.put(this.widthKey, new Setting(this.widthKey, 2, "Crosshair Width", (double)0.25F, (double)0.25F, (double)10.0F));
      this.settingMap.put(this.sizeKey, new Setting(this.sizeKey, 7, "Crosshair Size/Length", (double)0.25F, (double)0.25F, (double)15.0F));
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      double var2 = ((Number)((Setting)this.settingMap.get(this.gapKey)).getValue()).doubleValue();
      double var4 = ((Number)((Setting)this.settingMap.get(this.widthKey)).getValue()).doubleValue();
      double var6 = ((Number)((Setting)this.settingMap.get(this.sizeKey)).getValue()).doubleValue();
      ScaledResolution var8 = new ScaledResolution(mc);
      RenderUtil.drawBorderedRect((double)((float)var8.getScaledWidth() / 2.0F) - var4, (double)((float)var8.getScaledHeight() / 2.0F) - var2 - var6 - (double)(this.isDynamicActive() ? 2 : 0), (double)((float)var8.getScaledWidth() / 2.0F + 1.0F) + var4, (double)((float)var8.getScaledHeight() / 2.0F) - var2 - (double)(this.isDynamicActive() ? 2 : 0), (double)0.5F, ColorPalette.colorRGBA_9.toArgb(), ColorUtil.toArgb(0, 0, 0, ColorPalette.colorRGBA_9.alpha));
      RenderUtil.drawBorderedRect((double)((float)var8.getScaledWidth() / 2.0F) - var4, (double)((float)var8.getScaledHeight() / 2.0F) + var2 + (double)1.0F + (double)(this.isDynamicActive() ? 2 : 0) - 0.15, (double)((float)var8.getScaledWidth() / 2.0F + 1.0F) + var4, (double)((float)var8.getScaledHeight() / 2.0F + 1.0F) + var2 + var6 + (double)(this.isDynamicActive() ? 2 : 0) - 0.15, (double)0.5F, ColorPalette.colorRGBA_9.toArgb(), ColorUtil.toArgb(0, 0, 0, ColorPalette.colorRGBA_9.alpha));
      RenderUtil.drawBorderedRect((double)((float)var8.getScaledWidth() / 2.0F) - var2 - var6 - (double)(this.isDynamicActive() ? 2 : 0) + 0.15, (double)((float)var8.getScaledHeight() / 2.0F) - var4, (double)((float)var8.getScaledWidth() / 2.0F) - var2 - (double)(this.isDynamicActive() ? 2 : 0) + 0.15, (double)((float)var8.getScaledHeight() / 2.0F + 1.0F) + var4, (double)0.5F, ColorPalette.colorRGBA_9.toArgb(), ColorUtil.toArgb(0, 0, 0, ColorPalette.colorRGBA_9.alpha));
      RenderUtil.drawBorderedRect((double)((float)var8.getScaledWidth() / 2.0F) + (double)0.5F + var2 + (double)(this.isDynamicActive() ? 2 : 0), (double)((float)var8.getScaledHeight() / 2.0F) - var4, (double)((float)var8.getScaledWidth() / 2.0F) + var6 + var2 + (double)0.5F + (double)(this.isDynamicActive() ? 2 : 0), (double)((float)var8.getScaledHeight() / 2.0F + 1.0F) + var4, (double)0.5F, ColorPalette.colorRGBA_9.toArgb(), ColorUtil.toArgb(0, 0, 0, ColorPalette.colorRGBA_9.alpha));
   }

   public boolean isDynamicActive() {
      return (Boolean)((Setting)this.settingMap.get(this.dynamicKey)).getValue() && !mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isSneaking() && (mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F);
   }
}
