package com.smartstay.reports.filterOptions.invoice;

import com.smartstay.reports.ennum.*;
import com.smartstay.reports.responses.invoice.EnumFilterRes;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Static filter options for the invoice consolidated report.
 * Created by and floors come from data, so they are built in the service.
 */
@Data
public class InvoiceConsolidatedFilterOptions {

    List<EnumFilterRes> period;
    List<EnumFilterRes> paymentStatus;
    List<EnumFilterRes> invoiceModes;
    List<EnumFilterRes> invoiceTypes;
    List<EnumFilterRes> groupBy;

    public InvoiceConsolidatedFilterOptions() {

        period = new ArrayList<>();
        period.add(new EnumFilterRes(PeriodEnum.THIS_MONTH.name(), "This month"));
        period.add(new EnumFilterRes(PeriodEnum.LAST_MONTH.name(), "Last month"));
        period.add(new EnumFilterRes(PeriodEnum.LAST_3_MONTHS.name(), "Last 3 months"));
        period.add(new EnumFilterRes(PeriodEnum.LAST_6_MONTHS.name(), "Last 6 months"));

        paymentStatus = new ArrayList<>();
        paymentStatus.add(new EnumFilterRes(PaymentStatus.PAID.name(), "Paid"));
        paymentStatus.add(new EnumFilterRes(PaymentStatus.PENDING.name(), "Pending"));
        paymentStatus.add(new EnumFilterRes(PaymentStatus.PARTIAL_PAYMENT.name(), "Partial Payment"));

        invoiceModes = new ArrayList<>();
        invoiceModes.add(new EnumFilterRes(InvoiceMode.AUTOMATIC.name(), "Automatic"));
        invoiceModes.add(new EnumFilterRes(InvoiceMode.MANUAL.name(), "Manual"));
        invoiceModes.add(new EnumFilterRes(InvoiceMode.RECURRING.name(), "Recurring"));

        invoiceTypes = new ArrayList<>();
        invoiceTypes.add(new EnumFilterRes(InvoiceType.RENT.name(), "Rent"));
        invoiceTypes.add(new EnumFilterRes(InvoiceType.REASSIGN_RENT.name(), "Reassign Rent"));
        invoiceTypes.add(new EnumFilterRes(InvoiceType.ADVANCE.name(), "Advance"));
        invoiceTypes.add(new EnumFilterRes(InvoiceType.ADDITIONAL_ADVANCE.name(), "Additional Advance"));
        invoiceTypes.add(new EnumFilterRes(InvoiceType.OTHER.name(), "Other"));
        invoiceTypes.add(new EnumFilterRes(InvoiceType.EB.name(), "Eb"));

        groupBy = new ArrayList<>();
        groupBy.add(new EnumFilterRes(GroupByEnum.FLOOR_ROOM_BED.name(), "Floor -> Room -> Bed"));
        groupBy.add(new EnumFilterRes(GroupByEnum.ROOM_BED.name(), "Room -> Bed"));
    }
}
