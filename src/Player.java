import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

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

    static AtomicBoolean win = new AtomicBoolean(false);


    //the player is assigned a player number, starting at 1
    public Player(int playerNum, CardDeck leftDeck, CardDeck rightDeck) {
        if (playerNum <= 0) {
            throw new IllegalArgumentException("Player number must be non-negative");
        }
        this.playerNum = playerNum;

        this.leftDeck = leftDeck;
        this.rightDeck = rightDeck;
        this.filePath = Path.of("Player" + playerNum + "_output.txt");


    }

    /**    (non-Javadoc)
     * This is for the player game in its own thread. This will then join with otehr threads for multi-threading
     * @see java.lang.Runnable#run()
     */
    public synchronized void run() {
        //First we need to create the player's output file
        try {
            System.out.println("Player " + playerNum + " got here");

            // BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            // String path = br.readLine();
            // FileWriter fWriter = new FileWriter(path);
            FileWriter fWriter = new FileWriter("Player" + playerNum + "_output.txt");

            //stores the player number and which card is in their hand 
            fWriter.write("player " + playerNum + " initial hand " + playersCards() + "\n\n");

            //the game continues until a player wins
            while (win.get() == false) {

                if (leftDeck.getDeckSize() < 4) {
                    wait();
                }
                
                // while (leftDeck.getDeckSize() < 4) {
                //     wait (50);
                //     // System.out.println("Player " + playerNum + " sleeping");
                // }
                // if (leftDeck.getDeckSize() == 4 && rightDeck.getDeckSize() == 4) {
                    int discardPos = cardToDiscard();
                    Card discard = removePlayerCard(discardPos);
                    Card toDraw = null;

                    try {
                        toDraw = CardDeck.moveCard(leftDeck, rightDeck, discard);
                    } catch (Exception e) {
                        newCardToHand(discard);
                    }

                    // System.out.println("Deck " + playerNum + " has size " + leftDeck.getDeckSize());
                    // System.out.println("Deck " + (playerNum + 1) + " has size " + rightDeck.getDeckSize());

                    if (toDraw == null) { //if the card to draw is null
                        newCardToHand(discard);
                    }
                    newCardToHand(toDraw); //adds the to draw card to the players hand
                    int cardNum = toDraw.getCardValue();

                    //Once this is done, we write the players move to their file
                    fWriter.write("player " + playerNum + " draws " + cardNum + " from the deck of " + leftDeck.getdeckNum() + "\n");    
                    //new line in file
                    fWriter.write("player " + playerNum + " discards the card " + discard.getCardValue() + " from the deck of " + rightDeck.getdeckNum() + "\n");    
                    fWriter.write("player " + playerNum + " has the current cards of " + playersCards() +"\n\n");    

                    //after each move we need to see if any player has won the game
                    if (hasPlayerWon(playersCards()) == true)
                    {
                        win.set(true);
                        //prints to the terminal
                        System.out.println("player " + playerNum + " has won");

                        //writes it in the file
                        fWriter.write("player " + playerNum + " has won\n");
                        fWriter.write("player " + playerNum + " has the current cards of " + playersCards());    

                        return;
                    }

                // } else {
                //     continue;
                // }
                // System.out.println("Player " + playerNum + ": Got here!");
            }

            // System.out.println(leftDeck.toString());
            // System.out.println(rightDeck.toString());

            fWriter.close();
            
        } catch (Exception e) {
            // System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        } 
    }

    /**
     * If a player wins automatically before starting the same
     * @param card
     * @return
     */
    public void automaticWin(int winner) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            String path = br.readLine();
            FileWriter fWriter = new FileWriter(path);

            fWriter.write("player " + playerNum + " initial hand " + playersCards());

            if (winner == playerNum) {
                System.out.println("player " + playerNum + " has won");

                //writes it in the file
                fWriter.write("player " + playerNum + " has won");
                fWriter.write("player " + playerNum + " has the current cards of " + playersCards());    
            }
            else {
                System.out.println("player " + winner + " has won");

                //writes it in the file
                fWriter.write("winner  " + playerNum + " has won");
                fWriter.write("player " + playerNum + " has the current cards of " + playersCards());    
            }

        } catch (Exception e) {
            System.err.println("Unexpected error" + e.getMessage());
        }
        // System.out.println("Player " + playerNum + ": Got here!");

        // if (checkWon() == true) {
        //     //player wins
        //     win();
        // }

        // Card buffer = leftDeck.removeCard();

        // for (Card card : hand) {
        //     if (card.getCardValue() != playerNum) {
        //     }
        // }
    }

    // private boolean checkWon() {
    //     for (int i = 0; i < 4; i++) {
    //         if (i == 3) {
    //             if (hand[i].getCardValue() == hand[0].getCardValue()) {
    //                 return true;
    //             }
    //         }
    //         else {
    //             if (hand[i].getCardValue() == hand[i+1].getCardValue()) {
    //                 continue;
    //             }
    //             else {
    //                 break;
    //             }
    //         }
    //     }

    //     return false;
    // }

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
}
