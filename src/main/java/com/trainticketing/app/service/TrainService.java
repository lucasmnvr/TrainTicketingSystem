package com.trainticketing.app.service;

import com.trainticketing.app.domain.Booking;
import com.trainticketing.app.domain.Train;
import com.trainticketing.app.repository.BookingRepository;
import com.trainticketing.app.repository.TrainRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TrainService
{
    private TrainRepository trainRepository;
    private BookingRepository bookingRepository;
    private JavaMailSender mailSender;
    public TrainService(TrainRepository trainRepository, BookingRepository bookingRepository, JavaMailSender mailSender)
    {
        this.trainRepository = trainRepository;
        this.bookingRepository = bookingRepository;
        this.mailSender = mailSender;
    }
    public void addTrain(Train train)
    {
        trainRepository.save(train);
    }
    public void deleteTrain(Long id)
    {
        if (!trainRepository.existsById(id))
        {
            throw new RuntimeException("Train not found with id: " + id);
        }
        trainRepository.deleteById(id);
    }
    public Train updateTrain(Long id, Train train)
    {
        Train existingTrain = trainRepository.findById(id).orElseThrow(()->new RuntimeException("Train not found with id: " + id));
        existingTrain.setType(train.getType());
        existingTrain.setCapacity(train.getCapacity());
        return trainRepository.save(existingTrain);
    }
    public List<Train> getTrains()
    {
        return trainRepository.findAll();
    }
    public void registerTrainDelay(Long trainId, int delayMinutes, String reason)
    {
        Train train = trainRepository.findById(trainId).orElseThrow(() -> new RuntimeException("The train was not found!"));
        List<Booking> affectedBookings = bookingRepository.findByTrainId(trainId);
        if (affectedBookings.isEmpty())
        {
            return;
        }
        Set<String> uniqueEmails = affectedBookings.stream()
                .map(booking -> booking.getUser().getEmail())
                .collect(Collectors.toSet());
        for (String email : uniqueEmails)
        {
            sendDelayNotificationEmail(email, train.getType(), delayMinutes, reason);
        }
    }
    private void sendDelayNotificationEmail(String toEmail, String trainType, int delayMinutes, String reason)
    {
        try
        {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Atentie: Intarziere Tren " + trainType);
            String body = String.format("Salut,\n\nTe informam ca trenul tau va avea o intarziere estimata de %d minute.\nMotivul intarzierii: %s.\n\nNe cerem scuze pentru neplacerile create!", delayMinutes, reason);
            message.setText(body);
            mailSender.send(message);
        }
        catch (Exception e)
        {
            System.out.println("Nu s-a putut trimite mailul către " + toEmail + " din cauza limitei de testare.");
        }
    }
}
