
/**
 * This class represents the cards and it respective denomination
 */

public class Card {
    private final int cardValue; //This is the card denomination value. Final means that it cannot be changed after being made. 

    /**
     * Constructor to make a new card with the value 
     * @param cardValue this is the non-negative integer value
     */
    public Card(int cardValue) {
        if (cardValue < 0) {
            throw new IllegalArgumentException("Card must be a non-negative integer");
        }
        this.cardValue = cardValue;
    }

    /**
     * Getter method to get the card value
     */
    public int getCardValue() {
        return cardValue;
    }

    /*@Override ///NOT SURE IF WE NEED THIS
    public String toString() {
        return Integer.toString(cardValue);
    }*/ 
    
}
