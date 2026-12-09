import models.Contact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    // konstanter
    static final String NAME_REGEX = "[\\p{L}]+([ '-][\\p{L}]+)*";
    static final String PHONE_REGEX = "\\d+";
    static final String MAIL_REGEX = "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}";

    final String FILE_NAME = "kontakter.txt";
    final String SEPARATOR = ";";
    final ArrayList<Contact> contacts = new ArrayList<>();
    final Scanner scanner = new Scanner(System.in);

    void main() {

        loadContacts();

        boolean running = true;
        while (running) {
            clearScreen();
            showMenu();
            int choice = readInt("Ditt val: ");
            // lista med de olika valen
            switch (choice) {
                case 1 -> addContact();
                case 2 -> showAllContacts();
                case 3 -> showContact();
                case 4 -> editContact();
                case 5 -> deleteContact();
                case 0 -> {
                    IO.println("Hej då!");
                    running = false;
                }
                default -> IO.println("Okänt menyval, välj ett nummer mellan 0 och 5.");
            }

            if (running) {
                IO.print("\nTryck Enter för att fortsätta...");
                scanner.nextLine();
            }
        }
    }
    // rensar skärmen varje gång man gör ett val
    void clearScreen() {
        IO.print("\033[H\033[2J");
    }

    void showMenu() {
        IO.println("""
                === KONTAKTBOK ===
                1. Lägg till kontakt
                2. Visa alla kontakter
                3. Visa en kontakt
                4. Redigera kontakt
                5. Ta bort kontakt
                0. Avsluta
                """);
    }
    // funktion för att lägga till kontakt
    void addContact() {
        String name = readName("Namn: ");
        String email = readMail("E-post: ");
        String phone = readPhone("Telefon: ");

        contacts.add(new Contact(name, email, phone));
        saveContacts();
        IO.println("Kontakten har lagts till.");
    }

    // funktion för att visa hela kontaktlistan
    void showAllContacts() {
        if (contacts.isEmpty()) {
            IO.println("Kontaktlistan är tom.");
            return;
        }

        IO.println("--- Alla kontakter ---");
        for (int i = 0; i < contacts.size(); i++) {
            IO.println((i + 1) + ". " + contacts.get(i).getName());
        }
    }
    // funktion för att visa specifik kontakt
    void showContact() {
        Contact contact = selectContact();
        if (contact == null) return;

        IO.println("""
                --- Kontakt ---
                Namn:    %s
                E-post:  %s
                Telefon: %s""".formatted(contact.getName(), contact.getEmail(), contact.getPhone()));
    }

    // funktion för att redigera specifik kontakt
    void editContact() {
        Contact contact = selectContact();
        if (contact == null) return;

        IO.println("Lämna fältet tomt för att behålla nuvarande värde.");

        contact.setName(readName("Nytt namn", contact.getName()));
        contact.setEmail(readMail("Ny e-post", contact.getEmail()));
        contact.setPhone(readPhone("Nytt telefonnummer", contact.getPhone()));

        saveContacts();
        IO.println("Kontakten har uppdaterats.");
    }
    // funktion för att radera specifik kontakt
    void deleteContact() {
        Contact contact = selectContact();
        if (contact == null) return;

        contacts.remove(contact);
        saveContacts();
        IO.println("Kontakten " + contact.getName() + " har tagits bort.");
    }

}
