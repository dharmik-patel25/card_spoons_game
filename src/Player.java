import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A class representing a player
 */
public class Player implements Runnable {
    private final Card[] hand = new Card[4]; //Each player must have 4 cards after every move
    private final int playerNum;

    private final CardDeck leftDeck;
    private final CardDeck rightDeck;

    private final Random random = new Random(); //Used to choose which card to discard from the ones the player can 


    static AtomicInteger winner = new AtomicInteger(0);


    //the player is assigned a player number, starting at 1
    public Player(int playerNum, CardDeck leftDeck, CardDeck rightDeck) {
        if (playerNum <= 0) {
            throw new IllegalArgumentException("Player number must be non-negative");
        }
        this.playerNum = playerNum;

        this.leftDeck = leftDeck;
        this.rightDeck = rightDeck;
    }

    /**
     * getter method to get the player number
     * @return the player number
     */
    public int getPlayerNum() {
        return playerNum;
    }

    public int getWinner() {
        return winner.get();
    }

    /**    (non-Javadoc)
     * This is for the player game in its own thread. This will then join with otehr threads for multi-threading
     * @see java.lang.Runnable#run()
     */
    public void run() {
        //Immediate win scenario
        if (winner.get() == playerNum) {
            System.out.println("player " + playerNum + " wins");
        }

        //checks if the player has already won
        if (hasPlayerWon() == true && winner.compareAndSet(0, playerNum)) {
            //prints to the terminal
            System.out.println("player " + playerNum + " wins");
        }
        //First we need to create the player's output file
        try {
            FileWriter playerWriter = new FileWriter("player" + playerNum + "_output.txt");
            FileWriter deckWriter = new FileWriter("deck" + playerNum + "_output.txt");

            //stores the player number and which card is in their hand 
            playerWriter.write("player " + playerNum + " initial hand " + playersCards() + "\n\n");

            //the game continues until a player wins
            while (winner.get() == 0) {
                // performs player turn on loop - made its own function in order to call it from testing files
                if (!doPlayerTurn(playerWriter, deckWriter)) {
                    leftDeck.waitForCard();
                    continue;
                }
            }

            if (winner.get() != playerNum) {
                // if another player has won, writes that to the player's file
                playerWriter.write("player " + winner.get() + " has informed player " + playerNum + " that player " + winner.get() + " wins\n");
                playerWriter.write("player " + playerNum + " exits\n");
                playerWriter.write("player " + playerNum + " final hand: " + playersCards());
            } else {
                // if the player has won, writes it to their file
                playerWriter.write("player " + playerNum + " wins\n");
                playerWriter.write("player " + playerNum + " exits\n");
                playerWriter.write("player " + playerNum + " has the current cards of " + playersCards());
            }

            playerWriter.close();
            deckWriter.close();

            return;
            
        } catch (Exception e) {
            e.printStackTrace();
        } 
    }

    /**
     * Performs one player turn, drawing a card, discarding another, writing to the file and checking for a win. 
     * In it's own function in order to test this action
     */
    boolean doPlayerTurn(FileWriter playerWriter, FileWriter deckWriter) throws IOException, InterruptedException{
        int discardPos = cardToDiscard();
        Card discard = hand[discardPos];

        Card cardDrawn = CardDeck.moveCard(leftDeck, rightDeck, discard);

        if (cardDrawn == null) {
            return false;
        }

        removePlayerCard(discardPos);
        newCardToHand(cardDrawn); //adds the to draw card to the players hand

        //Once this is done, we write the players move to their file
        playerWriter.write("player " + playerNum + " draws " + cardDrawn.getCardValue() + " from the deck of " + leftDeck.getdeckNum() + "\n");    
        //new line in file
        playerWriter.write("player " + playerNum + " discards the card " + discard.getCardValue() + " from the deck of " + rightDeck.getdeckNum() + "\n");    
        playerWriter.write("player " + playerNum + " has the current cards of " + playersCards() +"\n\n");    

        //after each move we need to see if any player has won the game
        if (hasPlayerWon() == true)
        {
            winner.compareAndSet(0, playerNum);
            //prints to the terminal
            System.out.println("player " + playerNum + " has won");
            return true;
        }
        return true;
    }
    

    /**
     * Adds a card to the player's hand
     * The card will be added to the first free space in the player's hand, without considering order of the cards
     * @param card the card to be added to the player's hand
     * @return Returns true if the card is sucesfully added, false if not
     */
    synchronized boolean addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("A card cannot be null");
        }
            
        //iterates through every spot in the hand. If one is empty, adds the card to that first empty spot.
        //returns true if card added sucessfully
        for (int i = 0; i < 4; i++) {
            if (hand[i] == null) {
                hand[i] = card;
                return true;
            }
        }

        //returns false if card can't be added, meaning deck is full
        return false;
    }

    public synchronized Card[] getPlayerHand() {
        return hand.clone();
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
    public synchronized boolean hasPlayerWon() {
        //checks if the player's hand has 4 cards or not
        for (Card card: hand) {
            if (card == null) {
                return false;
            }
        }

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
     * This methods chooses one of the 4 cards to discard into the deck, and returns its index in the hand array. 
     * It does this by finding its denomination using its player number, 
     * and then discarding any other card at random 
     */
    public synchronized int cardToDiscard() {
        List<Integer> discardList = new ArrayList<>();

        //for loop that loops through each card and adds it's index to the list, if it is not the preferred denomination
        for (int i = 0; i < hand.length; i++) {
            if (hand[i].getCardValue() != playerNum) {
                discardList.add(i);
            }    
        }
        //Randomly chooses one of the cards, from the list of non-preferred cards, and returns its index
        if (!discardList.isEmpty()) {
            int removeCard = random.nextInt(discardList.size());
            return discardList.get(removeCard);
        }

        //otherwise returns a random index (random card from othe hand)
        return random.nextInt(hand.length);
    }

    /**
     * Removes a card from the players hand
     * @return removed card
     */
    private synchronized Card removePlayerCard(int position) {
        Card removeCard = hand[position];

        if (removeCard == null) {
            throw new IllegalArgumentException("Card position is empty");
        }
        hand[position] = null;
        return removeCard;
    }


    /**
     * Adds a new card to the empty position in the hand 
     */
    public synchronized void newCardToHand(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }

        for (int i = 0; i < hand.length; i++) {
            if (hand[i] == null) { //finds the empty space in hand
                hand[i] = card;

                return;
            }
        }
    }

}