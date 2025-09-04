import java.io.*;
import java.net.*;
import java.util.Random;

public class Client {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;

    private static int offset;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            offset = Integer.parseInt(args[0]);
        }

        Random random = new Random();
        offset = random.nextInt(-20, 20 );

        Socket socket = new Socket(HOST, PORT);
        System.out.println("Conectado ao servidor. Offset inicial = " + offset);

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        while (true) {
            String msg = in.readLine();
            if (msg == null) break;

            if (msg.equals("TIME_REQUEST")) {
                out.println(offset);
                System.out.println("Enviei meu offset: " + offset);
            } else {
                int ajuste = Integer.parseInt(msg);
                offset += ajuste;
                System.out.println("Recebi ajuste de " + ajuste + " -> novo offset: " + offset);
            }
        }

        socket.close();
    }
}
