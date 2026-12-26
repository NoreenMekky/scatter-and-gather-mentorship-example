package com.example.flights.service;

import com.example.flights.model.Flight;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class FlightService {

    public Flight egyptAir() {
        return new Flight("EgyptAir", 8000);
    }

    public Flight saudia() {
        return new Flight("Saudia", 10000);
    }

    public Flight flynas() {
        return new Flight("Flynas", 6000);
    }

    public List<Flight> searchFlights() {

        // Scatter: start the three searches asynchronously.
        CompletableFuture<Flight> f1 =
                CompletableFuture.supplyAsync(() -> egyptAir());

        CompletableFuture<Flight> f2 =
                CompletableFuture.supplyAsync(() -> saudia());

        CompletableFuture<Flight> f3 =
                CompletableFuture.supplyAsync(() -> flynas());

        // Wait for all searches to finish.
        CompletableFuture.allOf(f1, f2, f3).join();

        // Gather: collect the results.
        List<Flight> flights = Arrays.asList(
                f1.join(),
                f2.join(),
                f3.join()
        );

        // Sort by cheapest price (LE).
        flights.sort(Comparator.comparingInt(Flight::getPrice));

        return flights;
    }
}
