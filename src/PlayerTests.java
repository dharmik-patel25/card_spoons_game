import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class PlayerTests {
    private static CardDeck testDeckLeft;
    private static CardDeck testDeckRight;
    private static Player player;

    @BeforeAll 
    static void resetWinner() {
        Player.winner.set(0);
    }

    /**
     * Creates a player and two decks with cards 1,2,3,4. The player has player number 1.
     */
    void setupBasic() {
        testDeckLeft = new CardDeck(1);
        testDeckRight = new CardDeck(1);
        

        for (int i = 0; i < 4; i++) {
            Card card1 = new Card(i+1);
            Card card2 = new Card(i+1);
            testDeckLeft.addCard(card1);
            testDeckRight.addCard (card2);
        }
        player = new Player(1, testDeckLeft, testDeckRight);
        for (int i = 0; i < 4; i++) {
            Card card = new Card(i+1);
            player.addCard(card);
        }
    }

    /**
     * Creates two decks with cards 1,2,3,4, and a player with cards 1,1,1,1, and player number 1. 
     * Designed so that the player should immediately win.
     */
    void setupImmediateWin() {
        testDeckLeft = new CardDeck(1);
        testDeckRight = new CardDeck(1);
        
        for (int i = 0; i < 4; i++) {
            Card card1 = new Card(i+1);
            Card card2 = new Card(i+1);
            testDeckLeft.addCard(card1);
            testDeckRight.addCard (card2);
        }

        player = new Player(1, testDeckLeft, testDeckRight);
        for (int i = 0; i < 4; i++) {
            Card card = new Card(1);
            player.addCard(card);
        }
    }

    /**
     * Tests that the player's hand will not exceed size of 4
     * @throws IOException
     * @throws InterruptedException
     */
    @Test
    void maintainsHandSize() throws IOException, InterruptedException{
        setupBasic();
        FileWriter playerWriter = new FileWriter("player1_output.txt");
        FileWriter deckWriter = new FileWriter("deck1_output.txt");
        player.doPlayerTurn(playerWriter, deckWriter);

        assertEquals (player.getPlayerHand().length, 4);
    }

    /**
     * Tests that the player's hand will not accept cards if full
     * @throws IOException
     * @throws InterruptedException
     */
    @Test
    void handOverflow() throws IOException, InterruptedException {
        setupBasic();
        Card card = new Card(1);
        boolean cardAdded = player.addCard(card);

        assertFalse(cardAdded);
        assertEquals(player.getPlayerHand().length, 4);
    }

    /**
     * Tests if the player will pick a preferred card to be discarded
     * @throws IOException
     * @throws InterruptedException
     */
    @Test 
    void discardPicked() throws IOException, InterruptedException {
        setupBasic();
        int discard = player.cardToDiscard();
        int value = player.getPlayerHand()[discard].getCardValue();
        
        assertNotEquals(discard, 0);
        assertNotEquals(value, 1);
    }

    /**
     * Checks if the player will allow a card to stay in it's hand indefinetely. 
     * Does this by selecting a card to discard 100 times, and checking each non-preferred card in the hand appears once in these selected cards.
     * @throws IOException
     * @throws InterruptedException
     */
    @Test 
    void testCardStagnate() throws IOException, InterruptedException {
        setupBasic();
        boolean hasTwo = false;
        boolean hasThree = false;
        boolean hasFour = false;

        for (int i = 0; i < 100; i ++) {
            int discard = player.cardToDiscard();
            int value = player.getPlayerHand()[discard].getCardValue();
            if (value == 2) {
                hasTwo = true;
            } else if (value == 3) {
                hasThree = true;
            } else if (value == 4) {
                hasFour = true;
            }
        }

        assertTrue(hasTwo);
        assertTrue(hasThree);
        assertTrue(hasFour);
    }

    /**
     * Tests that the value of static integer "win" refers to the winning player upon game win
     * @throws IOException
     * @throws InterruptedException
     */
    @Test
    void correctWinnerValue() throws IOException, InterruptedException {
        setupImmediateWin();
        FileWriter playerWriter = new FileWriter("player1_output.txt");
        FileWriter deckWriter = new FileWriter("deck1_output.txt");

        Player player2 = new Player(2, testDeckLeft, testDeckRight);

        player.doPlayerTurn(playerWriter, deckWriter);
        assertEquals(player.getWinner(), 1);
        assertEquals(player2.getWinner(),1);
    }

    /**
     * Checks that the winner output files contain a message saying who won
     * @throws IOException
     * @throws InterruptedException
     */
    @Test
    void correctWinnerOutputFiles() throws IOException, InterruptedException {
        CardDeck deck1 = new CardDeck(1);
        CardDeck deck2 = new CardDeck(1);
        CardDeck deck3 = new CardDeck(3);

        for (int i = 0; i <4; i++) {
            Card card1 = new Card(i+1);
            Card card2 = new Card(i+1);
            Card card3 = new Card(i+1);
            deck1.addCard(card1);
            deck2.addCard(card2);
            deck3.addCard(card3);
        }

        Player player1 = new Player(1, deck1, deck2);
        Player player2 = new Player(2, deck2, deck3);
        Player player3 = new Player(3, deck3, deck1);

        for (int i = 0; i < 4; i++) {
            Card card1 = new Card(i+1);
            Card card2 = new Card(i+1);
            Card card3 = new Card(i+1);
            player1.addCard(card1);
            player2.addCard(card2);
            player3.addCard(card3);
        }

        ArrayList<Thread> threads = new ArrayList<>();

        Thread thread1 = new Thread(player1);
        threads.add(thread1);
        thread1.start();
        Thread thread2 = new Thread(player2);
        threads.add(thread2);
        thread2.start();
        Thread thread3 = new Thread(player3);
        threads.add(thread3);
        thread3.start();

        for (Thread thread : threads) {
            thread.join();
        }

        String fileString1 = Files.readString(Path.of("player1_output.txt"));
        String fileString2 = Files.readString(Path.of("player2_output.txt"));
        String fileString3 = Files.readString(Path.of("player3_output.txt"));

        assertTrue(fileString1.contains("player 1 wins") || fileString1.contains("player 2 has informed player 1 that player 2 wins") || fileString1.contains("player 3 has informed player 1 that player 3 wins"));
        assertTrue(fileString2.contains("player 2 wins") || fileString2.contains("player 1 has informed player 2 that player 1 wins") || fileString2.contains("player 3 has informed player 2 that player 3 wins"));
        assertTrue(fileString3.contains("player 3 wins") || fileString3.contains("player 1 has informed player 3 that player 1 wins") || fileString3.contains("player 2 has informed player 3 that player 2 wins"));
    }
}