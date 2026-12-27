package net.minecraft.realms;

import java.util.List;
import net.minecraft.util.IChatComponent;

public class DisconnectedRealmsScreen extends RealmsScreen {
   public String title;
   public IChatComponent reason;
   public List lines;
   public final RealmsScreen parent;
   public int textHeight;
   public static final String b = "gui.back";

   public DisconnectedRealmsScreen(RealmsScreen var1, String var2, IChatComponent var3) {
      this.parent = var1;
      this.title = getLocalizedString(var2);
      this.reason = var3;
   }

   public void init() {
      Realms.setConnectedToRealms(false);
      this.T();
      this.lines = this.fontSplit(this.reason.getFormattedText(), this.w() - 50);
      this.textHeight = this.lines.size() * this.P();
      this.x(newButton(0, this.w() / 2 - 100, this.s() / 2 + this.textHeight / 2 + this.P(), getLocalizedString("gui.back")));
   }

   public void keyPressed(char var1, int var2) {
      if (var2 == 1) {
         Realms.setScreen(this.parent);
      }

   }

   public void buttonClicked(RealmsButton var1) {
      if (var1.id() == 0) {
         Realms.setScreen(this.parent);
      }

   }

   public void render(int var1, int var2, float var3) {
      this.renderBackground();
      this.L(this.title, this.w() / 2, this.s() / 2 - this.textHeight / 2 - this.P() * 2, 11184810);
      int var5 = this.s() / 2 - this.textHeight / 2;
      if (this.lines != null) {
         for(String var7 : client.util.DecompilerRuntime.<String>asIterable(this.lines)) {
            this.L(var7, this.w() / 2, var5, 16777215);
            var5 += this.P();
         }
      }

      super.render(var1, var2, var3);
   }
}
