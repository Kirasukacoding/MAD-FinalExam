package com.example.finalexam;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
public class ExampleUnitTest {
    @Test
    public void discountDate_isCorrect() {
        assertTrue(DateUtil.isInRange("2024-12-12", "2024-12-12", "2024-12-12"));
        assertFalse(DateUtil.isInRange("2024-12-11", "2024-12-12", "2024-12-12"));
        assertFalse(DateUtil.isInRange("2024-12-13", "2024-12-12", "2024-12-12"));
        assertEquals("12-12-2024", DateUtil.toDisplay("2024-12-12"));
    }
    @Test
    public void discountPrice_isCorrect() {
        Product product = new Product();
        product.price = 15000;
        product.discountPercent = 10;
        assertEquals(13500, product.getDiscountPrice(), 0.01);
    }
}
