package com.webexample.Webservice2018n;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "Invalid input value")
public class ShapeToolFaultException extends RuntimeException {

    public ShapeToolFaultException(String message) {
        super(message);
    }
}
