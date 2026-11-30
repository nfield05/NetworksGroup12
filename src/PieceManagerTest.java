import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class PieceManagerTest {

    public static void main(String[] args) throws Exception {
        Path testDirectory = Files.createTempDirectory("piece-test");

        Path seedDirectory = testDirectory.resolve("peer_1001");
        Path receiverDirectory = testDirectory.resolve("peer_1002");

        byte[] original = new byte[4500];

        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 251);
        }

        Files.createDirectories(seedDirectory);
        Files.write(seedDirectory.resolve("test.dat"), original);

        PieceManager seed = new PieceManager(
                seedDirectory, "test.dat", 4500, 1000);

        PieceManager receiver = new PieceManager(
                receiverDirectory, "test.dat", 4500, 1000);

        seed.validateSeedFile();
        receiver.initializeEmptyFile();

        check(seed.getNumberOfPieces() == 5, "Piece count");
        check(seed.getPieceLength(0) == 1000, "First piece length");
        check(seed.getPieceLength(4) == 500, "Final piece length");

        check(Arrays.equals(
                seed.readPiece(0),
                Arrays.copyOfRange(original, 0, 1000)),
                "Reading first piece");

        check(Arrays.equals(
                seed.readPiece(4),
                Arrays.copyOfRange(original, 4000, 4500)),
                "Reading final piece");

        int[] order = {4, 2, 0, 3, 1};

        for (int index : order) {
            receiver.savePiece(index, seed.readPiece(index));
        }

        byte[] downloaded = Files.readAllBytes(
                receiverDirectory.resolve("test.dat"));

        check(Arrays.equals(original, downloaded),
                "Reconstructed file matches original");

        check(downloaded.length == 4500, "Final file size");

        receiver.validateSeedFile();

        Files.delete(receiverDirectory.resolve("test.dat"));
        Files.delete(seedDirectory.resolve("test.dat"));
        Files.delete(receiverDirectory);
        Files.delete(seedDirectory);
        Files.delete(testDirectory);

        System.out.println("All PieceManager tests passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }

        System.out.println("PASS: " + description);
    }
}