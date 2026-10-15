import java.nio.file.Path;
import java.util.Random;

/**
 * A class representing a player
 */
public class Player implements Runnable {
    private final Card[] hand = new Card[4]; //Each player must have 4 cards after every move
    private final int playerNum;

    private final CardDeck leftDeck;
    private final CardDeck rightDeck;

    private final Random random = new Random(); //Used to choose which card to discard from the ones the player can 

    private final Path filePath; //each player writes to its own output file


    //the player is assigned a player number, starting at 1
    public Player(int playerNum, CardDeck leftDeck, CardDeck rightDeck) {
        if (playerNum <= 0) {
            throw new IllegalArgumentException("Player number must be non-negative");
        }

        this.playerNum = playerNum;
        this.leftDeck = leftDeck;
        this.rightDeck = rightDeck;
        this.filePath = Path.get("Player" + playerNum + "_output.txt");


    }

    public void run() {
        //implement
    }

    /**
     * Adds a card to the player's hand
     * The card will be added to the first free space in the player's hand, without considering order of the cards
     * @param card the card to be added to the player's hand
     * @return Returns true if the card is sucesfully added, false if not
     */
    public synchronized boolean addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("A card cannot be null");
        }
            

        for (int i = 0; i < 4; i++) {
            if (hand[i] == null) {
                hand[i] = card;
                return true;
            }
        }
        return false;
    }

    //Don't think any of this is necesary - I've made player a thread so main shouldn't need to call these
    // /**
    //  * Getter method for the player's hand.
    //  * Returns a clone of the array so that the array attribute can't be modified by the caller of the method
    //  * @return a clone of the hand array
    //  */
    // public Card[] getHand() {
    //     return hand.clone();
    // }

    // /**
    //  * Getter method for the player number
    //  * (Note - not sure if this is needed, if unused we can remove)
    //  * @return The player number attribute
    //  */
    // public int getPlayerNum() {
    //     return playerNum;
    // }
}
