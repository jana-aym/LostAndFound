# LostAndFound
## Database (bonus)

Items, claims, history and missing-item reports are also saved in a SQLite file called `lostandfound.db`, so the data is still there when the program is opened again. The database is the permanent copy, and the data structures (BST, queue, linked list) are still used while the program runs. To use it, download the SQLite driver jar `sqlite-jdbc-3.46.1.3.jar` from https://github.com/xerial/sqlite-jdbc/releases/download/3.46.1.3/sqlite-jdbc-3.46.1.3.jar and put it in the project folder next to the `.java` files.

Mac / Linux:

```
javac -cp ".:sqlite-jdbc-3.46.1.3.jar" *.java
java -cp ".:sqlite-jdbc-3.46.1.3.jar" Main
```

Windows:

```
javac -cp ".;sqlite-jdbc-3.46.1.3.jar" *.java
java -cp ".;sqlite-jdbc-3.46.1.3.jar" Main
```

If the jar is missing, the program still runs, but it works in memory only and nothing is saved.
