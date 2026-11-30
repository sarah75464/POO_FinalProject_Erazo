package data;

import domain.Store;
import java.io.*;

/**
 * Handles binary serialization and deserialization for saving/loading Store state.
 */
public class DataManager {

    public static void saveStore(Store store, String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(store);
        }
    }

    public static Store loadStore(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Store) ois.readObject();
        }
    }
}