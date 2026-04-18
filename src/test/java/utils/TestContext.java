package utils;
import io.restassured.response.Response;
import pojos.*;
import java.util.HashMap;
import java.util.Map;
/**
 * Singleton class to share data between step definitions
 * Stores data for the current scenario execution
 */
public class TestContext {

    private static TestContext instance;

    // Store different types of data
    private Response response;
    private String authToken;
    private Integer bookingId;
    private Booking bookingRequest;
    private BookingResponse bookingResponse;

    // Generic storage for any additional data
    private Map<String, Object> scenarioData;
    // Private constructor - Singleton pattern
    private TestContext() {
        scenarioData = new HashMap<>();
    }
    // Get single instance
    public static synchronized TestContext getInstance() {
        if (instance == null) {
            instance = new TestContext();
        }
        return instance;
    }
    // Clear data after each scenario
    public void clear() {
        response = null;
        authToken = null;
        bookingId = null;
        bookingRequest = null;
        bookingResponse = null;
        scenarioData.clear();
    }
    // Getters and Setters
    public Response getResponse() {
        return response;
    }
    public void setResponse(Response response) {
        this.response = response;
    }
    public String getAuthToken() {
        return authToken;
    }
    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }
    public Integer getBookingId() {
        return bookingId;
    }
    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }
    public Booking getBookingRequest() {
        return bookingRequest;
    }
    public void setBookingRequest(Booking bookingRequest) {
        this.bookingRequest = bookingRequest;
    }
    public BookingResponse getBookingResponse() {
        return bookingResponse;
    }
    public void setBookingResponse(BookingResponse bookingResponse) {
        this.bookingResponse = bookingResponse;
    }
    // Generic get/set for any data
    public void set(String key, Object value) {
        scenarioData.put(key, value);
    }
    public Object get(String key) {
        return scenarioData.get(key);
    }
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        return (T) scenarioData.get(key);
    }
}
