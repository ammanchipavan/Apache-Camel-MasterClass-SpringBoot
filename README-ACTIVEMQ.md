Local ActiveMQ (Homebrew): quick start

1) Install and start (already done via Homebrew):

   # Install (if needed)
   brew install activemq

   # Start as a macOS service (restarts at login)
   brew services start activemq

   # Or run in foreground for debugging
   /opt/homebrew/opt/activemq/bin/activemq console

2) Web console

   - URL: http://127.0.0.1:8161/
   - Default credentials in this installation (check `conf/credentials.properties` and `conf/users.properties` in the ActiveMQ installation):
     - `activemq.username=system` / `activemq.password=manager` (component credentials)
     - `admin` / `admin` (web console admin user in `users.properties`)
   - The console may require Basic auth (`ActiveMQRealm`). Use the `admin` user for full access.

3) Stop ActiveMQ

   brew services stop activemq
   # or
   /opt/homebrew/opt/activemq/bin/activemq stop

4) Project integration (dev)

   - The app reads `spring.activemq.broker-url` from Spring Boot properties. For local development, ensure the broker URL is `tcp://localhost:61616`.
   - To run the application with the `dev` profile (see `application-dev.properties`), pass:

     mvn spring-boot:run -Dspring-boot.run.profiles=dev

5) Security note

   - Do NOT expose the ActiveMQ web console or the broker port to untrusted networks without hardening credentials and network protections.
