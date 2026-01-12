package com.camel.routes;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.stereotype.Component;

import com.camel.beans.InboundNameAddress;

import jakarta.jms.JMSException;
import java.net.ConnectException;

@Component
public class NewRestRoute extends RouteBuilder {
    @Override
    public void configure() throws Exception {

        // use platform-http to integrate with the embedded Spring Boot web server instead of Camel Jetty
        restConfiguration().component("platform-http").host("0.0.0.0").port(8080).bindingMode(RestBindingMode.json).enableCORS(true);

        onException(JMSException.class)
                .handled(true)
                .log(LoggingLevel.INFO, "JMS connection could not be established");

        onException(ConnectException.class)
                .handled(true)
                .log(LoggingLevel.INFO, "JMS connection could not be established");

        rest("masterclass")
                .produces("application/json")
                .post("nameAddress").type(InboundNameAddress.class).to("direct:handleRestNameAddress");

        from("direct:handleRestNameAddress")
                .routeId("newRestRouteId")
                .log(LoggingLevel.INFO, String.valueOf(simple("${body}")))
                .to("direct:persistMessage")
                .wireTap("seda:sendToQueue")
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(200))
                .transform().simple("Message Processed: ${body}");



        from("direct:persistMessage")
                .routeId("persistMessageRouteId")
                // usePersist=true ensures EntityManager.persist() is used so
                // the database-generated identity value is correctly applied
                // and Hibernate does not attempt to insert a NULL id.
                .to("jpa:"+InboundNameAddress.class.getName()+"?usePersist=true");

        // In dev we use a SEDA queue to decouple and allow a separate consumer
        // The actual consumer is implemented in `QueueMessageReceiver` so
        // we do not define another consumer here to avoid multiple consumers
        // for the same endpoint which is not allowed.

    }
}
