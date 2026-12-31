IvoryHall

Website: open the CineBook folder in VS Code, install the Live Server extension,
right-click web/index.html and choose "Open with Live Server".
Website changes are not saved after a refresh.

Swing app (needs JDK 11 or newer): in a terminal
  cd swing
  ant
Without ANT:
  cd swing
  javac -d build -sourcepath src src/Main.java
  java -cp build Main

Admin login (Swing): admin / admin123
Customers can create a session-only account from the sign-in screen.
