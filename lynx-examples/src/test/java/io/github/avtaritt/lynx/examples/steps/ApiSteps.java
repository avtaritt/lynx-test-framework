package io.github.avtaritt.lynx.examples.steps;

import io.github.avtaritt.lynx.api.ApiClient;
import io.github.avtaritt.lynx.api.ApiResponse;
import io.github.avtaritt.lynx.api.AuthStrategy;
import io.github.avtaritt.lynx.bdd.TestContext;
import io.github.avtaritt.lynx.core.LynxConfig;
import io.github.avtaritt.lynx.core.TestData;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ApiSteps {

    public record Booking(String firstname, String lastname, int totalprice, boolean depositpaid,
                          BookingDates bookingdates, String additionalneeds) {

        public Booking withTotalPrice(int newPrice) {
            return new Booking(firstname, lastname, newPrice, depositpaid, bookingdates, additionalneeds);
        }

        public Booking withFirstName(String newFirstName) {
            return new Booking(newFirstName, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
        }

        public Booking withLastName(String newLastName) {
            return new Booking(firstname, newLastName, totalprice, depositpaid, bookingdates, additionalneeds);
        }
    }

    public record BookingDates(String checkin, String checkout) {
    }

    public record CreatedBooking(int bookingid, Booking booking) {
    }

    private static final AuthStrategy.TokenCache BOOKER_TOKEN =
            AuthStrategy.cacheToken(ApiSteps::fetchBookerToken, Duration.ofMinutes(10));
    private static final String CUSTOMER_PASSWORD = "Lynx-Pass-2026";

    private final TestContext context;
    private final ApiClient booker = ApiClient.forService("booker");
    private final ApiClient shop = ApiClient.forService("juiceshop");
    private final ApiClient practice = ApiClient.forService("practice");

    private Booking booking;
    private Integer bookingId;
    private String customerEmail;
    private String customerToken;
    private int customerBasketId;

    public ApiSteps(TestContext context) {
        this.context = context;
    }

    public void prepareBooking(String guestName, int price, String checkin, String checkout) {
        String[] names = guestName.split(" ", 2);
        booking = new Booking(names[0], names.length > 1 ? names[1] : "", price, true,
                new BookingDates(checkin, checkout), "Breakfast");
    }

    public void prepareBookingFromTestData(String name) {
        booking = TestData.readJsonEntry("testdata/bookings.json", name, Booking.class);
    }

    public void prepareBookingFromTestDataWithUniqueLastName(String name) {
        prepareBookingFromTestData(name);
        booking = booking.withLastName(booking.lastname() + "-" + TestData.randomText(8));
    }

    public void createBooking() {
        ApiResponse response = booker.post("/booking", booking)
                .verifyStatus(200)
                .verifyMatchesSchema("schemas/booking-created.json");
        CreatedBooking created = response.getBodyAs(CreatedBooking.class);
        assertThat(created.bookingid()).as("new booking id").isPositive();
        assertThat(created.booking()).as("booking returned on creation").isEqualTo(booking);
        bookingId = created.bookingid();
        int createdId = bookingId;
        context.addCleanup("delete booking " + createdId, () -> bookerWithToken().delete("/booking/" + createdId));
        context.setResponse(response);
    }

    public void checkBookingServiceHealth() {
        context.setResponse(booker.get("/ping"));
    }

    public void fetchBookingById() {
        context.setResponse(booker.request().pathParam("id", bookingId).get("/booking/{id}"));
    }

    public void changeTotalPriceWithToken(int price) {
        Booking changed = booking.withTotalPrice(price);
        ApiResponse response = bookerWithToken().put("/booking/" + bookingId, changed)
                .verifyStatus(200)
                .verifyBodyEquals(Booking.class, changed);
        booking = changed;
        context.setResponse(response);
    }

    public void changeTotalPriceWithoutToken(int price) {
        context.setResponse(booker.put("/booking/" + bookingId, booking.withTotalPrice(price)));
    }

    public void changeFirstNameWithToken(String firstName) {
        ApiResponse response = bookerWithToken().patch("/booking/" + bookingId, Map.of("firstname", firstName))
                .verifyStatus(200)
                .verifyValue("firstname", firstName);
        booking = booking.withFirstName(firstName);
        context.setResponse(response);
    }

    public void deleteBookingWithToken() {
        context.setResponse(bookerWithToken().delete("/booking/" + bookingId));
    }

    public void fetchBookingWithId(int id) {
        context.setResponse(booker.get("/booking/" + id));
    }

    public void createBookingWithOnlyFirstName() {
        context.setResponse(booker.post("/booking", Map.of("firstname", "Asha")));
    }

    public void sendMalformedBooking() {
        context.setResponse(booker.request().contentType("application/json").body("{\"firstname\": ").post("/booking"));
    }

    public void changeTotalPriceWithToken(int price, String token) {
        context.setResponse(booker.withAuth(AuthStrategy.cookie("token", () -> token))
                .put("/booking/" + bookingId, booking.withTotalPrice(price)));
    }

    public void deleteBookingWithoutToken() {
        context.setResponse(booker.delete("/booking/" + bookingId));
    }

    public void searchBookingsByGuestName() {
        context.setResponse(booker.getWithQuery("/booking",
                Map.of("firstname", booking.firstname(), "lastname", booking.lastname())));
    }

    public void verifySearchFindsTheBooking() {
        context.getResponse().verifyStatus(200).verifyListContains("bookingid", bookingId);
    }

    public void verifyBookingMatchesWhatWasSent() {
        fetchBooking().verifyStatus(200).verifyBodyEquals(Booking.class, booking);
    }

    public void verifyOnlyTotalPriceChanged(int price) {
        fetchBooking().verifyBodyEquals(Booking.class, booking.withTotalPrice(price));
    }

    public void verifyOnlyFirstNameChanged(String firstName) {
        fetchBooking().verifyBodyEquals(Booking.class, booking.withFirstName(firstName));
    }

    public void verifyBookingUnchanged() {
        fetchBooking().verifyBodyEquals(Booking.class, booking);
    }

    public void verifyBookingIsGone() {
        fetchBooking().verifyStatus(404);
    }

    public void loginToBookerWithValidCredentials() {
        context.setResponse(loginToBooker(LynxConfig.get("booker.username"), LynxConfig.get("booker.password")));
    }

    public void loginToBookerWithWrongPassword() {
        context.setResponse(loginToBooker(LynxConfig.get("booker.username"), "definitely-not-the-password"));
    }

    public void verifyIssuedTokenCanUpdateBooking() {
        String token = context.getResponse().verifyValuePresent("token").getValue("token");
        prepareBooking("Token Check", 100, "2026-12-10", "2026-12-11");
        createBooking();
        Booking changed = booking.withTotalPrice(101);
        booker.withAuth(AuthStrategy.cookie("token", () -> token)).put("/booking/" + bookingId, changed)
                .verifyStatus(200);
        fetchBooking().verifyBodyEquals(Booking.class, changed);
    }

    public void verifyNoTokenIssued() {
        context.getResponse().verifyValueAbsent("token").verifyValue("reason", "Bad credentials");
    }

    public void searchProducts(String name) {
        context.setResponse(shop.getWithQuery("/rest/products/search", Map.of("q", name)));
    }

    public void searchProductsInEnglish(String name) {
        context.setResponse(shop.get("/rest/products/search", Map.of("Accept-Language", "en"), Map.of("q", name)));
    }

    public void fetchProductCatalogue() {
        context.setResponse(shop.get("/api/Products"));
    }

    public List<String> getProductNames(String searchTerm) {
        return shop.getWithQuery("/rest/products/search", Map.of("q", searchTerm))
                .verifyStatus(200)
                .getList("data.name", String.class);
    }

    public void verifyResultsInclude(String productName) {
        context.getResponse().verifyStatus(200).verifyValue("status", "success").verifyListContains("data.name", productName);
    }

    public void verifyNoProductsFound() {
        context.getResponse().verifyStatus(200).verifyListSize("data", 0);
    }

    public void verifyEveryProductHasNameAndPrice() {
        ApiResponse response = context.getResponse().verifyStatus(200);
        List<String> names = response.getList("data.name", String.class);
        List<Object> prices = response.getList("data.price");
        assertThat(names).isNotEmpty().allSatisfy(name -> assertThat(name).isNotBlank());
        assertThat(prices).hasSameSizeAs(names)
                .allSatisfy(price -> assertThat(((Number) price).doubleValue()).isPositive());
    }

    public void registerNewCustomer() {
        customerEmail = TestData.randomEmail();
        shop.post("/api/Users", Map.of("email", customerEmail, "password", CUSTOMER_PASSWORD,
                        "passwordRepeat", CUSTOMER_PASSWORD))
                .verifyStatus(201)
                .verifyValue("data.email", customerEmail);
    }

    public void loginAsCustomer() {
        ApiResponse login = shop.post("/rest/user/login", Map.of("email", customerEmail, "password", CUSTOMER_PASSWORD))
                .verifyStatus(200)
                .verifyValuePresent("authentication.token")
                .verifyMatchesSchema("schemas/shop-login.json")
                .verifyValue("authentication.umail", customerEmail);
        customerToken = login.getValue("authentication.token");
        customerBasketId = login.getInt("authentication.bid");
    }

    public void loginToShopWithWrongPassword() {
        context.setResponse(shop.post("/rest/user/login", Map.of("email", "admin@juice-sh.op", "password", "wrong")));
    }

    public void openOwnBasketWithToken() {
        context.setResponse(customerShop().get("/rest/basket/" + customerBasketId));
    }

    public void openOwnBasketWithoutToken() {
        context.setResponse(shop.get("/rest/basket/" + customerBasketId));
    }

    public void verifyOwnBasketReturned() {
        context.getResponse().verifyStatus(200).verifyValue("data.id", customerBasketId);
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerPassword() {
        return CUSTOMER_PASSWORD;
    }

    public void openBasicAuthPage(String username, String password) {
        context.setResponse(practice.withAuth(AuthStrategy.basic(username, password)).get("/basic_auth"));
    }

    public void postLoginForm(String username, String password) {
        context.setResponse(practice.request()
                .noRedirects()
                .formParam("username", username)
                .formParam("password", password)
                .post("/authenticate"));
    }

    public void verifyRedirectTo(String path) {
        context.getResponse().verifyStatusIsRedirect().verifyHeaderContains("Location", path);
    }

    public void uploadFile(String fileName) {
        context.setResponse(practice.uploadFile("/upload", "file",
                TestData.createTempFile(fileName, "Uploaded by Lynx").toFile()));
    }

    public void sendHeadRequestToPracticeSite() {
        context.setResponse(practice.head("/"));
    }

    private ApiClient customerShop() {
        return shop.withAuth(AuthStrategy.bearer(customerToken));
    }

    private ApiResponse fetchBooking() {
        return booker.get("/booking/" + bookingId);
    }

    private ApiClient bookerWithToken() {
        return booker.withAuth(AuthStrategy.cookie("token", BOOKER_TOKEN));
    }

    private ApiResponse loginToBooker(String username, String password) {
        return booker.post("/auth", Map.of("username", username, "password", password));
    }

    private static String fetchBookerToken() {
        return ApiClient.forService("booker")
                .post("/auth", Map.of("username", LynxConfig.get("booker.username"),
                        "password", LynxConfig.get("booker.password")))
                .verifyValuePresent("token")
                .getValue("token");
    }
}
