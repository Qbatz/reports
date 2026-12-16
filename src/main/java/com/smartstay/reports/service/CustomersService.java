package com.smartstay.reports.service;

import com.smartstay.reports.dao.BookingsV1;
import com.smartstay.reports.dao.Customers;
import com.smartstay.reports.dao.Rooms;
import com.smartstay.reports.dao.TransactionV1;
import com.smartstay.reports.dto.beds.BedInformations;
import com.smartstay.reports.dto.customer.*;
import com.smartstay.reports.ennum.BookingStatus;
import com.smartstay.reports.repositories.CustomersRepository;
import com.smartstay.reports.utils.Utils;
import com.smartstay.reports.wrappers.CustomersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class CustomersService {

    @Autowired
    private CustomersRepository customersRepository;
    @Autowired
    private BookingsService bookingsService;
    @Autowired
    private RoomsService roomsService;
    @Autowired
    private BedsService bedsService;
    @Autowired
    private PDFServices pdfServices;
    @Autowired
    private HostelService hostelService;
    @Autowired
    private TransactionV1Service transactionV1Service;

    public ResponseEntity<?> getCustomers(String hostelId, String search, List<String> status,
                                          List<Integer> room, List<Integer> floor, List<String> sharingType,
                                          String startDate, String endDate) {

        CustomersDetails details = getCustomerDetails(hostelId, search, status, room, floor,
                sharingType, startDate, endDate);

        Context context = new Context();
        context.setVariable("tenants", details);

        String receiptsUrl = pdfServices.generateTenantPdf("tenant", context);

        return new ResponseEntity<>(receiptsUrl, HttpStatus.OK);
    }

    public ResponseEntity<?> getCustomersDetails(String hostelId, String search, List<String> status,
                                                 List<Integer> room, List<Integer> floor, List<String> sharingType,
                                                 String startDate, String endDate) {

        CustomersDetails details = getCustomerDetails(hostelId, search, status, room, floor,
                sharingType, startDate, endDate);

        return new ResponseEntity<>(details, HttpStatus.OK);
    }

    public CustomersDetails getCustomerDetails(String hostelId, String search, List<String> status,
                                               List<Integer> rooms, List<Integer> floor, List<String> sharingType,
                                               String startDate, String endDate) {

        Date sDate = Utils.stringToDate(startDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);
        Date eDate = Utils.stringToDate(endDate.replace("/", "-"), Utils.USER_INPUT_DATE_FORMAT);

        boolean noMatch = false;

        if (sharingType != null && !sharingType.isEmpty() &&
                (rooms == null || rooms.isEmpty())) {

            List<Integer> shareTypes = sharingType
                    .stream()
                    .map(Integer::parseInt)
                    .toList();

            List<Rooms> sharingRooms = roomsService
                    .findByHostelIdAndShareType(hostelId, shareTypes);

            rooms = sharingRooms == null ? new ArrayList<>() : sharingRooms
                    .stream()
                    .map(Rooms::getRoomId)
                    .filter(Objects::nonNull)
                    .toList();

            if (rooms.isEmpty()) {
                noMatch = true;
            }
        }

        List<String> customerIds = null;
        if (!noMatch && search != null && !search.isEmpty()) {

            List<Customers> lCustomers = customersRepository
                    .findByHostelIdAndFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(hostelId, search, search);

            customerIds = lCustomers == null ? new ArrayList<>() : lCustomers
                    .stream()
                    .map(Customers::getCustomerId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            if (customerIds.isEmpty()) {
                noMatch = true;
            }
        }

        List<BookingsV1> allBookings = noMatch ? new ArrayList<>() : bookingsService
                .findAllBookingsWithFilters(hostelId, sDate, eDate, customerIds, status, rooms, floor);
//        List<BookingsV1> listBookings = bookingsService.findBookingsByHostelIdAndStartDateAndEndDate(hostelId, sDate, eDate);

        if (allBookings == null){
            allBookings = new ArrayList<>();
        }

        List<String> cIds = allBookings
                .stream()
                .map(BookingsV1::getCustomerId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Customers> listCustomers = customersRepository.findAllById(cIds);
        List<TransactionV1> listTransactions = transactionV1Service.findTransactions(hostelId, cIds);

        List<Integer> bedIds = allBookings
                .stream()
                .map(BookingsV1::getBedId)
                .toList();

        List<BedInformations> listBedInformations = bedsService.getBedInformations(bedIds);

        List<BookingsV1> finalAllBookings = allBookings;
        List<com.smartstay.reports.dto.customer.Customers> listCustomerInfo = listCustomers
                .stream()
                .map(i -> new CustomersMapper(finalAllBookings, listBedInformations, listTransactions)
                        .apply(i))
                .toList();

        HostelInformation hostelInformation = hostelService.getHostelInformation(hostelId);

        String totalTenants = String.valueOf(listCustomers.size());
        long activeCounts = 0;
        long noticePeriodCount = 0;
        long checkoutCount = 0;
        long inactiveCount = 0;
        long bookingCount = 0;

        activeCounts = allBookings.stream()
                .filter(i -> BookingStatus.CHECKIN.name().equalsIgnoreCase(i.getCurrentStatus()))
                .count();

        noticePeriodCount = allBookings
                .stream()
                .filter(i -> BookingStatus.NOTICE.name().equalsIgnoreCase(i.getCurrentStatus()))
                .count();

        checkoutCount = allBookings
                .stream()
                .filter(i -> BookingStatus.VACATED.name().equalsIgnoreCase(i.getCurrentStatus()) ||
                        BookingStatus.TERMINATED.name().equalsIgnoreCase(i.getCurrentStatus()))
                .count();

        inactiveCount = allBookings
                .stream()
                .filter(i -> BookingStatus.CANCELLED.name().equalsIgnoreCase(i.getCurrentStatus()))
                .count();

        bookingCount = allBookings
                .stream()
                .filter(i -> BookingStatus.BOOKED.name().equalsIgnoreCase(i.getCurrentStatus()))
                .count();

        HeaderInfo headerInfo = new HeaderInfo(totalTenants,
                String.valueOf(activeCounts),
                String.valueOf(noticePeriodCount),
                String.valueOf(checkoutCount),
                String.valueOf(inactiveCount),
                String.valueOf(bookingCount),
                Utils.dateToString(sDate),
                Utils.dateToString(eDate));

        Date d = new Date();

        FooterInfo footerInfo = new FooterInfo(Utils.dateToString(d), Utils.dateToTime(d));

        return new CustomersDetails(hostelInformation, headerInfo, footerInfo, listCustomerInfo);
    }
}
