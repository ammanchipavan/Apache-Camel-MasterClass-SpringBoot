package com.camel.routes;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import com.camel.beans.InboundNameAddress;
import com.camel.processor.NameAddressProcessor;
import org.apache.camel.Exchange;
import java.util.Map;

@Component
public class BatchMessageProcessingRoute extends RouteBuilder {
    @Override
    public void configure() throws Exception {

        from("timer:batch?period=60000")
                .routeId("batchMessageRouteId")
                // Query H2 directly using Camel SQL component (DataSource managed by Spring Boot)
                .to("sql:SELECT ID, NAME, HOUSE_NUMBER, STREET, CITY, PROVINCE, POSTAL_CODE FROM NAME_ADDRESS?dataSource=#dataSource")
                .split(body())
                .log(LoggingLevel.INFO, "Read Row: ${body}")
                // Map SQL result (Map<String,Object>) to InboundNameAddress POJO
                .process(exchange -> {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> row = exchange.getIn().getBody(Map.class);
                    InboundNameAddress in = new InboundNameAddress();
                    if (row.get("ID") instanceof Number) {
                        in.setId(((Number) row.get("ID")).longValue());
                    } else if (row.get("ID") != null) {
                        in.setId(Long.valueOf(row.get("ID").toString()));
                    }
                    in.setName((String) row.get("NAME"));
                    in.setHouseNumber((String) row.get("HOUSE_NUMBER"));
                    in.setStreet((String) row.get("STREET"));
                    in.setCity((String) row.get("CITY"));
                    in.setProvince((String) row.get("PROVINCE"));
                    in.setPostalCode((String) row.get("POSTAL_CODE"));
                    exchange.getIn().setBody(in);
                })
                .process(new NameAddressProcessor())
                .convertBodyTo(String.class)
                .to("file:src/data/output?fileName=outputFile.csv&fileExist=append&appendChars=\\n")
                // Delete the processed row using SQL (consumedId header set by processor)
                .to("sql:DELETE FROM NAME_ADDRESS WHERE ID = :#consumedId?dataSource=#dataSource")
                .end();

    }
}
