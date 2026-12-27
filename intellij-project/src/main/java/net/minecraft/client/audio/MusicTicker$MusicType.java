package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public enum MusicTicker$MusicType {
   MENU(new ResourceLocation("minecraft:music.menu"), 20, 600),
   GAME(new ResourceLocation("minecraft:music.game"), 12000, 24000),
   CREATIVE(new ResourceLocation("minecraft:music.game.creative"), 1200, 3600),
   CREDITS(new ResourceLocation("minecraft:music.game.end.credits"), (int)-7076145088312639489L, (int)2274824323757768703L),
   NETHER(new ResourceLocation("minecraft:music.game.nether"), 1200, 3600),
   END_BOSS(new ResourceLocation("minecraft:music.game.end.dragon"), 0, 0),
   END(new ResourceLocation("minecraft:music.game.end"), 6000, 24000);

   public final ResourceLocation musicLocation;
   public final int q;
   public final int S;
   public static final MusicTicker$MusicType[] $VALUES = e();

   MusicTicker$MusicType(ResourceLocation arg2, int arg3, int arg4) {
      this.musicLocation = arg2;
      this.q = arg3;
      this.S = arg4;
   }

   public ResourceLocation getMusicLocation() {
      return this.musicLocation;
   }

   public int H() {
      return this.q;
   }

   public int W() {
      return this.S;
   }

   public static MusicTicker$MusicType[] e() {
      return new MusicTicker$MusicType[]{MENU, GAME, CREATIVE, CREDITS, NETHER, END_BOSS, END};
   }
}
