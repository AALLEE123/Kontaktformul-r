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
}
