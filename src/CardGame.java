import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;


/**
 * Main executable class for the card game
 */
//public class Main {
public class CardGame {

    public static void main(String[] args) throws InterruptedException, IOException { //Main executable 
        Scanner sc = new Scanner(System.in); //makes a scanner for the user to input         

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
        String locationOfPlayerPack;
        while (true) {
            System.out.println("Please enter location of pack to load: "); 
            locationOfPlayerPack = sc.nextLine().trim();
            if (checkPack(locationOfPlayerPack, numPlayers)) {
                break;
            }
        }
        sc.close();

        //Validation
        

        //creates an array of decks, assigning them a deck number starting from 1
        CardDeck[] decks = new CardDeck[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            decks[i] = new CardDeck(i + 1);
        }

        //creates an array of players, assigning them a player number starting from 1
        //note - this should work, idk, 
        Player[] players = new Player[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            if (i + 1 == numPlayers) {
                players[i] = new Player(i+1, decks[i], decks[0]);
            }
            else {
                players[i] = new Player(i + 1, decks[i], decks[i+1]);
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


        //checks for an immediate win 
        for (Player player: players) {
            if (player.hasPlayerWon()) {
                Player.winner.compareAndSet(0, player.getPlayerNum());
                break;
            }
        }

        Thread[] threads = new Thread[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            threads[i] = new Thread(players[i]);
            threads[i].start();
        }

        for (Thread thread: threads) {
            thread.join();
        }
        for (CardDeck deck: decks) {
            deck.writeOutput();
        }

        




        for (Player player: players) {
            Thread thread = new Thread(player);
            thread.start();
        }

        
    }
    /**
    * checks if the pack exists and contains 8n cards 
    * @return true or false
    */
    static boolean checkPack(String location, int numPlayers) {
        File packfile = new File(location);
        if (!packfile.isFile()) {
            System.out.println("Invalid pack");
            return false;
        }
        int cardCount = 0;
        try {
            Scanner reader = new Scanner(packfile);
            while (reader.hasNextLine()) {
                String nextLine = reader.nextLine().trim();
                if (nextLine.isEmpty()) {
                    continue; //ignores the empty line
                }
                cardCount++;
            }

        } catch (FileNotFoundException e) {
            System.out.println("Invalid pack");
            e.printStackTrace();
        }
        

        
        if (cardCount != 8 * numPlayers) { //8n cards
            System.out.println("Invalid pack. Card must be 8n cards. There are only " + cardCount);
            return false;
        }
        return true;
    }
}