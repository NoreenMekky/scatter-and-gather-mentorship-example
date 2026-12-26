package com.example.flights.model;

public class Flight {

    private final String airline;
    private final int price;

    public Flight(String airline, int price) {
        this.airline = airline;
        this.price = price;
    }

    public String getAirline() {
        return airline;
    }

    public int getPrice() {
        return price;
    }
}
