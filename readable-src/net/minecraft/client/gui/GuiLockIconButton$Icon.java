package net.minecraft.client.gui;

public enum GuiLockIconButton$Icon {
   LOCKED(0, 146),
   LOCKED_HOVER(0, 166),
   LOCKED_DISABLED(0, 186),
   UNLOCKED(20, 146),
   UNLOCKED_HOVER(20, 166),
   UNLOCKED_DISABLED(20, 186);

   public final int b;
   public final int R;
   public static final GuiLockIconButton$Icon[] $VALUES = w();

   GuiLockIconButton$Icon(int arg2, int arg3) {
      this.b = arg2;
      this.R = arg3;
   }

   public int B() {
      return this.b;
   }

   public int c() {
      return this.R;
   }

   public static GuiLockIconButton$Icon[] w() {
      return new GuiLockIconButton$Icon[]{LOCKED, LOCKED_HOVER, LOCKED_DISABLED, UNLOCKED, UNLOCKED_HOVER, UNLOCKED_DISABLED};
   }
}
