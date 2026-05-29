package com.sap.minierp.service;

import com.sap.minierp.entity.*;
import com.sap.minierp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sap.minierp.dto.InvoiceItemRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final InventoryRepository inventoryRepository;
    private final AccountRepository accountRepository;
    private final JournalHeaderRepository journalHeaderRepository;
    private final GLLineRepository glLineRepository;

    @Transactional // මේක තමයි SAP Magic එක! එකක් ෆේල් වුණොත් ඔක්කොම Rollback වෙනවා.
    public Invoice createInvoice(Long customerId, List<InvoiceItemRequest> itemRequests) {

        // 1. Customer ව හොයාගන්නවා
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        // 2. Invoice Header එක මුලින්ම create කරනවා
        Invoice invoice = new Invoice();
        invoice.setCustomer(customer);
        invoice.setInvoiceItems(new ArrayList<>());

        BigDecimal totalInvoiceAmount = BigDecimal.ZERO;
        List<InvoiceItem> invoiceItems = new ArrayList<>();

        // 3. බිලේ තියෙන හැම Item එකක්ම එකින් එක process කරනවා (SD & MM Integration)
        for (InvoiceItemRequest req : itemRequests) {
            Material material = materialRepository.findById(req.getMaterialId())
                    .orElseThrow(() -> new RuntimeException("Material not found with ID: " + req.getMaterialId()));

            // Inventory (Stock) එක චෙක් කරනවා (MM Module)
            Inventory inventory = inventoryRepository.findByMaterial(material)
                    .orElseThrow(() -> new RuntimeException("Inventory record missing for material: " + material.getMaterialName()));

            // ස්ටොක් මදි නම් බිල දාන්න දෙන්නේ නැහැ, Error එකක් throw කරනවා
            if (inventory.getQuantityOnHand() < req.getQuantity()) {
                throw new RuntimeException("Insufficient stock for " + material.getMaterialName()
                        + ". Available: " + inventory.getQuantityOnHand() + ", Requested: " + req.getQuantity());
            }

            // ස්ටොක් ප්‍රමාණය අඩු කරනවා (MM)
            inventory.setQuantityOnHand(inventory.getQuantityOnHand() - req.getQuantity());
            inventoryRepository.save(inventory);

            // Invoice Item එක හදනවා (SD)
            InvoiceItem item = new InvoiceItem();
            item.setInvoice(invoice);
            item.setMaterial(material);
            item.setQuantity(req.getQuantity());
            item.setUnitPrice(material.getPricePerUnit());

            BigDecimal itemTotal = material.getPricePerUnit().multiply(BigDecimal.valueOf(req.getQuantity()));
            totalInvoiceAmount = totalInvoiceAmount.add(itemTotal);

            invoiceItems.add(item);
        }

        invoice.setTotalAmount(totalInvoiceAmount);
        invoice.getInvoiceItems().addAll(invoiceItems);

        // Invoice එක DB එකට සේව් කරනවා
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 4. FINANCIAL ACCOUNTING (FI) INTEGRATION — ඔටෝමැටික් ජර්නල් එන්ට්‍රි වැටීම
        // Journal Header එක හැදීම
        JournalHeader jHeader = new JournalHeader();
        jHeader.setInvoice(savedInvoice);
        jHeader.setDescription("Automated FI Posting for Invoice ID: " + savedInvoice.getInvoiceId());
        JournalHeader savedJHeader = journalHeaderRepository.save(jHeader);

        // Accounts ටික ලෝඩ් කරගන්නවා
        Account cashAccount = accountRepository.findById(1000)
                .orElseThrow(() -> new RuntimeException("FI Account 1000 (Cash) not configured!"));
        Account revenueAccount = accountRepository.findById(4000)
                .orElseThrow(() -> new RuntimeException("FI Account 4000 (Revenue) not configured!"));

        // Double-Entry (හර/බැර) න්‍යායට අනුව:
        // Line 1: Cash Account ➡️ DEBIT (සල්ලි ලැබුණා - Asset වැඩි වුණා)
        GLLine debitLine = new GLLine();
        debitLine.setJournalHeader(savedJHeader);
        debitLine.setAccount(cashAccount);
        debitLine.setEntryType(GLLine.EntryType.DEBIT);
        debitLine.setAmount(totalInvoiceAmount);
        glLineRepository.save(debitLine);

        // Line 2: Sales Revenue Account ➡️ CREDIT (ආදායම වැඩි වුණා - Revenue)
        GLLine creditLine = new GLLine();
        creditLine.setJournalHeader(savedJHeader);
        creditLine.setAccount(revenueAccount);
        creditLine.setEntryType(GLLine.EntryType.CREDIT);
        creditLine.setAmount(totalInvoiceAmount);
        glLineRepository.save(creditLine);

        return savedInvoice;
    }
}