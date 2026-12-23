package com.scheduling.transfers.transfer.dto;

import java.time.LocalDate;

public class DateRangeResponse {

    private final LocalDate firstDate;
    private final LocalDate lastDate;

    public DateRangeResponse(LocalDate firstDate, LocalDate lastDate) {
        this.firstDate = firstDate;
        this.lastDate = lastDate;
    }

    public LocalDate getFirstDate() {
        return firstDate;
    }

    public LocalDate getLastDate() {
        return lastDate;
    }
}
