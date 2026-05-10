package com.trainticketing.app.repository;

import com.trainticketing.app.domain.TrainStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainStopRepository extends JpaRepository<TrainStop, Long>
{
    Optional<TrainStop> findByRouteIdAndStationId(Long routeId, Long stationId);
    List<TrainStop> findByStationId(Long stationId);
}
