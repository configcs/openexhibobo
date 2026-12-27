package client.util;

import client.minecraft.MinecraftHolder;
import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

public class ProtocolVersionUtil implements MinecraftHolder {
   public static boolean isSingleplayer() {
      return mc.isSingleplayer();
   }

   public static boolean isProtocolAbove47() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() > 47 && !isSingleplayer();
   }

   public static boolean isNewerThan1_8() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThan(ProtocolVersion.v1_8) && !isSingleplayer();
   }

   public static boolean isOlderThan1_9() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_9) && !isSingleplayer();
   }

   public static boolean isAtMost1_8() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_8) && !isSingleplayer();
   }

   public static boolean isAtLeast1_9() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_9) && !isSingleplayer();
   }

   public static boolean isAtLeast1_11() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_11) && !isSingleplayer();
   }

   public static boolean isAtLeast1_12() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_12) && !isSingleplayer();
   }

   public static boolean isAtMost1_12_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_12_2) && !isSingleplayer();
   }

   public static boolean isOlderThan1_13() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_13) && !isSingleplayer();
   }

   public static boolean isAtLeast1_13() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_13) && !isSingleplayer();
   }

   public static boolean isNewerThan1_13_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThan(ProtocolVersion.v1_13_2) && !isSingleplayer();
   }

   public static boolean isAtMost1_13_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_13_2) && !isSingleplayer();
   }

   public static boolean isOlderThan1_14() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_14) && !isSingleplayer();
   }

   public static boolean isAtLeast1_14() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_14) && !isSingleplayer();
   }

   public static boolean isAtLeast1_15() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_15) && !isSingleplayer();
   }

   public static boolean isAtMost1_15_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_15_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_16() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_16) && !isSingleplayer();
   }

   public static boolean isAtLeast1_16_4() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_16_4) && !isSingleplayer();
   }

   public static boolean isAtLeast1_17() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_17) && !isSingleplayer();
   }

   public static boolean isAtLeast1_18() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_18) && !isSingleplayer();
   }

   public static boolean isAtLeast1_19() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_19) && !isSingleplayer();
   }

   public static boolean isOlderThan1_19() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_19) && !isSingleplayer();
   }

   public static boolean isAtLeast1_19_4() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_19_4) && !isSingleplayer();
   }

   public static boolean isOlderThan1_20() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_20) && !isSingleplayer();
   }

   public static boolean isOlderThan1_20_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_20_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_20() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_20) && !isSingleplayer();
   }

   public static boolean isAtMost1_20_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_20_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_20_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_20_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_20_3() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_20_3) && !isSingleplayer();
   }

   public static boolean isAtMost1_20_5() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThanOrEqualTo(ProtocolVersion.v1_20_5) && !isSingleplayer();
   }

   public static boolean isAtLeast1_21() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_21) && !isSingleplayer();
   }

   public static boolean isOlderThan1_21_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().olderThan(ProtocolVersion.v1_21_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_21_2() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_21_2) && !isSingleplayer();
   }

   public static boolean isAtLeast1_21_5() {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v1_21_5) && !isSingleplayer();
   }
}
