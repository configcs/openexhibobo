package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuView;
import net.minecraft.client.gui.spectator.PlayerMenuObject;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings$GameType;

public class TeleportToPlayer implements ISpectatorMenuView, ISpectatorMenuObject {
   public static final Ordering S = Ordering.from(new TeleportToPlayer$1());
   public final List r;

   public TeleportToPlayer() {
      this(S.sortedCopy(Minecraft.getMinecraft().getNetHandler().getPlayerInfoMap()));
   }

   public TeleportToPlayer(Collection var1) {
      this.r = Lists.newArrayList();
      Iterator var3 = S.sortedCopy(var1).iterator();
      if (var3.hasNext()) {
         NetworkPlayerInfo var4 = (NetworkPlayerInfo)var3.next();
         if (var4.getGameType() != WorldSettings$GameType.SPECTATOR) {
            this.r.add(new PlayerMenuObject(var4.getGameProfile()));
         }
      }

   }

   public List s() {
      return this.r;
   }

   public IChatComponent b() {
      return new ChatComponentText("Select a player to teleport to");
   }

   public void r(SpectatorMenu var1) {
      var1.z(this);
   }

   public IChatComponent getSpectatorName() {
      return new ChatComponentText("Teleport to player");
   }

   public void a(float var1, int var2) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(GuiSpectator.c);
      Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, 16, 16, 256.0F, 256.0F);
   }

   public boolean r() {
      return !this.r.isEmpty();
   }
}
