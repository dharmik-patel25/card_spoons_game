import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.naming.spi.DirStateFactory;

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
        this.filePath = Paths.get("Player" + playerNum + "_output.txt");
    }

    public void run() {
        // System.out.println("Player " + playerNum + ": Got here!");

        if (checkWon() == true) {
            //player wins
            win();
        }

        Card buffer = leftDeck.removeCard();

        for (Card card : hand) {
            if (card.getCardValue() != playerNum) {
            }
        }
    }

    private void win() {
        System.out.println("Player " + playerNum + " wins!");
        //implment
    }

    private boolean checkWon() {
        for (int i = 0; i < 4; i++) {
            if (i == 3) {
                if (hand[i].getCardValue() == hand[0].getCardValue()) {
                    return true;
                }
            }
            else {
                if (hand[i].getCardValue() == hand[i+1].getCardValue()) {
                    continue;
                }
                else {
                    break;
                }
            }
        }

        return false;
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

    /**
     * Method to convert the player's cards into a string format 
     * @return the string version of the player's cards
     */
    public synchronized String playersCards() {
        StringBuilder playerhand = new StringBuilder();
        for (Card card:hand) { //inherits class and methods from Card class
            if (card == null) {
                continue; //ignore any empty card
            }
            if (playerhand.length() > 0) {
                playerhand.append(' ');
            }
            playerhand.append(card.getCardValue());
        }
        return playerhand.toString();
    }

    /**
     * Checks if the player wins if their hand has 4 cards with the same denomination
     * @return either true or false
     */
    public synchronized boolean hasPlayerWon(String playerhand) {
        //checks if the player's hand has 4 cards or not
        /*if (.trim().length() < 4) {

        }*/

        int valueOfFirstCard = hand[0].getCardValue();
        //compare the rest of the card to see if they have the same value
        for (int i = 1; i < hand.length; i++) {
            if (hand[i].getCardValue() != valueOfFirstCard) {
                return false;
            }
        }
        return true;    
    }

    /**
     * This methods chooses one of the 4 cards to discard into the deck 
     * It does this by finding its denmination according to its player number 
     * And it discards any other card at random 
     */
    public synchronized int cardToDiscard() {
        List<Integer> discardList = new ArrayList<>();

        //for loop that loops through each card and adds it to the list if it is not the denomination
        for (int i = 0; i < hand.length; i++) {
            if (hand[i].getCardValue() != playerNum) {
                discardList.add(i);
            }    
        }
        //Randomly chooses one of the cards
        if (!discardList.isEmpty()) {
            int removeCard = random.nextInt(discardList.size());

            return discardList.get(removeCard);
        }
        return random.nextInt(hand.length);


    }
    //NOT SURE HOW TO REMOVE THE CARD SELECTED FROM PLAYER'S HAND

    /**
     * Adds a new card to the empty position in the hand 
     */
    public synchronized void newCardToHand(Card card) {
        for (int i = 0; i < hand.length; i++) {
            if (hand[i] == null) { //finds the empty space in hand
                hand[i] = card;
            }
        }
    }

    /**
     * Writes all the actions to the file
     */
    public synchronized void writeToFile() {
        //NEED TO FINISH THIS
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
