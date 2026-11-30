import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PeerLogger {

    private final String logFileName;
    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public PeerLogger(int peerId) {
        this.logFileName = "log_peer_" + peerId + ".log";
    }

    public synchronized void log(String message) {
        String timestamp = LocalDateTime.now().format(formatter);

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(logFileName, true))) {

            writer.println(timestamp + ": " + message);

        } catch (IOException e) {
            System.err.println(
                "Could not write to log file: " + e.getMessage()
            );
        }
    }

    public void logConnectionMade(int localPeerId, int remotePeerId) {
        log("Peer " + localPeerId +
            " makes a connection to Peer " + remotePeerId + ".");
    }

    public void logConnectionReceived(int localPeerId, int remotePeerId) {
        log("Peer " + localPeerId +
            " is connected from Peer " + remotePeerId + ".");
    }
    public void logPreferredNeighbors(int localPeerId, String neighbors) {
    log("Peer " + localPeerId +
        " has the preferred neighbors " + neighbors + ".");
}

public void logOptimisticallyUnchokedNeighbor(int localPeerId, int remotePeerId) {
    log("Peer " + localPeerId +
        " has the optimistically unchoked neighbor " + remotePeerId + ".");
}

public void logChokedBy(int localPeerId, int remotePeerId) {
    log("Peer " + localPeerId +
        " is choked by " + remotePeerId + ".");
}

public void logUnchokedBy(int localPeerId, int remotePeerId) {
    log("Peer " + localPeerId +
        " is unchoked by " + remotePeerId + ".");
}

public void logHaveReceived(int localPeerId, int remotePeerId, int pieceIndex) {
    log("Peer " + localPeerId +
        " received the 'have' message from " + remotePeerId +
        " for the piece " + pieceIndex + ".");
}

public void logInterestedReceived(int localPeerId, int remotePeerId) {
    log("Peer " + localPeerId +
        " received the 'interested' message from " + remotePeerId + ".");
}

public void logNotInterestedReceived(int localPeerId, int remotePeerId) {
    log("Peer " + localPeerId +
        " received the 'not interested' message from " + remotePeerId + ".");
}

public void logPieceDownloaded(int localPeerId, int remotePeerId,
                               int pieceIndex, int pieceCount) {
    log("Peer " + localPeerId +
        " has downloaded the piece " + pieceIndex +
        " from " + remotePeerId +
        ". Now the number of pieces it has is " + pieceCount + ".");
}

public void logCompleteFile(int localPeerId) {
    log("Peer " + localPeerId +
        " has downloaded the complete file.");
}
}