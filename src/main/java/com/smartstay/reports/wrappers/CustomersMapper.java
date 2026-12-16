package com.smartstay.reports.wrappers;

import com.smartstay.reports.dao.BookingsV1;
import com.smartstay.reports.dao.Customers;
import com.smartstay.reports.dao.TransactionV1;
import com.smartstay.reports.dto.beds.BedInformations;
import com.smartstay.reports.dto.customer.CustomerInfo;
import com.smartstay.reports.dto.customer.CustomerStayInfo;
import com.smartstay.reports.ennum.BookingStatus;
import com.smartstay.reports.utils.NameUtils;
import com.smartstay.reports.utils.Utils;

import java.util.Date;
import java.util.List;
import java.util.function.Function;

public class CustomersMapper implements Function<Customers, com.smartstay.reports.dto.customer.Customers> {

    List<BookingsV1> listBooking = null;
    List<BedInformations> listBedInformations = null;
    List<TransactionV1> listTransactions = null;

    public CustomersMapper(List<BookingsV1> bookings,
                           List<BedInformations> listBedInformations,
                           List<TransactionV1> listTransactions) {
        this.listBooking = bookings;
        this.listBedInformations = listBedInformations;
        this.listTransactions = listTransactions;
    }

    @Override
    public com.smartstay.reports.dto.customer.Customers apply(Customers customers) {

        String checkInDate = null;
        String bookingDate = null;
        String checkoutDate = null;

        String roomName = null;
        String floorName = null;
        String bedName = null;
        String sharingType = null;
        String stayDuration = null;
        String rent = null;
        String status = null;
        String lastPayment = null;

        String fullName = NameUtils.getFullName(customers.getFirstName(), customers.getLastName());
        String initils = NameUtils.getInitials(customers.getFirstName(), customers.getLastName());

        if (listBooking != null) {
            BookingsV1 bookingsV1 = listBooking
                    .stream()
                    .filter(i -> i.getCustomerId() != null
                            && i.getCustomerId().equalsIgnoreCase(customers.getCustomerId()))
                    .findFirst()
                    .orElse(null);

            if (bookingsV1 != null) {
                String currentStatus = bookingsV1.getCurrentStatus();
                if (bookingsV1.getRentAmount() != null) {
                    rent = "₹" + String.valueOf(bookingsV1.getRentAmount());
                }
                else {
                    rent = "NA";
                }
                if (bookingsV1.getJoiningDate() != null) {
                    checkInDate = Utils.dateToString(bookingsV1.getJoiningDate());
                }
                else if (bookingsV1.getExpectedJoiningDate() != null) {
                    bookingDate = Utils.dateToString(bookingsV1.getBookingDate());
                }

                if (BookingStatus.VACATED.name().equalsIgnoreCase(currentStatus) ||
                        BookingStatus.TERMINATED.name().equalsIgnoreCase(currentStatus)) {
                    status = "Checked out";
                }
                else if (BookingStatus.BOOKED.name().equalsIgnoreCase(currentStatus)) {
                    status = "Booked";
                }
                else if (BookingStatus.CHECKIN.name().equalsIgnoreCase(currentStatus)) {
                    status = "Checked in";
                }
                else if (BookingStatus.NOTICE.name().equalsIgnoreCase(currentStatus)) {
                    status = "Notice";
                }
                else if (BookingStatus.CANCELLED.name().equalsIgnoreCase(currentStatus)) {
                    status = "Cancelled";
                }

                if (BookingStatus.CHECKIN.name().equalsIgnoreCase(currentStatus) ||
                        BookingStatus.NOTICE.name().equalsIgnoreCase(currentStatus)) {
                    if (bookingsV1.getJoiningDate() != null) {
                        long duration = Utils.findNumberOfDays(bookingsV1.getJoiningDate(), new Date());
                        stayDuration = String.valueOf(duration);
                    }
                }
                else if (BookingStatus.VACATED.name().equalsIgnoreCase(currentStatus)) {
                    Date endDate = bookingsV1.getCheckoutDate() != null
                            ? bookingsV1.getCheckoutDate()
                            : bookingsV1.getSettlementGeneratedDate();
                    if (bookingsV1.getJoiningDate() != null && endDate != null) {
                        long duration = Utils.findNumberOfDays(bookingsV1.getJoiningDate(), endDate);
                        stayDuration = String.valueOf(duration) + " days";
                    }
                    checkoutDate = Utils.dateToString(bookingsV1.getCheckoutDate());
                }

                if (listBedInformations != null) {
                    BedInformations bedInformations = listBedInformations
                            .stream()
                            .filter(i -> i.bedId() != null &&
                                    i.bedId().equals(bookingsV1.getBedId()))
                            .findFirst()
                            .orElse(null);

                    if (bedInformations != null) {
                        bedName = bedInformations.bedName();
                        floorName = bedInformations.floorName();
                        roomName = bedInformations.roomName();

                        Integer sharing = bedInformations.sharing();
                        if (sharing != null) {
                            if (sharing == 1) {
                                sharingType = "Single sharing";
                            }
                            else if (sharing == 2) {
                                sharingType = "Two sharing";
                            }
                            else if (sharing == 3) {
                                sharingType = "Three sharing";
                            }
                            else {
                                sharingType = sharing + " sharing";
                            }
                        }
                    }
                }
             }
        }

        if (listTransactions != null) {
            TransactionV1 transactionV1 = listTransactions
                    .stream()
                    .filter(i -> i.getCustomerId() != null
                            && i.getCustomerId().equalsIgnoreCase(customers.getCustomerId()))
                    .findFirst()
                    .orElse(null);
            if (transactionV1 != null) {
                if (transactionV1.getPaidAmount() != null) {
                    if (status != null && !status.equalsIgnoreCase("Cancelled")) {
                        lastPayment = "₹"+String.valueOf(transactionV1.getPaidAmount());
                    }
                    else {
                        lastPayment = "NA";
                    }

                }
                else {
                    lastPayment = "NA";
                }

            }
        }

        CustomerInfo customerInfo = new CustomerInfo(customers.getFirstName(),
                customers.getLastName(),
                fullName,
                customers.getProfilePic(),
                initils,
                customers.getMobile(),
                status,
                lastPayment,
                rent,
                checkInDate,
                checkoutDate,
                stayDuration);

        CustomerStayInfo stayInfo = new CustomerStayInfo(bedName,
                floorName, roomName, sharingType);

        return new com.smartstay.reports.dto.customer.Customers(customerInfo, stayInfo);
    }
}
