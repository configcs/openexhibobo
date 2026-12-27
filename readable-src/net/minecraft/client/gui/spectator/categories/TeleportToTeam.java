package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class TeleportToTeam implements ISpectatorMenuView, ISpectatorMenuObject {
   public final List V = Lists.newArrayList();

   public TeleportToTeam() {
      Minecraft var2 = Minecraft.getMinecraft();
      Iterator var3 = var2.theWorld.getScoreboard().getTeams().iterator();
      if (var3.hasNext()) {
         ScorePlayerTeam var4 = (ScorePlayerTeam)var3.next();
         this.V.add(new TeleportToTeam$TeamSelectionObject(this, var4));
      }

   }

   public List s() {
      return this.V;
   }

   public IChatComponent b() {
      return new ChatComponentText("Select a team to teleport to");
   }

   public void r(SpectatorMenu var1) {
      var1.z(this);
   }

   public IChatComponent getSpectatorName() {
      return new ChatComponentText("Teleport to team member");
   }

   public void a(float var1, int var2) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.c);
      Gui.drawModalRectWithCustomSizedTexture(0, 0, 16.0F, 0.0F, 16, 16, 256.0F, 256.0F);
   }

   public boolean r() {
      for(ISpectatorMenuObject var3 : client.util.DecompilerRuntime.<ISpectatorMenuObject>asIterable(this.V)) {
         if (var3.r()) {
            return true;
         }
      }

      return false;
   }
}
