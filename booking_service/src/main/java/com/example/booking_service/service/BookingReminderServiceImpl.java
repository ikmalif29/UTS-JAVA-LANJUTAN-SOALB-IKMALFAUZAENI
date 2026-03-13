package com.example.booking_service.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.booking_service.dto.MessageResponse;
import com.example.booking_service.dto.ResponseLapanganDto;
import com.example.booking_service.models.Booking;
import com.example.booking_service.repositories.BookingRepository;

import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service
public class BookingReminderServiceImpl implements BookingReminderService {

    @Value("${smtp.host}")
    private String smtpHost;

    @Value("${smtp.port}")
    private String smtpPort;

    @Value("${smtp.username}")
    private String smtpUsername;

    @Value("${smtp.password}")
    private String smtpPassword;

    @Autowired
    private BookingRepository bookingRepository;

    private final WebClient webClient;

    public BookingReminderServiceImpl(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("http://localhost:8080")
                .build();
    }

    @Scheduled(fixedRate = 60000)
    public void checkUpcomingBookings() {

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        int nextHour = (now.getHour() + 1) % 24;

        System.out.println("Scheduler berjalan: " + now);

        List<Booking> bookings = bookingRepository
                .findByTanggalBookingAndJamMulaiAndReminderSent(
                        today,
                        nextHour,
                        false);

        if (bookings.isEmpty()) {
            System.out.println("Tidak ada booking yang perlu direminder");
            return;
        }

        for (Booking booking : bookings) {

            try {

                String namaLapangan = getLapanganName(booking.getIdLapangan());

                sendReminderEmail(booking, namaLapangan);

                booking.setReminderSent(true);
                bookingRepository.save(booking);

                System.out.println("Reminder berhasil dikirim ke: " + booking.getEmailBooking());

            } catch (Exception e) {
                System.out.println("Gagal mengirim reminder ke: " + booking.getEmailBooking());
                e.printStackTrace();
            }
        }
    }

    private String getLapanganName(Long idLapangan) {

        MessageResponse<ResponseLapanganDto> response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/lapangan/get-lapangan-by-id")
                        .queryParam("idLapangan", idLapangan)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<MessageResponse<ResponseLapanganDto>>() {
                })
                .block();

        if (response != null && response.getData() != null) {
            return response.getData().getNamaLapangan();
        }

        return "Lapangan";
    }

    private void sendReminderEmail(Booking booking, String namaLapangan) {

        try {

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);

            Session session = Session.getInstance(props,
                    new jakarta.mail.Authenticator() {
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(
                                    smtpUsername,
                                    smtpPassword);
                        }
                    });

            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(smtpUsername));

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(booking.getEmailBooking()));

            message.setSubject("Reminder Booking Lapangan");

            String html = """
                    <html>
                    <body>

                    <h2 style="color:#e67e22;">Reminder Jadwal Bermain</h2>

                    <p>Halo, jadwal bermain Anda akan dimulai dalam 1 jam.</p>

                    <table style="border-collapse:collapse;width:100%%;font-family:Arial;">
                    <thead>
                    <tr style="background-color:#2c3e50;color:white;">
                        <th style="padding:10px;border:1px solid #ddd;">Lapangan</th>
                        <th style="padding:10px;border:1px solid #ddd;">Tanggal</th>
                        <th style="padding:10px;border:1px solid #ddd;">Jam</th>
                    </tr>
                    </thead>

                    <tbody>
                    <tr>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                        <td style="padding:8px;border:1px solid #ddd;">%s</td>
                        <td style="padding:8px;border:1px solid #ddd;">%s:00</td>
                    </tr>
                    </tbody>

                    </table>

                    <br>
                    <p style="color:gray;font-size:12px">
                    Silakan datang tepat waktu.
                    </p>

                    </body>
                    </html>
                    """.formatted(
                    namaLapangan,
                    booking.getTanggalBooking(),
                    booking.getJamMulai());

            message.setContent(html, "text/html; charset=utf-8");

            Transport.send(message);

            System.out.println("Reminder email berhasil dikirim!");

        } catch (Exception e) {
            System.out.println("Gagal mengirim reminder email");
            e.printStackTrace();
        }
    }
}