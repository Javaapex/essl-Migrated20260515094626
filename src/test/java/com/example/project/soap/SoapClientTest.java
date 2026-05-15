```java
package com.example.project.soap;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import com.example.project.soap.model.Log;
import jakarta.xml.soap.SOAPConnectionFactory;
import jakarta.xml.soap.SOAPConnection;
import jakarta.xml.soap.SOAPMessage;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private static final String SOAP_URL = "http://192.168.0.100:90/iclock/WebAPIService.asmx";
    private static final String SOAP_ACTION = "http://tempuri.org/GetTransactionsLog";
    private static final String USERNAME = "dummy";
    private static final String PASSWORD = "Dummy@123";
    private static final String SERIAL_NUMBER = "JJA1251900136";

    @Mock
    private SOAPConnectionFactory soapConnectionFactory;

    @Mock
    private SOAPConnection soapConnection;

    @Mock
    private MessageFactory messageFactory;

    @InjectMocks
    private SoapClient soapClient;

    private PrintStream originalOut;

    @BeforeEach
    public void setup() {
        originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        ReflectionTestUtils.setField(soapClient, "SOAP_URL", SOAP_URL);
        ReflectionTestUtils.setField(soapClient, "SOAP_ACTION", SOAP_ACTION);
        ReflectionTestUtils.setField(soapClient, "USERNAME", USERNAME);
        ReflectionTestUtils.setField(soapClient, "PASSWORD", PASSWORD);
        ReflectionTestUtils.setField(soapClient, "SERIAL_NUMBER", SERIAL_NUMBER);
    }

    @Test
    public void testCallSoap_ValidDates_ReturnsSoapResponse() throws Exception {
        // Arrange
        String fromDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        String toDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        when(soapConnectionFactory.newInstance()).thenReturn(soapConnectionFactory);
        when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });
        when(soapConnection.call(any(SOAPMessage.class), anyString())).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act
        SOAPMessage response = soapClient.callSoap(fromDate, toDate);

        // Assert
        assertThat(response).isNotNull();
    }

    @Test
    public void testCallSoap_NullFromDate_ThrowsException() {
        // Arrange
        String fromDate = null;
        String toDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        when(soapConnectionFactory.newInstance()).thenReturn(soapConnectionFactory);
        when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });
        when(soapConnection.call(any(SOAPMessage.class), anyString())).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act and Assert
        assertThrows(Exception.class, () -> soapClient.callSoap(fromDate, toDate));
    }

    @Test
    public void testCallSoap_EmptyToDateTime_ThrowsException() {
        // Arrange
        String fromDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        String toDate = "";
        when(soapConnectionFactory.newInstance()).thenReturn(soapConnectionFactory);
        when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });
        when(soapConnection.call(any(SOAPMessage.class), anyString())).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act and Assert
        assertThrows(Exception.class, () -> soapClient.callSoap(fromDate, toDate));
    }

    @Test
    public void testBuildRequest_ValidDates_ReturnsSoapMessage() throws Exception {
        // Arrange
        String fromDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        String toDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        when(messageFactory.newInstance()).thenReturn(messageFactory);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act
        SOAPMessage message = soapClient.buildRequest(fromDate, toDate);

        // Assert
        assertThat(message).isNotNull();
    }

    @Test
    public void testBuildRequest_NullFromDateTime_ThrowsException() {
        // Arrange
        String fromDate = null;
        String toDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        when(messageFactory.newInstance()).thenReturn(messageFactory);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act and Assert
        assertThrows(Exception.class, () -> soapClient.buildRequest(fromDate, toDate));
    }

    @Test
    public void testBuildRequest_EmptyToDateTime_ThrowsException() {
        // Arrange
        String fromDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        String toDate = "";
        when(messageFactory.newInstance()).thenReturn(messageFactory);
        when(messageFactory.createMessage()).thenReturn(new SOAPMessage() {
            @Override
            public SOAPPart getSOAPPart() {
                return new SOAPPart();
            }
        });

        // Act and Assert
        assertThrows(Exception.class, () -> soapClient.buildRequest(fromDate, toDate));
    }
}
```