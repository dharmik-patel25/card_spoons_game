import java.io.FileWriter; //Deque is a double-ended queue that allows for adding and removing elements from both ends
import java.io.IOException; // a resizeable array-based implementation of Deque interface and helps to interact 
import java.util.ArrayDeque;
import java.util.Deque;
import java.io.FileWriter;
import java.io.IOException;

/**
 * This class will be as a queue and will implement the FIFO stucture 
 * 
 * It represents one deck of cards in the game depending on the player
 * 
 * FIFO:
 * One player will draw one card from the top
 * Another player will discard one card at the bottom 
 */

public class CardDeck {
    private final int deckNum; //this tracks which deck is being used/looked at as each player will have a different deck
    
    //Stores the cards as a deck
    private final Deque<Card> deck = new ArrayDeque<>(); //cards is the deck

    //Create a empty deck for the player number
    public CardDeck(int deckNum) {
        if (deckNum <= 0) {
            throw new IllegalArgumentException("Deck number must be non-negative");
        }
        this.deckNum = deckNum; //this shows which deck is being used for which player. E.g, player 1 = 1, player 2 = 2
    }

    /**
     * Getter method to get and return the number of the deck
     * @return the deck number
     */
    public int getdeckNum() {
        return deckNum;
    }

    public synchronized int getDeckSize() {
        int size = 0;

        for (Card card: deck) {
            size++;
        }

        return size;
    }

    /**
     * Add card to the deck
     * This method has to be synchronised as decks will be used by two people, one adding an done discarding
     * 
     * @param card , the card which is being put at the BOTTOM of the deck/at the BACK of the queue
     */

    public synchronized void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("A card cannot be null");
        }

        deck.addLast(card); //adding the card to the deck at the bottom. 
    }

    /**
     * Remove card to the deck
     * This method has to be synchronised as decks will be used by two people, one adding an done discarding
     * 
     * @return the card drawn from the deck
     */

    public synchronized Card removeCard() {
        return deck.pollFirst(); //this removes the first item in the queue 
    }

    /**
     * Method to check if the deck is empty or not
     * @return boolean expression. If deck is empty returns true
     */
    public synchronized boolean deckIsEmpty() {
        return deck.isEmpty(); //either returns true or false
    }

    /**
     * Method to check if the deck is empty or not
     * @return boolean expression. If deck is empty returns true
     */
    public synchronized int deckSize() {
        return deck.size(); //either returns true or false
    }

    /**
     * Gets the cards from the deck
     * Note - removes all cards, only call at end of game
     * @return the contents in the deck 
     */
    public synchronized String getDeck() {
        String contents = "";
        int size = deck.size();
        for (int i = 0; i < size; i++) {
            contents += Integer.toString(deck.removeFirst().getCardValue());
            contents += " ";
        }
        // return deck.toString();
        return contents;
    }

    public synchronized void writeDeckFile() throws IOException{
        FileWriter deckWriter = new FileWriter("deck" + deckNum + "_output.txt");
        deckWriter.write("deck" + deckNum + " contents: " + getDeck().trim() + "\n");
        deckWriter.close();
    }

    public synchronized void waitForCard() throws InterruptedException {
        // if (deck.isEmpty()) {
        if (deck.size() < 4) {
            wait(50);
        }
    }

    //writes to the deckX_output.txt
    public synchronized void writeOutput() throws IOException {
        StringBuilder content = new StringBuilder();
        for (Card card: deck) {
            if (content.length() > 0) {
                content.append(" ");
            }
            content.append(card.getCardValue());
        }
        try (FileWriter write = new FileWriter("deck" + deckNum + "_output.txt"))  {
            write.write("deck" + deckNum + " contents are " + content + "\n");
        }

    }

    /**
     * Moves a card which is a player's move
     * it first draws one card from one deck and dicards another card to another deck
     */
    public static Card moveCard(CardDeck firstDeck, CardDeck finalDeck, Card discardCard) {

        if (firstDeck == null || finalDeck == null || discardCard == null) {
            throw new IllegalArgumentException("Cannot be null");
        }

        // explain why this prevents deadlock!!!!!!!!!!!!!
        CardDeck lockfirst;
        CardDeck locksecond;

        if (firstDeck.getdeckNum() < finalDeck.getdeckNum()) {
            lockfirst = firstDeck;
            locksecond = finalDeck;
        }
        else {
            lockfirst = finalDeck;
            locksecond = firstDeck;
        }

        synchronized (lockfirst) {
            synchronized (locksecond) {
                try {
                    //draws the card
                    if (firstDeck.getDeckSize() >= 4) {
                        Card drawCard = firstDeck.deck.removeFirst();
                    
                        //puts the discard card at the back at final deck
                        finalDeck.deck.addLast(discardCard);

                        // firstDeck.notifyAll();
                        return drawCard; 
                    }
                } catch (Exception e) {
                    return null;
                }
            }
        }

        return null;
    }
}