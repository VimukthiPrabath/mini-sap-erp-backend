package com.sap.minierp.controller;

import com.sap.minierp.dto.InvoiceRequest;
import com.sap.minierp.entity.Invoice;
import com.sap.minierp.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000") // Next.js රන් වෙන්නේ 3000 නිසා CORS Error එන එක නවත්තන්න මේක දානවා
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<?> createInvoice(@RequestBody InvoiceRequest request) {
        try {
            // Service එකට ඩේටා ටික යවලා බිල හදනවා
            Invoice invoice = invoiceService.createInvoice(request.getCustomerId(), request.getItems());
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            // ස්ටොක් මදි වුණොත් හෝ වෙනත් Error එකක් ආවොත් ඒක Frontend එකට ලස්සනට යවනවා
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}