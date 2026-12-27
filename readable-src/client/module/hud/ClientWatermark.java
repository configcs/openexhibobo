package client.module.hud;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.minecraft.MinecraftHolder;
import client.module.Module;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.gui.click.ui.Menu;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.other.AutoSkin;
import exhibition.module.impl.other.ChatCommands;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;

public class ClientWatermark implements HudElement {
   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      RenderUtil.drawBorderedRect((double)2.0F, (double)2.0F, (double)60.0F, (double)34.0F, (double)1.0F, -1603704471, -16777216);
      Client.fontRenderer_2.drawStringWithShadowOffset("Virtue 6", (double)29.0F - (double)Client.fontRenderer_2.getStringWidthCached("Virtue 6") / (double)2.0F + (double)2.0F, (double)4.0F, -4210753, 0.8F);
      double var5 = Math.sqrt(Math.pow(MinecraftHolder.mc.thePlayer.posX - MinecraftHolder.mc.thePlayer.lastTickPosX, (double)2.0F) + Math.pow(MinecraftHolder.mc.thePlayer.posZ - MinecraftHolder.mc.thePlayer.lastTickPosZ, (double)2.0F)) * (double)20.0F;
      if (MinecraftHolder.mc.timer.timerSpeed > 1.0F) {
         var5 *= (double)MinecraftHolder.mc.timer.timerSpeed;
      }

      String var7 = String.format("%.2f", var5);
      String var8 = var7 + " | " + Client.getTps();
      Client.fontRenderer_2.drawStringWithShadowOffset("Fps: " + Minecraft.getDebugFPS(), (double)29.0F - (double)Client.fontRenderer_2.getStringWidthCached("Fps: " + Minecraft.getDebugFPS()) / (double)2.0F + (double)2.0F, (double)14.0F, -6513508, 1.2F);
      Client.fontRenderer_2.drawStringWithShadowOffset(var8, (double)29.0F - (double)Client.fontRenderer_2.getStringWidthCached(var8) / (double)2.0F + (double)2.0F, (double)24.0F, -6513508, 1.2F);
      List var9 = (List)Arrays.stream((Module[])Client.getModuleManager().getObjArray()).sorted(this::lambda$render$0).collect(Collectors.toList());
      int var10 = 2;

      for(Module var12 : client.util.DecompilerRuntime.<Module>asIterable((List)var9.stream().filter((java.lang.Object p0) -> this.lambda$render$1(((client.module.Module) p0))).collect(Collectors.toList()))) {
         String var13 = this.getStringForModule(var12);
         Client.fontRenderer_2.drawStringWithShadow(var13, (double)(var2.getScaledResolution().getScaledWidth() - Client.fontRenderer_2.getStringWidthCached(var13) - 2), (double)var10, 13356753);
         var10 += 10;
      }

   }

   public String getStringForModule(Module var1) {
      return String.format("%s" + (var1.getText() != null && !var1.getText().equals("") ? " §7(%s)" : ""), var1.getMain(), var1.getText());
   }

   public boolean isModule(Module var1) {
      return this.isClass(var1.getClass()) || var1.isHidden();
   }

   public boolean isClass(Class var1) {
      return var1.equals(ChatCommands.class) || var1.equals(TabGUI.class) || var1.equals(Menu.class) || var1.equals(HUD.class) || var1.equals(AutoSkin.class);
   }

   public boolean lambda$render$1(Module var1) {
      return !this.isModule(var1) && var1.isEnabled();
   }

   public int lambda$render$0(Module var1, Module var2) {
      String var3 = this.getStringForModule(var1);
      String var4 = this.getStringForModule(var2);
      return Client.fontRenderer_2.getStringWidthCached(var4) - Client.fontRenderer_2.getStringWidthCached(var3);
   }
}
