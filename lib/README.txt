Place the PostgreSQL JDBC Driver JAR file in this folder.

Download from: https://jdbc.postgresql.org/download/
Example filename: postgresql-42.7.4.jar

In Eclipse:
1. Copy the .jar file into this lib/ folder.
2. Refresh the project (F5).
3. Right-click the .jar -> Build Path -> Add to Build Path.

In Terminal:
java -cp "bin:lib/*" banking.Main
