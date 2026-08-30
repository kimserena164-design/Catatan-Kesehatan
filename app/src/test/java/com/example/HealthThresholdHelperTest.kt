package com.example

import com.example.data.model.HealthParameterType
import com.example.data.model.HealthRecord
import com.example.util.HealthThresholdHelper
import com.example.util.SafetySeverity
import org.junit.Assert.*
import org.junit.Test

class HealthThresholdHelperTest {

    @Test
    fun testBloodPressureThresholds() {
        // Normal / Safe
        val normalBp = HealthThresholdHelper.checkBloodPressureSafety(115, 75)
        assertNotNull(normalBp)
        assertTrue(normalBp!!.isSafe)
        assertEquals(SafetySeverity.SAFE, normalBp.severity)

        // Stage 1 Hypertension
        val stage1Bp = HealthThresholdHelper.checkBloodPressureSafety(135, 85)
        assertNotNull(stage1Bp)
        assertFalse(stage1Bp!!.isSafe)
        assertEquals(SafetySeverity.WARNING, stage1Bp.severity)

        // Stage 2 Hypertension (Danger)
        val stage2Bp = HealthThresholdHelper.checkBloodPressureSafety(150, 95)
        assertNotNull(stage2Bp)
        assertFalse(stage2Bp!!.isSafe)
        assertEquals(SafetySeverity.DANGER, stage2Bp.severity)

        // Crisis (Danger)
        val crisisBp = HealthThresholdHelper.checkBloodPressureSafety(190, 125)
        assertNotNull(crisisBp)
        assertFalse(crisisBp!!.isSafe)
        assertEquals(SafetySeverity.DANGER, crisisBp.severity)

        // Hypotension (Danger)
        val lowBp = HealthThresholdHelper.checkBloodPressureSafety(80, 50)
        assertNotNull(lowBp)
        assertFalse(lowBp!!.isSafe)
        assertEquals(SafetySeverity.DANGER, lowBp.severity)
    }

    @Test
    fun testBloodGlucoseThresholds() {
        // Fasting normal (70-99)
        val fastingNormal = HealthThresholdHelper.checkBloodGlucoseSafety(85f, "FASTING")
        assertNotNull(fastingNormal)
        assertTrue(fastingNormal!!.isSafe)
        assertEquals(SafetySeverity.SAFE, fastingNormal.severity)

        // Fasting prediabetes (100-125)
        val fastingPrediabetes = HealthThresholdHelper.checkBloodGlucoseSafety(110f, "FASTING")
        assertNotNull(fastingPrediabetes)
        assertFalse(fastingPrediabetes!!.isSafe)
        assertEquals(SafetySeverity.WARNING, fastingPrediabetes.severity)

        // Fasting diabetes (>=126)
        val fastingDiabetes = HealthThresholdHelper.checkBloodGlucoseSafety(140f, "FASTING")
        assertNotNull(fastingDiabetes)
        assertFalse(fastingDiabetes!!.isSafe)
        assertEquals(SafetySeverity.DANGER, fastingDiabetes.severity)

        // Hypoglycemia (<70)
        val hypo = HealthThresholdHelper.checkBloodGlucoseSafety(55f, "FASTING")
        assertNotNull(hypo)
        assertFalse(hypo!!.isSafe)
        assertEquals(SafetySeverity.DANGER, hypo.severity)

        // Random normal (<140)
        val randomNormal = HealthThresholdHelper.checkBloodGlucoseSafety(120f, "RANDOM")
        assertNotNull(randomNormal)
        assertTrue(randomNormal!!.isSafe)

        // Random diabetes (>=200)
        val randomDiabetes = HealthThresholdHelper.checkBloodGlucoseSafety(220f, "RANDOM")
        assertNotNull(randomDiabetes)
        assertFalse(randomDiabetes!!.isSafe)
        assertEquals(SafetySeverity.DANGER, randomDiabetes.severity)
    }

