ReviveApp - Java Swing + JDBC Prototype

Minimal project structure created as a starting point for a Swing/JDBC prototype.

Structure
- ReviveApp/
  - src/
    - Main.java          (entrypoint)
    - ui/
      - MainWindow.java  (simple Swing window)
    - model/
      - Database.java    (JDBC helper)
  - lib/                (put JDBC driver JARs here)

Quick compile & run (Windows PowerShell)

1) Add your JDBC driver JAR(s) to the `lib` folder (for example, `mysql-connector-java.jar`).

2) Compile:

```powershell
javac -d out -cp "lib/*" src\Main.java src\ui\MainWindow.java src\model\Database.java
```

3) Run:

```powershell
java -cp "out;lib/*" Main
```

Notes
- The sample `Database.getConnection` will attempt to load a driver class if you provide it using:
  `-Djdbc.driver=com.mysql.cj.jdbc.Driver` (example) when running `java`.
- This repository intentionally keeps packages minimal. Main is in the default (unnamed) package
  and references `ui` and `model` packages. You can reorganize packages later if desired.

Next steps you may want to do:
- Add a build script (Ant, Maven, Gradle) for easier builds.
- Add a sample JDBC driver JAR into `lib/` and update DB URL/credentials.
- Expand the UI and model classes as needed.
