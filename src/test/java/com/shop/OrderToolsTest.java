package com.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderToolsTest {

    @Test
    void exactOrderOnly() {

        var tools = new OrderTools();

        assertEquals(
                "Shipped via BlueVan",
                tools.orderStatus("A17")
        );

        assertEquals(
                "Order not found",
                tools.orderStatus("A18")
        );
    }
}