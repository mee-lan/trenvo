package com.example.fitness

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.fitness.model.Workout
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit
import org.json.JSONObject

/** Read-only verification of an explicitly named QA workout against the real backend. */
@RunWith(AndroidJUnit4::class)
class CloudRoundTripTest {
    @Test
    fun inspectAccount() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        val state = JSONObject()
            .put("uid", user?.uid)
            .put("email", user?.email)
            .put("authPackage", auth.app.applicationContext.packageName)
            .put("targetPackage", context.packageName)
        context.filesDir.resolve("qa-auth-identity.json").writeText(state.toString())
    }

    @Test
    fun completedWorkoutRoundTripsFromServer() {
        val arguments = InstrumentationRegistry.getArguments()
        val name = requireNotNull(arguments.getString("qaWorkoutName"))
        require(name.startsWith("QA ")) { "Only QA records may be inspected by this test" }
        val duration = requireNotNull(arguments.getString("expectedDuration"))
        val user = requireNotNull(FirebaseAuth.getInstance().currentUser) {
            "Sign in before running the integration test"
        }
        arguments.getString("expectedUserId")?.let { expected ->
            assertTrue("Original account must be restored before cloud verification", user.uid == expected)
        }
        val query = FirebaseFirestore.getInstance().collection("users")
            .document(user.uid).collection("workouts").whereEqualTo("name", name)
        val documents = Tasks.await(query.get(Source.SERVER), 30, TimeUnit.SECONDS)
        assertEquals("A completed workout must upload exactly once", 1, documents.size())
        val workout = documents.documents.single().toObject(Workout::class.java)!!
        assertTrue("Completion flag must survive serialization", workout.isCompleted)
        assertFalse("Finished workout cannot remain active remotely", workout.hasStarted)
        assertEquals(duration, workout.duration)
        assertTrue(workout.id > 0)
        assertEquals(1, workout.exercises.size)
        val exercise = workout.exercises.single()
        assertEquals("Bench Press", exercise.name)
        assertEquals("QA auto note", exercise.note)
        assertEquals(3, exercise.sets.size)
        exercise.sets.forEachIndexed { index, set ->
            assertEquals(8 + index, set.reps)
            assertEquals(20f + index * 2.5f, set.weight, 0.001f)
            assertTrue("Completed set must round-trip", set.isCompleted)
        }
    }
}
