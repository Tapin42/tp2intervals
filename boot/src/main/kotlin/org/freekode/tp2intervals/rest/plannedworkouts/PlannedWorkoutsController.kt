package org.freekode.tp2intervals.rest.plannedworkouts

import org.freekode.tp2intervals.api.generated.model.PlannedWorkout
import org.freekode.tp2intervals.app.workout.WorkoutService
import org.freekode.tp2intervals.domain.Platform
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class PlannedWorkoutsController(
    private val workoutService: WorkoutService,
) {

    @GetMapping("/api/planned-workouts")
    fun getPlannedWorkouts(
        @RequestParam startDate: LocalDate,
        @RequestParam endDate: LocalDate,
        @RequestParam(defaultValue = "TRAINING_PEAKS") platform: Platform,
    ): List<PlannedWorkout> {
        val workouts = workoutService.getPlannedWorkouts(platform, startDate, endDate)
        return workouts.map { PlannedWorkoutMapper.toPlannedWorkout(it) }
    }
}