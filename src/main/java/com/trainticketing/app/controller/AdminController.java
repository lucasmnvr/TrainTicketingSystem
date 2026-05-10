package com.trainticketing.app.controller;

import com.trainticketing.app.domain.Route;
import com.trainticketing.app.domain.Station;
import com.trainticketing.app.domain.Train;
import com.trainticketing.app.domain.TrainStop;
import com.trainticketing.app.repository.TrainStopRepository;
import com.trainticketing.app.service.BookingService;
import com.trainticketing.app.service.RouteService;
import com.trainticketing.app.service.StationService;
import com.trainticketing.app.service.TrainService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController
{
    private TrainService trainService;
    private RouteService routeService;
    private BookingService bookingService;
    private StationService stationService;
    private TrainStopRepository trainStopRepository;
    public AdminController(TrainService trainService, RouteService routeService, BookingService bookingService, StationService stationService, TrainStopRepository trainStopRepository)
    {
        this.trainService = trainService;
        this.routeService = routeService;
        this.bookingService = bookingService;
        this.stationService = stationService;
        this.trainStopRepository = trainStopRepository;
    }
    @GetMapping("/dashboard")
    public String dashboard(Model model)
    {
        model.addAttribute("trains", trainService.getTrains());
        model.addAttribute("routes", routeService.getRoutes());
        model.addAttribute("stations", stationService.getStations());
        return "admin-dashboard";
    }
    @PostMapping("/routes/add")
    public String addroute(@RequestParam String name)
    {
        try
        {
            routeService.addRoute(name);
            return "redirect:/admin/dashboard?success=Route added successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to add route!";
        }
    }
    @PostMapping("/routes/delete")
    public String deleteRoute(@RequestParam Long routeId)
    {
        try
        {
            routeService.deleteRoute(routeId);
            return "redirect:/admin/dashboard?success=Route deleted successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to delete route!";
        }
    }
    @PostMapping("/routes/stops/add")
    public String addStopToRoute(@RequestParam Long routeId,
                                 @RequestParam Long trainId,
                                 @RequestParam Long stationId,
                                 @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrival,
                                 @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime departure,
                                 @RequestParam int stopOrder)
    {
        try
        {
            routeService.addStopToRoute(routeId, trainId, stationId, arrival, departure, stopOrder);
            return "redirect:/admin/dashboard?success=Stop added successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to add stop!";
        }
    }
    @PostMapping("/routes/stops/delete")
    public String deleteStopFromRoute(@RequestParam Long trainStopId)
    {
        try
        {
            TrainStop stop = trainStopRepository.findById(trainStopId)
                    .orElseThrow(() -> new RuntimeException("Stop not found!"));
            Route route = stop.getRoute();
            routeService.removeTrainStop(trainStopId);
            routeService.recalculateStopOrders(route.getId());
            return "redirect:/admin/dashboard?success=Stop deleted successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to delete stop!";
        }
    }
    @PostMapping("/trains/add")
    public String addTrain(@RequestParam String type, @RequestParam int capacity)
    {
        try
        {
            Train newTrain=new Train(type, capacity);
            trainService.addTrain(newTrain);
            return "redirect:/admin/dashboard?success=Train added successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to add train!";
        }
    }
    @PostMapping("/trains/delete")
    public String deleteTrain(@RequestParam Long trainId)
    {
        try
        {
            trainService.deleteTrain(trainId);
            return "redirect:/admin/dashboard?success=Train deleted successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to delete train!";
        }
    }
    @PostMapping("/trains/update")
    public String updateTrain(@RequestParam Long trainId, @RequestParam String type, @RequestParam int capacity)
    {
        try
        {
            trainService.updateTrain(trainId, new Train(trainId, type, capacity));
            return "redirect:/admin/dashboard?success=Train updated successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to update train!";
        }
    }
    @GetMapping("/bookings")
    public String viewBookingsForTrain(@RequestParam Long trainId, Model model)
    {
        try
        {
            model.addAttribute("bookings", bookingService.findBookingsByTrain(trainId));
            return "admin-bookings";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to load bookings!";
        }
    }
    @PostMapping("/trains/delay")
    public String registerDelay(@RequestParam Long trainId, @RequestParam int delayMinutes, @RequestParam String reason)
    {
        try
        {
            trainService.registerTrainDelay(trainId, delayMinutes, reason);
            return "redirect:/admin/dashboard?success=Train delay registered successfully!";
        }
        catch (Exception e)
        {
            return "redirect:/admin/dashboard?error=Failed to register train delay!";
        }
    }
    @PostMapping("/stations/add")
    public String addStation(@RequestParam String name)
    {
        Station station = new Station(name);
        stationService.addStation(station);
        return "redirect:/admin/dashboard?success=Station added!";
    }
}
