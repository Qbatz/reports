package com.smartstay.reports.responses.invoice;

import java.util.List;

public record InvConsolidatedRes(String invoiceNumber,
                                 String name,
                                 String invoiceType,
                                 String invoiceDate,
                                 String dueDate,
                                 String invoiceAmount,
                                 String paidAmount,
                                 String dueAmount,
                                 String status,
                                 String invoiceUrl,
                                 boolean isOverdue,
                                 String redeemedAmount,
                                 List<InvoiceRedeemedFromResponse> redeemedFrom) {
}
