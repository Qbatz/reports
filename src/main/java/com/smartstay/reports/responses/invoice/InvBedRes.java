package com.smartstay.reports.responses.invoice;

import java.util.List;

public record InvBedRes(Integer bedId,
                        String bedName,
                        String tenantName,
                        String tenantCountryCode,
                        String tenantMobile,
                        String tenantProfilePic,
                        String tenantInitials,
                        String status,
                        String actualRent,
                        String pendingRent,
                        String pendingOther,
                        String pendingEb,
                        String pendingAdvance,
                        String pendingNonRefundable,
                        String totalPendingAmount,
                        String invoiceCount,
                        List<InvConsolidatedRes> invoices) {
}
