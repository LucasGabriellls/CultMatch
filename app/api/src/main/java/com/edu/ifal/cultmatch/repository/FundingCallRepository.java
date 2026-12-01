package com.edu.ifal.cultmatch.repository;

import com.edu.ifal.cultmatch.entity.FundingCall;
import com.edu.ifal.cultmatch.enums.FundingCallStatus;
import com.edu.ifal.cultmatch.enums.FundingSphere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FundingCallRepository extends JpaRepository<FundingCall, Long> {

    @Query("SELECT call FROM FundingCall call "
            + "WHERE (:fundingSphere IS NULL OR call.fundingSphere = :fundingSphere) "
            + "AND (:city IS NULL OR call.city = :city) "
            + "AND (:artisticArea IS NULL OR call.artisticArea = :artisticArea) "
            + "AND (:status IS NULL OR call.status = :status)")
    List<FundingCall> findByFilters(
            @Param("fundingSphere") FundingSphere fundingSphere,
            @Param("city") String city,
            @Param("artisticArea") String artisticArea,
            @Param("status") FundingCallStatus status);
}
