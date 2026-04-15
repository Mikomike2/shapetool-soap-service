# ShapeTool SOAP Web Service — Project Documentation

## 1. Overview

ShapeTool is a contract-first SOAP web service built with Java 21 and Spring Boot 3.2.5 (Spring-WS). It calculates the area of five geometric shapes: Circle, Square, Rectangle, Parallelogram, and Triangle. It follows document/literal style messaging and validates all inputs against an XSD schema.

---

## 2. Design Decisions

The service was built using a contract-first approach. The XSD schema was written first, and all Java request/response classes were generated from it using the `jaxb2-maven-plugin`. This guarantees the message structure is strictly defined before any code is written, making the contract independent of the implementation.

Spring Boot was chosen because it provides an embedded Tomcat server and auto-configuration with no external server setup required. Spring-WS was used on top of it for SOAP support, including automatic WSDL generation, payload routing, and fault handling.

---

## 3. Schema Structure

File: `src/main/resources/schemas/shapetool.xsd`

A custom simple type called `positiveDouble` is defined using `xs:restriction` on `xs:double` with `xs:minExclusive value="0"`. This enforces that all dimension inputs must be strictly greater than zero at the schema level.

Each operation has its own dedicated request element and response element:

| Operation         | Request Inputs  | Response Output |
|-------------------|-----------------|-----------------|
| circleArea        | radius          | area            |
| squareArea        | side            | area            |
| rectangleArea     | length, width   | area            |
| parallelogramArea | base, height    | area            |
| triangleArea      | base, height    | area            |

All input fields use the `positiveDouble` type. All response fields use `xs:double`. The schema uses `elementFormDefault="qualified"` which means namespace prefixes are required on all elements in SOAP messages.

---

## 4. Namespace Usage

The target namespace defined in the XSD is:

```
http://shapetool.example.com/shapes
```

This namespace is referenced consistently in three places:

- In `shapetool.xsd` as `targetNamespace`
- In `WebServiceConfig.java` via `def.setTargetNamespace()`
- In `ShapeToolEndpoint.java` in every `@PayloadRoot(namespace = NAMESPACE)` annotation

All three must match exactly. If they differ, Spring-WS cannot route incoming SOAP messages to the correct endpoint method. In Postman requests, the namespace is declared as `xmlns:sh="http://shapetool.example.com/shapes"` and all request elements are prefixed with `sh:`.

---

## 5. Validation Strategy

Two layers of validation are applied:

1. XSD-level: The `positiveDouble` restriction rejects zero and negative values before the request reaches any Java code. Spring-WS validates the incoming XML against the schema automatically.
2. Java-level: The `validatePositive()` method in `ShapeToolEndpoint` checks each input value again. If a value is less than or equal to zero, it throws `ShapeToolFaultException`. This acts as a safety net in case schema validation is bypassed or the service is called without schema enforcement.

---

## 6. Service Operation Design

Each shape operation follows the same pattern:

1. Spring-WS receives a SOAP request and matches it to a method using `@PayloadRoot`
2. The XML payload is deserialized into a generated Java request object via `@RequestPayload`
3. The endpoint method validates the inputs
4. The area is calculated using the appropriate formula
5. The result is set on a generated response object and returned with `@ResponsePayload`
6. Spring-WS serializes the response back to XML and wraps it in a SOAP envelope

Formulas used:

| Shape         | Formula             |
|---------------|---------------------|
| Circle        | PI × radius²        |
| Square        | side²               |
| Rectangle     | length × width      |
| Parallelogram | base × height       |
| Triangle      | 0.5 × base × height |

The Java classes used in the endpoint (`CircleAreaRequest`, `CircleAreaResponse`, etc.) are generated automatically by the `jaxb2-maven-plugin` during the Maven `generate-sources` phase. Output is placed in `target/generated-sources/xjc/com/shapetool/generated/`.

---

## 7. Error Handling Mechanism

Error handling uses the standard SOAP Fault mechanism. `ShapeToolFaultException` extends `RuntimeException` and is annotated with:

```java
@SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "Invalid input value")
```

When this exception is thrown, Spring-WS intercepts it and automatically generates a SOAP Fault response:

```xml
<soapenv:Fault>
    <faultcode>soapenv:Client</faultcode>
    <faultstring>Invalid input value</faultstring>
</soapenv:Fault>
```

`faultcode: Client` indicates the error was caused by bad input from the caller. The endpoint method only throws the exception — Spring-WS handles the rest.

---

## 8. WSDL Generation

The WSDL is not written manually. It is generated at runtime by Spring-WS through the `DefaultWsdl11Definition` bean in `WebServiceConfig.java`. The bean is named `"shapetool"` which makes it accessible at:

```
http://localhost:8080/ws/shapetool.wsdl
```

The WSDL describes all 5 operations, their input/output message types, port type `ShapeToolPort`, SOAP 1.1 binding, and the endpoint location.

---

## 9. How to Run

```powershell
.\mvnw.cmd spring-boot:run
```

Then open: `http://localhost:8080/ws/shapetool.wsdl`

---

## 10. How to Test (Postman)

1. Set method to `POST`, URL to `http://localhost:8080/ws`
2. Set Body to `raw` / `XML`
3. Paste a SOAP envelope from `docs/sample-soap-messages.xml`
4. Send and verify the area in the response
5. Test with a negative value to verify the SOAP Fault response
