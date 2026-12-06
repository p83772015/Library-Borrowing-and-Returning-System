import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.regex.Pattern;

public class LibrarySystem {
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BOLD = "\u001B[1m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_RED = "\u001B[31m";

    public static Book[] loadBooks(String fileName) {
        ArrayList<Book> booksTempList = new ArrayList<>();

        try (Scanner scanner = new Scanner(new File(fileName)))
        {
            while(scanner.hasNextLine()) {
                String[] line = scanner.nextLine().split("[|]");
                booksTempList.add(new Book(Integer.parseInt(line[0]),
                                           line[1],
                                           line[2],
                                           Integer.parseInt(line[3]),
                                           Integer.parseInt(line[4])));
            }
        }
        catch (IOException e) {
            System.err.println("Could not read file: " + e.getMessage());
        }

        Book[] books = new Book[booksTempList.size()];
        books = booksTempList.toArray(books);

        return books;
    }

    public static LinkedList<Member> loadMembers(String fileName) {
        LinkedList<Member> members = new LinkedList<>();

        try (Scanner scanner = new Scanner(new File(fileName)))
        {
            while(scanner.hasNextLine()) {
                String[] line = scanner.nextLine().split("[|]");
                members.add(new Member(Integer.parseInt(line[0]),
                                       line[1]));
            }
        }
        catch (IOException e) {
            System.err.println("Could not read file: " + e.getMessage());
        }

        return members;
    }

    public static Member getMember(LinkedList<Member> members, String name) {
        // Linear Search
        for (Member member : members) {
            if (Pattern.matches(".*" + name.toLowerCase() + ".*", member.name.toLowerCase()))
                return member;
        }
        return null;
    }

    public static Book getBook(Book[] books, String name) {
        // Linear Search
        for (Book book : books) {
            if (Pattern.matches(".*" + name.toLowerCase() + ".*", book.title.toLowerCase()))
                return book;
        }
        return null;
    }

    public static String[] parseBooks(String commandArgsString) {
        String[] args = commandArgsString.trim().split("&&");

        for (int i = 0; i < args.length; i++) {
            args[i] = args[i].trim();
        }

        return args;
    }

    public static void displayTable(String[][] table, String[] headers) {
        int[] columnWidths = new int[headers.length];

        for (int i = 0; i < headers.length; i++) {
            if (headers[i].length() > columnWidths[i])
                columnWidths[i] = headers[i].length();
        }

        for (String[] row : table) {
            for (int i = 0; i < row.length; i++) {
                if (row[i].length() > columnWidths[i])
                    columnWidths[i] = row[i].length();
            }
        }

        for (int i = 0; i < columnWidths.length; i++) {
            columnWidths[i] += 2;
        }

        // Print Header
        System.out.print("|");
        for (int i = 0; i < headers.length; i++) {
            String leftSpace = " ";
            String rightSpace = new String(" ").repeat(columnWidths[i] - (leftSpace.length() + headers[i].length()));
            System.out.print(leftSpace + headers[i] + rightSpace + "|");
        }
        System.out.println("");

        // Print Header Separator
        System.out.print("|");
        for (int i = 0; i < columnWidths.length; i++) {
            System.out.print("-".repeat(columnWidths[i]) + ((i == columnWidths.length - 1) ? "|" : "+"));
        }
        System.out.println("");

        for (String[] row : table) {
            System.out.print("|");
            for (int i = 0; i < row.length; i++) {
                String leftSpace = " ";
                String rightSpace = new String(" ").repeat(columnWidths[i] - (leftSpace.length() + row[i].length()));
                System.out.print(leftSpace + row[i] + rightSpace + "|");
            }
            System.out.println("");
        }
    }

    public static String[][] requestsToTable(Queue<BorrowRecord> requests) {
        String[][] table = new String[requests.size()][];
        int i = 0;

        for (BorrowRecord request : requests) {
            table[i] = new String[] { request.action, request.member.name, request.bookTitle };
            i++;
        }
        return table;
    }

    public static String formatSecondsTime(int seconds) {
        int[] timePoints = {60, 60, 24};
        String[] letters = {"s", "m", "h"};
        int resdiv;
        int resmod;
        String str = "";

        for (int i = 0; i < timePoints.length; i++) {
            resdiv = seconds / timePoints[i];
            resmod = seconds % timePoints[i];
            str = resmod + letters[i] + str;
            seconds = resdiv;
            if (resdiv < timePoints[i+1]) {
                str = resdiv + letters[i+1] + str;
                break;
            }
        }

        return str;
    }

    public static String[][] returnHistoryToTable(Stack<BorrowRecord> returnHistory) {
        String[][] table = new String[returnHistory.size()][];
        int i = 0;

        for (BorrowRecord br : returnHistory) {
            int elapsed = (int) ((new Date().getTime()) - br.date.getTime()) / 1000;
            table[i] = new String[] { br.bookTitle, br.member.name, formatSecondsTime(elapsed) + " ago"};
        }
        return table;
    }

    public static String[][] borrowedListToTable(LinkedList<BorrowRecord> borrowedList) {
        String[][] table = new String[borrowedList.size()][];
        int i = 0;

        for (BorrowRecord borrowRecord : borrowedList) {
            table[i] = new String[] { borrowRecord.bookTitle, borrowRecord.member.name, borrowRecord.date.toString() };
            i++;
        }
        return table;
    }

    public static String[][] membersToTable(LinkedList<Member> members) {
        String[][] table = new String[members.size()][];
        int i = 0;

        for (Member member : members) {
            table[i] = new String[] { Integer.valueOf(member.id).toString(), member.name };
            i++;
        }
        return table;
    }

    public static String[][] booksToTable(Book[] books) {
        String[][] table = new String[books.length][];
        int i = 0;

        for (Book book : books) {
            table[i] = new String[] {
                Integer.valueOf(book.id).toString(),
                book.title,
                book.author,
                Integer.valueOf(book.year).toString(),
                Integer.valueOf(book.copies).toString()
            };
            i++;
        }
        return table;
    }

    public static void processRequests(Book[] books, Queue<BorrowRecord> requests, LinkedList<BorrowRecord> borrowedList) {
        BorrowRecord request;
        Book currentBook;

        while (requests.peek() != null) {
            request = requests.poll();

            switch (request.action) {
            case "request":
                currentBook = getBook(books, request.bookTitle);
                if (currentBook.copies > 0) {
                    System.out.println(ANSI_BOLD + ANSI_GREEN +  "[Approved] " + ANSI_RESET + request.member.name + "'s request to borrow " + request.bookTitle + ".");
                    borrowedList.add(request);
                    currentBook.copies--;
                } else {
                    System.out.println(ANSI_BOLD + ANSI_RED +    "[Declined] " + ANSI_RESET + request.member.name + "'s request to borrow " + request.bookTitle + ".");
                    break;
                }
            }
        }
    }

    public static void showCommands() {
        System.out.println("Commands:");
        System.out.println("- select [member]                 :: Select a member");
        System.out.println("- request [book1 && book2 && ...] :: Put a request transaction to books");
        System.out.println("- process                         :: Process transactions");
        System.out.println("- return [book1 && book2 && ...]  :: Return book1, book2, ...");
        System.out.println("- undo return                     :: Undo previous return command");
        System.out.println("- welcome                         :: Show welcome message");
        System.out.println("- commands                        :: Show available commands");
        System.out.println("- list requests                   :: List the current pending requests");
        System.out.println("- list borrowed                   :: List the current borrowed books");
        System.out.println("- list returnhistory              :: List the return history");
        System.out.println("- list books                      :: List all books");
        System.out.println("- list members                    :: List the registered members");
    }

    public static void showWelcome(LinkedList<Member> members) {
        System.out.println("__        __   _                            _        ");
        System.out.println("\\ \\      / /__| | ___ ___  _ __ ___   ___  | |_ ___  ");
        System.out.println(" \\ \\ /\\ / / _ \\ |/ __/ _ \\| '_ ` _ \\ / _ \\ | __/ _ \\ ");
        System.out.println("  \\ V  V /  __/ | (_| (_) | | | | | |  __/ | || (_) |");
        System.out.println("   \\_/\\_/ \\___|_|\\___\\___/|_| |_| |_|\\___|  \\__\\___/ ");
        System.out.println("                                                     ");
        System.out.println(" _     _ _                            ____            _                 ");
        System.out.println("| |   (_) |__  _ __ __ _ _ __ _   _  / ___| _   _ ___| |_ ___ _ __ ___  ");
        System.out.println("| |   | | '_ \\| '__/ _` | '__| | | | \\___ \\| | | / __| __/ _ \\ '_ ` _ \\ ");
        System.out.println("| |___| | |_) | | | (_| | |  | |_| |  ___) | |_| \\__ \\ ||  __/ | | | | |");
        System.out.println("|_____|_|_.__/|_|  \\__,_|_|   \\__, | |____/ \\__, |___/\\__\\___|_| |_| |_|");
        System.out.println("                              |___/         |___/      ");
        System.out.println("");
        System.out.println("Members:");
        for (int i = 0; i < members.size(); i++) {
            System.out.println(i+1 + ") " + members.get(i).name);
        }
        System.out.println("");
        showCommands();
    }

    public static void main(String[] args) {
        // ========================================
        // DEFINE CONSTANTS
        // ========================================
        LinkedList<Member> members = loadMembers("members.txt");    // Load 'members.txt' into an LinkedList of `Member` Objects
        Scanner scanner = new Scanner(System.in);                   // Create Scanner Object

        // ========================================
        // DEFINE VARIABLES
        // ========================================
        Book[] books = loadBooks("books.txt");                      // Load 'books.txt' into an Array of `Book` Objects

        Member currentMember = null;                                // Keeps track of the selected member, for now it is set to
                                                                    // `null`.

        String[] commandList;                                       // An array of commands (strings). E.g. If command is 'request
                                                                    // Noli && El Fili', `commandList` would be `["request", "Noli
                                                                    // && El Fili"]`

        String command = "";                                        // The first element of `commandList`. E.g. "request"
        String commandArgsString = "";                              // The second element of `commandList`. E.g. "Noli && El Fili"

        LinkedList<BorrowRecord> borrowedList = new LinkedList<>(); // A LinkedList that contains every book borrowed.

        Queue<BorrowRecord> requests = new LinkedList<>();          // A queue that contains every request pending for
                                                                    // process. Each 'request' action adds a request item to this
                                                                    // queue.

        Stack<BorrowRecord> returnHistory = new Stack<>();          // A stack that records every 'return'. It is a stack so the
                                                                    // last return history is popped first when undone.

        // ========================================
        // DISPLAY WELCOME MESSAGE
        // ========================================
        showWelcome(members);

        // ========================================
        // THE MAIN LOOP
        // ========================================

        // This is an "interactive shell", and as an interactive
        // shell, it keeps on reading commands until the user runs the
        // 'quit' command or quits the program entirely. This loop
        // executes these primary procedures: 1. Display the prompt
        // string.  2. Read and parse the user's command.  3. Execute
        // the process based the the user's command.  4. Update this
        // method's variables.
        mainLoop:
        while(true) {
            // ========================================
            // 1. Display prompt string
            // ========================================
            if (currentMember == null) {
                System.out.print(ANSI_GREEN + "[No member selected] > " + ANSI_RESET);
            } else {
                System.out.print(ANSI_GREEN + "[Current Member: " +
                                 ANSI_BOLD + ANSI_BLUE + currentMember.name + ANSI_GREEN + "]> " + ANSI_RESET);
            }

            //

            // ===================================================================
            // 2. Read and parse the user's command to: ["command", "commandArgs"]
            // ===================================================================
            commandList = scanner.nextLine().trim().split("\\s", 2);  // Wait and get the user's input, trim it to remove
                                                                      // unecessary whitespace and split it into two. E.g. if
                                                                      // command is 'request Noli && El Fili', commandList would
                                                                      // be '["request", "Noli && El Fili"]'. The second element
                                                                      // "Noli && El Fili" would then be parsed further within the
                                                                      // program.

            command = commandList[0];                                 // Set the 'command' variable to the first element of 'commandList'
            if (commandList.length > 1) {
                commandArgsString = commandList[1];                   // Set 'commandsArgsString' variable to the second element
                                                                      // of 'commandList' if 'command' has more than one token.
            }

            // ========================================
            // 3. Execute command
            // ========================================
            //
            // The last part of the main loop. The remaining behavior of the program will
            // now be determined by which command the user entered.
            switch (command) {
            case "SELECT":
            case "Select":
            case "select":
                // This entire case block handles the 'select' command.
                //
                // Remember, `commandArgsString` is the second element of `commandList`,
                // so if `command` is "select", `commandArgsString` should be mean
                // member. The variable is named memberString because it only contains a
                // String not an actual `Member` object. We'll get its `Member` object later.
                String memberString = commandArgsString.trim();

                // Check if member is specified, otherwise rerun main loop
                if (memberString == "") {
                    System.out.println("Please specify a member.");
                    System.out.println("To see the list of registered members, run 'members'.");
                    continue;
                }

                // Get member from `memberString` and set to the `currentMember` variable.
                // If member is not registered, display a warning message and rerun the main loop.
                currentMember = getMember(members, memberString);
                if (currentMember == null) {
                    System.out.println("'" + memberString + "' is not a registered member.");
                }
                break;
            case "REQUEST":
            case "Request":
            case "request":
                // This entire case block handles the 'request' command.

                // First, it checks if `currentMember` has been set to a member and if one
                // or more books has been specified as the command argument, if not, it
                // displays a fail message and reruns the main loop.
                if (currentMember == null) {
                    System.out.println("Cannot process request.");
                    System.out.println("Run 'select [member]' to select a member.");
                    System.out.println("To see the list of registered members, run 'members'.");
                    continue;
                }
                if (commandArgsString.trim() == "") {
                    System.out.println("Please specify a book. Run 'books' to see the list of avaiable books.");
                    continue;
                }

                // Second we declare an empty ArrayList. We parse the `commandArgString`
                // and loop though each parsed `bookTitle`. For each `bookTitle`, get it's
                // corresponding `Book` object stored in `Book[] books` array, check if it
                // has copies, and add it to the `requests` queue we defined earier at the
                // top of the `main` method.
                for (String bookTitle : parseBooks(commandArgsString)) {
                    Book book = getBook(books, bookTitle);

                    if (book != null) {
                        requests.add(new BorrowRecord(command, currentMember, book.title, new Date()));
                    } else {
                        System.out.println("The book '" + bookTitle + "' isn't available in this library.");
                    }
                }

                // After we populate the `requests` queue, we display it using a
                // well-formatted table.
                displayTable(requestsToTable(requests),
                             new String[] {"Action", "Member", "Book"});
                System.out.println("Total Transaction(s): " + requests.size());
                System.out.println("");
                break;
            case "PROCESS":
            case "Process":
            case "process":
                // This entire case block handles the 'process' command.

                // If the `requests` queue is empty, just display an error message and
                // rerun loop
                if (requests.peek() == null) {
                    System.out.println("Requests queue is empty.");
                    continue;
                }

                // Run the `processRequests` method on the `requests` queue. When a borrow
                // request has been processed, subtract copy from the `Book[] books` array
                // and add a record to `borrowedList`.
                processRequests(books, requests, borrowedList);
                break;
            case "RETURN":
            case "Return":
            case "return":
                for (String bookTitle : parseBooks(commandArgsString)) {
                    Book book = getBook(books, bookTitle);
                    String returnMessage = " today.";

                    if (book != null) {
                        // return book
                        for (BorrowRecord br : borrowedList) {
                            if (!(br.member.name.equals(currentMember.name)) &&
                                (br.bookTitle.equals(book.title))) {
                                System.out.println(br.bookTitle + " is not borrowed by " + currentMember.name + ".");
                                continue;
                            }
                            if (br.bookTitle.equals(book.title)) {
                                // Push to returnHistory stack
                                returnHistory.push(br);
                                borrowedList.remove(br);
                                // Compute fines
                                int daysPastBorrowDate = (int) ((new Date().getTime() - br.date.getTime()) / 1000 / 60 / 60 / 24);
                                int daysPastLoanPeriod = daysPastBorrowDate - 6;
                                if (daysPastBorrowDate > 0) {
                                    returnMessage = " after " + daysPastBorrowDate + " days";
                                }
                                if (daysPastLoanPeriod > 0) {
                                    returnMessage = returnMessage + " (penalty2: -" + (daysPastLoanPeriod * 5) + "Php";
                                }
                                System.out.println("Returned " + br.bookTitle + returnMessage);
                            }
                        }
                    } else {
                        System.out.println("The book '" + bookTitle + "' isn't available in this library.");
                    }
                }
                break;
            case "UNDO":
            case "Undo":
            case "undo":
                switch (commandArgsString) {
                case "return":
                    BorrowRecord br = returnHistory.pop();
                    borrowedList.add(br);
                    System.out.println("'" + br.bookTitle + "' is borrowed again.");
                    break;
                default:
                    System.out.println("What do you want to undo?");
                    System.out.println("(e.g. 'undo return')");
                }
                break;
            case "WELCOME":
            case "Welcome":
            case "welcome":
                // Show the "welcome message" and rerun loop.
                showWelcome(members);
                break;
            case "COMMANDS":
            case "Commands":
            case "commands":
                // Show this program's available commands.
                showCommands();
                break;
            case "LIST":
            case "List":
            case "list":
                switch (commandArgsString) {
                case "borrowed":
                    displayTable(borrowedListToTable(borrowedList),
                                 new String[] {"Book", "Member", "Date"});
                    break;
                case "REQUESTS":
                case "Requests":
                case "requests":
                    // This entire case block handles the 'transactions' command.
                    
                    // Display the current items of the `requests` queue.
                    if (requests.peek() == null) {
                        System.out.println("Requests Queue is empty.");
                    } else {
                        displayTable(requestsToTable(requests),
                                     new String[] {"Action", "Member", "Book"});
                    }
                    break;
                case "RETURNHISTORY":
                case "Returnhistory":
                case "returnhistory":
                    if (returnHistory.size() < 1) {
                        System.out.println("You've not yet returned a book.");
                    } else {
                        displayTable(returnHistoryToTable(returnHistory),
                                     new String[] {"Title", "Member", "Borrowed"});
                    }
                    break;
                case "BOOKS":
                case "Books":
                case "books":
                    // This entire case block handles the 'books' command.

                    // Display the current books in the `books` array.
                    displayTable(booksToTable(books),
                                 new String[] {"Id", "Title", "Author", "Year", "Copies"});
                    break;
                case "MEMBERS":
                case "Members":
                case "members":
                    // This entire case block handles the 'members' command.

                    // Display the current items of the `members` LinkedList.
                    displayTable(membersToTable(members),
                                 new String[] {"Id", "Name"});
                    break;
                default:
                    System.out.println("Incomplete command.");
                }
                break;
            case "EXIT":
            case "Exit":
            case "exit":
            case "e":
            case "QUIT":
            case "Quit":
            case "quit":
            case "q":
                // Quit the program; break out of the main loop
                break mainLoop;
            case "":
                continue;
            default:
                // Display message when a command is not supported
                System.out.println("Command '" + command + "' not supported.");
            }
            // After the program executes a user command, reset `commandArgsString` to "".
            commandArgsString = "";
        }
    }
}

class Book {
    int id;
    String title;
    String author;
    int year;
    int copies;

    Book(int id, String title, String author, int year, int copies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.copies = copies;
    }
}

class Member {
    int id;
    String name;

    Member(int id, String name) {
        this.id = id;
        this.name = name;
    }
}

class BorrowRecord {
    String action;
    Member member;
    String bookTitle;
    Date date;

    BorrowRecord(String action, Member member, String bookTitle, Date date) {
        this.action = action;
        this.member = member;
        this.bookTitle = bookTitle;
        this.date = date;
    }
}
