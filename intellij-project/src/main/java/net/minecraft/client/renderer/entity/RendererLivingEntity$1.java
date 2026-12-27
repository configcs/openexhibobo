package net.minecraft.client.renderer.entity;

import net.minecraft.scoreboard.Team$EnumVisible;

// $FF: synthetic class
public class RendererLivingEntity$1 {
   static final int[] $SwitchMap$net$minecraft$scoreboard$Team$EnumVisible = new int[Team$EnumVisible.values().length];

   static {
      try {
         $SwitchMap$net$minecraft$scoreboard$Team$EnumVisible[Team$EnumVisible.ALWAYS.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         $SwitchMap$net$minecraft$scoreboard$Team$EnumVisible[Team$EnumVisible.NEVER.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         $SwitchMap$net$minecraft$scoreboard$Team$EnumVisible[Team$EnumVisible.HIDE_FOR_OTHER_TEAMS.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         $SwitchMap$net$minecraft$scoreboard$Team$EnumVisible[Team$EnumVisible.HIDE_FOR_OWN_TEAM.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
