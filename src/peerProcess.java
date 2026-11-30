import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Starts one peer using the ID passed on the command line
public class peerProcess {
    private static final int COMPLETION_CHECK_INTERVAL = 100;
    private static final int SHUTDOWN_TIMEOUT = 5000;

    public static void main(String[] args)
            throws IOException, InterruptedException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: peerProcess <peerID>");
        }

        int localPeerId = Integer.parseInt(args[0]);
        CommonConfig config = ConfigReader.readCommonConfig("Common.cfg");
        List<PeerInfo> peers = ConfigReader.readPeerInfo("PeerInfo.cfg");
        PeerInfo localPeer = ConfigReader.findPeer(peers, localPeerId);

        // Checks the seed file or prepares an empty file for downloading
        PieceManager pieceManager = new PieceManager(Path.of("peer_" + localPeerId), config.getFileName(),config.getFileSize(), config.getPieceSize());

        if (localPeer.hasFile()) {
            pieceManager.validateSeedFile();
        } 
        else {
            pieceManager.initializeEmptyFile();
        }

        PeerState state = new PeerState(config.getNumberOfPieces());
        state.initializeLocalBitfield(localPeer.hasFile());
        PeerLogger logger = new PeerLogger(localPeerId);
        MessageHandler handler = new MessageHandler(localPeerId, state, logger, pieceManager, config);

        // Keeps the addresses in the same order as PeerInfo.cfg
        List<ConnectionManager.PeerAddress> addresses = new ArrayList<>();
        for (PeerInfo peer : peers) {
            addresses.add(new ConnectionManager.PeerAddress(peer.getPeerId(), peer.getHostName(), peer.getPort()));
        }

        int pieceLength = Math.addExact(config.getPieceSize(), 5);
        int bitfieldLength = 1 + (int) ((config.getNumberOfPieces() + 7L) / 8);
        int maxLength = Math.max(pieceLength, bitfieldLength);
        ConnectionManager manager = new ConnectionManager(localPeerId, addresses, maxLength, handler);
        handler.setConnectionManager(manager);

        ChokeScheduler scheduler = new ChokeScheduler(localPeerId, state, logger, manager, config);

        try {
            manager.start();
            scheduler.start();
            System.out.println("Peer " + localPeerId + " is ready.");

            while (!handler.allPeersComplete(peers)) {
                Thread.sleep(COMPLETION_CHECK_INTERVAL);
            }
        } 
        finally {
            scheduler.stop();
            try {
                manager.close();
            } finally {
                if (!manager.awaitTermination(SHUTDOWN_TIMEOUT)) {
                    System.err.println("Timed out waiting for network workers.");
                }
            }
        }
    }
}