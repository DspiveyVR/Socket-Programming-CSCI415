package socketprogramming;

import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class WebServer {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(8080)) {
            System.out.println("Web server is running on port 8080...");
            while (true) {
                // wait for a connection
                Socket client = server.accept();
                Scanner infrom = new Scanner(client.getInputStream());
                DataOutputStream outTo = new DataOutputStream(client.getOutputStream());

                // get the request line of the HTTP request message
                String requestLine = infrom.nextLine();
                String[] tokens = requestLine.split("\s");
                String statusLine = "";
                String headlines = "";
                String response = "";
                if (!tokens[0].equals("GET")) {
                    statusLine = "HTTP/1.0 405 Method Not Allowed\r\n";
                    headlines = "Content-Length: 0\r\n\r\n";
                    response = statusLine + headlines;
                    continue;
                }
                if (!tokens[2].equals("HTTP/1.0")) {
                    statusLine = "HTTP/1.0 400 Bad Request\r\n";
                    headlines = "Content-Length: 0\r\n\r\n";
                    response = statusLine + headlines;
                    continue;
                }
                try {
                    String requestPath = tokens[1];
                    Path path = Paths.get("../files" + requestPath);
                    String extension = requestPath.split("\\.")[1];
                    switch (extension) {
                        case "txt": {
                            String content = Files.readString(path, StandardCharsets.UTF_8);
                            statusLine = "HTTP/1.0 200 OK\r\n";
                            headlines = String.format("Content-Type: text/plain\r\nContent-Length: %d\r\n\r\n",
                                    content.length());
                            response = statusLine + headlines + content;
                        }
                            break;
                        case "html": {
                            String content = Files.readString(path, StandardCharsets.UTF_8);
                            statusLine = "HTTP/1.0 200 OK\r\n";
                            headlines = String.format("Content-Type: text/html\r\nContent-Length: %d\r\n\r\n",
                                    content.length());
                            response = statusLine + headlines + content;
                        }
                            break;
                        case "png": {
                            byte[] content = Files.readAllBytes(path);
                            statusLine = "HTTP/1.0 200 OK\r\n";
                            headlines = String.format("Content-Type: image/png\r\nContent-Length: %d\r\n\r\n",
                                    content.length);
                            response = statusLine + headlines;

                            // construct the response message
                            // send the response message
                            outTo.writeBytes(response);
                            outTo.write(content);
                            outTo.flush();
                            // close everything
                            infrom.close();
                            outTo.close();
                            client.close();

                            continue;
                        }
                        default:
                            statusLine = "HTTP/1.0 400 Bad Request\r\n";
                            headlines = "Content-Length: 0\r\n\r\n";
                            response = statusLine + headlines;
                            break;
                    }
                } catch (NoSuchFileException e) {
                    System.err.println(e);
                    statusLine = "HTTP/1.0 404 Not Found\r\n";
                    headlines = "Content-Length: 0\r\n\r\n";
                    response = statusLine + headlines;
                } catch (Exception e) {
                    statusLine = "HTTP/1.0 400 Bad Request\r\n";
                    headlines = "Content-Length: 0\r\n\r\n";
                    response = statusLine + headlines;
                }

                // construct the response message
                // send the response message
                outTo.writeBytes(response);
                outTo.flush();
                // close everything
                infrom.close();
                outTo.close();
                client.close();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
