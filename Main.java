import java.io.*;
import java.util.*;

class Show {
    int duration;
    String name;

    // PRE: Valid duration and show name.
    // POST: Creates a show object.
    Show(int duration, String name) {
        this.duration = duration;
        this.name = name;
    }
}

class MyLinkedList<T> {
    class Node {
        T data;
        Node next;

        Node(T data) {
            this.data = data;
            next = null;
        }
    }

    Node head;

    // PRE: List is created.
    // POST: List starts empty.
    MyLinkedList() {
        head = null;
    }

    // PRE: Data is valid.
    // POST: Data is added to the list.
    void add(T data) {
        Node newNode = new Node(data);

        if (head == null) {
            head = newNode;
            return;
        }

        Node current = head;

        while (current.next != null) {
            current = current.next;
        }

        current.next = newNode;
    }
}

class MyHashMap {
    private static final int TABLE_SIZE = 101;
    private MyLinkedList<Show>[] table;

    // PRE: Map is created.
    // POST: All buckets are initialized.
    @SuppressWarnings("unchecked")
    MyHashMap() {
        table = new MyLinkedList[TABLE_SIZE];

        for (int i = 0; i < TABLE_SIZE; i++) {
            table[i] = new MyLinkedList<>();
        }
    }

    // PRE: Duration is an integer.
    // POST: Returns the bucket number.
    private int hashFunction(int duration) {
        return duration % TABLE_SIZE;
    }

    // PRE: Duration is nonnegative and name is not empty.
    // POST: Adds the show unless it already exists for that duration.
    boolean addShow(int duration, String name) {
        int index = hashFunction(duration);
        MyLinkedList<Show>.Node current = table[index].head;

        while (current != null) {
            if (current.data.duration == duration &&
                current.data.name.equalsIgnoreCase(name)) {
                return false;
            }

            current = current.next;
        }

        table[index].add(new Show(duration, name));
        return true;
    }

    // PRE: Duration is nonnegative.
    // POST: Prints shows with that duration and returns true if found.
    boolean searchDuration(int duration, PrintWriter out) {
        int index = hashFunction(duration);
        MyLinkedList<Show>.Node current = table[index].head;
        boolean found = false;

        while (current != null) {
            if (current.data.duration == duration) {
                out.println(current.data.name);
                found = true;
            }

            current = current.next;
        }

        return found;
    }

    // PRE: Name is the show to delete.
    // POST: Deletes the show if found.
    boolean deleteShow(String name) {
        for (int i = 0; i < TABLE_SIZE; i++) {
            MyLinkedList<Show>.Node current = table[i].head;
            MyLinkedList<Show>.Node previous = null;

            while (current != null) {
                if (current.data.name.equalsIgnoreCase(name)) {
                    if (previous == null) {
                        table[i].head = current.next;
                    } else {
                        previous.next = current.next;
                    }

                    return true;
                }

                previous = current;
                current = current.next;
            }
        }

        return false;
    }

    // PRE: Map is initialized.
    // POST: Prints all unique durations.
    void printKeys(PrintWriter out) {
        ArrayList<Integer> keys = new ArrayList<>();

        for (int i = 0; i < TABLE_SIZE; i++) {
            MyLinkedList<Show>.Node current = table[i].head;

            while (current != null) {
                int duration = current.data.duration;

                if (!keys.contains(duration)) {
                    keys.add(duration);
                }

                current = current.next;
            }
        }

        Collections.sort(keys);

        for (int key : keys) {
            out.println(key);
        }
    }

    // PRE: Map is initialized.
    // POST: Prints all shows and durations.
    void printMap(PrintWriter out) {
        for (int i = 0; i < TABLE_SIZE; i++) {
            MyLinkedList<Show>.Node current = table[i].head;

            while (current != null) {
                out.println(current.data.duration + " : " +
                            current.data.name);

                current = current.next;
            }
        }
    }
}

public class Main {

    private static Scanner keyboard = new Scanner(System.in);

    // PRE: A CSV line is provided.
    // POST: Returns the fields from the line.
    private static ArrayList<String> splitCSV(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (inQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(ch);
            }
        }

