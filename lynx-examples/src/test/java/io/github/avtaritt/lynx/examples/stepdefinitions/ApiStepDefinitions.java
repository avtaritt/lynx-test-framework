package io.github.avtaritt.lynx.examples.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.avtaritt.lynx.examples.steps.ApiSteps;

public class ApiStepDefinitions {

    private final ApiSteps api;

    public ApiStepDefinitions(ApiSteps api) {
        this.api = api;
    }

    @Given("a guest booking for {string} costing {int} with deposit paid from {string} to {string}")
    public void prepareBooking(String guestName, int price, String checkin, String checkout) {
        api.prepareBooking(guestName, price, checkin, checkout);
    }

    @Given("the booking {string} from the test data")
    public void prepareBookingFromTestData(String name) {
        api.prepareBookingFromTestData(name);
    }

    @Given("the booking {string} from the test data with a unique last name")
    public void prepareBookingWithUniqueLastName(String name) {
        api.prepareBookingFromTestDataWithUniqueLastName(name);
    }

    @When("I fetch the booking with id {int}")
    public void fetchBookingWithId(int id) {
        api.fetchBookingWithId(id);
    }

    @When("I create a booking with only a first name")
    public void createBookingWithOnlyFirstName() {
        api.createBookingWithOnlyFirstName();
    }

    @When("I send malformed JSON as a new booking")
    public void sendMalformedBooking() {
        api.sendMalformedBooking();
    }

    @When("I try to change the total price to {int} with the token {string}")
    public void changeTotalPriceWithToken(int price, String token) {
        api.changeTotalPriceWithToken(price, token);
    }

    @When("I try to delete the booking without a token")
    public void deleteBookingWithoutToken() {
        api.deleteBookingWithoutToken();
    }

    @When("I search bookings by the guest's name")
    public void searchBookingsByGuestName() {
        api.searchBookingsByGuestName();
    }

    @Then("the search finds the booking")
    public void verifySearchFindsTheBooking() {
        api.verifySearchFindsTheBooking();
    }

    @When("I log in to the shop API with a wrong password")
    public void loginToShopWithWrongPassword() {
        api.loginToShopWithWrongPassword();
    }

    @Given("the booking exists")
    @When("I create the booking")
    public void createBooking() {
        api.createBooking();
    }

    @When("I check the booking service health")
    public void checkBookingServiceHealth() {
        api.checkBookingServiceHealth();
    }

    @When("I fetch the booking by its id")
    public void fetchBookingById() {
        api.fetchBookingById();
    }

    @When("I change the total price to {int} with a valid token")
    public void changeTotalPriceWithToken(int price) {
        api.changeTotalPriceWithToken(price);
    }

    @When("I try to change the total price to {int} without a token")
    public void changeTotalPriceWithoutToken(int price) {
        api.changeTotalPriceWithoutToken(price);
    }

    @When("I change the first name to {string} with a valid token")
    public void changeFirstNameWithToken(String firstName) {
        api.changeFirstNameWithToken(firstName);
    }

    @When("I delete the booking with a valid token")
    public void deleteBookingWithToken() {
        api.deleteBookingWithToken();
    }

    @Then("the booking can be retrieved with exactly the same details")
    public void verifyBookingMatchesWhatWasSent() {
        api.verifyBookingMatchesWhatWasSent();
    }

    @Then("the booking now has a total price of {int} and all other details unchanged")
    public void verifyOnlyTotalPriceChanged(int price) {
        api.verifyOnlyTotalPriceChanged(price);
    }

    @Then("the booking now has the first name {string} and all other details unchanged")
    public void verifyOnlyFirstNameChanged(String firstName) {
        api.verifyOnlyFirstNameChanged(firstName);
    }

    @Then("the booking is unchanged")
    public void verifyBookingUnchanged() {
        api.verifyBookingUnchanged();
    }

    @Then("the booking can no longer be found")
    public void verifyBookingIsGone() {
        api.verifyBookingIsGone();
    }

    @When("I log in to the booking API with valid credentials")
    public void loginToBookerWithValidCredentials() {
        api.loginToBookerWithValidCredentials();
    }

    @When("I log in to the booking API with an incorrect password")
    public void loginToBookerWithWrongPassword() {
        api.loginToBookerWithWrongPassword();
    }

    @Then("the token is accepted for updating a booking")
    public void verifyIssuedTokenCanUpdateBooking() {
        api.verifyIssuedTokenCanUpdateBooking();
    }

    @Then("no token is issued because the credentials are bad")
    public void verifyNoTokenIssued() {
        api.verifyNoTokenIssued();
    }

    @When("I search the product API for {string}")
    public void searchProducts(String name) {
        api.searchProducts(name);
    }

    @When("I search the product API for {string} asking for English")
    public void searchProductsInEnglish(String name) {
        api.searchProductsInEnglish(name);
    }

    @When("I fetch the product catalogue")
    public void fetchProductCatalogue() {
        api.fetchProductCatalogue();
    }

    @Then("the results include {string}")
    public void verifyResultsInclude(String productName) {
        api.verifyResultsInclude(productName);
    }

    @Then("the search returns no products")
    public void verifyNoProductsFound() {
        api.verifyNoProductsFound();
    }

    @Then("every product has a name and a price above zero")
    public void verifyEveryProductHasNameAndPrice() {
        api.verifyEveryProductHasNameAndPrice();
    }

    @Given("a new shop customer is registered through the API")
    public void registerNewCustomer() {
        api.registerNewCustomer();
    }

    @When("the customer logs in through the API")
    public void loginAsCustomer() {
        api.loginAsCustomer();
    }

    @When("I open the customer's basket using the bearer token")
    public void openOwnBasketWithToken() {
        api.openOwnBasketWithToken();
    }

    @When("I open the customer's basket without a token")
    public void openOwnBasketWithoutToken() {
        api.openOwnBasketWithoutToken();
    }

    @Then("the API returns the customer's own basket")
    public void verifyOwnBasketReturned() {
        api.verifyOwnBasketReturned();
    }

    @When("I open the basic auth page as {string} with password {string}")
    public void openBasicAuthPage(String username, String password) {
        api.openBasicAuthPage(username, password);
    }

    @When("I post the login form as {string} with password {string}")
    public void postLoginForm(String username, String password) {
        api.postLoginForm(username, password);
    }

    @Then("the response redirects to {string}")
    public void verifyRedirectTo(String path) {
        api.verifyRedirectTo(path);
    }

    @When("I upload the file {string} through the API")
    public void uploadFile(String fileName) {
        api.uploadFile(fileName);
    }

    @When("I send a HEAD request to the practice site")
    public void sendHeadRequest() {
        api.sendHeadRequestToPracticeSite();
    }
}
