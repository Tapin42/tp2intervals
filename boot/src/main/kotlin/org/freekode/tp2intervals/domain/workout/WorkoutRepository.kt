package org.freekode.tp2intervals.domain.workout

import java.time.LocalDate
import org.freekode.tp2intervals.domain.ExternalData
import org.freekode.tp2intervals.domain.Platform
import org.freekode.tp2intervals.domain.librarycontainer.LibraryContainer

interface WorkoutRepository {
    fun platform(): Platform

    fun getWorkoutsFromCalendar(startDate: LocalDate, endDate: LocalDate): List<Workout>

    /**
     * Returns workouts with completed-workout metadata (attachments, comments, compliance) when available.
     * Default implementation returns getWorkoutsFromCalendar; TrainingPeaks overrides to enrich with TP-specific data.
     */
    fun getWorkoutsFromCalendarWithCompletedInfo(startDate: LocalDate, endDate: LocalDate): List<Workout> =
        getWorkoutsFromCalendar(startDate, endDate)

    fun getWorkoutsFromLibrary(libraryContainer: LibraryContainer): List<Workout>

    fun getWorkoutFromLibrary(externalData: ExternalData): Workout

    fun findWorkoutsFromLibraryByName(name: String): List<WorkoutDetails>

    fun saveWorkoutsToCalendar(workouts: List<Workout>)

    fun saveWorkoutsToLibrary(libraryContainer: LibraryContainer, workouts: List<Workout>)

    fun deleteWorkoutsFromCalendar(startDate: LocalDate, endDate: LocalDate)
}
