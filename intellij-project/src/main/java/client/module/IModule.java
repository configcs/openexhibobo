package client.module;

public interface IModule {
   void toggle();

   void onToggle();

   void onEnable();

   void onDisable();

   boolean isEnabled();
}
