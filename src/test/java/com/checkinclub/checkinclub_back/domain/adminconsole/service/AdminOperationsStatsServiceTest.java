package com.checkinclub.checkinclub_back.domain.adminconsole.service;
import org.junit.jupiter.api.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdminOperationsStatsServiceTest {
    JdbcTemplate jdbc;
    AdminOperationsStatsService service;
    LocalDate from=LocalDate.of(2026,11,1), to=LocalDate.of(2026,11,7);
    @BeforeEach void setup() {
        jdbc=new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:"+UUID.randomUUID()+";MODE=PostgreSQL;DB_CLOSE_DELAY=-1","sa",""));
        jdbc.execute("CREATE TABLE users(user_id bigint primary key, role varchar(40), is_test_account boolean)");
        jdbc.execute("CREATE TABLE checkins(checkin_id bigint, checkin_date date, user_id bigint, action_id bigint)");
        jdbc.execute("CREATE TABLE goals(goal_id bigint,user_id bigint,workspace_id bigint,status varchar(30),start_date date,target_date date,completed_at timestamp)");
        jdbc.execute("CREATE TABLE actions(action_id bigint,goal_id bigint)");
        jdbc.execute("CREATE TABLE workspaces(workspace_id bigint,name varchar(100),status varchar(40))");
        jdbc.execute("CREATE TABLE workspace_members(workspace_id bigint,user_id bigint)");
        jdbc.execute("CREATE TABLE admin_console_records(record_id bigint,record_type varchar(40),status varchar(40),title varchar(250),related_id bigint,created_at timestamp,resolution_at timestamp)");
        jdbc.update("INSERT INTO users VALUES (1,'ROLE_USER',false),(2,'ROLE_USER',false),(3,'ROLE_USER',false),(4,'ROLE_USER',true)");
        service=new AdminOperationsStatsService(jdbc);
    }
    @SuppressWarnings("unchecked") Map<String,Object> summary(Map<String,Object> r) { return (Map<String,Object>)r.get("summary"); }
    @Test void emptyPeriodHasEveryDateAndFiniteZeroRates() {
        var r=service.operations(from,to);
        assertEquals(7,((List<?>)r.get("dailyTrend")).size());
        assertEquals(0.0,summary(r).get("cohortCompletionRate"));
        assertEquals(0.0,summary(r).get("averageReportResolutionHours"));
    }
    @Test void totalsAreNotLimitedToOnePageAndMembersAreDistinctAcrossDates() {
        for(int i=0;i<105;i++) jdbc.update("INSERT INTO checkins VALUES(?,?,?,?)",i,from,1,1);
        jdbc.update("INSERT INTO checkins VALUES(106,?,?,1)",to,1);
        jdbc.update("INSERT INTO checkins VALUES(107,?,?,1)",to,4);
        var r=summary(service.operations(from,to));
        assertEquals(106L,r.get("checkins")); assertEquals(1L,r.get("activeMembers"));
    }
    @Test void completedDateAndStartCohortHaveDifferentDenominators() {
        jdbc.update("INSERT INTO goals VALUES(1,1,null,'COMPLETED','2026-10-01','2026-11-07','2026-11-02 12:00:00')");
        jdbc.update("INSERT INTO goals VALUES(2,1,null,'COMPLETED','2026-11-01','2026-11-07','2026-11-03 12:00:00')");
        jdbc.update("INSERT INTO goals VALUES(3,1,null,'PAUSED','2026-11-01','2026-11-07',null)");
        jdbc.update("INSERT INTO goals VALUES(4,1,null,'DELETED','2026-11-01','2026-11-07',null)");
        var r=summary(service.operations(from,to));
        assertEquals(2L,r.get("goalsStarted")); assertEquals(2L,r.get("goalsCompleted"));
        assertEquals(1L,r.get("cohortGoalsCompleted")); assertEquals(50.0,r.get("cohortCompletionRate"));
        assertEquals(1L,r.get("pausedGoalsInCohort"));
    }
    @Test void resolutionUsesDedicatedTimestampAndArchivedReportsDoNotInflateCounts() {
        jdbc.update("INSERT INTO admin_console_records VALUES(1,'REPORT','RESOLVED','CHECKIN #3 신고',3,'2026-11-01 00:00:00','2026-11-01 06:00:00')");
        jdbc.update("INSERT INTO admin_console_records VALUES(2,'REPORT','OPEN','CHECKIN #3 신고',3,'2026-11-02 00:00:00',null)");
        jdbc.update("INSERT INTO admin_console_records VALUES(3,'REPORT','ARCHIVED','USER #3 신고',3,'2026-11-03 00:00:00',null)");
        var r=summary(service.operations(from,to));
        assertEquals(2L,r.get("reports")); assertEquals(1L,r.get("openReports"));
        assertEquals(1L,r.get("repeatedReportTargets")); assertEquals(1,r.get("reportsWithResolutionTime"));
        assertEquals(6.0,r.get("averageReportResolutionHours"));
    }
    @Test @SuppressWarnings("unchecked") void crewParticipationUsesCurrentMembershipAndCrewLinkedCheckins() {
        jdbc.update("INSERT INTO workspaces VALUES(1,'crew','IN_PROGRESS')");
        jdbc.update("INSERT INTO workspace_members VALUES(1,1),(1,2)");
        jdbc.update("INSERT INTO goals VALUES(1,1,1,'GOAL_ACTIVE','2026-11-01','2026-11-07',null)");
        jdbc.update("INSERT INTO actions VALUES(1,1)");
        jdbc.update("INSERT INTO checkins VALUES(1,'2026-11-01',1,1),(2,'2026-11-02',1,1),(3,'2026-10-31',1,1)");
        var crews=(List<Map<String,Object>>)service.operations(from,to).get("lowParticipationCrews");
        assertTrue(crews.isEmpty(), "50% with no decline is not a low-participation crew");
        jdbc.update("INSERT INTO workspace_members VALUES(1,3)");
        crews=(List<Map<String,Object>>)service.operations(from,to).get("lowParticipationCrews");
        assertEquals(3L,crews.getFirst().get("currentMembers")); assertEquals(1L,crews.getFirst().get("activeMembers"));
        assertEquals(33.3,crews.getFirst().get("participationRate")); assertEquals(0.0,crews.getFirst().get("participationChangePercentagePoints"));
    }
    @Test void invalidAndUnboundedPeriodsAreRejected() {
        assertThrows(ResponseStatusException.class,()->service.operations(to,from));
        assertThrows(ResponseStatusException.class,()->service.operations(from,from.plusDays(366)));
    }
}
