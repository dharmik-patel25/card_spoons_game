import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import java.io.FileWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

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

        // System.out.println(testDeckLeft.getDeck());
        // System.out.println(testDeckRight.getDeck());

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

        player.doPlayerTurn(playerWriter, deckWriter);
        assertEquals(player.getWinner(), 1);
    }

    // @Test
    // void correctWinnerAnnounced() throws IOException, InterruptedException {
    //     setupImmediateWin();
    //     FileWriter playerWriter = new FileWriter("player1_output.txt");
    //     FileWriter deckWriter = new FileWriter("deck1_output.txt");

    //     player.doPlayerTurn(playerWriter, deckWriter);

    //     // File outputFile = new File("player1_output.txt");
    //     boolean lineFound = false;
    //     Scanner sc = new Scanner(System.in);
    //     while (sc.hasNextLine()) {
    //         // System.out.println(sc.nextLine());
    //         if (sc.nextLine() == "player 1 has won") {
    //             lineFound = true;
    //         }
    //         System.out.println("true");
    //     }

    //     sc.close();


    //     assertTrue(lineFound);
    // }

}