package com.example.fitness.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.fitness.data.entity.ExerciseEntity
import com.example.fitness.data.entity.WorkoutEntity
import com.example.fitness.data.entity.WorkoutSetEntity

data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(parentColumn = "exerciseId", entityColumn = "exerciseOwnerId") val sets: List<WorkoutSetEntity>
)

data class WorkoutWithExercises(
    @Embedded val workout: WorkoutEntity,
    @Relation (parentColumn = "workoutId", entityColumn = "workoutOwnerId", entity = ExerciseEntity::class) val exercise: List<ExerciseWithSets>
)