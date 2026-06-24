import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ConcurrentHashMap;

public class BookingDashboard {
    private static final ConcurrentHashMap<String, String> seats = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ReentrantLock> seatLocks = new ConcurrentHashMap<>();
    private static final StringBuilder liveLogs = new StringBuilder();

    static {
        // Initialize 24 layout seats (Rows A to C, Seats 1 to 8)
        String[] rows = {"A", "B", "C"};
        for (String row : rows) {
            for (int i = 1; i <= 8; i++) {
                String seatId = row + i;
                seats.put(seatId, "Available");
                seatLocks.put(seatId, new ReentrantLock());
            }
        }
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(18080), 0);
        
        // Route 1: Loads and serves the separate index.html file cleanly
        server.createContext("/", exchange -> {
            String htmlContent;
            try {
                htmlContent = new String(Files.readAllBytes(Paths.get("index.html")));
            } catch (IOException e) {
                htmlContent = "<h3>Error: index.html file missing from directory structure!</h3>";
            }
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, htmlContent.getBytes().length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(htmlContent.getBytes());
            }
        });

        // Route 2: Returns seat mappings as JSON data structures
        server.createContext("/status", exchange -> {
            StringBuilder json = new StringBuilder("{");
            seats.forEach((id, status) -> json.append("\"").append(id).append("\":\"").append(status).append("\","));
            if (json.length() > 1) json.setLength(json.length() - 1); 
            json.append("}");
            
            byte[] responseBytes = json.toString().getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        // Route 3: Fires off parallel multithreaded simulation
        server.createContext("/book", exchange -> {
            liveLogs.setLength(0);
            ExecutorService executor = Executors.newFixedThreadPool(30);

            for (int i = 1; i <= 30; i++) {
                final int userId = i;
                final String targetedSeat = (userId <= 10) ? "A" + ((userId % 4) + 1) : 
                                            (userId <= 20) ? "B" + ((userId % 4) + 1) : 
                                                             "C" + ((userId % 4) + 1);

                executor.execute(() -> attemptSeatBooking(userId, targetedSeat));
            }

            executor.shutdown();
            while (!executor.isTerminated()) {}

            byte[] responseBytes = liveLogs.toString().getBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/plain");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });

        System.out.println("🎬 Backend API Platform Online! Open: http://localhost:18080");
        server.start();
    }

    private static void attemptSeatBooking(int userId, String seatId) {
        ReentrantLock lock = seatLocks.get(seatId);
        liveLogs.append("TRYING|User ").append(userId).append(" is requesting Seat ").append(seatId).append("...\n");
        
        lock.lock(); 
        try {
            Thread.sleep(150); 
            if (seats.get(seatId).equals("Available")) {
                seats.put(seatId, "Booked");
                liveLogs.append("SUCCESS|User ").append(userId).append(" successfully claimed Seat ").append(seatId).append("!\n");
            } else {
                liveLogs.append("COLLISION|User ").append(userId).append(" rejected! Seat ").append(seatId).append(" is already taken.\n");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }
}