/**
 * A class representing a player
 */
public class Player {
    private Card[] hand = new Card[4];
    private int playerNum;

    //the player is assigned a player number, starting at 1
    public Player(int playerNum) {
        this.playerNum = playerNum;
    }

    /**
     * Adds a card to the player's hand
     * The card will be added to the first free space in the player's hand, without considering order of the cards
     * @param card the card to be added to the player's hand
     * @return Returns true if the card is sucesfully added, false if not
     */
    public boolean addCard(Card card) {
        for (int i = 0; i < 4; i++) {
            if (hand[i] == null) {
                hand[i] = card;
                return true;
            }
        }
        return false;
    }

    /**
     * Getter method for the player's hand
     * returns a clone of the array so that the array attribute can't be modified by the caller of the method
     * @return a clone of the hand array
     */
    public Card[] getHand() {
        return hand.clone();
    }
}
