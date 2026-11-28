package com.example

import com.example.data.model.RepairTeam
import com.example.data.model.RoadReport
import com.example.data.model.UserAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testRoadReportModel() {
        val report = RoadReport(
            reportId = "SFX-8921",
            userId = "user_123",
            category = "Pothole",
            severity = "High",
            status = "Reported"
        )
        assertEquals("SFX-8921", report.reportId)
        assertEquals("High", report.severity)
        assertEquals("Reported", report.status)
        assertEquals("Pothole", report.category)
    }

    @Test
    fun testUserRoleVerification() {
        val admin = UserAccount(uid = "admin_1", role = "admin")
        val citizen = UserAccount(uid = "user_1", role = "user")
        assertTrue(admin.isAdmin)
        assertFalse(citizen.isAdmin)
    }

    @Test
    fun testRepairTeamModel() {
        val team = RepairTeam(
            teamId = "TEAM-01",
            teamName = "Alpha Rapid Repair Unit",
            contactNumber = "+1 (555) 019-2831",
            status = "Available"
        )
        assertEquals("TEAM-01", team.teamId)
        assertEquals("Available", team.status)
    }
}
