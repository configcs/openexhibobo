package net.minecraft.crash;

import client.minecraft.Reflector;
import client.minecraft.optifine.CrashReportWriter;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.util.ReportedException;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
   public static final Logger logger = LogManager.getLogger();
   public final String description;
   public final Throwable cause;
   public final CrashReportCategory theReportCategory = new CrashReportCategory(this, "System Details");
   public final List crashReportSections = Lists.newArrayList();
   public File crashReportFile;
   public boolean firstCategoryInCrashReport = true;
   public StackTraceElement[] stacktrace = new StackTraceElement[0];
   public boolean k = false;

   public CrashReport(String var1, Throwable var2) {
      this.description = var1;
      this.cause = var2;
      this.populateEnvironment();
   }

   public void populateEnvironment() {
      this.theReportCategory.addCrashSectionCallable("Minecraft Version", new CrashReport$1(this));
      this.theReportCategory.addCrashSectionCallable("Operating System", new CrashReport$2(this));
      this.theReportCategory.addCrashSectionCallable("Java Version", new CrashReport$3(this));
      this.theReportCategory.addCrashSectionCallable("Java VM Version", new CrashReport$4(this));
      this.theReportCategory.addCrashSectionCallable("Memory", new CrashReport$5(this));
      this.theReportCategory.addCrashSectionCallable("JVM Flags", new CrashReport$6(this));
      this.theReportCategory.addCrashSectionCallable("IntCache", new CrashReport$7(this));
      if (Reflector.reflectorMethod_13.exists()) {
         Object var1 = Reflector.invokeStaticObject(Reflector.reflectorMethod_17, new Object[0]);
         Reflector.invokeString(var1, Reflector.reflectorMethod_13, new Object[]{this, this.theReportCategory});
      }

   }

   public String getDescription() {
      return this.description;
   }

   public Throwable getCrashCause() {
      return this.cause;
   }

   public void getSectionsInStringBuilder(StringBuilder var1) {
      if ((this.stacktrace == null || this.stacktrace.length <= 0) && this.crashReportSections.size() > 0) {
         this.stacktrace = (StackTraceElement[])ArrayUtils.subarray(((CrashReportCategory)this.crashReportSections.get(0)).getStackTrace(), 0, 1);
      }

      if (this.stacktrace != null && this.stacktrace.length > 0) {
         var1.append("-- Head --\n");
         var1.append("Stacktrace:\n");

         for(StackTraceElement var6 : this.stacktrace) {
            var1.append("\t").append("at ").append(var6.toString());
            var1.append("\n");
         }

         var1.append("\n");
      }

      for(CrashReportCategory var8 : client.util.DecompilerRuntime.<CrashReportCategory>asIterable(this.crashReportSections)) {
         var8.appendToStringBuilder(var1);
         var1.append("\n\n");
      }

      this.theReportCategory.appendToStringBuilder(var1);
   }

   public String getCauseStackTraceOrString() {
      StringWriter var2 = null;
      PrintWriter var3 = null;
      Object var4 = this.cause;
      if (((Throwable)var4).getMessage() == null) {
         if (var4 instanceof NullPointerException) {
            var4 = new NullPointerException(this.description);
         } else if (var4 instanceof StackOverflowError) {
            var4 = new StackOverflowError(this.description);
         } else if (var4 instanceof OutOfMemoryError) {
            var4 = new OutOfMemoryError(this.description);
         }

         ((Throwable)var4).setStackTrace(this.cause.getStackTrace());
      }

      String var5 = ((Throwable)var4).toString();

      try {
         var2 = new StringWriter();
         var3 = new PrintWriter(var2);
         ((Throwable)var4).printStackTrace(var3);
         var5 = var2.toString();
      } finally {
         IOUtils.closeQuietly(var2);
         IOUtils.closeQuietly(var3);
      }

      return var5;
   }

   public String getCompleteReport() {
      if (!this.k) {
         this.k = true;
         CrashReportWriter.sendCrashReport(this, this.theReportCategory);
      }

      StringBuilder var2 = new StringBuilder();
      var2.append("---- Minecraft Crash Report ----\n");
      Reflector.invokeStaticObject(Reflector.reflectorMethod, new Object[]{var2});
      Reflector.invokeStaticObject(Reflector.reflectorMethod_2, new Object[]{var2});
      var2.append("// ");
      var2.append(getWittyComment());
      var2.append("\n\n");
      var2.append("Time: ");
      var2.append((new SimpleDateFormat()).format(new Date()));
      var2.append("\n");
      var2.append("Description: ");
      var2.append(this.description);
      var2.append("\n\n");
      var2.append(this.getCauseStackTraceOrString());
      var2.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

      for(int var3 = 0; var3 < 87; ++var3) {
         var2.append("-");
      }

      var2.append("\n\n");
      this.getSectionsInStringBuilder(var2);
      return var2.toString();
   }

   public File getFile() {
      return this.crashReportFile;
   }

   public boolean saveToFile(File var1) {
      if (this.crashReportFile != null) {
         return false;
      } else {
         if (var1.getParentFile() != null) {
            var1.getParentFile().mkdirs();
         }

         try {
            FileWriter var2 = new FileWriter(var1);
            var2.write(this.getCompleteReport());
            var2.close();
            this.crashReportFile = var1;
            return true;
         } catch (Throwable var3) {
            logger.error("Could not save crash report to " + String.valueOf(var1), var3);
            return false;
         }
      }
   }

   public CrashReportCategory getCategory() {
      return this.theReportCategory;
   }

   public CrashReportCategory makeCategory(String var1) {
      return this.makeCategoryDepth(var1, 1);
   }

   public CrashReportCategory makeCategoryDepth(String var1, int var2) {
      CrashReportCategory var4 = new CrashReportCategory(this, var1);
      if (this.firstCategoryInCrashReport) {
         int var5 = var4.getPrunedStackTrace(var2);
         StackTraceElement[] var6 = this.cause.getStackTrace();
         StackTraceElement var7 = null;
         StackTraceElement var8 = null;
         int var9 = var6.length - var5;
         if (var9 < 0) {
            System.out.println("Negative index in crash report handler (" + var6.length + "/" + var5 + ")");
         }

         if (var6 != null && 0 <= var9 && var9 < var6.length) {
            var7 = var6[var9];
            if (var6.length + 1 - var5 < var6.length) {
               var8 = var6[var6.length + 1 - var5];
            }
         }

         this.firstCategoryInCrashReport = var4.firstTwoElementsOfStackTraceMatch(var7, var8);
         if (var5 > 0 && !this.crashReportSections.isEmpty()) {
            CrashReportCategory var10 = (CrashReportCategory)this.crashReportSections.get(this.crashReportSections.size() - 1);
            var10.trimStackTraceEntriesFromBottom(var5);
         } else if (var6 != null && var6.length >= var5 && 0 <= var9 && var9 < var6.length) {
            this.stacktrace = new StackTraceElement[var9];
            System.arraycopy(var6, 0, this.stacktrace, 0, this.stacktrace.length);
         } else {
            this.firstCategoryInCrashReport = false;
         }
      }

      this.crashReportSections.add(var4);
      return var4;
   }

   public static String getWittyComment() {
      String[] var0 = new String[]{"Who set us up the TNT?", "Everything's going to plan. No, really, that was supposed to happen.", "Uh... Did I do that?", "Oops.", "Why did you do that?", "I feel sad now :(", "My bad.", "I'm sorry, Dave.", "I let you down. Sorry :(", "On the bright side, I bought you a teddy bear!", "Daisy, daisy...", "Oh - I know what I did wrong!", "Hey, that tickles! Hehehe!", "I blame Dinnerbone.", "You should try our sister game, Minceraft!", "Don't be sad. I'll do better next time, I promise!", "Don't be sad, have a hug! <3", "I just don't know what went wrong :(", "Shall we play a game?", "Quite honestly, I wouldn't worry myself about that.", "I bet Cylons wouldn't have this problem.", "Sorry :(", "Surprise! Haha. Well, this is awkward.", "Would you like a cupcake?", "Hi. I'm Minecraft, and I'm a crashaholic.", "Ooh. Shiny.", "This doesn't make any sense!", "Why is it breaking :(", "Don't do that.", "Ouch. That hurt :(", "You're mean.", "This is a token for 1 free hug. Redeem at your nearest Mojangsta: [~~HUG~~]", "There are four lights!", "But it works on my machine."};

      try {
         return var0[(int)(System.nanoTime() % (long)var0.length)];
      } catch (Throwable var2) {
         return "Witty comment unavailable :(";
      }
   }

   public static CrashReport makeCrashReport(Throwable var0, String var1) {
      CrashReport var3;
      if (var0 instanceof ReportedException) {
         var3 = ((ReportedException)var0).getCrashReport();
      } else {
         var3 = new CrashReport(var1, var0);
      }

      return var3;
   }
}
