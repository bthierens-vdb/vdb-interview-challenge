# TO DO

DO NOT SHARE THIS FILE WITH APPLICANT - defeats the purpose

## Problems

- multiple beans found for interface UrlShortenerService
  - Solution: mark the correct as `@Primary`, or add a `@Qualifier somewhere`
- Maven compilation does not work because the pom is set to Java 11 and we use later API's (records and stream API)
  - Solution: fix version in pom (preferred) / or update code
- Bad Spring Repository setup
  - fix the JpaRepository interface extension
- provide a working docker-compose file to start MySQL / Elastic (+ the app)
- MySQL connection does not work
  - Solution: we're not using the default port but 3308 in the connection-string so the mysql docker needs to reflect that

## Todo's

- Update the Elastic templated indexing code to use the Elastic Java DSL instead