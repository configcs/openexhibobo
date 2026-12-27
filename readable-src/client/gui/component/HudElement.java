package client.gui.component;

import client.event.RenderGuiEvent;
import client.module.hud.HudContext;
import exhibition.module.impl.hud.HUD;

public interface HudElement {
   void render(HUD var1, RenderGuiEvent var2, HudContext var3);
}
