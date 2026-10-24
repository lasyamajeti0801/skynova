package com.airline.charter.repository;

import com.airline.charter.entity.CharterQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharterQuoteRepository extends JpaRepository<CharterQuote, Long> {

    Optional<CharterQuote> findByQuoteNumber(String quoteNumber);

    List<CharterQuote> findByClientEmail(String clientEmail);
}
