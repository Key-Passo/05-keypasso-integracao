package config;

import java.net.Socket;
import java.io.IOException;
import java.net.InetSocketAddress;

public class VerificadorMySQL {

    public static boolean verificarServidor(String endereco, int porta) {

        try (Socket socket = new Socket()) {

            socket.connect(new InetSocketAddress(endereco, porta), 3000);

            return true;

        } catch (IOException e) {

            return false;

        }
    }
}