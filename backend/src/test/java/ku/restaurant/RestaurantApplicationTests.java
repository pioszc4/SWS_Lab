package ku.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Use the H2 "test" profile so the test does not need the PostgreSQL container
@SpringBootTest
@ActiveProfiles("test")
class RestaurantApplicationTests {

	@Test
	void contextLoads() {
	}

}