        fields.add(field.toString());
        return fields;
    }

    // PRE: CSV file exists.
    // POST: Loads shows into the map.
    private static int loadShows(String filename, MyHashMap shows) {
        int count = 0;

        try (BufferedReader input =
                new BufferedReader(new FileReader(filename))) {

            String line;

            while ((line = input.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                ArrayList<String> fields = splitCSV(line);

                if (fields.size() < 3) {
                    continue;
                }

                try {
                    int duration = Integer.parseInt(fields.get(2).trim());
                    String name = fields.get(1).trim();

                    if (duration >= 0 && !name.isEmpty()) {
                        if (shows.addShow(duration, name)) {
                            count++;
                        }
                    }

                } catch (NumberFormatException e) {
                    // Skip invalid rows.
                }
            }

        } catch (IOException e) {
            System.out.println("Could not open " + filename);
        }

        return count;
    }

    // PRE: Report file is open.
    // POST: Prints the message to the screen and report.
    private static void message(PrintWriter report, String text) {
        System.out.println(text);
        report.println(text);
        report.flush();
    }

    // PRE: Map and report are ready.
    // POST: Returns a valid duration.
    private static int readDuration() {
        while (true) {
            System.out.print("Enter the duration: ");
            String value = keyboard.nextLine().trim();

            try {
                int duration = Integer.parseInt(value);

                if (duration >= 0) {
                    return duration;
                }

                System.out.println("Invalid duration. Cannot be negative.");

            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
            }
        }
    }

    // PRE: Map and report are ready.
    // POST: Searches for shows with the entered duration.
    private static void searchShows(MyHashMap shows,
                                    PrintWriter report) {
        int duration = readDuration();

        StringWriter text = new StringWriter();
        PrintWriter results = new PrintWriter(text);

        if (shows.searchDuration(duration, results)) {
            report.println("Shows with duration " + duration + ":");
            report.print(text.toString());
            report.flush();

            System.out.println("Shows with duration " + duration +
                               " were written to the report file.");
        } else {
            message(report, "This duration " + duration +
                            " is not in the map.");
        }
    }

    // PRE: Map and report are ready.
    // POST: Adds a show if it is not already in the map.
    private static void addShow(MyHashMap shows,
                                PrintWriter report) {
        int duration = readDuration();

        System.out.print("Enter the name of the show: ");
        String name = keyboard.nextLine().trim();

        if (name.isEmpty()) {
            message(report, "A show name cannot be empty.");
            return;
        }

        if (shows.addShow(duration, name)) {
            message(report, "This new show was added to the map: " +
                    name + " with the duration of " + duration + " years.");
        } else {
            message(report, "The show " + name +
                    " already exists for the duration: " + duration);
        }
    }

    // PRE: Map and report are ready.
    // POST: Deletes a show if it exists.
    private static void removeShow(MyHashMap shows,
                                   PrintWriter report) {
        System.out.print("Enter the show name: ");
        String name = keyboard.nextLine().trim();

        if (shows.deleteShow(name)) {
            message(report, "Deleted item " + name + " from the map.");
        } else {
            message(report, "Unable to delete " + name +
                            ". Item is not in the map.");
        }
    }

    // PRE: Map and report are ready.
    // POST: Prints all keys to the report.
    private static void printKeys(MyHashMap shows,
                                  PrintWriter report) {
        report.println("\nAll keys in the map:");
        shows.printKeys(report);
        report.flush();

        System.out.println("Key listing was printed to the report file.");
    }

    // PRE: Map and report are ready.
    // POST: Prints all shows to the report.
    private static void printMap(MyHashMap shows,
                                 PrintWriter report) {
        report.println("\nAll shows in the map:");
        shows.printMap(report);
        report.flush();

        System.out.println("Map listing was printed to the report file.");
    }

    // PRE: Map and report are ready.
    // POST: Runs the menu until Q is entered.
    private static void runMenu(MyHashMap shows,
                                PrintWriter report) {
        String choice;

        do {
            System.out.println("\n------ SHOW MAP MENU ------");
            System.out.println("S - Search by duration");
            System.out.println("A - Add a show");
            System.out.println("D - Delete a show");
            System.out.println("K - Print all keys");
            System.out.println("P - Print the entire map");
            System.out.println("Q - Quit");
            System.out.print("Enter your choice: ");

            choice = keyboard.nextLine().trim().toUpperCase();

            switch (choice) {
                case "S":
                    searchShows(shows, report);
                    break;

                case "A":
                    addShow(shows, report);
                    break;

                case "D":
                    removeShow(shows, report);
                    break;

                case "K":
                    printKeys(shows, report);
                    break;

                case "P":
                    printMap(shows, report);
                    break;

                case "Q":
                    System.out.println("Program ended.");
                    report.println("Program ended.");
                    break;

                default:
                    System.out.println("Invalid menu choice. Try again.");
            }

        } while (!choice.equals("Q"));
    }

    // PRE: Program starts in the folder containing tsv.csv.
    // POST: Loads the data, runs the menu, and closes the report.
    public static void main(String[] args) {
        MyHashMap shows = new MyHashMap();

        int total = loadShows("tsv.csv", shows);
        System.out.println(total + " shows loaded.");

        try (PrintWriter report =
                new PrintWriter(new FileWriter("report.txt"))) {

            report.println("CS303 Program 8 - Show Report");
            report.println(total + " shows loaded.");

            runMenu(shows, report);

        } catch (IOException e) {
            System.out.println("Could not create report.txt");
        }
    }
}