    @Test
    fun testUricAcidCholesterolTriglyceridesThresholds() {
        // Uric acid normal <= 7.0
        val uricNormal = HealthThresholdHelper.checkUricAcidSafety(5.5f)
        assertNotNull(uricNormal)
        assertTrue(uricNormal!!.isSafe)

        // Uric acid warning 7.1 - 8.5
        val uricWarning = HealthThresholdHelper.checkUricAcidSafety(7.8f)
        assertNotNull(uricWarning)
        assertFalse(uricWarning!!.isSafe)
        assertEquals(SafetySeverity.WARNING, uricWarning.severity)

        // Uric acid danger > 8.5
        val uricDanger = HealthThresholdHelper.checkUricAcidSafety(9.2f)
        assertNotNull(uricDanger)
        assertFalse(uricDanger!!.isSafe)
        assertEquals(SafetySeverity.DANGER, uricDanger.severity)

        // Cholesterol normal < 200
        val cholNormal = HealthThresholdHelper.checkTotalCholesterolSafety(180f)
        assertNotNull(cholNormal)
        assertTrue(cholNormal!!.isSafe)

        // Cholesterol high >= 240
        val cholHigh = HealthThresholdHelper.checkTotalCholesterolSafety(250f)
        assertNotNull(cholHigh)
        assertFalse(cholHigh!!.isSafe)
        assertEquals(SafetySeverity.DANGER, cholHigh.severity)

        // Triglycerides normal < 150
        val trigNormal = HealthThresholdHelper.checkTriglyceridesSafety(120f)
        assertNotNull(trigNormal)
        assertTrue(trigNormal!!.isSafe)

        // Triglycerides critical >= 500
        val trigCritical = HealthThresholdHelper.checkTriglyceridesSafety(550f)
        assertNotNull(trigCritical)
        assertFalse(trigCritical!!.isSafe)
        assertEquals(SafetySeverity.DANGER, trigCritical.severity)
    }

    @Test
    fun testKidneyAndFibroScanThresholds() {
        // Kidney BUN normal 7 - 24
        val bunNormal = HealthThresholdHelper.checkKidneyUreumSafety(18f)
        assertNotNull(bunNormal)
        assertTrue(bunNormal!!.isSafe)

        // Kidney BUN high > 40
        val bunHigh = HealthThresholdHelper.checkKidneyUreumSafety(48f)
        assertNotNull(bunHigh)
        assertFalse(bunHigh!!.isSafe)
        assertEquals(SafetySeverity.DANGER, bunHigh.severity)

        // Creatinine normal 0.6 - 1.2
        val crNormal = HealthThresholdHelper.checkKidneyCreatinineSafety(0.9f)
        assertNotNull(crNormal)
        assertTrue(crNormal!!.isSafe)

        // Creatinine high > 1.8
        val crHigh = HealthThresholdHelper.checkKidneyCreatinineSafety(2.4f)
        assertNotNull(crHigh)
        assertFalse(crHigh!!.isSafe)
        assertEquals(SafetySeverity.DANGER, crHigh.severity)

        // FibroScan normal <= 7.0
        val fibroNormal = HealthThresholdHelper.checkFibroScanSafety(5.2f)
        assertNotNull(fibroNormal)
        assertTrue(fibroNormal!!.isSafe)

        // FibroScan Cirrhosis >= 12.5
        val fibroCirrhosis = HealthThresholdHelper.checkFibroScanSafety(14.8f)
        assertNotNull(fibroCirrhosis)
        assertFalse(fibroCirrhosis!!.isSafe)
        assertEquals(SafetySeverity.DANGER, fibroCirrhosis.severity)
    }

    @Test
    fun testCheckHealthRecordSafetySummary() {
        val normalRecord = HealthRecord(
            systolic = 118,
            diastolic = 76,
            bloodGlucose = 88f,
            bloodGlucoseType = "FASTING",
            uricAcid = 5.2f,
            totalCholesterol = 175f,
            triglycerides = 110f,
            ureumBun = 16f,
            creatinine = 0.85f,
            fibroScanKpa = 4.5f
        )
        val normalSummary = HealthThresholdHelper.checkHealthRecordSafety(normalRecord)
        assertFalse(normalSummary.hasOutOfRangeValues)
        assertEquals(0, normalSummary.outOfRangeCount)
        assertEquals(SafetySeverity.SAFE, normalSummary.maxSeverity)

        val outOfRangeRecord = HealthRecord(
            systolic = 160,
            diastolic = 100,
            bloodGlucose = 150f,
            bloodGlucoseType = "FASTING",
            uricAcid = 9.0f
        )
        val outOfRangeSummary = HealthThresholdHelper.checkHealthRecordSafety(outOfRangeRecord)
        assertTrue(outOfRangeSummary.hasOutOfRangeValues)
        assertEquals(3, outOfRangeSummary.outOfRangeCount)
        assertEquals(SafetySeverity.DANGER, outOfRangeSummary.maxSeverity)
        assertTrue(outOfRangeSummary.alertTitle.contains("⚠️"))
    }
}
