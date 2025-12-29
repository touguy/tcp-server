package manual.tcp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer extends Thread {

    BufferedReader br;
    BufferedWriter bw;
    InputStream is;
    OutputStream os;
    int port;
    int headerLength = 4;

    public TCPServer(int port, int headerLength) {
        this.port = port;
        this.headerLength = headerLength;
    }

    @Override
    public void run() {
        ServerSocket serverSocket = null;
        try {
            System.out.println("Start TCP Server");
            serverSocket = new ServerSocket(port);
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Accept from client:" + port);

                is = socket.getInputStream();
                os = socket.getOutputStream();
                br = new BufferedReader(new InputStreamReader(is));
                bw = new BufferedWriter(new OutputStreamWriter(os));

                System.out.println("read...");

                char[] headerbuf = new char[headerLength];
                br.read(headerbuf, 0, headerLength);
                System.out.println("recv length: " + new String(headerbuf));

                int bodybufLength = Integer.parseInt(new String(headerbuf));
                char[] bodybuf = new char[bodybufLength];
                br.read(bodybuf, 0, bodybufLength);
                System.out.println("recv data: " + new String(bodybuf));

                System.out.println("write...");
                String retMessage = "00261000KIMCHEOLSU20160720SP01";
                System.out.println("send message: " + retMessage);
                bw.write(retMessage);
                System.out.println("write done");

                bw.flush();
                br.close();
                bw.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (serverSocket != null) {
                    serverSocket.close();
                }
            } catch (Throwable t) {
            }
        }
    }

    public static void main(String[] args) {
        TCPServer server = new TCPServer(38000, 4);
        server.start();

        try {
            Thread.sleep(600000);
        } catch (InterruptedException e) {
        }
    }
}