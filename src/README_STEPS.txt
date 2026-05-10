EV Interface Upgrade - What to Replace

1. Put style.css in the same folder as your Java files.
2. Replace:
   - AdminInterface.java
   - OwnerInterface.java
   - DriverInterface.java
   - KnowledgeCenter.java
3. Add new file:
   - StationMap.java
4. Add the methods from DatabaseHelper_Additions.txt inside DatabaseHelper.java before the final closing brace.
5. If you have not already created the database tables/columns, run UPGRADE_DATABASE.sql as EV_USER.
6. Run Main.java from VS Code using your JavaFX launch.json.

Important:
- If Oracle says "column already exists" or "table already exists", that is okay because you already created them.
- The map does not require an image. It draws a simple PUBG-style city map using JavaFX roads and station markers.
