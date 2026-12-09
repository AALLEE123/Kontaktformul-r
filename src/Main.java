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

    // validering

    String readLine(String prompt) {
        IO.print(prompt);
        return scanner.nextLine().trim();
    }

    int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                IO.println("Ogiltig inmatning, skriv en siffra.");
            }
        }
    }

    String readValidated(String prompt, String regex, String errorMessage) {
        return readValidated(prompt, regex, errorMessage, null);
    }

    // om current inte är null: tom inmatning behåller nuvarande värde
    String readValidated(String prompt, String regex, String errorMessage, String current) {
        while (true) {
            String input = readLine(prompt);
            if (current != null && input.isBlank()) {
                return current;
            }
            if (input.matches(regex)) {
                return input;
            }
            IO.println(errorMessage);
        }
    }

    // måste innehålla bokstäver och inga specialtecken
    String readName(String prompt) {
        return readValidated(prompt, NAME_REGEX, "Vänligen fyll i ett giltigt namn");
    }

    String readName(String prompt, String current) {
        return readValidated(prompt + " (" + current + "): ", NAME_REGEX,
                "Vänligen fyll i ett giltigt namn", current);
    }

    // måste innehålla siffror
    String readPhone(String prompt) {
        return readValidated(prompt, PHONE_REGEX, "Vänligen fyll i ett giltigt nummer");
    }

    String readPhone(String prompt, String current) {
        return readValidated(prompt + " (" + current + "): ", PHONE_REGEX,
                "Vänligen fyll i ett giltigt nummer", current);
    }

    // måste innehålla strukturen username@domain.topdomain
    String readMail(String prompt) {
        return readValidated(prompt, MAIL_REGEX, "Vänligen fyll i en giltig E-post adress");
    }

    String readMail(String prompt, String current) {
        return readValidated(prompt + " (" + current + "): ", MAIL_REGEX,
                "Vänligen fyll i en giltig E-post adress", current);
    }

    // returnerar den valda kontakten eller null om ingen är vald
    Contact selectContact() {
        if (contacts.isEmpty()) {
            IO.println("Kontaktlistan är tom.");
            return null;
        }

        showAllContacts();
        int number = readInt("Ange kontaktens nummer: ");

        if (number < 1 || number > contacts.size()) {
            IO.println("Det finns ingen kontakt med nummer " + number + ".");
            return null;
        }
        return contacts.get(number - 1);
    }

    // läser in kontakter från filen. Finns ingen fil ännu startar vi med en tom lista.
    void loadContacts() {
        Path path = Path.of(FILE_NAME);
        if (!Files.exists(path)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                if (line.isBlank()) continue;

                String[] parts = line.split(SEPARATOR);
                if (parts.length != 3) {
                    continue; // hoppa över rader som inte har rätt format
                }
                contacts.add(new Contact(parts[0], parts[1], parts[2]));
            }
        } catch (IOException e) {
            IO.println("Kunde inte läsa filen " + FILE_NAME + ": " + e.getMessage());
        }
    }
    // skriver alla kontakter till filen: namn;e-post;telefon
    void saveContacts() {
        List<String> lines = new ArrayList<>();
        for (Contact contact : contacts) {
            lines.add(contact.getName() + SEPARATOR + contact.getEmail() + SEPARATOR + contact.getPhone());
        }

        try {
            Files.write(Path.of(FILE_NAME), lines);
        } catch (IOException e) {
            IO.println("Kunde inte spara till filen " + FILE_NAME + ": " + e.getMessage());
        }
    }
}


