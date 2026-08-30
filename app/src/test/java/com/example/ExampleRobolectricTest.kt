package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.HealthRecord
import com.example.data.model.HealthStatusLevel
import com.example.util.HealthEvaluationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Catatan Kesehatan", appName)
    }

    @Test
    fun `test health evaluation logic for normal values`() {
        val record = HealthRecord(
            systolic = 118,
            diastolic = 78,
            bloodGlucose = 90f,
            bloodGlucoseType = "FASTING",
            uricAcid = 5.0f,
            totalCholesterol = 180f,
            triglycerides = 120f,
            ureumBun = 15f,
            creatinine = 0.9f,
            fibroScanKpa = 5.0f
        )
        val evaluation = HealthEvaluationHelper.evaluateRecord(record)
        assertEquals(false, evaluation.hasAbnormal)
        assertEquals(HealthStatusLevel.NORMAL, evaluation.overallStatus)
    }

    @Test
    fun `test health evaluation logic for hypertension and high cholesterol`() {
        val record = HealthRecord(
            systolic = 150,
            diastolic = 95,
            totalCholesterol = 250f
        )
        val evaluation = HealthEvaluationHelper.evaluateRecord(record)
        assertTrue(evaluation.hasAbnormal)
        assertEquals(HealthStatusLevel.DANGER_HIGH, evaluation.overallStatus)
    }
}
