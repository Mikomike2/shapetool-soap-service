package com.webexample.Webservice2018n;

import com.shapetool.generated.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@Endpoint
public class ShapeToolEndpoint {

    private static final String NAMESPACE = "http://shapetool.example.com/shapes";

    // Circle: area = PI * r^2
    @PayloadRoot(namespace = NAMESPACE, localPart = "CircleAreaRequest")
    @ResponsePayload
    public CircleAreaResponse circleArea(@RequestPayload CircleAreaRequest request) {
        validatePositive(request.getRadius(), "radius");
        CircleAreaResponse response = new CircleAreaResponse();
        response.setArea(Math.PI * request.getRadius() * request.getRadius());
        return response;
    }

    // Square: area = side^2
    @PayloadRoot(namespace = NAMESPACE, localPart = "SquareAreaRequest")
    @ResponsePayload
    public SquareAreaResponse squareArea(@RequestPayload SquareAreaRequest request) {
        validatePositive(request.getSide(), "side");
        SquareAreaResponse response = new SquareAreaResponse();
        response.setArea(request.getSide() * request.getSide());
        return response;
    }

    // Rectangle: area = length * width
    @PayloadRoot(namespace = NAMESPACE, localPart = "RectangleAreaRequest")
    @ResponsePayload
    public RectangleAreaResponse rectangleArea(@RequestPayload RectangleAreaRequest request) {
        validatePositive(request.getLength(), "length");
        validatePositive(request.getWidth(), "width");
        RectangleAreaResponse response = new RectangleAreaResponse();
        response.setArea(request.getLength() * request.getWidth());
        return response;
    }

    // Parallelogram: area = base * height
    @PayloadRoot(namespace = NAMESPACE, localPart = "ParallelogramAreaRequest")
    @ResponsePayload
    public ParallelogramAreaResponse parallelogramArea(@RequestPayload ParallelogramAreaRequest request) {
        validatePositive(request.getBase(), "base");
        validatePositive(request.getHeight(), "height");
        ParallelogramAreaResponse response = new ParallelogramAreaResponse();
        response.setArea(request.getBase() * request.getHeight());
        return response;
    }

    // Triangle: area = 0.5 * base * height
    @PayloadRoot(namespace = NAMESPACE, localPart = "TriangleAreaRequest")
    @ResponsePayload
    public TriangleAreaResponse triangleArea(@RequestPayload TriangleAreaRequest request) {
        validatePositive(request.getBase(), "base");
        validatePositive(request.getHeight(), "height");
        TriangleAreaResponse response = new TriangleAreaResponse();
        response.setArea(0.5 * request.getBase() * request.getHeight());
        return response;
    }

    // Validation helper — throws SOAP Fault on invalid input
    private void validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new ShapeToolFaultException(
                "Invalid value for '" + fieldName + "': must be greater than zero. Got: " + value
            );
        }
    }
}
