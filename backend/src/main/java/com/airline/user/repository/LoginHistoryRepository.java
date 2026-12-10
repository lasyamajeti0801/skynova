package com.airline.user.repository;

import com.airline.user.entity.LoginHistory;
import com.airline.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for recording and querying user login attempts.
 */
@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    Page<LoginHistory> findByUserOrderByLoginTimestampDesc(User user, Pageable pageable);

    Page<LoginHistory> findAllByOrderByLoginTimestampDesc(Pageable pageable);
}
