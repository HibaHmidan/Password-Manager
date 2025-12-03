package model;
import utils.PasswordManagerUtils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * System test class for creating a nested structure and verifying the toString method.
 */
class CategoryTest {

    /**
     * Test Setup: Create the tree structure as described.
     */
    @Test
    void testCategoryTreeStructure() {
        // Create categories and entities
        Category infrastructure = new Category("Infrastructure");

        Category servers = new Category("Servers");
        infrastructure.addChild(servers);

        Category backendServices = new Category("Backend Services");
        servers.addChild(backendServices);

        Entity authService = new Entity("Auth-Service", "Pa55-Auth!");
        backendServices.addChild(authService);

        Entity mainDb = new Entity("Main-DB", "DBadmin_Secure42");
        backendServices.addChild(mainDb);

        Category applications = new Category("Applications");
        infrastructure.addChild(applications);

        Entity mobileApp = new Entity("Mobile-App", "MobApp_Access19");
        applications.addChild(mobileApp);

        Entity webPortal = new Entity("Web-Portal", "WebP0rtal_Token77");
        applications.addChild(webPortal);

        // Test Condition: A tree structure exists
        // Check whether the tree structure is created correctly by verifying toString()
        String result = infrastructure.toString();
        String expected = "Category: Infrastructure\n" +
                "  Category: Servers\n" +
                "    Category: Backend Services\n" +
                "      Entity: Auth-Service\n" +
                "      Entity: Main-DB\n" +
                "  Category: Applications\n" +
                "    Entity: Mobile-App\n" +
                "    Entity: Web-Portal\n";
        assertEquals(expected, result, "The toString method does not return the expected structure.\nExpected:\n" + expected + "\nActual:\n" + result);

        // Test the password validation for each entity
        assertDoesNotThrow(() -> PasswordManagerUtils.isValidPassword(authService.getPassword()));
        assertDoesNotThrow(() -> PasswordManagerUtils.isValidPassword(mainDb.getPassword()));
        assertDoesNotThrow(() -> PasswordManagerUtils.isValidPassword(mobileApp.getPassword()));
        assertDoesNotThrow(() -> PasswordManagerUtils.isValidPassword(webPortal.getPassword()));

        // Test Cleanup: Delete the created object structure (set the lists to null)
        infrastructure.setChildren(null);
        servers.setChildren(null);
        backendServices.setChildren(null);
        applications.setChildren(null);
    }

}
