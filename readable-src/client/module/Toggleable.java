package client.module;

import client.util.Keybind;

public interface Toggleable {
   void processKeybind(Keybind var1);

   void onKeyPressed();

   void onKeyReleased();
}
