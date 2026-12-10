package com.airline.checkin.repository;

import com.airline.checkin.entity.BoardingPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BoardingPassRepository extends JpaRepository<BoardingPass, Long> {

    Optional<BoardingPass> findByBoardingPassNumber(String boardingPassNumber);

    Optional<BoardingPass> findByCheckInRecordId(Long checkInRecordId);

    Optional<BoardingPass> findByBarcodeData(String barcodeData);
}
