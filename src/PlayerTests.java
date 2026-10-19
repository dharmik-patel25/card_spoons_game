import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileWriter;
import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;

public class PlayerTests {
    private static CardDeck testDeckLeft;
    private static CardDeck testDeckRight;
    private static Player player;
    @BeforeAll 
    static void setup() {
        testDeckLeft = new CardDeck(1);
        testDeckRight = new CardDeck(1);
        player = new Player(1, testDeckLeft, testDeckRight);

        for (int i = 0; i < 4; i++) {
            Card card1 = new Card(i+1);
            Card card2 = new Card(i+1);
            Card card3 = new Card(i+1);
            testDeckLeft.addCard(card1);
            testDeckRight.addCard (card2);
            player.addCard(card3);
        }
    }

    @Test
    void maintainsHandSize() throws IOException, InterruptedException{
        FileWriter playerWriter = new FileWriter("player1_output.txt");
        FileWriter deckWriter = new FileWriter("deck1_output.txt");
        player.doPlayerTurn(playerWriter, deckWriter);

        assertEquals (player.getPlayerHand().length, 4);
    }
}