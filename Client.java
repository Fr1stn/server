package ru.demo.socket.inc;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 8080);
             InputStream inputStream = socket.getInputStream();
             OutputStream outputStream = socket.getOutputStream();
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Подключено к серверу.");
            System.out.println("Вводите числа от 0 до 255 (каждое с новой строки).");
            System.out.println("Чтобы завершить работу, введите любое не-число (например, 'q').");

            while (scanner.hasNextInt()) {
                int value = scanner.nextInt();

                // Проверяем диапазон: один байт может хранить значение от 0 до 255
                if (value < 0 || value > 255) {
                    System.out.println("Число должно быть от 0 до 255, попробуйте снова.");
                    continue;
                }

                outputStream.write(value);
                outputStream.flush();
                System.out.println("отправлено серверу: " + value);

                // Ждём ответ сервера - этот байт уже увеличен на 1
                int response = inputStream.read();
                if (response == -1) {
                    System.out.println("Сервер закрыл соединение.");
                    break;
                }
                System.out.println("получено от сервера: " + response);
            }

            System.out.println("Клиент завершает работу.");
            // Когда try-with-resources закроет socket, сервер увидит -1 при
            // следующем read() и корректно завершит свой цикл
        }
    }
}
