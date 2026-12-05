package qe.tripdesk.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Passenger {
  String title;
  String firstName;
  String lastName;
  String nationality;
  String birthDate;
  String idType;
  String idNumber;
  String email;
  String phone;

  public String getFullName() {
    return firstName + " " + lastName;
  }
}
