package client.gui.component;

import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;

public class ProtocolSlider extends GuiButton {
   public float initialRatio;
   public final List protocols;
   public float sliderRatio;
   public boolean isDragging;

   public ProtocolSlider(int var1, int var2, int var3, int var4, int var5) {
      super(var1, var2, var3, Math.max(var4, 110), var5, "");
      this.initialRatio = (float)ViaLoadingBase.SUPPORTED_VERSIONS.indexOf(ViaLoadingBase.getINSTANCE().getProtocolVersion()) / (float)(ViaLoadingBase.SUPPORTED_VERSIONS.size() - 1);
      this.protocols = ViaLoadingBase.SUPPORTED_VERSIONS;
      Collections.reverse(this.protocols);
      this.sliderRatio = this.initialRatio;
      this.displayString = ((ProtocolVersion)this.protocols.get((int)Math.ceil((double)(this.sliderRatio * (float)(this.protocols.size() - 1))))).getName();
   }

   public void drawButton(Minecraft var1, int var2, int var3) {
      super.drawButton(var1, var2, var3);
   }

   public int getHoverState(boolean var1) {
      return 0;
   }

   public void mouseDragged(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         if (this.isDragging) {
            this.sliderRatio = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
            this.sliderRatio = MathHelper.clamp_float(this.sliderRatio, 0.0F, 1.0F);
            this.initialRatio = this.sliderRatio;
            int var4 = (int)Math.ceil((double)(this.sliderRatio * (float)(this.protocols.size() - 1)));
            this.displayString = ((ProtocolVersion)this.protocols.get(var4)).getName();
            ViaLoadingBase.getINSTANCE().processProtocolVersion((ProtocolVersion)this.protocols.get(var4));
         }

         var1.getTextureManager().bindTexture(buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderRatio * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderRatio * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
      }

   }

   public boolean mousePressed(Minecraft var1, int var2, int var3) {
      if (super.mousePressed(var1, var2, var3)) {
         this.sliderRatio = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
         this.sliderRatio = MathHelper.clamp_float(this.sliderRatio, 0.0F, 1.0F);
         this.initialRatio = this.sliderRatio;
         int var4 = (int)Math.ceil((double)(this.sliderRatio * (float)(this.protocols.size() - 1)));
         this.displayString = ((ProtocolVersion)this.protocols.get(var4)).getName();
         ViaLoadingBase.getINSTANCE().processProtocolVersion((ProtocolVersion)this.protocols.get(var4));
         this.isDragging = true;
         return true;
      } else {
         return false;
      }
   }

   public void mouseReleased(int var1, int var2) {
      this.isDragging = false;
   }

   public void setProtocolVersion(int var1) {
      this.initialRatio = (float)ViaLoadingBase.SUPPORTED_VERSIONS.indexOf(ProtocolVersion.getProtocol(var1)) / (float)(ViaLoadingBase.SUPPORTED_VERSIONS.size() - 1);
      this.sliderRatio = this.initialRatio;
      int var2 = (int)Math.ceil((double)(this.sliderRatio * (float)(this.protocols.size() - 1)));
      this.displayString = ((ProtocolVersion)this.protocols.get(var2)).getName();
   }
}
