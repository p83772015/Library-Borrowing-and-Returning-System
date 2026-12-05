import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import java.util.Date;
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
	System.out.println("- transactions                    :: List the current transaction queue");
	System.out.println("- members                         :: List the registered members");
	System.out.println("- welcome                         :: Show welcome message");	
	System.out.println("- commands                        :: Show available commands");	
	System.out.println("- books                           :: Show all books status");	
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
	// Constants
	LinkedList<Member> members = loadMembers("members.txt"); // load members
	Scanner scanner = new Scanner(System.in);

	// Variables
	Book[] books = loadBooks("books.txt"); // load books
	Member currentMember = null;
	String[] commandList;
	String command = "";
	String commandArgsString = "";
	LinkedList<BorrowRecord> borrowedList = new LinkedList<>();
	Queue<BorrowRecord> requests = new LinkedList<>();
	Stack<BorrowRecord> returnHistory = new Stack<>();

	// Display welcome message
	showWelcome(members);

	mainLoop:
	while(true) {
	    // 1. Display Prompt String
	    if (currentMember == null) {
		System.out.print(ANSI_GREEN + "[No member selected] > " + ANSI_RESET);
	    } else {
		System.out.print(ANSI_GREEN + "[Current Member: " +
				 ANSI_BOLD + ANSI_BLUE + currentMember.name + ANSI_GREEN + "]> " + ANSI_RESET);
	    }

	    // 2. Read and Parse prompt to: ["command", "commandArgs"]
	    commandList = scanner.nextLine().trim().split("\\s", 2);
	    command = commandList[0];
	    if (commandList.length > 1) {
		commandArgsString = commandList[1];
	    }

	    // 3. Execute command
	    switch (command) {
	    case "SELECT":
	    case "Select":
	    case "select":
		String memberString = commandArgsString.trim();

		if (memberString == "") {
		    System.out.println("Please specify a member.");
		    System.out.println("To see the list of registered members, run 'members'.");
		    continue;
		}

		currentMember = getMember(members, memberString);
		if (currentMember == null) {
		    System.out.println("'" + memberString + "' is not a registered member.");
		}
		break;
	    case "REQUEST":
	    case "Request":
	    case "request":
		// Request to borrow book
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
		ArrayList<String> requestedBooks = new ArrayList<>();
		for (String bookTitle : parseBooks(commandArgsString)) {
		    Book book = getBook(books, bookTitle);

		    if (book != null) {
			requests.add(new BorrowRecord(command, currentMember, book.title, new Date()));
		    } else {
			System.out.println("The book '" + bookTitle + "' isn't available in this library.");
		    }
		}
		displayTable(requestsToTable(requests),
			     new String[] {"Action", "Member", "Book"});
		System.out.println("Total Transaction(s): " + requests.size());
		System.out.println("");
		break;
	    case "PROCESS":
	    case "Process":
	    case "process":
		if (requests.peek() == null) {
		    System.out.println("Requests queue is empty.");
		    continue;
		}
		processRequests(books, requests, borrowedList);
		break;
	    case "TRANSACTIONS":
	    case "Transactions":
	    case "transactions":
		// Track books currently borrowed
		if (requests.peek() == null) {
		    System.out.println("Requests Queue is empty.");
		} else {
		    displayTable(requestsToTable(requests),
				 new String[] {"Action", "Member", "Book"});
		}
		break;
	    case "MEMBERS":
	    case "Members":
	    case "members":
		displayTable(membersToTable(members),
			     new String[] {"Id", "Name"});
		break;
	    case "BOOKS":
	    case "Books":
	    case "books":
		displayTable(booksToTable(books),
			     new String[] {"Id", "Title", "Author", "Year", "Copies"});
		break;
	    case "WELCOME":
	    case "Welcome":
	    case "welcome":
		showWelcome(members);
		break;
	    case "COMMANDS":
	    case "Commands":
	    case "commands":
		showCommands();
		break;
	    case "EXIT":
	    case "Exit":
	    case "exit":
	    case "e":
	    case "QUIT":
	    case "Quit":
	    case "quit":
	    case "q":
		break mainLoop;
	    case "":
		continue;
	    default:
		System.out.println("Command '" + command + "' not supported.");
	    }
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
