package com.habibi.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ConsumerService {

    @Autowired
    private JavaMailSender mailSender;

    // Mengambil alamat email pengirim dari application.properties
    @Value("${spring.mail.username}")
    private String pengirim;

    // 1. Method untuk mendengarkan pesan masuk dari RabbitMQ
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void terimaPesan(String pesan) {
        System.out.println("=========================================");
        System.out.println("Pesan masuk dari antrean RabbitMQ:\n" + pesan);

        String emailTujuan = "ariskihabibi04@gmail.com"; // Fallback default
        String subjek = "Notifikasi Pesanan Baru (RabbitMQ)";
        String isiEmail = "Halo,\n\n" + pesan;

        // Periksa apakah pesan membawa metadata email pelanggan terdaftar
        if (pesan != null && pesan.startsWith("EMAIL_TUJUAN:")) {
            String[] parts = pesan.split("\n---RINCIAN---\n", 2);
            String header = parts[0];

            if (parts.length > 1) {
                isiEmail = "Halo,\n\n" + parts[1];
            }

            for (String line : header.split("\n")) {
                line = line.trim();
                if (line.startsWith("EMAIL_TUJUAN:")) {
                    String extractedEmail = line.substring("EMAIL_TUJUAN:".length()).trim();
                    if (!extractedEmail.isEmpty()) {
                        emailTujuan = extractedEmail;
                    }
                } else if (line.startsWith("SUBJEK_PESAN:")) {
                    String extractedSubject = line.substring("SUBJEK_PESAN:".length()).trim();
                    if (!extractedSubject.isEmpty()) {
                        subjek = extractedSubject;
                    }
                }
            }
            System.out.println("--> Mengirim email langsung ke email pelanggan terdaftar: " + emailTujuan);
        } else {
            System.out.println("--> Pesan umum tanpa email pelanggan, mengirim ke email default: " + emailTujuan);
        }

        kirimEmail(emailTujuan, subjek, isiEmail);
        System.out.println("=========================================");
    }

    // 2. Method tambahan khusus untuk mengirim email
    public void kirimEmail(String tujuan, String subjek, String isiPesan) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(pengirim);
            message.setTo(tujuan);
            message.setSubject(subjek);
            message.setText(isiPesan);

            mailSender.send(message);
            System.out.println("Email berhasil dikirim ke: " + tujuan);
        } catch (Exception e) {
            System.err.println("Gagal mengirim email ke " + tujuan + ": " + e.getMessage());
        }
    }
}
