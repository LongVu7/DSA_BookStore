package Test;

import java.util.Scanner;
import java.util.ArrayList; // Used for order list

// Class Book (Unchanged from your original)
class Book {
    private Integer id;
    private String title;
    private String author;

    public Book(Integer id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public Integer getId() {
        return this.id;
    }
    public String getTitle() {
        return this.title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getAuthor() {
        return this.author ;
    }
    public void setAuthor(String author) {
        this.author = author;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                '}';
    }
}

// Class Node
class Node {
    private Book data;
    private Node next;

    public Node(Book data) {
        this.data = data;
        this.next = null;
    }
    public Book getData() {
        return this.data;
    }
    public Node getNext() {
        return this.next;
    }
    public void setNext(Node next) {
        this.next = next;
    }
}

// LinkedList class
class LinkedList {
    private Node root;
    private int size;

    public LinkedList() {
        this.root = null;
        this.size = 0;
    }

    public void add(Book book) {
        Node newNode = new Node(book);
        if (root == null) {
            root = newNode;
        } else {
            Node temp = root;
            while (temp.getNext() != null) {
                temp = temp.getNext();
            }
            temp.setNext(newNode);
        }
        size++;
    }

    public boolean removeById(int id) {
        if (root == null) return false;

        if (root.getData().getId() == id) {
            root = root.getNext();
            size--;
            return true;
        }
        Node temp = root;
        while (temp.getNext() != null) {
            if (temp.getNext().getData().getId() == id) {
                temp.setNext(temp.getNext().getNext());
                size--;
                return true;
            }
            temp = temp.getNext();
        }
        return false;
    }

    public Book get(int index) {
        if (index < 0 || index >= size)
            return null;
        Node temp = root;
        for (int i = 0; i < index; i++) {
            temp = temp.getNext();
        }
        return temp.getData();
    }

    public int getSize() {
        return size;
    }

    public Book[] toArray() {
        Book[] arr = new Book[size];
        Node temp = root;
        int i = 0;
        while (temp != null) {
            arr[i++] = temp.getData();
            temp = temp.getNext();
        }
        return arr;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String toString() {
        if (root == null) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        Node temp = root;
        while (temp != null) {
            sb.append(temp.getData().getTitle()); // Just show book title for brevity in order
            if (temp.getNext() != null) sb.append(", ");
            temp = temp.getNext();
        }
        sb.append("]");
        return sb.toString();
    }
}

// ===== KEPT & MODIFIED CLASSES =====

/**
 * Enum for Order Status (Kept)
 */
enum OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}

/**
 * Modified Order class
 * Now just stores the customer's name as a String
 */
class Order {
    private static int orderCounter = 1;
    private int orderId;
    private String customerName; // Simplified from User object
    private LinkedList books; // Uses your existing LinkedList
    private OrderStatus status;

    public Order(String customerName, LinkedList cart) {
        this.orderId = orderCounter++;
        this.customerName = customerName;
        this.books = cart;
        this.status = OrderStatus.PENDING;
    }

    public int getOrderId() {
        return orderId;
    }
    public String getCustomerName() {
        return customerName;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", customerName='" + customerName + '\'' +
                ", status=" + status +
                ", books=" + books.toString() + // Uses LinkedList's toString
                '}';
    }
}


// Class Manage (Renamed to BookManager - Unchanged from previous)
class BookManager {
    private LinkedList books = new LinkedList();
    private int nextId  = 1;

    public void addBookAuto(String title, String author) {
        Book book = new Book(nextId++, title, author);
        books.add(book);
    }

    public boolean removeBook(int id) {
        return books.removeById(id);
    }

    public boolean updateBook(int id, String newTitle, String newAuthor) {
        for (int i = 0; i < books.getSize(); i++) {
            Book b = books.get(i);
            if (b.getId() == id) {
                b.setTitle(newTitle);
                b.setAuthor(newAuthor);
                return true;
            }
        }
        return false;
    }

    /**
     * Linear search by ID.
     * This is safer for finding books to add to a cart,
     * as it doesn't require the list to be sorted.
     */
    public Book findBookById(int id) {
        for (int i = 0; i < books.getSize(); i++) {
            Book b = books.get(i);
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    // QuickSort by ID
    private void quickSort(Book[] arr, int low, int high) {
        if (low < high) {
            int p = partition(arr, low, high);
            quickSort(arr, low, p - 1);
            quickSort(arr, p + 1, high);
        }
    }

    // Partition
    private int partition(Book[] arr, int low, int high) {
        int pivot = arr[high].getId();
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j].getId() < pivot) {
                i++;
                Book temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        Book temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        return i + 1;
    }

    public void sortBooks() {
        Book[] arr = books.toArray();
        if (arr.length > 1) {
            quickSort(arr, 0, arr.length - 1);
            books.clear();
            for (Book b : arr) {
                books.add(b);
            }
        }
    }

    // Binary search by ID
    public Book searchBook(int id) {
        Book[] arr = books.toArray();
        int low = 0, high = arr.length - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (arr[mid].getId() == id) return arr[mid];
            else if (arr[mid].getId() < id) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    public void displayBooks() {
        if (books.getSize() == 0) {
            System.out.println("No books in the library.");
            return;
        }
        for (int i = 0; i < books.getSize(); i++) {
            System.out.println(books.get(i));
        }
    }
}

/**
 * Modified OrderManager class
 * Now works with customerName (String)
 */
class OrderManager {
    private ArrayList<Order> orders = new ArrayList<>();

    public void placeOrder(String customerName, LinkedList cart) {
        if (cart.getSize() == 0) {
            System.out.println("Your cart is empty. Cannot place order.");
            return;
        }
        // Create a new order and add it to the list
        Order newOrder = new Order(customerName, cart);
        orders.add(newOrder);
        System.out.println("✅ Order placed successfully! Your Order ID is: " + newOrder.getOrderId());
    }

    public void viewOrderHistory(String customerName) {
        System.out.println("\n--- Your Order History (" + customerName + ") ---");
        boolean foundOrders = false;
        for (Order order : orders) {
            if (order.getCustomerName().equalsIgnoreCase(customerName)) {
                System.out.println(order);
                foundOrders = true;
            }
        }
        if (!foundOrders) {
            System.out.println("You have no past orders.");
        }
    }

    // For Admin (Unchanged)
    public void viewAllOrders() {
        System.out.println("\n--- All Customer Orders ---");
        if (orders.isEmpty()) {
            System.out.println("No orders have been placed yet.");
            return;
        }
        for (Order order : orders) {
            System.out.println(order);
        }
    }

    // For Admin (Unchanged)
    public Order findOrderById(int orderId) {
        for (Order order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }
        return null;
    }

    // For Admin (Unchanged)
    public boolean updateOrderStatus(int orderId, OrderStatus newStatus) {
        Order order = findOrderById(orderId);
        if (order != null) {
            order.setStatus(newStatus);
            System.out.println("✅ Order " + orderId + " status updated to " + newStatus);
            return true;
        }
        return false;
    }
}



// Main
class Main {
    // Static instances to be shared across all methods
    private static Scanner sc = new Scanner(System.in);
    private static BookManager bookManager = new BookManager();
    private static OrderManager orderManager = new OrderManager();

    public static void main(String[] args) {
        // Pre-populate some books for testing
        bookManager.addBookAuto("Accelerate", "Nicole Forsgren");
        bookManager.addBookAuto("The Art of Invisibility", "Kevin D. Mitnick");
        bookManager.addBookAuto("The Fifth Discipline", "Peter M. Senge");

        while (true) {
            System.out.println("\n===== 📚 Welcome to the Book Store =====");
            System.out.println("Choose your role:");
            System.out.println("1. Customer");
            System.out.println("2. Admin");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    showCustomerMenu();
                    break;
                case 2:
                    showAdminMenu();
                    break;
                case 0:
                    System.out.println("Thank you for visiting. Goodbye!");
                    sc.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    // --- Admin Menu ---
    private static void showAdminMenu() {
        while (true) {
            System.out.println("\n===== 👑 ADMIN MENU =====");
            System.out.println("--- Book Management ---");
            System.out.println("1. Add book");
            System.out.println("2. Display all books");
            System.out.println("3. Update book by ID");
            System.out.println("4. Delete book by ID");
            System.out.println("--- Order Management ---");
            System.out.println("5. View All Orders");
            System.out.println("6. Update Order Status");
            System.out.println("------------------------");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choose: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    handleAddBook();
                    break;
                case 2:
                    System.out.println("\n--- Current list of books ---");
                    bookManager.displayBooks();
                    break;
                case 3:
                    handleUpdateBook();
                    break;
                case 4:
                    handleDeleteBook();
                    break;
                case 5:
                    orderManager.viewAllOrders();
                    break;
                case 6:
                    handleUpdateOrderStatus();
                    break;
                case 0:
                    return; // Go back to the main role-selection loop
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // --- Customer Menu ---
    private static void showCustomerMenu() {
        while (true) {
            System.out.println("\n===== 🧑 CUSTOMER MENU =====");
            System.out.println("1. View all books");
            System.out.println("2. Sort books by ID (QuickSort)");
            System.out.println("3. Search book by ID (Binary Search - requires sort first)");
            System.out.println("4. Place a new order");
            System.out.println("5. View my order history");
            System.out.println("------------------------");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choose: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Available Books ---");
                    bookManager.displayBooks();
                    break;
                case 2:
                    bookManager.sortBooks();
                    System.out.println("Books sorted by ID.");
                    bookManager.displayBooks(); // Show sorted list
                    break;
                case 3:
                    handleSearchBook();
                    break;
                case 4:
                    handlePlaceOrder();
                    break;
                case 5:
                    handleViewMyOrderHistory();
                    break;
                case 0:
                    return; // Go back to the main role-selection loop
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // --- Admin Handler Methods ---

    private static void handleAddBook() {
        System.out.print("Enter title: ");
        String title = sc.nextLine();
        System.out.print("Enter author: ");
        String author = sc.nextLine();
        bookManager.addBookAuto(title, author);
        System.out.println("Book added successfully!");
    }

    private static void handleUpdateBook() {
        System.out.print("Enter ID to update: ");
        int updateId = getIntInput();
        System.out.print("New title: ");
        String newTitle = sc.nextLine();
        System.out.print("New author: ");
        String newAuthor = sc.nextLine();
        if (bookManager.updateBook(updateId, newTitle, newAuthor))
            System.out.println("✅ Updated successfully!");
        else
            System.out.println("Book not found!");
    }

    private static void handleDeleteBook() {
        System.out.print("Enter ID to delete: ");
        int deleteId = getIntInput();
        if (bookManager.removeBook(deleteId))
            System.out.println("Deleted successfully!");
        else
            System.out.println("Book not found!");
    }

    private static void handleUpdateOrderStatus() {
        System.out.print("Enter Order ID to update: ");
        int orderId = getIntInput();
        Order order = orderManager.findOrderById(orderId);

        if (order == null) {
            System.out.println("Order not found!");
            return;
        }

        System.out.println("Current Status: " + order.getStatus());
        System.out.println("Select new status:");
        int i = 1;
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(i++ + ". " + status);
        }
        System.out.print("Choose: ");
        int statusChoice = getIntInput();

        if (statusChoice > 0 && statusChoice <= OrderStatus.values().length) {
            OrderStatus newStatus = OrderStatus.values()[statusChoice - 1];
            orderManager.updateOrderStatus(orderId, newStatus);
        } else {
            System.out.println("Invalid status choice.");
        }
    }

    // --- Customer Handler Methods ---

    private static void handleSearchBook() {
        System.out.print("Enter ID to search: ");
        int searchId = getIntInput();
        Book found = bookManager.searchBook(searchId); // Uses Binary Search
        if (found != null) System.out.println("Found: " + found);
        else System.out.println("Book not found. (Have you sorted the list first?)");
    }

    private static void handlePlaceOrder() {
        System.out.print("Enter your name: ");
        String customerName = sc.nextLine();

        LinkedList cart = new LinkedList(); // Create a new cart for this order
        System.out.println("\n--- Create New Order for " + customerName + " ---");
        bookManager.displayBooks(); // Show available books

        while (true) {
            System.out.print("Enter Book ID to add to cart (or 0 to finish): ");
            int bookId = getIntInput();
            if (bookId == 0) break;

            Book book = bookManager.findBookById(bookId); // Use reliable linear search
            if (book != null) {
                cart.add(book);
                System.out.println("Added to cart: " + book.getTitle());
            } else {
                System.out.println("Book with ID " + bookId + " not found.");
            }
        }

        // Pass the customer's name and the cart to the order manager
        orderManager.placeOrder(customerName, cart);
    }

    private static void handleViewMyOrderHistory() {
        System.out.print("Enter your name to view history: ");
        String customerName = sc.nextLine();
        orderManager.viewOrderHistory(customerName);
    }

    // --- Utility Method ---

    private static int getIntInput() {
        int input = -1;
        boolean validInput = false;
        while (!validInput) {
            try {
                input = Integer.parseInt(sc.nextLine());
                validInput = true;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
        return input;
    }
}