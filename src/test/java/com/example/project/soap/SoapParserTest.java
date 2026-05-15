```java
package com.example.project.soap;

import com.example.project.model.AttendanceSoapData;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapParserTest {

    @Mock
    private SOAPMessage soapMessage;

    @Mock
    private SOAPBody soapBody;

    @Mock
    private SOAPElement soapElement;

    private SoapParser soapParser;

    @BeforeEach
    void setup() throws SOAPException {
        soapParser = new SoapParser();
        when(soapMessage.getSOAPBody()).thenReturn(soapBody);
    }

    @Test
    void testParseNullSoapMessage() {
        assertThrows(NullPointerException.class, () -> soapParser.parse(null));
    }

    @Test
    void testParseEmptySoapBody() throws Exception {
        when(soapBody.getChildElements()).thenReturn(new java.util.ArrayList<>());
        List<AttendanceSoapData> result = soapParser.parse(soapMessage);
        assertEquals(0, result.size());
    }

    @Test
    void testParseSoapBodyWithStrDataList() throws Exception {
        when(soapBody.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getLocalName()).thenReturn("strDataList");
        when(soapElement.getValue()).thenReturn("some value");
        List<AttendanceSoapData> result = soapParser.parse(soapMessage);
        assertEquals(0, result.size());
    }

    @Test
    void testParseSoapBodyWithRowElement() throws Exception {
        when(soapBody.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getLocalName()).thenReturn("row");
        when(soapElement.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getNodeName()).thenReturn("userid");
        when(soapElement.getTextContent()).thenReturn("some user id");
        List<AttendanceSoapData> result = soapParser.parse(soapMessage);
        assertEquals(1, result.size());
    }

    @Test
    void testParseXmlString() throws Exception {
        String xml = "<row><userid>some user id</userid></row>";
        List<AttendanceSoapData> result = soapParser.parseXMLString(xml);
        assertEquals(1, result.size());
    }

    @Test
    void testParseTextFormat() {
        String text = "some user id some date some time some direction";
        List<AttendanceSoapData> result = soapParser.parseTextFormat(text);
        assertEquals(1, result.size());
    }

    @Test
    void testExtractStrDataList() throws Exception {
        when(soapBody.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getLocalName()).thenReturn("strDataList");
        when(soapElement.getValue()).thenReturn("some value");
        String result = soapParser.extractStrDataList(soapBody);
        assertEquals("some value", result);
    }

    @Test
    void testTraverse() throws Exception {
        when(soapElement.getLocalName()).thenReturn("row");
        when(soapElement.getChildElements()).thenReturn(java.util.Collections.singletonList(soapElement));
        when(soapElement.getNodeName()).thenReturn("userid");
        when(soapElement.getTextContent()).thenReturn("some user id");
        List<AttendanceSoapData> result = new java.util.ArrayList<>();
        soapParser.traverse(soapElement, result);
        assertEquals(1, result.size());
    }

    @Test
    void testParseSoapMessageWithXmlString() throws Exception {
        MessageFactory messageFactory = MessageFactory.newInstance();
        SOAPMessage soapMessage = messageFactory.createMessage();
        SOAPBody soapBody = soapMessage.getSOAPBody();
        soapBody.addChildElement("row").addChildElement("userid").addTextNode("some user id");
        List<AttendanceSoapData> result = soapParser.parse(soapMessage);
        assertEquals(1, result.size());
    }

    @Test
    void testParseSoapMessageWithTextFormat() throws Exception {
        MessageFactory messageFactory = MessageFactory.newInstance();
        SOAPMessage soapMessage = messageFactory.createMessage();
        SOAPBody soapBody = soapMessage.getSOAPBody();
        soapBody.addChildElement("strDataList").addTextNode("some user id some date some time some direction");
        List<AttendanceSoapData> result = soapParser.parse(soapMessage);
        assertEquals(1, result.size());
    }
}
```