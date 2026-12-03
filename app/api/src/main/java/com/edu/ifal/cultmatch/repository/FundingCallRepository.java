package com.edu.ifal.cultmatch.repository;

import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FundingCallRepository extends JpaRepository<FundingCall, Long> {

    @Query("SELECT call FROM FundingCall call "
            + "WHERE (:fundingSphere IS NULL OR call.sphere = :fundingSphere) "
            + "AND (:city IS NULL OR call.city = :city) "
            + "AND (:artisticArea IS NULL OR call.artisticArea = :artisticArea) "
            + "AND (:status IS NULL OR call.status = :status) "
            + "AND call.registrationDeadline >= :today")
    List<FundingCall> findByFilters(
            @Param("fundingSphere") FundingSphere sphere,
            @Param("city") String city,
            @Param("artisticArea") String artisticArea,
            @Param("status") FundingCallStatus status,
            @Param("today") LocalDate today);
}
