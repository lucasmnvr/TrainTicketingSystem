package com.trainticketing.app.service;

import com.trainticketing.app.domain.Booking;
import com.trainticketing.app.domain.Station;
import com.trainticketing.app.domain.Train;
import com.trainticketing.app.domain.User;
import com.trainticketing.app.repository.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService
{
    private BookingRepository bookingRepository;
    private TrainStopRepository trainStopRepository;
    private UserRepository userRepository;
    private StationRepository stationRepository;
    private TrainRepository trainRepository;
    private JavaMailSender mailSender;
    public BookingService(BookingRepository bookingRepository, TrainStopRepository trainStopRepository, UserRepository userRepository, StationRepository stationRepository, TrainRepository trainRepository, JavaMailSender mailSender)
    {
        this.bookingRepository = bookingRepository;
        this.trainStopRepository = trainStopRepository;
        this.userRepository = userRepository;
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
        this.mailSender = mailSender;
    }
    public Booking addBooking(Long userId, Long trainId, Long routeId, Long departureStationId, Long arrivalStationId, int numberOfTickets)
    {
        User user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("User not found with id: " + userId));
        Train train = trainRepository.findById(trainId).orElseThrow(()->new RuntimeException("Train not found with id: " + trainId));
        Station departureStation = stationRepository.findById(departureStationId).orElseThrow(()->new RuntimeException("Departure station not found with id: " + departureStationId));
        Station arrivalStation = stationRepository.findById(arrivalStationId).orElseThrow(()->new RuntimeException("Arrival station not found with id: " + arrivalStationId));
        int startOrder=trainStopRepository.findByRouteIdAndStationId(routeId,departureStationId).orElseThrow(()->new RuntimeException("Departure station not found in route with id: " + routeId)).getStopOrder();
        int endOrder=trainStopRepository.findByRouteIdAndStationId(routeId,arrivalStationId).orElseThrow(()->new RuntimeException("Arrival station not found in route with id: " + routeId)).getStopOrder();
        if (startOrder>=endOrder) throw new RuntimeException("Invalid direction!");
        checkAvailability(train, routeId, startOrder, endOrder, numberOfTickets);
        Booking booking = new Booking(user, train, departureStation, arrivalStation, numberOfTickets, LocalDateTime.now());
        bookingRepository.save(booking);
        sendConfirmationEmail(user.getEmail(),train.getType(),departureStation.getName(),arrivalStation.getName(),numberOfTickets);
        return booking;
    }
    private void checkAvailability(Train train, Long routeId, int start, int end, int ticketsToBuy)
    {
        List<Booking> existingBookings=bookingRepository.findByTrainId(train.getId());
        for (int segment=start;segment<end;segment++)
        {
            int cont=0;
            for (Booking b : existingBookings)
            {
                int bstart=trainStopRepository.findByRouteIdAndStationId(routeId,b.getDepartureStation().getId()).orElseThrow(()->new RuntimeException("Departure station not found in route with id: " + routeId)).getStopOrder();
                int bend=trainStopRepository.findByRouteIdAndStationId(routeId,b.getArrivalStation().getId()).orElseThrow(()->new RuntimeException("Arrival station not found in route with id: " + routeId)).getStopOrder();
                if (bstart<=segment && bend>segment) cont+=b.getNumberOfTickets();
            }
            if (cont+ticketsToBuy>train.getCapacity())
            {
                throw new RuntimeException("Not enough seats available on segment "+segment);
            }
        }
    }
    private void sendConfirmationEmail(String toEmail, String trainType, String from, String to, int tickets)
    {
        try
        {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your ticket confirmation");
            message.setText("Greetings,\n\n" + "You have successfully booked " + tickets + " tickets for the " + trainType + " train from " + from + " to " + to + ".\n\nHave a nice journey!\n\n");
            mailSender.send(message);
        }
        catch (Exception e)
        {
            System.out.println("Nu s-a putut trimite mailul către " + toEmail + " din cauza limitei de testare.");
        }
    }
    public List<Booking> findBookingsByTrain(Long trainId)
    {
        return bookingRepository.findByTrainId(trainId);
    }
}
