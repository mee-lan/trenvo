    package com.example.fitness.data.entity

    import androidx.room.Entity
    import androidx.room.ForeignKey
    import androidx.room.PrimaryKey


    @Entity(
        tableName = "workout_sets",
        foreignKeys = [ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["exerciseId"],
            childColumns = ["exerciseOwnerId"],
            onDelete = ForeignKey.CASCADE
        )]
    )
    data class WorkoutSetEntity (
        @PrimaryKey(autoGenerate = true)val setId:Long=0,
        val setNumber: Int,
        val exerciseOwnerId: Long=0, // foreign key to ExerciseEntity
        val reps: Int,
        val weight: Float,
        val isCompleted: Boolean=false
    )