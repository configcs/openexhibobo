package client.gui;

public enum ScrollDirection {
   LEFT,
   SCROLL_RIGHT,
   RIGHT,
   SCROLL_LEFT;

   public static final ScrollDirection[] scrollDirectionArray = getScrollDirectionArray();

   public static ScrollDirection[] getScrollDirectionArray() {
      return new ScrollDirection[]{LEFT, SCROLL_RIGHT, RIGHT, SCROLL_LEFT};
   }
}
