# CPU and Disk Scheduling Simulator

## Requirements

- Java 9 or newer (JDK to compile from source; JRE or JDK to run the executable JAR).
- The application uses Java Swing and requires a graphical desktop environment.

## Run

From the folder containing `schedOS.jar`, run:

```
java -jar schedOS.jar
```

On Windows, you can also double-click `schedOS.jar` if `.jar` files are associated
with Java.

## Build from source

From the repository root, compile with JDK 9 or newer:

```text
New-Item -ItemType Directory -Force build\classes
javac --release 9 -encoding UTF-8 -d build\classes (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
Copy-Item src\GUI\cpu.jpg,src\GUI\disk.png build\classes\GUI\
jar --create --file schedOS.jar --main-class GUI.gui -C build\classes .
```

The commands above are for PowerShell. `--release 9` keeps the resulting
application compatible with Java 9 and newer.

## Source package

`SourceCode.zip` contains the `src` folder, the executable `schedOS.jar`, and
this README.

## Repository

https://github.com/reaand9/schedOS
