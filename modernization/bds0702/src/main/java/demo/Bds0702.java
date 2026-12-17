package demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

public class Bds0702 {
    private static final int RECORD_LENGTH = 43;
    private static final DateTimeFormatter OUTPUT_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public static void main(String[] args) throws IOException {
        String envPath = System.getenv("EMPFILE_PATH");
        if (envPath == null) {
            System.err.println("Environment variable EMPFILE_PATH not set");
            System.exit(1);
        }
        Path file = Path.of(envPath);
        byte[] allBytes = Files.readAllBytes(file);
        for (int offset = 0; offset + RECORD_LENGTH <= allBytes.length; offset += RECORD_LENGTH) {
            String record = new String(allBytes, offset, RECORD_LENGTH);
            String ssn = record.substring(0, 9);
            String surname = record.substring(9, 24);
            String forename = record.substring(24, 34);
            String yob = record.substring(34, 38);
            String mob = record.substring(38, 40);
            String dob = record.substring(40, 42);
            String dateStr = mob + "/" + dob + "/" + yob;
            System.out.println(forename + " " + surname + " - " + dateStr);
        }
    }
}
