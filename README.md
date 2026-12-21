# api-tests-java

![Tests](https://github.com/Bbed1989/api-tests-java/actions/workflows/tests.yml/badge.svg)

API tests for [Restful-Booker](https://restful-booker.herokuapp.com/apidoc/index.html) written in Java: create, read, update and delete bookings.

**Stack:** Java 21, Maven, TestNG, REST Assured.

## Running the tests

Requires JDK 21 and Maven. Clone the repository and run:

```
mvn test
```

The base URL and credentials are stored in `src/test/resources/config.properties`. Tests also run automatically on every push via GitHub Actions