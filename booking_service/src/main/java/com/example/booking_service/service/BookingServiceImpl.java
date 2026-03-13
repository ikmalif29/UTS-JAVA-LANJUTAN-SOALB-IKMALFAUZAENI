package com.example.booking_service.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.booking_service.dto.MessageResponse;
import com.example.booking_service.dto.RequestBookingDto;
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
public class BookingServiceImpl implements BookingService {

        @Value("${smtp.host}")
        private String smtpHost;

        @Value("${smtp.port}")
        private String smtpPort;

        @Value("${smtp.username}")
        private String smtpUsername;

        @Value("${smtp.password}")
        private String smtpPassword;

        private final WebClient webClient;

        public BookingServiceImpl(WebClient.Builder builder) {
                this.webClient = builder
                                .baseUrl("http://localhost:8080")
                                .build();
        }

        @Autowired
        private BookingRepository bookingRepository;

        @Override
        public void addBooking(RequestBookingDto requestBookingDto) throws Exception {

                MessageResponse<ResponseLapanganDto> response = webClient.get()
                                .uri(uriBuilder -> uriBuilder
                                                .path("/lapangan/get-lapangan-by-id")
                                                .queryParam("idLapangan", requestBookingDto.getIdLapangan())
                                                .build())
                                .retrieve()
                                .bodyToMono(new ParameterizedTypeReference<MessageResponse<ResponseLapanganDto>>() {
                                })
                                .block();

                if (response == null || response.getData() == null) {
                        throw new Exception("Lapangan tidak ditemukan!");
                }

                Integer jamMulai = requestBookingDto.getJamBooking();
                Integer lamaBooking = requestBookingDto.getLamaBooking();

                if (jamMulai < 0 || jamMulai > 23) {
                        throw new Exception("Jam booking tidak valid!");
                }

                if (lamaBooking <= 0) {
                        throw new Exception("Durasi booking tidak valid!");
                }

                Integer jamSelesai = jamMulai + lamaBooking;

                LocalDate tanggalBooking = LocalDate.parse(requestBookingDto.getTanggalBooking());

                if (tanggalBooking.isBefore(LocalDate.now())) {
                        throw new Exception("Tanggal booking tidak boleh di masa lalu!");
                }

                boolean isBooked = bookingRepository
                                .existsByIdLapanganAndTanggalBookingAndJamMulaiLessThanAndJamSelesaiGreaterThan(
                                                requestBookingDto.getIdLapangan(),
                                                tanggalBooking,
                                                jamSelesai,
                                                jamMulai);

                if (isBooked) {
                        throw new Exception("Lapangan sudah dibooking pada waktu tersebut!");
                }

                Booking booking = Booking.builder()
                                .emailBooking(requestBookingDto.getEmail())
                                .idLapangan(requestBookingDto.getIdLapangan())
                                .tanggalBooking(tanggalBooking)
                                .jamMulai(jamMulai)
                                .jamSelesai(jamSelesai)
                                .statusBooking("BOOKED")
                                .reminderSent(false)
                                .createdAt(LocalDateTime.now())
                                .build();

                bookingRepository.save(booking);

                String namaLapangan = response.getData().getNamaLapangan();

                sendBookingEmail(requestBookingDto, namaLapangan);
        }

        private void sendBookingEmail(RequestBookingDto requestBookingDto, String namaLapangan) {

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

                        LocalDateTime now = LocalDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                        Message message = new MimeMessage(session);

                        message.setFrom(new InternetAddress(smtpUsername));

                        message.setRecipients(
                                        Message.RecipientType.TO,
                                        InternetAddress.parse(requestBookingDto.getEmail()));

                        message.setSubject("Konfirmasi Booking Lapangan - " + now.format(formatter));

                        String html = """
                                        <html>
                                        <body>
                                        <h2 style="color:#2c3e50;">Booking Lapangan Berhasil</h2>

                                        <table style="border-collapse:collapse;width:100%%;font-family:Arial;">
                                        <thead>
                                        <tr style="background-color:#2c3e50;color:white;">
                                            <th style="padding:10px;border:1px solid #ddd;">Lapangan</th>
                                            <th style="padding:10px;border:1px solid #ddd;">Tanggal</th>
                                            <th style="padding:10px;border:1px solid #ddd;">Jam</th>
                                            <th style="padding:10px;border:1px solid #ddd;">Durasi</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        <tr>
                                            <td style="padding:8px;border:1px solid #ddd;">%s</td>
                                            <td style="padding:8px;border:1px solid #ddd;">%s</td>
                                            <td style="padding:8px;border:1px solid #ddd;">%s:00</td>
                                            <td style="padding:8px;border:1px solid #ddd;">%s Jam</td>
                                        </tr>
                                        </tbody>
                                        </table>

                                        <br>
                                        <p style="font-size:12px;color:gray;">
                                        Terima kasih telah melakukan booking lapangan.
                                        </p>

                                        </body>
                                        </html>
                                        """.formatted(
                                        namaLapangan,
                                        requestBookingDto.getTanggalBooking(),
                                        requestBookingDto.getJamBooking(),
                                        requestBookingDto.getLamaBooking());

                        message.setContent(html, "text/html; charset=utf-8");

                        Transport.send(message);

                        System.out.println("Email booking berhasil dikirim!");

                } catch (Exception e) {
                        System.out.println("Gagal mengirim email booking");
                        e.printStackTrace();
                }
        }

        @Override
        public void deleteBooking(Long id) throws Exception {

                Booking booking = bookingRepository
                                .findById(id)
                                .orElseThrow(() -> new Exception("Booking tidak ditemukan!"));

                bookingRepository.delete(booking);
        }
}