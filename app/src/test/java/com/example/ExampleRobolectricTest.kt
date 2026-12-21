package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SeismoDatabase
import com.example.data.model.EarthLayerId
import com.example.data.model.MissionId
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: SeismoDatabase
    private lateinit var repo: ProgressRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SeismoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = ProgressRepository(db.progressDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appNameMatchesSeismo3D() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SEISMO 3D", context.getString(R.string.app_name))
    }

    @Test
    fun roomPersistsExploredLayersMissionsAndSettings() = runTest {
        repo.markLayerExplored(EarthLayerId.CRUST)
        repo.markLayerExplored(EarthLayerId.OUTER_CORE)
        repo.markWaveObserved(p = true, s = true)
        repo.completeMission(MissionId.TRACK_P_WAVE)
        repo.addScore(140, correctAnswer = true, challengeCompleted = true)
        repo.updateSettings(reducedMotion = true, autoRotateHome = false)

        val state = repo.progressState.first()
        assertEquals(140, state.totalScore)
        assertTrue(EarthLayerId.CRUST in state.exploredLayers)
        assertTrue(EarthLayerId.OUTER_CORE in state.exploredLayers)
        assertTrue(MissionId.TRACK_P_WAVE in state.completedMissions)
        assertTrue(state.pWaveObserved)
        assertTrue(state.sWaveObserved)
        assertTrue(state.reducedMotion)
        assertEquals(false, state.autoRotateHome)
    }
}
