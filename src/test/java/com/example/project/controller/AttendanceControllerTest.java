package com.example.project.controller;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.model.AttendanceReportLog;
import com.example.project.service.AttendanceService;
import com.example.project.service.EmailService;
import com.example.project.service.WeeklyAttendanceReportService;
import com.example.project.service.AttendanceReportLogService;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceReportLogService reportLogService;

    @InjectMocks
    private AttendanceController attendanceController;

    @BeforeEach
    void setup() {
        attendanceController = new AttendanceController(attendanceService, soapClient, emailService, weeklyReportService, reportLogService);
    }

    @Test
    void testBuildSummary() {
        String result = attendanceController.buildSummary(1, "Manual");
        assertEquals("1 Employee (Manual)", result);

        result = attendanceController.buildSummary(2, "Manual");
        assertEquals("2 Employees (Manual)", result);

        result = attendanceController.buildSummary(1, "Cron");
        assertEquals("1 Employee", result);
    }

    @Test
    void testFetchAttendance() throws Exception {
        SOAPMessage soapMessage = mock(SOAPMessage.class);
        when(soapClient.callSoap(any(), any())).thenReturn(soapMessage);

        List<AttendanceSoapData> attendanceSoapData = new ArrayList<>();
        when(SoapParser.parse(soapMessage)).thenReturn(attendanceSoapData);

        List<AttendanceRecord> attendanceRecords = new ArrayList<>();
        when(attendanceService.processSoapData(attendanceSoapData)).thenReturn(attendanceRecords);

        List<AttendanceRecord> result = attendanceController.fetchAttendance("2022-01-01");
        assertEquals(attendanceRecords, result);
    }

    @Test
    void testGetAttendanceDaily() {
        SOAPMessage soapMessage = mock(SOAPMessage.class);
        when(soapClient.callSoap(any(), any())).thenReturn(soapMessage);

        List<AttendanceSoapData> attendanceSoapData = new ArrayList<>();
        when(SoapParser.parse(soapMessage)).thenReturn(attendanceSoapData);

        List<AttendanceRecord> attendanceRecords = new ArrayList<>();
        when(attendanceService.processSoapData(attendanceSoapData)).thenReturn(attendanceRecords);

        ResponseEntity<Map<String, Object>> result = attendanceController.getAttendance("2022-01-01", "daily");
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(attendanceRecords.size(), result.getBody().get("summary"));
        assertEquals(attendanceRecords, result.getBody().get("records"));
    }

    @Test
    void testGetAttendanceWeekly() {
        SOAPMessage soapMessage = mock(SOAPMessage.class);
        when(soapClient.callSoap(any(), any())).thenReturn(soapMessage);

        List<AttendanceSoapData> attendanceSoapData = new ArrayList<>();
        when(SoapParser.parse(soapMessage)).thenReturn(attendanceSoapData);

        List<AttendanceRecord> attendanceRecords = new ArrayList<>();
        when(attendanceService.processSoapData(attendanceSoapData)).thenReturn(attendanceRecords);

        LocalDate weekStart = LocalDate.of(2022, 1, 3);
        when(weeklyReportService.getWeekStartMonday(any())).thenReturn(weekStart);

        ResponseEntity<Map<String, Object>> result = attendanceController.getAttendance("2022-01-01", "weekly");
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(attendanceRecords.size(), ((List<AttendanceRecord>) result.getBody().get("records")).size());
    }

    @Test
    void testSendEmail() {
        AttendanceController.EmailRequest emailRequest = new AttendanceController.EmailRequest();
        emailRequest.to = new ArrayList<>();
        emailRequest.to.add("test@example.com");

        ResponseEntity<Map<String, Object>> result = attendanceController.sendEmail(emailRequest);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());

        emailRequest.to = new ArrayList<>();
        emailRequest.cc = new ArrayList<>();
        emailRequest.subject = "Test Subject";
        emailRequest.htmlBody = "Test Body";

        result = attendanceController.sendEmail(emailRequest);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void testGetHistory() {
        List<AttendanceReportLog> attendanceReportLogs = new ArrayList<>();
        when(reportLogService.findAll()).thenReturn(attendanceReportLogs);

        ResponseEntity<List<AttendanceController.HistoryEntry>> result = attendanceController.getHistory();
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(attendanceReportLogs.size(), result.getBody().size());
    }

    @Test
    void testGetAttendanceException() {
        when(soapClient.callSoap(any(), any())).thenThrow(new RuntimeException());

        ResponseEntity<Map<String, Object>> result = attendanceController.getAttendance("2022-01-01", "daily");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
    }

    @Test
    void testSendEmailException() {
        AttendanceController.EmailRequest emailRequest = new AttendanceController.EmailRequest();
        emailRequest.to = new ArrayList<>();
        emailRequest.to.add("test@example.com");

        doThrow(new RuntimeException()).when(emailService).sendHtmlEmail(any(), any(), any(), any(), any());

        ResponseEntity<Map<String, Object>> result = attendanceController.sendEmail(emailRequest);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
    }
}