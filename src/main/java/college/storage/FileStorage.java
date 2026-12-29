package college.storage;

import college.model.College;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Saves the college to a file with Java serialization. */
public class FileStorage implements Storage {
    private final Path file;

    public FileStorage(String fileName) {
        this.file = Path.of(fileName);
    }

    /** A file that cannot be read is renamed, so the next save does not overwrite it. */
    @Override
    public College load() throws IOException {
        if (!Files.exists(file)) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (College) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            Path backup = Path.of(file + ".unreadable");
            Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
            throw new IOException("The saved data could not be read. It was kept as " + backup.getFileName(), e);
        }
    }

    @Override
    public void save(College college) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(college);
        }
    }
}
