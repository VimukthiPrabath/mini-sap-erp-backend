package com.sap.minierp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "fi_journal_headers")
@Getter
@Setter
public class JournalHeader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long documentId;

    @OneToOne
    @JoinColumn(name = "reference_invoice_id", referencedColumnName = "invoice_id", unique = true)
    private Invoice invoice;

    @Column(name = "posting_date", updatable = false)
    private LocalDateTime postingDate = LocalDateTime.now();

    @Column(name = "description", length = 255)
    private String description;
}