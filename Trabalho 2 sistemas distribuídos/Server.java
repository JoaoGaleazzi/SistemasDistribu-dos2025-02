import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final int PORT = 5000;
    private static final List<Socket> clientes = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(PORT);

        Thread acceptThread = new Thread(() -> {
            try {
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    clientes.add(clientSocket);
                    System.out.println("Cliente conectado");
                }
            } catch (IOException e) {
                System.out.println("Thread de aceitação finalizada.");
            }
        });
        acceptThread.start();

        Thread syncThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(10000);
                    sincronizarRelogios();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        syncThread.start();
    }

    private static void sincronizarRelogios() {
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente conectado para sincronizar.");
            return;
        }

        try {
            List<Integer> diffs = new ArrayList<>();
            diffs.add(0);

            synchronized (clientes) {
                for (Socket client : clientes) {
                    try {
                        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                        out.println("TIME_REQUEST");
                    } catch (IOException e) {
                        System.out.println("Erro ao solicitar hora de um cliente.");
                    }
                }

                for (Socket client : clientes) {
                    try {
                        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                        String resposta = in.readLine();
                        if (resposta != null) {
                            int diff = Integer.parseInt(resposta);
                            diffs.add(diff);
                        }
                    } catch (IOException e) {
                        System.out.println("Erro ao receber resposta de um cliente.");
                    }
                }

                int soma = 0;
                for (int d : diffs) 
                    soma += d;
                int media = soma / diffs.size();
                System.out.println("Nova média calculada: " + media);

                int i = 1;
                for (Socket client : clientes) {
                    try {
                        int diff = diffs.get(i++);
                        int ajuste = media - diff;
                        int novoOffset = diff + ajuste;
                        
                        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                        out.println(ajuste);

                        System.out.println("Enviado ajuste = " + ajuste + " | offset antigo = " + diff + " | novo offset = " + novoOffset);
                    } catch (IOException e) {
                        System.out.println("Erro ao enviar ajuste para cliente.");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
