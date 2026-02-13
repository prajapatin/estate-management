package com.estate.backend.repository;

import com.estate.backend.model.Attendance;
import com.estate.backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends MongoRepository<Attendance, String> {
    List<Attendance> findByStaff(User staff);

    Optional<Attendance> findByStaffAndDate(User staff, LocalDate date);

    List<Attendance> findByDate(LocalDate date);
}
