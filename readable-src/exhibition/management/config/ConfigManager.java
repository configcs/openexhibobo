package exhibition.management.config;

import client.event.EventBus;
import client.gui.click.ClickGuiSettings;
import client.management.SettingGroup;
import client.module.LegacyCategory;
import client.module.Module;
import client.util.ChatUtil;
import client.util.FileCategory;
import client.util.KeyModifier;
import client.util.Keybind;
import client.util.ModeSetting;
import client.util.Setting;
import client.util.ValueParser;
import exhibition.Client;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ConfigManager {
   public ConfigManager() {
      String var2 = Client.getFile_3().getAbsolutePath();
      String var3 = var2 + (var2.endsWith(File.separator) ? FileCategory.Configs.getText() : File.separator + FileCategory.Configs.getText());
      File var4 = new File(var3);
      if (!var4.exists()) {
         var4.mkdirs();
      }

   }

   public void createConfig(String var1) {
      String var3 = var1.toLowerCase();
      if (var3.equalsIgnoreCase("")) {
         ChatUtil.sendClientMessage("§4[§cE§4]§7 ERROR: Config name cannot be blank!");
      } else {
         File var4 = this.getFile();
         if (var4.isDirectory() && var4.listFiles() != null) {
            for(File var8 : var4.listFiles()) {
               if (var8.getAbsolutePath().endsWith(".cfg") && var8.getName().equalsIgnoreCase(var3 + ".cfg")) {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Config already exists!");
                  return;
               }
            }
         }

         String var10002 = String.valueOf(var4);
         File var10 = new File(var10002 + "/" + var3 + ".cfg");

         try {
            if (var10.createNewFile()) {
               this.saveConfig(var3);
               ChatUtil.sendClientMessage("§4[§cE§4]§7 Successfully created config file!");
            }
         } catch (IOException var9) {
            ChatUtil.sendClientMessage("§4[§cE§4]§7 An internal error occurred: §c" + var9.getMessage());
         }

      }
   }

   public void deleteConfig(String var1) {
      File var3 = this.getFile();
      if (var3.isDirectory() && var3.listFiles() != null) {
         for(File var7 : var3.listFiles()) {
            if (var7.getAbsolutePath().endsWith(".cfg")) {
               String var10000 = var7.getName();
               String var10001 = var1.toLowerCase();
               if (var10000.equalsIgnoreCase(var10001 + ".cfg")) {
                  if (var7.delete()) {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Config deleted successfully!");
                  } else {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 An error occurred deleting config.!");
                  }

                  return;
               }
            }
         }

         ChatUtil.sendClientMessage("§4[§cE§4]§7 No configs with the name \"§7" + var1 + "§8\" exist! Try §a.config list§8!");
      }

   }

   public List getConfigNames() {
      File var2 = this.getFile();
      ArrayList var3 = new ArrayList();
      if (var2.isDirectory() && var2.listFiles() != null) {
         for(File var7 : var2.listFiles()) {
            if (var7.getAbsolutePath().endsWith(".cfg")) {
               var3.add(var7.getName().replace(".cfg", ""));
            }
         }
      }

      return var3;
   }

   public void loadConfig(String var1) {
      File var3 = this.getFile();
      if (var3.isDirectory() && var3.listFiles() != null) {
         for(File var7 : var3.listFiles()) {
            if (var7.getAbsolutePath().endsWith(".cfg")) {
               String var10000 = var7.getName();
               String var10001 = var1.toLowerCase();
               if (var10000.equalsIgnoreCase(var10001 + ".cfg")) {
                  ArrayList var8 = new ArrayList();

                  try {
                     BufferedReader var9 = new BufferedReader(new InputStreamReader(new FileInputStream(var7), StandardCharsets.UTF_8));

                     String var10;
                     while((var10 = var9.readLine()) != null) {
                        var8.add(var10);
                     }

                     var9.close();
                     if (!var8.isEmpty()) {
                        this.applyModules(var8);
                        this.applySettings(var8);
                        this.applyKeybinds(var8);
                     }

                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Config loaded successfully!");
                     return;
                  } catch (Exception var11) {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Error loading config: §c" + var11.getMessage());
                     var11.printStackTrace();
                  }
               }
            }
         }

         ChatUtil.sendClientMessage("§4[§cE§4]§7 No configs with the name \"§7" + var1 + "§8\" exist! Try §a.config list§8!");
      }

   }

   public void saveConfig(String var1) {
      File var3 = this.getFile();

      try {
         if (var3.isDirectory() && var3.listFiles() != null) {
            for(File var7 : var3.listFiles()) {
               if (var7.getAbsolutePath().endsWith(".cfg")) {
                  String var10000 = var7.getName();
                  String var10001 = var1.toLowerCase();
                  if (var10000.equalsIgnoreCase(var10001 + ".cfg")) {
                     List var8 = (List)Stream.concat(Stream.concat(this.serializeModules().stream(), this.serializeSettings().stream()), this.serializeKeybinds().stream()).collect(Collectors.toList());

                     try {
                        BufferedWriter var9 = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(var7), StandardCharsets.UTF_8));

                        for(String var11 : client.util.DecompilerRuntime.<String>asIterable(var8)) {
                           ((Writer)var9).write(var11 + System.getProperty("line.separator"));
                        }

                        ((Writer)var9).close();
                        ChatUtil.sendClientMessage("§4[§cE§4]§7 Config saved successfully!");
                        return;
                     } catch (Exception var12) {
                        var12.printStackTrace();
                        ChatUtil.sendClientMessage("§4[§cE§4]§7 An error occurred while saving config: §c" + var12.getMessage());
                     }
                  }
               }
            }

            ChatUtil.sendClientMessage("§4[§cE§4]§7 No configs with the name \"§7" + var1 + "§8\" exist! Try §a.config list§8!");
         }
      } catch (Exception var13) {
      }

   }

   public File getFile() {
      String var10002 = Client.getFile_3().getAbsolutePath();
      File var2 = new File(var10002 + File.separator + FileCategory.Configs.getText());
      if (!var2.exists()) {
         var2.mkdirs();
      }

      return var2;
   }

   public List serializeModules() {
      ArrayList var2 = new ArrayList();

      for(Module var6 : (Module[])Client.getModuleManager().getObjArray()) {
         String var7 = var6.getMain();
         String var8 = Boolean.toString(var6.isEnabled());
         String var9 = Boolean.toString(var6.isHidden());
         var2.add(String.format("%s:%s:%s:%s", "MOD", var7, var8, var9));
      }

      return var2;
   }

   public List serializeSettings() {
      ArrayList var2 = new ArrayList();

      for(Module var6 : (Module[])Client.getModuleManager().getObjArray()) {
         for(Setting var8 : client.util.DecompilerRuntime.<Setting>asIterable(var6.getSettingMap().values())) {
            if (var8.getValue() instanceof ModeSetting) {
               String var9 = var6.getMain();
               String var10 = var8.getText();
               String var11 = ((ModeSetting)var8.getValue()).getText_2();
               var2.add(String.format("%s:%s:%s:%s", "SET", var9, var10, var11));
            } else if (var8.getValue() instanceof SettingGroup) {
               String var13 = var6.getMain();
               String var15 = var8.getText();
               ArrayList var17 = new ArrayList();
               ((SettingGroup)var8.getValue()).getSettings().forEach((java.lang.Object p0) -> ConfigManager.lambda$saveSettings$0((java.util.List)null, ((client.util.Setting) p0)));
               String var12 = var17.toString();
               var2.add(String.format("%s:%s:%s:%s", "SET", var13, var15, var12));
            } else {
               String var14 = var6.getMain();
               String var16 = var8.getText();
               String var18 = var8.getValue().toString();
               var2.add(String.format("%s:%s:%s:%s", "SET", var14, var16, var18));
            }
         }
      }

      return var2;
   }

   public List serializeKeybinds() {
      ArrayList var2 = new ArrayList();

      for(Module var6 : (Module[])Client.getModuleManager().getObjArray()) {
         Keybind var7 = var6.getKeybind();
         var2.add(String.format("%s:%s:%s:%s:%s:%s", "BIND", var6.getMain(), var7.getKeyCode(), var7.getKeyModifier().name(), var7.isMouse(), var6.isHoldMode()));
      }

      return var2;
   }

   public void applyModules(List var1) {
      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
         String[] var5 = var4.split(":");
         if (var5[0].equalsIgnoreCase("MOD")) {
            String var6 = var5[1];

            for(Module var10 : (Module[])Client.getModuleManager().getObjArray()) {
               if ((var10.getLegacyCategory() != LegacyCategory.legacyCategory_4 || (Boolean)ClickGuiSettings.loadVisuals.getValue()) && var10.getMain().equalsIgnoreCase(var6)) {
                  boolean var11 = Boolean.parseBoolean(var5[2]);
                  if (var11 && !var10.isEnabled()) {
                     var10.setEnabled(true);
                     EventBus.processEventListener(var10);
                     var10.onEnable();
                  } else if (!var11 && var10.isEnabled()) {
                     var10.setEnabled(false);
                     EventBus.processEventListener_2(var10);
                     var10.onDisable();
                  }

                  if (var5.length > 3) {
                     var10.setHidden(Boolean.parseBoolean(var5[3]));
                  }
                  break;
               }
            }
         }
      }

   }

   public void applySettings(List var1) {
      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
         String[] var5 = var4.split(":");
         if (var5[0].equalsIgnoreCase("SET")) {
            for(Module var9 : (Module[])Client.getModuleManager().getObjArray()) {
               if ((var9.getLegacyCategory() != LegacyCategory.legacyCategory_4 || (Boolean)ClickGuiSettings.loadVisuals.getValue()) && var9.getMain().equalsIgnoreCase(var5[1])) {
                  Setting var10 = Module.computeSetting(var9.getSettingMap(), var5[2]);
                  if (var10 != null) {
                     if (var5.length <= 3) {
                        if (var10.getValue().getClass().equals(String.class)) {
                           var10.setValue("");
                        }
                     } else {
                        String var11 = var5[3];
                        if (var10.getValue() instanceof Number) {
                           Object var15 = ValueParser.parseValue(var11, var10.getValue());
                           if (var15 != null) {
                              var10.setValue(var15);
                           }
                        } else if (!var10.getValue().getClass().equals(String.class)) {
                           if (var10.getValue().getClass().equals(Boolean.class)) {
                              var10.setValue(Boolean.parseBoolean(var11));
                           } else if (var10.getValue().getClass().equals(ModeSetting.class)) {
                              ((ModeSetting)var10.getValue()).setValue(var11);
                           } else if (var10.getValue().getClass().equals(SettingGroup.class)) {
                              SettingGroup var14 = (SettingGroup)var10.getValue();
                              List var17 = Arrays.asList(var11.replace("[", "").replace("]", "").split("\\s*,\\s*"));
                              var17.forEach((java.lang.Object p0) -> ConfigManager.lambda$loadSettings$2((client.management.SettingGroup)null, ((java.lang.String) p0)));
                           }
                        } else {
                           StringBuilder var12 = new StringBuilder(var11);

                           for(int var13 = 4; var13 < var5.length; ++var13) {
                              var12.append(":");
                              var12.append(var5[var13]);
                           }

                           String var16 = var12.toString();
                           if (!var10.getText().equalsIgnoreCase("URL")) {
                              var16 = var16.replace("_", " ");
                           }

                           var10.setValue(var16);
                        }
                     }
                  }
               }
            }
         }
      }

   }

   public void applyKeybinds(List var1) {
      if ((Boolean)ClickGuiSettings.loadBinds.getValue()) {
         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
            String[] var5 = var4.split(":");
            if (var5[0].equalsIgnoreCase("BIND") && var5.length >= 3) {
               String var6 = var5[1];

               for(Module var10 : (Module[])Client.getModuleManager().getObjArray()) {
                  if (var10.getMain().equalsIgnoreCase(var6)) {
                     int var11 = Integer.parseInt(var5[2]);
                     KeyModifier var12 = var5.length > 3 ? KeyModifier.computeKeyModifier(var5[3]) : KeyModifier.None;
                     boolean var13 = var5.length > 4 && Boolean.parseBoolean(var5[4]);
                     if (var12 == KeyModifier.None && !var13) {
                        var10.processKeybind(new Keybind(var10, var11));
                     } else {
                        var10.processKeybind(new Keybind(var10, var13 ? var11 + 100 : var11, var12, var13));
                     }

                     if (var5.length > 5) {
                        var10.setHoldMode(Boolean.parseBoolean(var5[5]));
                     }
                     break;
                  }
               }
            }
         }

      }
   }

   public static void lambda$loadSettings$2(SettingGroup var0, String var1) {
      var0.getSettings().forEach((java.lang.Object p0) -> ConfigManager.lambda$loadSettings$1((java.lang.String)null, ((client.util.Setting) p0)));
   }

   public static void lambda$loadSettings$1(String var0, Setting var1) {
      String[] var2 = var0.split("=");
      if (var2[0].equalsIgnoreCase(var1.getText())) {
         String var3 = var2[1];
         var1.setValue(Boolean.valueOf(var3));
      }

   }

   public static void lambda$saveSettings$0(List var0, Setting var1) {
      String var10001 = var1.getText();
      var0.add(var10001 + "=" + String.valueOf(var1.getValue()));
   }
}
