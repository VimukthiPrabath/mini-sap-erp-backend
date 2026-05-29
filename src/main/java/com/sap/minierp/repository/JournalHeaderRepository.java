package com.sap.minierp.repository;

import com.sap.minierp.entity.JournalHeader;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalHeaderRepository extends JpaRepository<JournalHeader, Long> {
}