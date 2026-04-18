package pojos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookingResponse {
    @JsonProperty("bookingid")
    private Integer bookingId;
    private Booking booking;
}
