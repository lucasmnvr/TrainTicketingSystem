package com.trainticketing.app.service;

import com.trainticketing.app.domain.Station;
import com.trainticketing.app.domain.Train;
import com.trainticketing.app.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StationService
{
    private StationRepository stationRepository;
    public StationService(StationRepository stationRepository)
    {
        this.stationRepository = stationRepository;
    }
    public void addStation(Station station)
    {
        stationRepository.save(station);
    }
    public void deleteStation(Long id)
    {
        if (!stationRepository.existsById(id))
        {
            throw new RuntimeException("Station not found with id: " + id);
        }
        stationRepository.deleteById(id);
    }
    public Station updateStation(Long id, Station station)
    {
        Station existingStation = stationRepository.findById(id).orElseThrow(()->new RuntimeException("Station not found with id: " + id));
        existingStation.setName(station.getName());
        return stationRepository.save(existingStation);
    }
    public List<Station> getStations()
    {
        return stationRepository.findAll();
    }
}
