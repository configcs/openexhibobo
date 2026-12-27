#!/usr/bin/env python3
"""Create IntelliJ-ready project directory from verified readable-src + resources + libs.jar."""
import os, shutil, zipfile, subprocess, json

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
PROJ = os.path.join(ROOT, "intellij-project")
SRC = os.path.join(ROOT, "readable-src")
JAR = os.path.join(ROOT, "Client.readable.jar")
LIBS_SRC = r"C:\Users\bocchi\AppData\Local\Programs\Exhibobo Launcher\Client\packs\via-release\libs.jar"
NATIVES = r"C:\Users\bocchi\AppData\Local\Programs\Exhibobo Launcher\Client\jdk\bin\natives"
CLIENT_DIR = r"C:\Users\bocchi\AppData\Local\Programs\Exhibobo Launcher\Client"
D = chr(36)

IML = '''<?xml version="1.0" encoding="UTF-8"?>
<module type="JAVA_MODULE" version="4">
  <component name="NewModuleRootManager" inherit-compiler-output="false">
    <output url="file://@D@MODULE_DIR@D@/out/production/Client" />
    <output-test url="file://@D@MODULE_DIR@D@/out/test/Client" />
    <exclude-output />
    <content url="file://@D@MODULE_DIR@D@">
      <sourceFolder url="file://@D@MODULE_DIR@D@/src/main/java" isTestSource="false" />
      <sourceFolder url="file://@D@MODULE_DIR@D@/src/main/resources" type="java-resource" />
    </content>
    <orderEntry type="inheritedJdk" />
    <orderEntry type="sourceFolder" forTests="false" />
    <orderEntry type="module-library">
      <library name="libs" type="java-imported" export="plain">
        <CLASSES>
          <root url="jar://@D@MODULE_DIR@D@/libs/libs.jar!/" />
        </CLASSES>
        <JAVADOC />
        <SOURCES />
      </library>
    </orderEntry>
  </component>
</module>
'''.replace("@D@", D)

MODULES = '''<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="ProjectModuleManager">
    <modules>
      <module fileurl="file://@D@PROJECT_DIR@D@/intellij-project.iml" filepath="@D@PROJECT_DIR@D@/intellij-project.iml" />
    </modules>
  </component>
</project>
'''.replace("@D@", D)

MISC = '''<?xml version="1.0" encoding="UTF-8"?>
<project version="4">
  <component name="ProjectRootManager" version="2" languageLevel="JDK_25" project-jdk-name="25" project-jdk-type="JavaSDK">
    <output url="file://@D@PROJECT_DIR@D@/out" />
  </component>
</project>
'''.replace("@D@", D)

RUN = '''<component name="ProjectRunConfigurationManager">
  <configuration default="false" name="Run Client" type="Application" factoryName="Application">
    <option name="MAIN_CLASS_NAME" value="client.Start" />
    <module name="intellij-project" />
    <option name="WORKING_DIRECTORY" value="__CLIENT_DIR__" />
    <option name="VM_PARAMETERS" value="-Xmx2G -Djava.library.path=__NATIVES__" />
    <option name="PROGRAM_PARAMETERS" value="" />
    <classpathModifications>
      <entry path="@D@MODULE_DIR@D@/src/main/resources" />
    </classpathModifications>
    <method v="2">
      <option name="Make" enabled="true" />
    </method>
  </configuration>
</component>
'''.replace("@D@", D).replace("__CLIENT_DIR__", CLIENT_DIR).replace("__NATIVES__", NATIVES)

README = """# Exhibition Client 1.8.9 readable IntelliJ project

- Open this folder in IntelliJ IDEA (File > Open).
- Project SDK: JDK 21+ (bytecode class file major 65). libs/libs.jar provides all bundled dependency classes
  (via-release libs.jar) required by the decompiled source.
- Run configuration Run Client runs client.Start with the game directory set to the installed Exhibobo client
  and LWJGL natives on java.library.path.
- Build with IntelliJ (Build > Build Project) or from CLI:

    javac -J-Xmx8g -nowarn -proc:none -encoding UTF-8 -d out -cp libs/libs.jar @sources.txt
"""

def main():
    shutil.rmtree(PROJ, ignore_errors=True)
    java_dst = os.path.join(PROJ, "src", "main", "java")
    res_dst = os.path.join(PROJ, "src", "main", "resources")
    shutil.copytree(SRC, java_dst)
    os.makedirs(res_dst, exist_ok=True)
    z = zipfile.ZipFile(JAR)
    nres = 0
    for n in z.namelist():
        if n.endswith("/") or n.endswith(".class") or n.startswith("META-INF/"): continue
        z.extract(n, res_dst); nres += 1
    os.makedirs(os.path.join(PROJ, "libs"), exist_ok=True)
    shutil.copy2(LIBS_SRC, os.path.join(PROJ, "libs", "libs.jar"))
    os.makedirs(os.path.join(PROJ, ".idea", "runConfigurations"), exist_ok=True)
    open(os.path.join(PROJ, "intellij-project.iml"), "w", encoding="utf-8").write(IML)
    open(os.path.join(PROJ, ".idea", "modules.xml"), "w", encoding="utf-8").write(MODULES)
    open(os.path.join(PROJ, ".idea", "misc.xml"), "w", encoding="utf-8").write(MISC)
    open(os.path.join(PROJ, ".idea", "runConfigurations", "RunClient.xml"), "w", encoding="utf-8").write(RUN)
    open(os.path.join(PROJ, "README.md"), "w", encoding="utf-8").write(README)
    files = []
    for dp, dn, fn in os.walk(java_dst):
        for f in fn:
            if f.endswith(".java"):
                files.append(os.path.relpath(os.path.join(dp, f), PROJ).replace("\\", "/"))
    open(os.path.join(PROJ, "sources.txt"), "w", encoding="ascii").write("\n".join('"' + f + '"' for f in files))
    print("IntelliJ project created:", PROJ, "resources:", nres, "java files:", len(files))

if __name__ == "__main__":
    main()
