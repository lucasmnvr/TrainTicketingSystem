package com.trainticketing.app.service;

import com.trainticketing.app.domain.TrainStop;
import com.trainticketing.app.dto.RouteResponseDTO;
import com.trainticketing.app.dto.SegmentDTO;
import com.trainticketing.app.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService
{
    private TrainStopRepository trainStopRepository;
    public SearchService(TrainStopRepository trainStopRepository)
    {
        this.trainStopRepository = trainStopRepository;
    }
    public List<RouteResponseDTO> search(Long ida, Long idb)
    {
        List<RouteResponseDTO> routes = new ArrayList<>();
        List<TrainStop> departures=trainStopRepository.findByStationId(ida);
        List<TrainStop> arrivals=trainStopRepository.findByStationId(idb);
        for (TrainStop departure : departures)
        {
            for (TrainStop arrival : arrivals)
            {
                if (departure.getTrain().getId().equals(arrival.getTrain().getId()) && departure.getRoute().getId().equals(arrival.getRoute().getId()) && departure.getStopOrder()<arrival.getStopOrder())
                {
                    SegmentDTO segment = createSegment(departure, arrival);
                    RouteResponseDTO route = new RouteResponseDTO();
                    route.setSegments(List.of(segment));
                    route.setDescription("Tren direct: " + departure.getTrain().getType() + " ; " + departure.getStation().getName() + " -> " + arrival.getStation().getName());
                    route.setHasChangeover(false);
                    routes.add(route);
                }
            }
        }
        if (!routes.isEmpty()) return routes;
        for (TrainStop departure : departures)
        {
            for (TrainStop arrival : arrivals)
            {
                if (!departure.getTrain().getId().equals(arrival.getTrain().getId()))
                {
                    List<TrainStop> firstStops=departure.getRoute().getTrainStops();
                    List<TrainStop> secondStops=arrival.getRoute().getTrainStops();
                    for (TrainStop firstStop : firstStops)
                    {
                        if (firstStop.getStopOrder()>departure.getStopOrder())
                        {
                            for (TrainStop secondStop : secondStops)
                            {
                                if (secondStop.getStopOrder()<arrival.getStopOrder())
                                {
                                    if (firstStop.getStation().getId().equals(secondStop.getStation().getId()))
                                    {
                                        if (firstStop.getArrivalTime().plusMinutes(15).isBefore(secondStop.getDepartureTime()))
                                        {
                                            SegmentDTO stop1 = createSegment(departure, firstStop);
                                            SegmentDTO stop2 = createSegment(secondStop, arrival);
                                            RouteResponseDTO route = new RouteResponseDTO();
                                            route.setSegments(List.of(stop1, stop2));
                                            route.setDescription("Escala la: " + firstStop.getStation().getName() + " (Asteptare: " + stop1.getArrivalTime() + " -> " + stop2.getDepartureTime() + ")");
                                            route.setHasChangeover(true);
                                            routes.add(route);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (routes.isEmpty()) throw new RuntimeException("No routes found!");
        return routes;
    }
    private SegmentDTO createSegment(TrainStop startTarget, TrainStop endTarget)
    {
        SegmentDTO segment = new SegmentDTO();
        segment.setTrainId(startTarget.getTrain().getId());
        segment.setRouteId(startTarget.getRoute().getId());
        segment.setFromStationId(startTarget.getStation().getId());
        segment.setToStationId(endTarget.getStation().getId());
        segment.setFromStationName(startTarget.getStation().getName());
        segment.setToStationName(endTarget.getStation().getName());
        segment.setTrainType(startTarget.getTrain().getType());
        segment.setArrivalTime(endTarget.getArrivalTime());
        segment.setDepartureTime(startTarget.getDepartureTime());
        return segment;
    }
}
