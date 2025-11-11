package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.*;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookstoreTraditionalTest {

    static Playwright playwright;
    static Browser browser;

    @BeforeAll
    static void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
        );
    }

    @AfterAll
    static void teardown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    void bookstoreSearchAndAddToCart() {
        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setRecordVideoDir(Paths.get("videos/"))
                        .setRecordVideoSize(1280, 720)
        );
        Page page = context.newPage();

        // === My recorded steps (slightly cleaned) ===
        page.navigate("https://depaul.bncollege.com/");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search")).click();
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search")).fill("earbuds");
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search")).press("Enter");

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Brand")).click();

        page.locator(".facet__list.js-facet-list.js-facet-top-values > li:nth-child(3) > form > label > .facet__list__label > .facet__list__mark > .facet-unchecked > svg").first().click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Color")).click();
        page.locator("label:has-text(\"Black\")").click();

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Price")).click();
        page.locator("#facet-price > .facet__values > .facet__list > li:nth-child(2) > form > label > .facet__list__label > .facet__list__mark > .facet-unchecked > svg").click();

        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("JBL Quantum True Wireless")).click();


        // === Assertions | Test Case 1: Bookstore ===

        // 1) Product name is visible
        assertThat(
                page.getByRole(
                        AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("JBL Quantum True Wireless").setExact(false)
                )
        ).isVisible();

        // 2) SKU visible
        int skuCount = page.getByText("SKU", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(skuCount > 0, "Expected SKU text to be present on the product page");

        // 3) Price visible
        assertThat(page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)))
                .isVisible();

        // 4) Description visible
        assertThat(
                page.getByText("Adaptive noise cancelling", new Page.GetByTextOptions().setExact(false)).first()
        ).isVisible();

        // 5) Add quantity 1 to cart
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to Cart")).click();


        // 6) Assert cart shows "1 Items" in the upper-right
        assertThat(
                page.getByRole(AriaRole.LINK,
                        new Page.GetByRoleOptions().setName("Cart 1 Items").setExact(false))
        ).isVisible();

        // 7) Click the cart icon
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Cart 1 items")).click();


        // === Assertions | Test Case 2: Shopping Cart Page ===

        // AssertThat you are at cart: "Your Shopping Cart"
        assertThat(
                page.getByRole(
                        AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("Your Shopping Cart").setExact(false)
                ).first()
        ).isVisible();

        // AssertThat product name is shown in the cart
        assertThat(
                page.getByText("JBL Quantum True Wireless Noise Cancelling Gaming",
                        new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // AssertThat quantity is 1
        assertThat(
                page.getByText("(1 Item)", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        // AssertThat price is correct for the item
        assertThat(
                page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        page.getByText("FAST In-Store Pickup", new Page.GetByTextOptions().setExact(false)).click();

        // AssertThat sidebar subtotal
        assertThat(
                page.getByText("Subtotal", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // Assert subtotal value is 164.98
        assertThat(
                page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        // Assert that handling fee shows "$3.00"
        assertThat(
                page.getByText("$3.00", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        // Assert that Taxes are "TBD"
        assertThat(
                page.getByText("TBD", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // Assert that estimated total is 167.98
        assertThat(
                page.getByText("$167.98", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // Enter promo code TEST
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Promo Code")).fill("TEST");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Apply")).click();

        // AssertThat promo code reject message is displayed
        assertThat(
                page.getByText("invalid", new Page.GetByTextOptions().setExact(false))
                        .or(page.getByText("not valid", new Page.GetByTextOptions().setExact(false)))
        ).isVisible();

        page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Proceed to Checkout").setExact(false)).nth(1)
                .click();


        // === Assertions | Test Case 3: Create Account Page ===

        // Assert that “Create Account” label is present.
        assertThat(
                page.getByText("Create Account", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        // Select “Proceed as Guest”
        page.getByText("Proceed as Guest", new Page.GetByTextOptions().setExact(false)).click();


        // === Assertions | Test Case 4: Contact Information Page ===

        // AssertThat you are at Contact Information page
        assertThat(
                page.getByText("Contact Information", new Page.GetByTextOptions().setExact(false)).nth(1)
        ).isVisible();

        // Enter a first name, a last name, an email address, a phone number
        page.getByLabel("First Name", new Page.GetByLabelOptions().setExact(false))
                .fill("John");

        page.getByLabel("Last Name", new Page.GetByLabelOptions().setExact(false))
                .fill("Doe");

        page.getByLabel("Email Address", new Page.GetByLabelOptions().setExact(false)).first()
                .fill("john.doe@email.com");

        page.getByLabel("Phone Number", new Page.GetByLabelOptions().setExact(false)).first()
                .fill("7731234567");

        // AssertThat sidebar subtotal (164.98)
        int subtotalCount = page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(subtotalCount > 0, "Expected $164.98 subtotal in the cart summary");

        // AssertThat handling (3.00)
        int handlingCount = page.getByText("$3.00", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(handlingCount > 0, "Expected 3.00 handling fee in the cart summary");

        // AssertThat taxes (value is “TBD”)
        int tbdCount = page.getByText("TBD", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(tbdCount > 0, "Expected 'TBD' taxes in the cart summary");

        // AssertThat estimated total (167.98).
        int estTotalCount = page.getByText("$167.98", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(estTotalCount > 0, "Expected $167.98 estimated total in the cart summary");

        // Click CONTINUE
        page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Continue").setExact(false)).nth(0)
                .click();


        // === Assertions | Test Case 5: Pickup Information ===


        // AssertThat you are on Pickup Information page
        assertThat(
                page.getByText("Pick Up Information", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // AssertThat Contact Information: name, email, and phone are correct
        assertThat(
                page.getByText("John Doe", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        assertThat(
                page.getByText("john.doe@email.com", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        assertThat(
                page.getByText("7731234567", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // AssertThat Pick Up location (DePaul University Loop Campus & SAIC)
        int pickupLocationCount = page.getByText(
                "DePaul University Loop Campus & SAIC",
                new Page.GetByTextOptions().setExact(false)
        ).count();

        Assertions.assertTrue(
                pickupLocationCount > 1,
                "Expected pickup location 'DePaul University Loop Campus & SAIC' to appear on Pickup Information page"
        );

        // AssertThat selected Pickup Person (“I’ll pick them up”)
        assertThat(
                page.getByText("I'll pick them up", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // AssertThat sidebar order summary values
        int pickupSubtotal = page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(pickupSubtotal > 0, "Expected $164.98 subtotal on Pickup Information page");

        int pickupHandling = page.getByText("$3.00", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(pickupHandling > 0, "Expected $3.00 handling on Pickup Information page");

        int pickupTaxes = page.getByText("TBD", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(pickupTaxes > 0, "Expected 'TBD' taxes on Pickup Information page");

        int pickupEstimated = page.getByText("$167.98", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(pickupEstimated > 0, "Expected $167.98 estimated total on Pickup Information page");

        // AssertThat pickup item and price are correct
        int pickupItemCount = page.getByText(
                "JBL Quantum True Wireless",
                new Page.GetByTextOptions().setExact(false)
        ).count();

        Assertions.assertTrue(
                pickupItemCount > 0,
                "Expected pickup item 'JBL Quantum True Wireless' to appear on Pickup Information page"
        );

        assertThat(
                page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).nth(3)
        ).isVisible();

        // Click CONTINUE to go to Payment Information
        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Continue").setExact(false)
        ).click();


        // === Assertions | Test Case 6: Payment Information ===

        // AssertThat you are on Payment Information page
        assertThat(
                page.getByText("Payment Information", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        // AssertThat Sidebar order subtotal (164.98), handling (3.00), taxes (17.22), and total (185.20)
        int subtotalCount2 = page.getByText("$164.98", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(subtotalCount2 > 0, "Expected sidebar subtotal $164.98 on Payment Information page");

        int handlingCount3 = page.getByText("$3.00", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(handlingCount3 > 0, "Expected sidebar handling $3.00 on Payment Information page");

        int taxesCount = page.getByText("$17.22", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(taxesCount > 0, "Expected sidebar taxes $17.22 on Payment Information page");

        int totalCount = page.getByText("$185.20", new Page.GetByTextOptions().setExact(false)).count();
        Assertions.assertTrue(totalCount > 0, "Expected sidebar total $185.20 on Payment Information page");

        // AssertThat pickup item and price are correct
        int pickupItemCount2 = page.getByText(
                "JBL Quantum True Wireless Noise Cancelling Gaming",
                new Page.GetByTextOptions().setExact(false)
        ).count();

        Assertions.assertTrue(
                pickupItemCount2 > 0,
                "Expected pickup item 'JBL Quantum True Wireless Noise Cancelling Gaming' to appear on Pickup Information page"
        );

        int pickupPriceCount = page.getByText(
                "$164.98",
                new Page.GetByTextOptions().setExact(false)
        ).count();

        Assertions.assertTrue(
                pickupPriceCount > 0,
                "Expected pickup item price '$164.98' to appear on Pickup Information page"
        );

        // Click "< BACK TO CART" (upper-right of page)
        page.getByRole(
                AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Back to Cart").setExact(false)
        ).click();


        // === Assertions | Test Case 7: Your Shopping Cart ===

        // AssertThat you are on Your Shopping Cart page
        assertThat(
                page.getByRole(
                        AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("Your Shopping Cart").setExact(false)
                ).first()
        ).isVisible();

        // Delete product from cart
        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Remove product JBL Quantum").setExact(false)
        ).click();

        // AssertThat the cart is now empty
        assertThat(
                page.getByText("Your cart is empty", new Page.GetByTextOptions().setExact(false))
        ).isVisible();

        context.close();
    }
}