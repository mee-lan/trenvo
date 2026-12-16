package com.example.fitness

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fitness.data.AppDatabase
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity
import com.example.fitness.data.relations.WorkoutWithExercises
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** A separate WAL database exercises the same reader/writer overlap as cloud recovery. */
@RunWith(AndroidJUnit4::class)
class WorkoutRelationReadTest {
    @Test(timeout = 60000)
    fun concurrentImportsKeepWorkoutRelationsConsistent() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "qa-room-relations-${UUID.randomUUID()}.db"
        val database = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .build()
        val dao = database.workoutDao()
        val owner = "qa-room-recovery"
        val observations = AtomicInteger()

        fun validate(rows: List<WorkoutWithExercises>) {
            rows.forEach { row ->
                assertEquals(owner, row.workout.userId)
                assertEquals(2, row.exercise.size)
                row.exercise.forEach { exercise ->
                    assertEquals(row.workout.workoutId, exercise.exercise.workoutOwnerId)
                    assertEquals(3, exercise.sets.size)
                    exercise.sets.sortedBy { it.setNumber }.forEachIndexed { index, set ->
                        assertEquals(exercise.exercise.exerciseId.toLong(), set.exerciseOwnerId)
                        assertEquals(index + 1, set.setNumber)
                        assertEquals(8 + index, set.reps)
                        assertEquals(20f + index * 2.5f, set.weight, 0f)
                        assertTrue(set.isCompleted)
                    }
                }
            }
        }

        suspend fun insert(index: Int): Long = dao.insertWorkoutWithExercisesAndSets(
            WorkoutEntity(
                name = "QA import $index", dateTime = index.toLong(),
                hasStarted = false, duration = "01:00", isComplete = true, userId = owner
            ),
            List(2) { exercise ->
                ExerciseEntity(
                    exerciseIndex = exercise, name = "QA exercise $exercise",
                    type = "Back", noOfSets = 3, note = "QA note"
                ) to List(3) { set ->
                    WorkoutSetEntity(
                        setNumber = set + 1, reps = 8 + set,
                        weight = 20f + set * 2.5f, isCompleted = true
                    )
                }
            }
        )

        try {
            withTimeout(50000) {
                val firstId = insert(0)
                coroutineScope {
                    val recentReady = CompletableDeferred<Unit>()
                    val allReady = CompletableDeferred<Unit>()
                    val recent = launch(Dispatchers.IO) {
                        dao.getRecentWorkouts(owner).collect { rows ->
                            validate(rows); observations.incrementAndGet()
                            recentReady.complete(Unit)
                        }
                    }
                    val all = launch(Dispatchers.IO) {
                        dao.getAllWorkouts(owner).collect { rows ->
                            validate(rows); observations.incrementAndGet()
                            allReady.complete(Unit)
                        }
                    }
                    recentReady.await(); allReady.await()
                    val writer = launch(Dispatchers.IO) {
                        repeat(150) { index -> insert(index + 1); delay(1) }
                    }
                    val readers = launch(Dispatchers.IO) {
                        repeat(40) {
                            val one = dao.getWorkoutById(firstId, owner)
                            assertNotNull(one); validate(listOf(requireNotNull(one)))
                            validate(requireNotNull(dao.getWorkoutsInRange(owner, 0, Long.MAX_VALUE)))
                            delay(1)
                        }
                    }
                    writer.join(); readers.join()
                    val restored = dao.getAllWorkouts(owner).first { it.size == 151 }
                    validate(restored)
                    assertEquals(151, restored.map { it.workout.workoutId }.toSet().size)
                    assertEquals(5, dao.getRecentWorkouts(owner).first().size)
                    assertTrue(observations.get() >= 4)
                    recent.cancelAndJoin(); all.cancelAndJoin()
                }
            }
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }
}
