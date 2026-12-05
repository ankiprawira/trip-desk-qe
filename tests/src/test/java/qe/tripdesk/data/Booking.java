package qe.tripdesk.data;

import lombok.Value;

@Value
public class Booking {
  String passengerName;
  String flightNumber;
  String paymentMethod;
  String paymentStatus;
}