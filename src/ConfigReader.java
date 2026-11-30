import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class ConfigReader {

    public static CommonConfig readCommonConfig(String filePath)
            throws IOException {

        int numberOfPreferredNeighbors = -1;
        int unchokingInterval = -1;
        int optimisticUnchokingInterval = -1;
        String fileName = null;
        long fileSize = -1;
        int pieceSize = -1;
        Set<String> seenSettings = new HashSet<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\s+", 2);

                if (parts.length != 2) {
                    throw new IOException(
                        "Invalid line in Common.cfg: " + line
                    );
                }

                String key = parts[0];
                String value = parts[1];
                if (!seenSettings.add(key)) {
                    throw new IOException("Duplicate Common.cfg setting: " + key);
                }

                switch (key) {
                    case "NumberOfPreferredNeighbors":
                        numberOfPreferredNeighbors =
                            Integer.parseInt(value);
                        break;

                    case "UnchokingInterval":
                        unchokingInterval =
                            Integer.parseInt(value);
                        break;

                    case "OptimisticUnchokingInterval":
                        optimisticUnchokingInterval =
                            Integer.parseInt(value);
                        break;

                    case "FileName":
                        fileName = value;
                        break;

                    case "FileSize":
                        fileSize = Long.parseLong(value);
                        break;

                    case "PieceSize":
                        pieceSize = Integer.parseInt(value);
                        break;

                    default:
                        throw new IOException(
                            "Unknown Common.cfg setting: " + key
                        );
                }
            }
        }catch (NumberFormatException e) {
            throw new IOException("Invalid numeric value in Common.cfg", e);
        }

        if (numberOfPreferredNeighbors < 0 ||
            unchokingInterval <= 0 ||
            optimisticUnchokingInterval <= 0 ||
            fileName == null ||
            fileSize <= 0 ||
            pieceSize <= 0) {

            throw new IOException(
                "Common.cfg is missing one or more required settings."
            );
        }

        return new CommonConfig(
            numberOfPreferredNeighbors,
            unchokingInterval,
            optimisticUnchokingInterval,
            fileName,
            fileSize,
            pieceSize
        );
    }

    public static List<PeerInfo> readPeerInfo(String filePath)
            throws IOException {

        List<PeerInfo> peers = new ArrayList<>();
        Set<Integer> seenPeerIds = new HashSet<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\s+");

                if (parts.length != 4) {
                    throw new IOException(
                        "Invalid line in PeerInfo.cfg: " + line
                    );
                }

                int peerId = Integer.parseInt(parts[0]);
                String hostName = parts[1];
                int port = Integer.parseInt(parts[2]);

                int hasFileValue = Integer.parseInt(parts[3]);

                if (peerId <= 0) {
                    throw new IOException("Peer ID must be positive.");
                }

                if (port < 1 || port > 65535) {
                    throw new IOException("Invalid port for peer " + peerId);
                }

                if (!seenPeerIds.add(peerId)) {
                    throw new IOException("Duplicate peer ID: " + peerId);
                }


                if (hasFileValue != 0 && hasFileValue != 1) {
                    throw new IOException(
                        "Peer file flag must be 0 or 1."
                    );
                }

                peers.add(
                    new PeerInfo(
                        peerId,
                        hostName,
                        port,
                        hasFileValue == 1
                    )
                );
            }
        }catch (NumberFormatException e) {
            throw new IOException("Invalid numeric value in PeerInfo.cfg", e);
        }

        if (peers.isEmpty()) {
            throw new IOException("PeerInfo.cfg contains no peers.");
        }

        return peers;
    }

    public static PeerInfo findPeer(
            List<PeerInfo> peers,
            int peerId) {

        for (PeerInfo peer : peers) {
            if (peer.getPeerId() == peerId) {
                return peer;
            }
        }

        throw new IllegalArgumentException(
            "Peer ID not found: " + peerId
        );
    }
}