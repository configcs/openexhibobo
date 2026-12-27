package net.minecraft.client.gui.stream;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IStream;
import net.minecraft.client.stream.NullStream;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Session$Type;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import tv.twitch.ErrorCode;

public class GuiStreamUnavailable extends GuiScreen {
   public static final Logger g = LogManager.getLogger();
   public final IChatComponent o = new ChatComponentTranslation("stream.unavailable.title", new Object[0]);
   public final GuiScreen parentScreen;
   public final GuiStreamUnavailable$Reason W;
   public final List Y;
   public final List C = Lists.newArrayList();

   public GuiStreamUnavailable(GuiScreen var1, GuiStreamUnavailable$Reason var2) {
      this(var1, var2, (List)null);
   }

   public GuiStreamUnavailable(GuiScreen var1, GuiStreamUnavailable$Reason var2, List var3) {
      this.parentScreen = var1;
      this.W = var2;
      this.Y = var3;
   }

   @Override
   public void initGui() {
      if (this.C.isEmpty()) {
         this.C.addAll(this.fontRendererObj.listFormattedStringToWidth(this.W.k().getFormattedText(), (int)(this.width * 0.75F)));
         if (this.Y != null) {
            this.C.add("");

            for (ChatComponentTranslation var3 : client.util.DecompilerRuntime.<ChatComponentTranslation>asIterable(this.Y)) {
               this.C.add(var3.getUnformattedTextForChat());
            }
         }
      }

      if (this.W.P() != null) {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 50, 150, 20, I18n.format("gui.cancel", new Object[0])));
         this.buttonList
            .add(new GuiButton(1, this.width / 2 - 155 + 160, this.height - 50, 150, 20, I18n.format(this.W.P().getFormattedText(), new Object[0])));
      } else {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 75, this.height - 50, 150, 20, I18n.format("gui.cancel", new Object[0])));
      }
   }

   @Override
   public void onGuiClosed() {
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      int var5 = Math.max((int)(this.height * 0.85 / 2.0 - this.C.size() * this.fontRendererObj.FONT_HEIGHT / 2.0F), 50);
      this.drawCenteredString(this.fontRendererObj, this.o.getFormattedText(), this.width / 2, var5 - this.fontRendererObj.FONT_HEIGHT * 2, 16777215);

      for (String var7 : client.util.DecompilerRuntime.<String>asIterable(this.C)) {
         this.drawCenteredString(this.fontRendererObj, var7, this.width / 2, var5, 10526880);
         var5 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(var1, var2, var3);
   }

   @Override
   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 1) {
            switch (this.W) {
               case LIBRARY_FAILURE:
               case INITIALIZATION_FAILURE:
               case UNKNOWN:
                  this.G("http://bugs.mojang.com/browse/MC");
               case UNSUPPORTED_OS_WINDOWS:
               case UNSUPPORTED_OS_OTHER:
               case FAILED_TWITCH_AUTH_ERROR:
               default:
                  break;
               case UNSUPPORTED_OS_MAC:
                  this.G("http://www.apple.com/osx/");
                  break;
               case ACCOUNT_NOT_MIGRATED:
                  this.G("https://account.mojang.com/migrate");
                  break;
               case ACCOUNT_NOT_BOUND:
               case FAILED_TWITCH_AUTH:
                  this.G("https://account.mojang.com/me/settings");
            }
         }

         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   public void G(String var1) {
      try {
         Class var2 = Class.forName("java.awt.Desktop");
         Object var3 = var2.getMethod("getDesktop").invoke(null);
         var2.getMethod("browse", URI.class).invoke(var3, new URI(var1));
      } catch (Throwable var4) {
         g.error("Couldn't open link", var4);
      }
   }

   public static void g(GuiScreen var0) {
      Minecraft var2 = Minecraft.getMinecraft();
      IStream var3 = var2.getTwitchStream();
      if (!OpenGlHelper.framebufferSupported) {
         ArrayList var4 = Lists.newArrayList();
         var4.add(new ChatComponentTranslation("stream.unavailable.no_fbo.version", new Object[]{GL11.glGetString(7938)}));
         var4.add(new ChatComponentTranslation("stream.unavailable.no_fbo.blend", new Object[]{GLContext.getCapabilities().GL_EXT_blend_func_separate}));
         var4.add(new ChatComponentTranslation("stream.unavailable.no_fbo.arb", new Object[]{GLContext.getCapabilities().GL_ARB_framebuffer_object}));
         var4.add(new ChatComponentTranslation("stream.unavailable.no_fbo.ext", new Object[]{GLContext.getCapabilities().GL_EXT_framebuffer_object}));
         var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.NO_FBO, var4));
      } else if (var3 instanceof NullStream) {
         if (((NullStream)var3).X().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
            var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.LIBRARY_ARCH_MISMATCH));
         } else {
            var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.LIBRARY_FAILURE));
         }
      } else if (!var3.isStreamingAvailable() && var3.getErrorCode() == ErrorCode.TTV_EC_OS_TOO_OLD) {
         switch (GuiStreamUnavailable$1.B[Util.getOSType().ordinal()]) {
            case 1:
               var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.UNSUPPORTED_OS_WINDOWS));
               break;
            case 2:
               var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.UNSUPPORTED_OS_MAC));
               break;
            default:
               var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.UNSUPPORTED_OS_OTHER));
         }
      } else if (!var2.getTwitchDetails().containsKey("twitch_access_token")) {
         if (var2.getSession().getSessionType() == Session$Type.LEGACY) {
            var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.ACCOUNT_NOT_MIGRATED));
         } else {
            var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.ACCOUNT_NOT_BOUND));
         }
      } else if (!var3.isAuthenticated()) {
         switch (GuiStreamUnavailable$1.P[var3.getAuthFailureReason().ordinal()]) {
            case 1:
               var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.FAILED_TWITCH_AUTH));
               break;
            case 2:
            default:
               var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.FAILED_TWITCH_AUTH_ERROR));
         }
      } else if (var3.getErrorCode() != null) {
         List var5 = Arrays.asList(
            new ChatComponentTranslation("stream.unavailable.initialization_failure.extra", new Object[]{ErrorCode.getString(var3.getErrorCode())})
         );
         var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.INITIALIZATION_FAILURE, var5));
      } else {
         var2.displayGuiScreen(new GuiStreamUnavailable(var0, GuiStreamUnavailable$Reason.UNKNOWN));
      }
   }
}
