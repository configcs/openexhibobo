package client.module.misc;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.EntityVisibilityUtil;
import client.util.Setting;

public class Performance extends Module {
   public static boolean enabled = false;
   public static Setting fastload = new Setting("FASTLOAD", true, "Skip GC during world load");
   public static Setting particlecolor = new Setting("PARTICLECOLOR", true, "Fixed particle brightness");
   public static Setting chunklimit = new Setting("CHUNKLIMIT", true, "Limit chunk updates per frame");
   public static Setting chunklimitmax = new Setting("CHUNKLIMITMAX", 50, "Max chunk updates per frame", (double)1.0F, (double)0.0F, (double)250.0F);
   public static Setting fps = new Setting("FPS", 30, "Max FPS when enabled", (double)1.0F, (double)0.0F, (double)360.0F);
   public static Setting particleslimit = new Setting("PARTICLESLIMIT", 400, "Max particle emitters", (double)1.0F, (double)0.0F, (double)2000.0F);
   public static Setting entityculling = new Setting("ENTITYCULLING", true, "Cull entities blocked from view");
   public static Setting cullinginterval = new Setting("CULLINGINTERVAL", 75, "Interval between occlusion checks (ms)", (double)5.0F, (double)5.0F, (double)500.0F);
   public static Setting smartentityculling = new Setting("SMARTENTITYCULLING", true, "Disable culling while shaders are active");
   public static Setting nocullplayer = new Setting("NOCULLPLAYER", true, "Never cull player entities");
   public static Setting nocullentity = new Setting("NOCULLENTITY", true, "Never cull named entities");
   public static Setting noarmorstand = new Setting("NOARMORSTAND", true, "Never cull named armor stands");
   public static Setting checkrule = new Setting("CHECKRULE", true, "Keep important armor stand markers visible");
   public static Setting entitybackfacecull = new Setting("ENTITYBACKFACECULL", false, "Cull back faces of entities");
   public static Setting playerbackfacecull = new Setting("PLAYERBACKFACECULL", false, "Cull back faces of players");
   public static Setting fontrenderer = new Setting("FONTRENDERER", true, "Optimize vanilla FontRenderer only");
   public static Setting lowanimation = new Setting("LOWANIMATION", true, "Lower animation tick rate");
   public static Setting batchrendering = new Setting("BATCHRENDERING", true, "Minor batching for model rendering");
   public static Setting worldswapping = new Setting("WORLDSWAPPING", true, "Skip extra work during world swaps");

   public Performance(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{fastload, particlecolor, chunklimit, chunklimitmax, fps, particleslimit, entityculling, cullinginterval, smartentityculling, nocullplayer, nocullentity, noarmorstand, checkrule, entitybackfacecull, playerbackfacecull, fontrenderer, lowanimation, batchrendering, worldswapping});
   }

   public void onEnable() {
      enabled = true;
      EntityVisibilityUtil.clearCache();
   }

   public void onDisable() {
      enabled = false;
      EntityVisibilityUtil.clearCache();
   }

   public void onEvent(Event var1) {
   }
}
