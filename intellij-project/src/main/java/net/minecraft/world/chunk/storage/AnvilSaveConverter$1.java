package net.minecraft.world.chunk.storage;

import java.io.File;
import java.io.FilenameFilter;

public class AnvilSaveConverter$1 implements FilenameFilter {
   public static final String a = ".mcr";

   AnvilSaveConverter$1(AnvilSaveConverter var1) {
   }

   public boolean accept(File var1, String var2) {
      return var2.endsWith(".mcr");
   }
}
