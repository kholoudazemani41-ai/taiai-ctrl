package com.whatsappclone.client;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.function.Consumer;

public class GestionnaireAppelUDP {
    private DatagramSocket socketUDP;
    private String remoteAddress;
    private int remotePort;
    private boolean isRunning = false;

    // Audio format PCM 16000Hz, 16-bit, mono
    private final AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);

    public GestionnaireAppelUDP() {
        try {
            this.socketUDP = new DatagramSocket();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getLocalPort() {
        return socketUDP != null ? socketUDP.getLocalPort() : -1;
    }

    public void demarrerAppel(String address, int port, Consumer<byte[]> onVideoReceived) {
        this.remoteAddress = address;
        this.remotePort = port;
        this.isRunning = true;

        // Thread pour l'envoi Audio
        new Thread(this::capturerEtEnvoyerAudio).start();
        // Thread pour l'envoi Vidéo
        new Thread(this::capturerEtEnvoyerVideo).start();
        // Thread pour la réception
        new Thread(() -> recevoirDonnees(onVideoReceived)).start();
    }

    private void capturerEtEnvoyerAudio() {
        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);
            line.open(format);
            line.start();

            byte[] buffer = new byte[1024];
            while (isRunning) {
                int count = line.read(buffer, 0, buffer.length);
                if (count > 0) {
                    envoyerPaquet(buffer, count);
                }
            }
            line.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void capturerEtEnvoyerVideo() {
        VideoCapture capture = new VideoCapture(0);
        Mat frame = new Mat();
        MatOfByte mem = new MatOfByte();
        while (isRunning && capture.isOpened()) {
            if (capture.read(frame)) {
                Imgcodecs.imencode(".jpg", frame, mem);
                byte[] data = mem.toArray();
                if (data.length < 60000) {
                    envoyerPaquet(data, data.length);
                }
            }
            try { Thread.sleep(40); } catch (InterruptedException e) {}
        }
        capture.release();
    }

    private void recevoirDonnees(Consumer<byte[]> onVideoReceived) {
        byte[] buffer = new byte[65535];
        try {
            SourceDataLine speakers = AudioSystem.getSourceDataLine(format);
            speakers.open(format);
            speakers.start();

            while (isRunning) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socketUDP.receive(packet);
                
                if (packet.getLength() > 2048) {
                    byte[] data = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), 0, data, 0, packet.getLength());
                    onVideoReceived.accept(data);
                } else {
                    speakers.write(packet.getData(), 0, packet.getLength());
                }
            }
            speakers.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void envoyerPaquet(byte[] data, int length) {
        try {
            InetAddress address = InetAddress.getByName(remoteAddress);
            DatagramPacket packet = new DatagramPacket(data, length, address, remotePort);
            if (socketUDP != null && !socketUDP.isClosed()) {
                socketUDP.send(packet);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void arreterAppel() {
        isRunning = false;
        if (socketUDP != null && !socketUDP.isClosed()) {
            socketUDP.close();
        }
    }
}
