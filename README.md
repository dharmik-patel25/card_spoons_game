# ECM2414-Pair-Programming
# Multi-threading Card Game

## Dependencies
JDK - OpenJDK 25.0.2
<br/>
JUnit version - **JUnit 5**, run with the JUnit Platform Console Standalone launcher 1.10.2 
<br/>
**No other dependencies needed**
<br/>
Put everything in the same folder as the .java files.
<br/>
## Compiling the test suite
From the folder containing all the files needed, (Card.java, CardDeck,java, CardGame.java, Player.java. These are all within src within the folder), run:
<br/>
javac -cp junit-platform-console-standalone-1.10.2.jar *.java
<br/>
Get the **Extension Pack for Java**, **Test Runner for Java**
## Running the test suite
From the same folder:
<br/>
java -jar junit-platform-console-standalone-1.10.2.jar --class-path . --select-class CardDeckTests --select-class CardGameTests --select-class CardTests --select-class PlayerTests  
<br/>
The tests create and delete their own pack and output files, so no other files are needed.
<br/>
Expected result: all tests pass. The run takes a few seconds, because two tests play complete games with real threads.
<br/>
**Note**: the tests must be run from the folder containing the class files, because the game writes its output files to the current folder.

## Running the game
From cards.jar:
<br/>
java -jar cards.jar
<br/>
Or if you have already compiled the classes:
<br/>
javac CardGame.java
<br/>
java CardGame
<br/>
<br/>
The program asks for:
<br/>
the number of players (a positive whole number), then <br/>
the location of a pack file: a plain text file with one non-negative whole number per line, and exactly 8 × (number of players) lines.
<br/>
**Note:** we have pack4.txt, pack6.txt and pack12.txt
<br/>
If either input is invalid, the program says so and asks again.







