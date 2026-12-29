package com.shop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;


public class OrderTools {

    private static final Logger LOG = LoggerFactory.getLogger(OrderTools.class);

    @Tool(description = """
            Look up shipment status by exact order ID.
            Example order ID A17.
            """)
    public String orderStatus(String id) {
        LOG.info("Executing orderStatus");

        return "A17".equals(id)
                ? "Shipped via BlueVan"
                : "Order not found";
    }
}
