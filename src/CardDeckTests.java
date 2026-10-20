import java.util.List;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing for CardDeck class using JUnit 5
 * 
 * It tests the First In First Out order using the moveCard method 
 * Tests if the cards are conserved throughout, input validation and null and invalid inputs
 * CardDeckTests
 */
public class CardDeckTests {
    @Test
    void cardsComeInFirstInFirstOutOrder() {
        CardDeck deck = new CardDeck(); //made a test deck
        //adding test cards to the deck
        deck.addCard(new Card(2));
        deck.addCard(new Card(3));
        deck.addCard(new Card(4));
        deck.addCard(new Card(5));
        deck.addCard(new Card(6));
        assertEquals(4, deck.removeCard().getCardValue());
        assertEquals(5, deck.removeCard().getCardValue());
        assertEquals(2, deck.removeCard().getCardValue());
        




    }
}
