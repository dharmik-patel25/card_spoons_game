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

    //reads the deck
    private static List<Integer> getCardsInDeck(CardDeck deck) {
        List<Integer> values = new ArrayList<>();
        int size = deck.deckSize();
        for (int i = 0; i < size; i++) {
            Card card = deck.removeCard();
            values.add(card.getCardValue());
            deck.addCard(card);
        }
        return values;
    }


    @Test
    void cardsComeInFirstInFirstOutOrder() {
        CardDeck deck = new CardDeck(1); //made a test deck
        //adding test cards to the deck
        deck.addCard(new Card(2)); //checks is cards are added
        deck.addCard(new Card(3));
        deck.addCard(new Card(4));
        deck.addCard(new Card(5));
        deck.addCard(new Card(6));
        assertEquals(2, deck.removeCard().getCardValue()); //checks if cards are removed
        assertEquals(3, deck.removeCard().getCardValue());
        assertEquals(4, deck.removeCard().getCardValue());
        assertEquals(5, deck.removeCard().getCardValue());
        assertEquals(6, deck.removeCard().getCardValue());
        assertTrue(deck.deckIsEmpty()); //checks if cards are removed 

    }
    @Test
    void returningNullIfRemovingFromEmptyDeck() {
        CardDeck deck = new CardDeck(1); //made a test deck
        assertNull(deck.removeCard());
        assertTrue(deck.deckIsEmpty());
    }
    @Test 
    void getAllCardsInDeck() {
        CardDeck deck = new CardDeck(1); //made a test deck
        //adding test cards to the deck
        deck.addCard(new Card(2)); //checks is cards are added
        deck.addCard(new Card(6));
        deck.addCard(new Card(1));
        deck.addCard(new Card(5));
        deck.addCard(new Card(8));
        assertEquals("2 6 1 5 8", deck.getDeck().trim());
    }
    @Test 
    void moveCardFromTopLeftDeckToBottomRightDeck() {
        CardDeck leftdeck = new CardDeck(1);
        CardDeck rightdeck = new CardDeck(2);
        leftdeck.addCard(new Card(1)); //checks is cards are added
        leftdeck.addCard(new Card(2));
        leftdeck.addCard(new Card(3));
        leftdeck.addCard(new Card(4));
        leftdeck.addCard(new Card(5));

        rightdeck.addCard(new Card(6)); //checks is cards are added
        rightdeck.addCard(new Card(7));
        rightdeck.addCard(new Card(8));
        rightdeck.addCard(new Card(9));
        rightdeck.addCard(new Card(10));

        Card drawCard = CardDeck.moveCard(leftdeck, rightdeck, new Card(11));
        assertEquals(1, drawCard.getCardValue()); //this draws the top card in the left deck
        assertEquals(List.of(2, 3, 4, 5), getCardsInDeck(leftdeck));
        assertEquals(List.of(6, 7, 8, 9, 10, 11), getCardsInDeck(rightdeck));

    }   
    @Test 
    void CardAreConservedDuringMoveCard() {
        CardDeck leftdeck = new CardDeck(1);
        CardDeck rightdeck = new CardDeck(2);
        leftdeck.addCard(new Card(1)); //checks is cards are added
        leftdeck.addCard(new Card(2));
        leftdeck.addCard(new Card(3));
        leftdeck.addCard(new Card(4));
        leftdeck.addCard(new Card(5));

        rightdeck.addCard(new Card(6)); //checks is cards are added
        rightdeck.addCard(new Card(7));
        rightdeck.addCard(new Card(8));
        rightdeck.addCard(new Card(9));
        rightdeck.addCard(new Card(10));

        int totalDeckBefore = leftdeck.deckSize() + rightdeck.deckSize();

        //does one atomic move card move
        CardDeck.moveCard(leftdeck, rightdeck, new Card(11));
        CardDeck.moveCard(leftdeck, rightdeck, new Card(12));

        assertEquals(totalDeckBefore, leftdeck.deckSize() + rightdeck.deckSize()); //checks if total number of cards remain the same
        assertEquals(3, leftdeck.deckSize()); //checks if left deck of cards are the same
        assertEquals(7, rightdeck.deckSize()); //checks if right deck of cards are the same
    }
    @Test
    void deckMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new CardDeck(-1));
    }
    @Test 
    void addingNullCardIsNotAllowed() {
        CardDeck deck = new CardDeck(1);
        deck.addCard(new Card(1));
        assertThrows(IllegalArgumentException.class, () -> deck.addCard(null));
    }

    @Test
    void cardHoldsValue() {
        Card card = new Card(1);
        assertEquals(card.getCardValue(), 1);
    }

}
