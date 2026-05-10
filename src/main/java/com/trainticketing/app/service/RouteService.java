package com.trainticketing.app.service;

import com.trainticketing.app.domain.Route;
import com.trainticketing.app.domain.Station;
import com.trainticketing.app.domain.Train;
import com.trainticketing.app.domain.TrainStop;
import com.trainticketing.app.repository.RouteRepository;
import com.trainticketing.app.repository.StationRepository;
import com.trainticketing.app.repository.TrainRepository;
import com.trainticketing.app.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class RouteService
{
    private RouteRepository routeRepository;
    private StationRepository stationRepository;
    private TrainStopRepository trainStopRepository;
    private TrainRepository trainRepository;
    public RouteService(RouteRepository routeRepository, StationRepository stationRepository, TrainStopRepository trainStopRepository, TrainRepository trainRepository)
    {
        this.routeRepository = routeRepository;
        this.stationRepository = stationRepository;
        this.trainStopRepository = trainStopRepository;
        this.trainRepository = trainRepository;
    }
    public Route addRoute(String name)
    {
        return routeRepository.save(new Route(name));
    }
    public TrainStop addStopToRoute(Long routeId, Long trainId, Long stationId, LocalDateTime arrival, LocalDateTime departure, int stopOrder)
    {
        Route route = routeRepository.findById(routeId).orElseThrow(()->new RuntimeException("Route not found with id: " + routeId));
        Train train = trainRepository.findById(trainId).orElseThrow(()->new RuntimeException("Train not found with id: " + trainId));
        Station station = stationRepository.findById(stationId).orElseThrow(()->new RuntimeException("Station not found with id: " + stationId));
        TrainStop trainStop = new TrainStop(station, train, route, arrival, departure, stopOrder);
        route.getTrainStops().add(trainStop);
        return trainStopRepository.save(trainStop);
    }
    public void deleteRoute(Long routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw new RuntimeException("Route not found!");
        }
        routeRepository.deleteById(routeId);
    }
    public void removeTrainStop(Long trainStopId) {
        if (!trainStopRepository.existsById(trainStopId)) {
            throw new RuntimeException("Train stop not found!");
        }
        trainStopRepository.deleteById(trainStopId);
    }
    public void recalculateStopOrders(Long routeId) {
        Route route = routeRepository.findById(routeId).orElseThrow(()->new RuntimeException("Route not found with id: " + routeId));
        List<TrainStop> stops = route.getTrainStops();
        stops.sort(Comparator.comparing(TrainStop::getDepartureTime));
        int order = 1;
        for (TrainStop stop : stops) {
            stop.setStopOrder(order);
            order++;
            trainStopRepository.save(stop);
        }
    }
    public List<Route> getRoutes()
    {
        return routeRepository.findAll();
    }
}
