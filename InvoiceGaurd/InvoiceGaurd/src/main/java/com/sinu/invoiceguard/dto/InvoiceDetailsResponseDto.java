package com.sinu.invoiceguard.dto;

import com.sinu.invoiceguard.entity.Invoice;
import com.sinu.invoiceguard.entity.InvoiceItem;
import java.util.List;

public class InvoiceDetailsResponseDto {

    private Invoice invoice;
    private List<InvoiceItem> items;

    public InvoiceDetailsResponseDto(
            Invoice invoice,
            List<InvoiceItem> items) {
        this.invoice = invoice;
        this.items = items;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }
}