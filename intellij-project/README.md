# Exhibition Client 1.8.9 readable IntelliJ project

- Open this folder in IntelliJ IDEA (File > Open).
- Project SDK: JDK 21+ (bytecode class file major 65). libs/libs.jar provides all bundled dependency classes
  (via-release libs.jar) required by the decompiled source.
- Run configuration Run Client runs client.Start with the game directory set to the installed Exhibobo client
  and LWJGL natives on java.library.path.
- Build with IntelliJ (Build > Build Project) or from CLI:

    javac -J-Xmx8g -nowarn -proc:none -encoding UTF-8 -d out -cp libs/libs.jar @sources.txt
