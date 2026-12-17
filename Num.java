import java.util.Scanner;
import java.util.Random;
import java.util.ArrayList;

public class Num {

    static Scanner sc = new Scanner(System.in);
    static Random random = new Random();

    public static int readNumber() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    public static void main(String[] args) {

        ArrayList<String> history = new ArrayList<>();

        int round = 0;
        int score = 0;
        String playAgain;

        System.out.println("================================");
        System.out.println("      NUMBER GUESSING GAME");
        System.out.println("================================");

        do {

            round++;

            System.out.println("\nROUND " + round);
            System.out.println("\nSelect Difficulty:");
            System.out.println("1. Easy (1-50, 10 attempts)");
            System.out.println("2. Medium (1-100, 7 attempts)");
            System.out.println("3. Hard (1-200, 5 attempts)");

            System.out.print("Enter your choice: ");
            int choice = readNumber();

            while (choice < 1 || choice > 3) {
                System.out.print("Choose 1, 2 or 3: ");
                choice = readNumber();
            }

            int max;
            int attempts;

            if (choice == 1) {
                max = 50;
                attempts = 10;
            }
            else if (choice == 2) {
                max = 100;
                attempts = 7;
            }
            else {
                max = 200;
                attempts = 5;
            }

            int secretNumber = random.nextInt(max) + 1;
            int count = 0;
            boolean guessed = false;

            System.out.println("\nGuess a number between 1 and " + max);
            System.out.println("You have " + attempts + " attempts.");

            while (count < attempts) {

                System.out.print("\nEnter your guess: ");
                int guess = readNumber();

                count++;

                System.out.println("Attempt: " + count + "/" + attempts);

                if (guess == secretNumber) {

                    System.out.println("Correct! You Won!");
                    guessed = true;
                    score++;

                    break;
                }
                else if (guess > secretNumber) {

                    System.out.println("Too High!");

                }
                else {

                    System.out.println("Too Low!");

                }

                System.out.println("Attempts remaining: "
                        + (attempts - count));
            }

            if (!guessed) {

                System.out.println("\nYou Lost!");
                System.out.println("Correct number: " + secretNumber);

            }

            if (guessed) {
                history.add("Round " + round
                        + " - Guessed in " + count + " attempts");
            }
            else {
                history.add("Round " + round
                        + " - Lost after " + count + " attempts");
            }

            System.out.println("\n========== SCOREBOARD ==========");
            System.out.println("Total Rounds: " + round);
            System.out.println("Rounds Won: " + score);
            System.out.println("Rounds Lost: " + (round - score));

            System.out.println("\n========== ROUND HISTORY ==========");

            for (String result : history) {
                System.out.println(result);
            }

            System.out.print("\nPlay Again? (yes/no): ");
            playAgain = sc.nextLine();

        } while (playAgain.equalsIgnoreCase("yes"));

        System.out.println("\n================================");
        System.out.println("       GAME OVER!");
        System.out.println("================================");
        System.out.println("Total Rounds: " + round);
        System.out.println("Total Wins: " + score);
        System.out.println("Total Losses: " + (round - score));
        System.out.println("Thanks for playing!");

        sc.close();
    }
}