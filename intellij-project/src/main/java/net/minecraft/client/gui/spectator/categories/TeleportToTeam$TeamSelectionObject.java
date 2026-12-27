package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class TeleportToTeam$TeamSelectionObject implements ISpectatorMenuObject {
   public final ScorePlayerTeam G;
   public final ResourceLocation e;
   public final List Y;

   public TeleportToTeam$TeamSelectionObject(final TeleportToTeam var1, ScorePlayerTeam var2) {
      this.G = var2;
      this.Y = Lists.newArrayList();

      for(String var5 : client.util.DecompilerRuntime.<String>asIterable(var2.getMembershipCollection())) {
         NetworkPlayerInfo var6 = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(var5);
         if (var6 != null) {
            this.Y.add(var6);
         }
      }

      if (!this.Y.isEmpty()) {
         String var7 = ((NetworkPlayerInfo)this.Y.get((new Random()).nextInt(this.Y.size()))).getGameProfile().getName();
         this.e = AbstractClientPlayer.getLocationSkin(var7);
         AbstractClientPlayer.getDownloadImageSkin(this.e, var7);
      } else {
         this.e = DefaultPlayerSkin.getDefaultSkinLegacy();
      }

   }

   public void r(SpectatorMenu var1) {
      var1.z(new TeleportToPlayer(this.Y));
   }

   public IChatComponent getSpectatorName() {
      return new ChatComponentText(this.G.getTeamName());
   }

   public void a(float var1, int var2) {
      int var4 = -1;
      String var5 = FontRenderer.getFormatFromString(this.G.getColorPrefix());
      if (var5.length() >= 2) {
         var4 = Minecraft.getMinecraft().fontRendererObj.getColorCode(var5.charAt(1));
      }

      if (var4 >= 0) {
         float var6 = (float)(var4 >> 16 & 255) / 255.0F;
         float var7 = (float)(var4 >> 8 & 255) / 255.0F;
         float var8 = (float)(var4 & 255) / 255.0F;
         Gui.H(1.0F, 1.0F, 15.0F, 15.0F, MathHelper.rgbFloatToInt(var6 * var1, var7 * var1, var8 * var1) | var2 << 24);
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(this.e);
      GlStateManager.color(var1, var1, var1, (float)var2 / 255.0F);
      Gui.drawScaledCustomSizeModalRect(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
      Gui.drawScaledCustomSizeModalRect(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
   }

   public boolean r() {
      return !this.Y.isEmpty();
   }
}
