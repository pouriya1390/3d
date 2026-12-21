package com.example

import com.example.data.ScientificContent
import com.example.data.model.EarthLayerId
import com.example.data.model.MissionId
import com.example.data.repository.LearningProgressState
import com.example.engine.Math3D
import com.example.engine.Vec3
import com.example.simulation.PersianFormat
import com.example.simulation.SeismicWaveSimulation
import com.example.simulation.SeismographGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeismoSimulationTest {

    @Test
    fun pWavePropagatesFasterThanSWave() {
        val t = 0.5f
        val pRadius = SeismicWaveSimulation.pWaveRadius(t)
        val sRadius = SeismicWaveSimulation.sWaveRadius(t)
        assertTrue("P-wave radius should exceed S-wave radius", pRadius > sRadius)
    }

    @Test
    fun sWaveIsBlockedInsideLiquidOuterCore() {
        assertTrue(SeismicWaveSimulation.isBlockedForSWave(0.40f))
        assertTrue(SeismicWaveSimulation.isBlockedForSWave(0.15f))
        assertFalse(SeismicWaveSimulation.isBlockedForSWave(0.75f))
        assertFalse(SeismicWaveSimulation.isBlockedForSWave(0.95f))
    }

    @Test
    fun hypocenterDepthIncreasesDistanceFromEpicenter() {
        val shallowY = SeismicWaveSimulation.hypocenterYNormalized(15f)
        val deepY = SeismicWaveSimulation.hypocenterYNormalized(500f)
        assertTrue("Shallow hypocenter should sit closer to surface (y=1.0)", shallowY > deepY)
        assertTrue("Hypocenter must always remain beneath surface", shallowY < 1.0f)
    }

    @Test
    fun sWaveReachesOuterCoreBoundaryOverTime() {
        assertFalse(SeismicWaveSimulation.hasSWaveReachedOuterCore(35f, 0.05f))
        assertTrue(SeismicWaveSimulation.hasSWaveReachedOuterCore(35f, 0.65f))
    }

    @Test
    fun seismographScenariosHaveValidArrivalOrderAndDistinctTraces() {
        val scenarios = ScientificContent.seismographScenarios
        assertTrue("At least 3 educational scenarios required", scenarios.size >= 3)

        scenarios.forEach { sc ->
            assertTrue(sc.pArrivalSec < sc.sArrivalSec)
            assertTrue(sc.sArrivalSec < sc.surfaceArrivalSec)
            assertTrue(sc.surfaceArrivalSec < sc.durationSec)
        }

        val nearDelay = SeismographGenerator.spDelaySeconds(scenarios[0])
        val farDelay = SeismographGenerator.spDelaySeconds(scenarios[2])
        assertTrue("Farther scenario should have longer S-P interval", farDelay > nearDelay)

        val trace1 = SeismographGenerator.generateTrace(scenarios[0])
        val trace2 = SeismographGenerator.generateTrace(scenarios[1])
        assertEquals(360, trace1.size)
        assertNotEquals(trace1[150].amplitude, trace2[150].amplitude)
    }

    @Test
    fun raySpherePickingDetectsEarthShell() {
        val hit = Math3D.intersectRaySphere(
            origin = Vec3(0f, 0f, 4f),
            dir = Vec3(0f, 0f, -1f),
            center = Vec3(0f, 0f, 0f),
            radius = 1.0f,
        )
        assertNotNull(hit)
        assertEquals(3.0f, hit!!, 0.001f)
    }

    @Test
    fun badgesUnlockOnlyWhenRealConditionsAreMet() {
        val empty = LearningProgressState()
        assertTrue(empty.earnedBadgeIds.isEmpty())

        val allLayers = LearningProgressState(exploredLayers = EarthLayerId.entries.toSet())
        assertTrue("beginner_geologist" in allLayers.earnedBadgeIds)
        assertTrue("layer_explorer" in allLayers.earnedBadgeIds)
        assertFalse("earth_researcher" in allLayers.earnedBadgeIds)

        val complete = allLayers.copy(
            completedMissions = MissionId.entries.toSet(),
            arrivalQuizSolved = true,
        )
        assertTrue("p_wave_hunter" in complete.earnedBadgeIds)
        assertTrue("seismograph_analyst" in complete.earnedBadgeIds)
        assertTrue("earth_researcher" in complete.earnedBadgeIds)
        assertEquals(1.0f, complete.overallCompletionFraction, 0.001f)
    }

    @Test
    fun persianNumeralFormattingWorks() {
        assertEquals("۱۲۳۴۵", PersianFormat.int(12345, usePersian = true))
        assertEquals("12345", PersianFormat.int(12345, usePersian = false))
        assertEquals("۷۵٪", PersianFormat.percent(0.75f, usePersian = true))
    }
}
