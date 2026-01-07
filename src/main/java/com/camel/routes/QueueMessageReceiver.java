package com.camel.routes;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class QueueMessageReceiver extends RouteBuilder {
    @Override
    public void configure() throws Exception {

         from("seda:sendToQueue")
             .routeId("sendToQueueRouteId")
             .log(LoggingLevel.INFO, "[dev] Received queued message: ${body}")
             // In development we simply log received messages and forward
             // to the ActiveMQ queue if available. In production this route
             // would be replaced by a proper JMS consumer against the broker.
             .to("activemq:queue:nameaddressqueue");
    }
}
