import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Main executable class for the card game
 */
//public class Main {
public class CardGame {

    public static void main(String[] args) { //Main executable 
        Scanner sc = new Scanner(System.in); //makes a scanner for the user to input 

        //Get the number of players
        // int num = 0;  Is this used?
        

        int numPlayers;
        while (true) { 
            System.out.println("Please enter the number of players: ");
            if (sc.hasNextInt()) {
                numPlayers = sc.nextInt(); //reads the user input line

                if (numPlayers > 0){
                    sc.nextLine();
                    break;
                }
            }
            else {
                sc.next();
            }
            System.out.println("Please enter a non-negative integer");
        }

        //Get pack location of file
        System.out.println("Please enter location of pack to load: "); 
        String locationOfPlayerPack = sc.nextLine().trim();
        
        sc.close();

        //Validation
        

        //creates an array of decks, assigning them a deck number starting from 1
        CardDeck[] decks = new CardDeck[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            decks[i] = new CardDeck(i + 1);
            System.out.println("Deck " + (i + 1) + " created");
        }

        //creates an array of players, assigning them a player number starting from 1
        //note - this should work, idk, 
        Player[] players = new Player[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            if (i + 1 == numPlayers) {
                players[i] = new Player(i+1, decks[i], decks[0]);
                System.out.println("Player " + (i + 1) + " created : decks " + (i+1) + " and 1");

            }
            else {
                players[i] = new Player(i + 1, decks[i], decks[i+1]);
                System.out.println("Player " + (i + 1) + " created : decks " + (i+1) + " and " + (i+2));
            }
        }

        //reads the data from the pack file, creates a card with that value, and distributes it to the player's hand / deck
        //note - idk if this works! Not sure how to test yet
        File packFile = new File(locationOfPlayerPack);
        try (Scanner packReader = new Scanner(packFile)) {
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < numPlayers; j++) {
                    // int nextValue = Integer.parseInt(packReader.nextLine());
                    int nextValue = packReader.nextInt();
                    Card card = new Card(nextValue);
                    players[j].addCard(card);
                    // note - should catch error here for full hand
                }
            }
            while (packReader.hasNextInt()) {
                for (int i = 0; i < numPlayers; i++) {
                    int nextValue = packReader.nextInt();
                    Card card = new Card(nextValue);
                    decks[i].addCard(card);
                    // note - should catch error here for full deck
                    // also catch error for no cards left in pack - because if pack file formatted correctly, then it should be able to finish this for loop each time
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Pack file not found");
            e.printStackTrace();
        }

        for (CardDeck deck : decks) {
            System.out.println("Deck " + deck.getdeckNum() + " has size " + deck.getDeckSize());
        }

        for (Player player:players) {
            // player.run();
            Thread thread = new Thread(player);
            thread.start();
        }
    }
}