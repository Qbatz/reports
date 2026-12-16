package com.smartstay.reports.responses.invoice;

public record InvoiceRedeemedFromResponse(String invoiceId,
                                          String invoiceNumber,
                                          String redeemedAmount,
                                          String redeemedDate) {
}