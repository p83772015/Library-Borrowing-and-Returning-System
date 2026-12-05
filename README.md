# Library System

The Library Borrowing and Returning System is a Java console-based
application that simulates how a school library lends and receives
books. The system loads books and members from text files, while
processing borrowing and returning using data structures such as
Arrays, Linked Lists, Queue, Stack, and Sorting and Searching.

## Checklist

- It Allows users to:
  - [X] Browse the book catalog [line: (will update soon)]
  - [X] Request to borrow books [line: (will update soon)]
  - [X] Process borrow reqeuests in order [line: (will update soon)]
  - [ ] Return books and compute late fines
  - [ ] Track and undo returns
- Modules and Features:
  - Book Management Module:
    - [X] Load books from books.txt [line: (will update soon)]
    - [X] View book catalog with available copies [line: (will update soon)]
    - [ ] Sort books by title and year 
    - [ ] Search book by title/author or ID
    - [X] Data Structure `Book[] books;`
  - Member Module:
    - [X] Load members from members.txt [line: (will update soon)]
    - [X] Select member before borrowing [line: (will update soon)]
    - [ ] Select member before returning
    - [X] Data Structure: `LinkedList<Member> members;` [line: (will update soon)]
  - Borrowing System:
    - [X] Track books currently borrowed [line: (will update soon)]
    - [ ] View borrowed books
    - [ ] Limit of 3 books per member
    - [X] Available copies decrease when a book is borrowed. [line: (will update soon)]
    - [X] Data Structure: `LinkedList<BorrowRecord> borrowedList;` [check
     line: (will update soon)]
  - Borrow Request Processing [Queue]
    - [X] Request to borrow a book [line: (will update soon)]
    - [X] Process requests in sequence [line: (will update soon)]
    - [X] Decline a request if no copies are left or the limit is reached
     [line 190]
    - [X] Data Sturcture: `Queue<BorrowedRecord> requests = new
     LinkedList<>[];` [line: (will update soon)]
  - Return History / Undo Return [Stack]
    - [ ] Return a book and compute the late fine
    - [ ] Store returned books in history
    - [ ] Undo last return [for a return recorded by mistake]
    - [X] Data Structure: `Stack<BorrowRecord> returnHistory = new
     Stack<>[];` [line: (will update soon)]
  - Search Module
    - [ ] Search book by title/author
    - [ ] Search book by ID
    - [ ] Search member
    - [ ] Algorithm: Binary/Linear Search
  - Sorting Module
    - [ ] Sort books by title
    - [ ] Sort books by year
    - [ ] Algorithms: Any sorting algorithm


## How to Run

```sh
$ java LibrarySystem.java
```

## Output

```sh
group-activity$ java LibrarySystem.java
__        __   _                            _        
\ \      / /__| | ___ ___  _ __ ___   ___  | |_ ___  
 \ \ /\ / / _ \ |/ __/ _ \| '_ ` _ \ / _ \ | __/ _ \ 
  \ V  V /  __/ | (_| (_) | | | | | |  __/ | || (_) |
   \_/\_/ \___|_|\___\___/|_| |_| |_|\___|  \__\___/ 
                                                     
 _     _ _                            ____            _                 
| |   (_) |__  _ __ __ _ _ __ _   _  / ___| _   _ ___| |_ ___ _ __ ___  
| |   | | '_ \| '__/ _` | '__| | | | \___ \| | | / __| __/ _ \ '_ ` _ \ 
| |___| | |_) | | | (_| | |  | |_| |  ___) | |_| \__ \ ||  __/ | | | | |
|_____|_|_.__/|_|  \__,_|_|   \__, | |____/ \__, |___/\__\___|_| |_| |_|
                              |___/         |___/      

Members:
1) Juan Dela Cruz
2) Maria Santos
3) Pedro Reyes
4) Ana Villanueva
5) Jose Bautista

Commands:
- select [member]                 :: Select a member
- request [book1 && book2 && ...] :: Put a request transaction to books
- process                         :: Process transactions
- transactions                    :: List the current transaction queue
- members                         :: List the registered members
- welcome                         :: Show welcome message
- commands                        :: Show available commands
- books                           :: Show all books status
[No member selected] > select juan
[Current Member: Juan Dela Cruz]> books
| Id | Title                       | Author             | Year | Copies |
|----+-----------------------------+--------------------+------+--------|
| 1  | Noli Me Tangere             | Jose Rizal         | 1887 | 2      |
| 2  | El Filibusterismo           | Jose Rizal         | 1891 | 1      |
| 3  | Florante at Laura           | Francisco Balagtas | 1838 | 1      |
| 4  | Java: How to Program        | Paul Deitel        | 2017 | 1      |
| 5  | Clean Code                  | Robert C. Martin   | 2008 | 1      |
| 6  | Introduction to Algorithms  | Thomas Cormen      | 2009 | 2      |
| 7  | Smaller and Smaller Circles | F.H. Batacan       | 2002 | 1      |
| 8  | Data Structures in Java     | Michael Goodrich   | 2014 | 2      |
[Current Member: Juan Dela Cruz]> request noli && el fili
| Action  | Member         | Book              |
|---------+----------------+-------------------|
| request | Juan Dela Cruz | Noli Me Tangere   |
| request | Juan Dela Cruz | El Filibusterismo |
Total Transaction(s): 2

[Current Member: Juan Dela Cruz]> select maria
[Current Member: Maria Santos]> request el fili
| Action  | Member         | Book              |
|---------+----------------+-------------------|
| request | Juan Dela Cruz | Noli Me Tangere   |
| request | Juan Dela Cruz | El Filibusterismo |
| request | Maria Santos   | El Filibusterismo |
Total Transaction(s): 3

[Current Member: Maria Santos]> process
[Approved] Juan Dela Cruz's request to borrow Noli Me Tangere.
[Approved] Juan Dela Cruz's request to borrow El Filibusterismo.
[Declined] Maria Santos's request to borrow El Filibusterismo.
[Current Member: Maria Santos]> 
```