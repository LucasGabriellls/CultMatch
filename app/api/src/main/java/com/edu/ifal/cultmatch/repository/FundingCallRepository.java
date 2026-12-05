package com.edu.ifal.cultmatch.repository;

import com.edu.ifal.cultmatch.entity.FundingCall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FundingCallRepository extends JpaRepository<FundingCall, Long>,
        JpaSpecificationExecutor<FundingCall> {
}
