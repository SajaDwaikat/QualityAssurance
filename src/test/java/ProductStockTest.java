package test.java;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ProductStockTest {

    private ProductStock stock;


    @BeforeAll
    static void beforeAll() {
        System.out.println("Starting ProductStock test suite...");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("Finished ProductStock test suite.");
    }

    @BeforeEach
    void setUp() {
        // initialOnHand = 10, reorderThreshold = 5, maxCapacity = 100
        stock = new ProductStock("P-001", "WH-1-A3", 10, 5, 100);
    }

    @AfterEach
    void tearDown() {
        System.out.println("Test finished. Current stock: " + stock);
    }


    @Test
    @Tag("sanity")
    @DisplayName("Constructor creates valid ProductStock with correct parameters")
    void constructor_validParameters_createsObject() {
        ProductStock ps = new ProductStock("P-100", "LOC-1", 20, 5, 50);

        assertAll(
                () -> assertEquals("P-100", ps.getProductId()),
                () -> assertEquals("LOC-1", ps.getLocation()),
                () -> assertEquals(20, ps.getOnHand()),
                () -> assertEquals(0, ps.getReserved()),
                () -> assertEquals(5, ps.getReorderThreshold()),
                () -> assertEquals(50, ps.getMaxCapacity())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects blank productId")
    void constructor_blankProductId_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("   ", "LOC-1", 10, 5, 50)
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects null location")
    void constructor_nullLocation_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("P-101", null, 10, 5, 50)
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects negative initialOnHand")
    void constructor_negativeInitialOnHand_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("P-102", "LOC-1", -1, 5, 50)
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects negative reorderThreshold")
    void constructor_negativeReorderThreshold_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("P-103", "LOC-1", 10, -1, 50)
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects non-positive maxCapacity")
    void constructor_nonPositiveMaxCapacity_throwsException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->
                        new ProductStock("P-104", "LOC-1", 10, 5, 0)
                ),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        new ProductStock("P-105", "LOC-1", 10, 5, -10)
                )
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor rejects initialOnHand greater than maxCapacity")
    void constructor_initialOnHandGreaterThanMaxCapacity_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new ProductStock("P-106", "LOC-1", 60, 5, 50)
        );
    }


    @Test
    @Tag("sanity")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("addStock increases onHand for valid positive amount")
    void addStock_validAmount_increasesOnHand() {
        stock.addStock(15);
        assertEquals(25, stock.getOnHand());
        assertEquals(25, stock.getAvailable());
    }

    @Test
    @Tag("regression")
    @DisplayName("addStock rejects non-positive amount")
    void addStock_nonPositiveAmount_throwsException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.addStock(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.addStock(-5))
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("addStock rejects exceeding maxCapacity")
    void addStock_exceedMaxCapacity_throwsException() {
        // onHand = 10, maxCapacity = 100, adding 100 → 110 > 100
        assertThrows(IllegalStateException.class, () -> stock.addStock(100));
    }

    @ParameterizedTest
    @Tag("sanity")
    @ValueSource(ints = {1, 5, 10})
    @DisplayName("addStock works for multiple positive amounts (parameterized)")
    void addStock_multipleValidAmounts_increaseOnHand(int amount) {
        int before = stock.getOnHand();
        stock.addStock(amount);
        assertEquals(before + amount, stock.getOnHand());
    }


    @Test
    @Tag("sanity")
    @DisplayName("reserve reduces available and increases reserved when amount is valid")
    void reserve_validAmount_updatesReservedAndAvailable() {
        stock.reserve(5);

        assertAll(
                () -> assertEquals(10, stock.getOnHand()),
                () -> assertEquals(5, stock.getReserved()),
                () -> assertEquals(5, stock.getAvailable())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("reserve rejects amount greater than available")
    void reserve_amountGreaterThanAvailable_throwsException() {
        assertThrows(IllegalStateException.class, () -> stock.reserve(11));
    }

    @Test
    @Tag("regression")
    @DisplayName("reserve rejects non-positive amount")
    void reserve_nonPositiveAmount_throwsException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.reserve(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.reserve(-3))
        );
    }

    @Test
    @Tag("sanity")
    @DisplayName("releaseReservation decreases reserved when amount is valid")
    void releaseReservation_validAmount_decreasesReserved() {
        stock.reserve(7);
        stock.releaseReservation(4);

        assertAll(
                () -> assertEquals(10, stock.getOnHand()),
                () -> assertEquals(3, stock.getReserved()),
                () -> assertEquals(7, stock.getAvailable())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("releaseReservation rejects amount greater than reserved")
    void releaseReservation_amountGreaterThanReserved_throwsException() {
        stock.reserve(5);
        assertThrows(IllegalStateException.class, () -> stock.releaseReservation(6));
    }


    @Test
    @Tag("sanity")
    @DisplayName("shipReserved reduces both onHand and reserved for valid amount")
    void shipReserved_validAmount_updatesOnHandAndReserved() {
        stock.reserve(6);           // onHand = 10, reserved = 6, available = 4
        stock.shipReserved(4);      // نشحن 4 من الـ 6

        assertAll(
                () -> assertEquals(6, stock.getOnHand()),
                () -> assertEquals(2, stock.getReserved()),
                () -> assertEquals(4, stock.getAvailable())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("shipReserved rejects amount greater than reserved")
    void shipReserved_amountGreaterThanReserved_throwsException() {
        stock.reserve(5);
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(6));
    }


    @Test
    @Tag("sanity")
    @DisplayName("removeDamaged reduces onHand for valid amount")
    void removeDamaged_validAmount_reducesOnHand() {
        stock.removeDamaged(3);
        assertEquals(7, stock.getOnHand());
        assertEquals(7, stock.getAvailable());
    }

    @Test
    @Tag("regression")
    @DisplayName("removeDamaged rejects amount greater than onHand")
    void removeDamaged_amountGreaterThanOnHand_throwsException() {
        assertThrows(IllegalStateException.class, () -> stock.removeDamaged(11));
    }

    @Test
    @Tag("regression")
    @DisplayName("removeDamaged adjusts reserved if it becomes greater than onHand")
    void removeDamaged_adjustsReservedToNotExceedOnHand() {
        stock.reserve(8);          // onHand = 10, reserved = 8
        stock.removeDamaged(5);    // onHand = 5, reserved يجب أن يُقص إلى 5

        assertAll(
                () -> assertEquals(5, stock.getOnHand()),
                () -> assertEquals(5, stock.getReserved()),
                () -> assertEquals(0, stock.getAvailable())
        );
    }


    @Test
    @Tag("sanity")
    @DisplayName("isReorderNeeded returns true when available < reorderThreshold")
    void isReorderNeeded_returnsTrue_whenAvailableBelowThreshold() {
        // threshold = 5, available = 10 حالياً
        stock.reserve(6); // available = 4 < 5
        assertTrue(stock.isReorderNeeded());
    }

    @Test
    @Tag("sanity")
    @DisplayName("isReorderNeeded returns false when available >= reorderThreshold")
    void isReorderNeeded_returnsFalse_whenAvailableAtOrAboveThreshold() {
        // initial: available = 10, threshold = 5
        assertFalse(stock.isReorderNeeded());

        stock.reserve(5); // available = 5 == threshold
        assertFalse(stock.isReorderNeeded());
    }


    @Test
    @Tag("sanity")
    @DisplayName("updateReorderThreshold accepts valid non-negative value <= maxCapacity")
    void updateReorderThreshold_validValue_updatesField() {
        stock.updateReorderThreshold(20);
        assertEquals(20, stock.getReorderThreshold());
    }

    @Test
    @Tag("regression")
    @DisplayName("updateReorderThreshold rejects negative or greater than maxCapacity")
    void updateReorderThreshold_invalidValues_throwException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(101)) // maxCapacity = 100
        );
    }

    @Test
    @Tag("sanity")
    @DisplayName("updateMaxCapacity accepts value >= onHand and > 0")
    void updateMaxCapacity_validValue_updatesField() {
        stock.updateMaxCapacity(200);
        assertEquals(200, stock.getMaxCapacity());
    }

    @Test
    @Tag("regression")
    @DisplayName("updateMaxCapacity rejects non-positive or less than onHand")
    void updateMaxCapacity_invalidValues_throwException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0)),
                () -> assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(5)) // onHand = 10
        );
    }

    @Disabled("Future scenario: business rule change for dynamic capacity handling")
    @Test
    @DisplayName("TODO: behavior when maxCapacity is decreased after reservations")
    void futureBehavior_maxCapacityDecreaseScenario() {
    }
}
