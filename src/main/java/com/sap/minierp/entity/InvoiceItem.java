package com.sap.minierp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "sd_invoice_items")
@Getter
@Setter
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    @JsonIgnore
    private Invoice invoice;

    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    // කලින් තිබ්බ totalItemPrice කොලම් එක වෙනුවට මේක දාන්න මචන්
    @Column(name = "total_item_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalItemPrice;

    // බිල සේව් වෙන්න කලින් ඔටෝම ගාණ හදන්න මේක පාවිච්චි කරනවා
    @PrePersist
    @PreUpdate
    public void calculateTotal() {
        if (this.quantity != null && this.unitPrice != null) {
            this.totalItemPrice = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        }
    }
}