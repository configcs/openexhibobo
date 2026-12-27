package net.minecraft.client.gui.stream;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public enum GuiStreamUnavailable$Reason {
   NO_FBO(new ChatComponentTranslation("stream.unavailable.no_fbo", new Object[0])),
   LIBRARY_ARCH_MISMATCH(new ChatComponentTranslation("stream.unavailable.library_arch_mismatch", new Object[0])),
   LIBRARY_FAILURE(
      new ChatComponentTranslation("stream.unavailable.library_failure", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.report_to_mojang", new Object[0])
   ),
   UNSUPPORTED_OS_WINDOWS(new ChatComponentTranslation("stream.unavailable.not_supported.windows", new Object[0])),
   UNSUPPORTED_OS_MAC(
      new ChatComponentTranslation("stream.unavailable.not_supported.mac", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.not_supported.mac.okay", new Object[0])
   ),
   UNSUPPORTED_OS_OTHER(new ChatComponentTranslation("stream.unavailable.not_supported.other", new Object[0])),
   ACCOUNT_NOT_MIGRATED(
      new ChatComponentTranslation("stream.unavailable.account_not_migrated", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.account_not_migrated.okay", new Object[0])
   ),
   ACCOUNT_NOT_BOUND(
      new ChatComponentTranslation("stream.unavailable.account_not_bound", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.account_not_bound.okay", new Object[0])
   ),
   FAILED_TWITCH_AUTH(
      new ChatComponentTranslation("stream.unavailable.failed_auth", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.failed_auth.okay", new Object[0])
   ),
   FAILED_TWITCH_AUTH_ERROR(new ChatComponentTranslation("stream.unavailable.failed_auth_error", new Object[0])),
   INITIALIZATION_FAILURE(
      new ChatComponentTranslation("stream.unavailable.initialization_failure", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.report_to_mojang", new Object[0])
   ),
   UNKNOWN(
      new ChatComponentTranslation("stream.unavailable.unknown", new Object[0]),
      new ChatComponentTranslation("stream.unavailable.report_to_mojang", new Object[0])
   );

   public final IChatComponent B;
   public final IChatComponent J;
   public static final GuiStreamUnavailable$Reason[] $VALUES = G();

   GuiStreamUnavailable$Reason(IChatComponent arg2) {
      this(arg2, (IChatComponent)null);
   }

   GuiStreamUnavailable$Reason(IChatComponent arg2, IChatComponent arg3) {
      this.B = arg2;
      this.J = arg3;
   }

   public IChatComponent k() {
      return this.B;
   }

   public IChatComponent P() {
      return this.J;
   }

   public static GuiStreamUnavailable$Reason[] G() {
      return new GuiStreamUnavailable$Reason[]{
         NO_FBO,
         LIBRARY_ARCH_MISMATCH,
         LIBRARY_FAILURE,
         UNSUPPORTED_OS_WINDOWS,
         UNSUPPORTED_OS_MAC,
         UNSUPPORTED_OS_OTHER,
         ACCOUNT_NOT_MIGRATED,
         ACCOUNT_NOT_BOUND,
         FAILED_TWITCH_AUTH,
         FAILED_TWITCH_AUTH_ERROR,
         INITIALIZATION_FAILURE,
         UNKNOWN
      };
   }
}
