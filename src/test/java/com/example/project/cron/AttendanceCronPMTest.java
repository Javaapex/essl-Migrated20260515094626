package com.example.project.cron;

import com.example.project.controller.AttendanceController;
import com.example.project.service.WeeklyAttendanceReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceCronPMTest {

    private static final Logger log = LoggerFactory.getLogger(AttendanceCronPMTest.class);

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceController attendanceController;

    @InjectMocks
    private AttendanceCronPM attendanceCronPM;

    @BeforeEach
    void setup() {
        attendanceCronPM = new AttendanceCronPM(weeklyReportService, attendanceController);
    }

    @Test
    void testSendDailyEmail() {
        attendanceCronPM.sendDailyEmail();
        verify(attendanceController, times(1)).sendAttendanceEmailHtml(any(), any(), any(), any());
    }

    @Test
    void testSendDailyEmailException() {
        doThrow(new RuntimeException()).when(attendanceController).sendAttendanceEmailHtml(any(), any(), any(), any());
        attendanceCronPM.sendDailyEmail();
        verify(attendanceController, times(1)).sendAttendanceEmailHtml(any(), any(), any(), any());
    }

    @Test
    void testSendWeeklyEmail() {
        LocalDate today = LocalDate.now();
        LocalDate currentMonday = today.withDayOfWeek(1);
        when(weeklyReportService.getWeekStartMonday(any())).thenReturn(currentMonday);
        attendanceCronPM.sendWeeklyEmail();
        verify(attendanceController, times(1)).sendWeeklyAttendanceEmailHtml(any(), any());
    }

    @Test
    void testSendWeeklyEmailException() {
        doThrow(new RuntimeException()).when(attendanceController).sendWeeklyAttendanceEmailHtml(any(), any());
        attendanceCronPM.sendWeeklyEmail();
        verify(attendanceController, times(1)).sendWeeklyAttendanceEmailHtml(any(), any());
    }

    @Test
    void testSendWeeklyEmailNullDate() {
        when(weeklyReportService.getWeekStartMonday(any())).thenReturn(null);
        attendanceCronPM.sendWeeklyEmail();
        verify(attendanceController, never()).sendWeeklyAttendanceEmailHtml(any(), any());
    }

    @Test
    void testSendDailyEmailNullController() {
        attendanceCronPM = new AttendanceCronPM(weeklyReportService, null);
        assertThrows(NullPointerException.class, () -> attendanceCronPM.sendDailyEmail());
    }

    @Test
    void testSendWeeklyEmailNullService() {
        attendanceCronPM = new AttendanceCronPM(null, attendanceController);
        attendanceCronPM.sendWeeklyEmail();
        verify(attendanceController, never()).sendWeeklyAttendanceEmailHtml(any(), any());
    }
}