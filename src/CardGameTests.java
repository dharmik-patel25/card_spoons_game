import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.File;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Testing for CardGame class using JUnit 5.
 * 
 * Tests pack validation, games ran through CardGame itself
 * (input handling, immediate win, normal win, four players per player at all times, conserved cards, 2n output files).
 * This all simulates a full game 
 */
public class CardGameTests {
    private static final String pack = "testpack.txt";
    private static final InputStream realInput = System.in;

    private void runGame(int players) throws Exception {
        System.setIn(new ByteArrayInputStream((players + "\n" + pack + "\n").getBytes()));
        CardGame.main(new String[0]);

        //set a timer for game to run
        long timer = System.currentTimeMillis() + 10000;
        for (int i = 1; i <= players; i++) {
            while (!deckFile(i).contains("contents:")) {
                if (System.currentTimeMillis() > timer) {
                    fail("Took longer than 10 seconds");
                }
                Thread.sleep(10);
            }
        }

    }
    //stores four cards of each donimation, 32 cards
    private static String testingPack() {
        String pack = "";
        for (int i = 1; i <= 8; i++) {
            pack += (i + "\n").repeat(4);
        }
        return pack;
    }

    private static String playerFile(int i) throws IOException {
        return Files.readString(Path.of("player" + i + "_output.txt"));
    }

    private static String deckFile(int i) throws IOException {
        Path file = Path.of("deck" + i + "_output.txt");
        return Files.exists(file) ? Files.readString(file): ""; 
    }

    private static int countCardsAtEnd(String line) {
        String[] words = line.trim().split(" ");
        int count = 0;
        for (int i = words.length - 1; i >= 0; i--) {
            if (!words[i].matches("[0-9]+")) {
                break; //end of cards
            }
            count++;
        }
        return count;
    }

    //number of cards on the last line of a player's file
    private static int cardsInHand(int i) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("player" + i + "_output.txt"));
        String lastLine = lines.get(lines.size() - 1);
        return countCardsAtEnd(lastLine);
    }

    private static int cardsInDeck(int i) throws IOException {
        return countCardsAtEnd(deckFile(i));
    }

    //deletes the test pack and all output files (delete() just does nothing if a file isn't there)
    private static void deleteFiles() {
        new File(pack).delete();
        for (int i = 1; i <= 4; i++) {
            new File("player" + i + "_output.txt").delete();
            new File("deck" + i + "_output.txt").delete();
        }
    }
    
    private static void writePack(String line) throws IOException {
        Files.writeString(Path.of(pack), line);
    }

    @BeforeEach 
    void setup() throws IOException {
        Player.winner.set(0);
        deleteFiles();
    }
    @AfterEach 
    void after() throws IOException {
        System.setIn(realInput);
        deleteFiles();
    }




    
    @Test 
    void isPackValid() throws IOException {
        writePack(testingPack());
        assertTrue(CardGame.checkPack(pack, 4));
    }
    @Test 
    void packWithWrongCards() throws IOException {
        writePack(testingPack());
        assertFalse(CardGame.checkPack(pack, 2));
    }
    @Test 
    void nullPackIsRejected() {
        assertFalse(CardGame.checkPack("error.txt", 4));
    }
    @Test
    void immediateWin() throws Exception {
        writePack("1\n2\n3\n2\n4\n2\n5\n2\n1\n1\n6\n6\n7\n7\n8\n8\n");
        runGame(2);

        assertTrue(playerFile(2).contains("player 2 wins"));
        assertTrue(playerFile(1).contains("player 2 has informed player 1"));
        assertFalse(playerFile(1).contains("draws")); //no moves were made
        assertFalse(playerFile(2).contains("draws"));
    }
    @Test
    void fullGameRuns() throws Exception {
        writePack(testingPack());
        runGame(4);
        int winners = 0;
        int cards = 0;

        for (int i = 1; i <= 4; i++) {
            if (playerFile(i).contains("player " + i + " wins")) {
                winners++;
            }
            assertEquals(4, cardsInHand(i)); //every player should have 4 cards
            cards += cardsInDeck(i) + cardsInHand(i);
        }
        assertEquals(1, winners);
        assertEquals(32, cards);
    }
    
}
