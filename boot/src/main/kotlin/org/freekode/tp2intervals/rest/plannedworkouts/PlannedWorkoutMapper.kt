package org.freekode.tp2intervals.rest.plannedworkouts

import org.freekode.tp2intervals.api.generated.model.CompletedWorkout
import org.freekode.tp2intervals.api.generated.model.ExternalData
import org.freekode.tp2intervals.api.generated.model.PlannedWorkout
import org.freekode.tp2intervals.api.generated.model.SingleStep
import org.freekode.tp2intervals.api.generated.model.StepLength
import org.freekode.tp2intervals.api.generated.model.StepTarget
import org.freekode.tp2intervals.api.generated.model.WorkoutStep
import org.freekode.tp2intervals.api.generated.model.WorkoutStructure
import org.freekode.tp2intervals.domain.ExternalData as DomainExternalData
import org.freekode.tp2intervals.domain.TrainingType
import org.freekode.tp2intervals.domain.workout.Workout
import org.freekode.tp2intervals.domain.workout.structure.MultiStep
import org.freekode.tp2intervals.domain.workout.structure.SingleStep as DomainSingleStep
import org.freekode.tp2intervals.domain.workout.structure.StepLength as DomainStepLength
import org.freekode.tp2intervals.domain.workout.structure.WorkoutStep as DomainWorkoutStep
import org.freekode.tp2intervals.domain.workout.structure.WorkoutStructure as DomainWorkoutStructure
import java.math.BigDecimal

object PlannedWorkoutMapper {

    fun toPlannedWorkout(workout: Workout): PlannedWorkout {
        val details = workout.details
        val date = workout.date ?: throw IllegalArgumentException("Workout must have a date")
        return PlannedWorkout(
            name = details.name,
            date = date,
            description = details.description,
            type = toApiType(details.type),
            durationMinutes = details.duration?.toMinutes()?.let { BigDecimal(it) },
            tssPlanned = details.load,
            structure = workout.structure?.let { toApiStructure(it) },
            externalData = toApiExternalData(details.externalData),
            completedWorkout = workout.completedWorkoutInfo?.takeIf { it.hasAnyData() }?.let { toApiCompletedWorkout(it) },
        )
    }

    private fun toApiCompletedWorkout(info: org.freekode.tp2intervals.domain.workout.CompletedWorkoutInfo): CompletedWorkout =
        CompletedWorkout(
            completedId = info.completedId,
            postActivityComments = info.postActivityComments.takeIf { it.isNotEmpty() },
            attachmentFileNames = info.attachmentFileNames.takeIf { it.isNotEmpty() },
            complianceDurationPercent = info.complianceDurationPercent?.let { java.math.BigDecimal.valueOf(it) },
            complianceDistancePercent = info.complianceDistancePercent?.let { java.math.BigDecimal.valueOf(it) },
            complianceTssPercent = info.complianceTssPercent?.let { java.math.BigDecimal.valueOf(it) },
        )

    private fun toApiType(type: TrainingType): PlannedWorkout.Type? =
        PlannedWorkout.Type.entries.find { it.value == type.name }

    private fun toApiStructure(structure: DomainWorkoutStructure): WorkoutStructure =
        WorkoutStructure(
            targetUnit = WorkoutStructure.TargetUnit.entries.find { it.value == structure.target.name },
            steps = structure.steps.map { toApiWorkoutStep(it) },
        )

    private fun toApiWorkoutStep(step: DomainWorkoutStep): WorkoutStep = when (step) {
        is DomainSingleStep -> WorkoutStep(
            type = WorkoutStep.Type.single,
            name = step.name,
            length = toApiStepLength(step.length),
            target = toApiStepTarget(step.target),
            cadence = step.cadence?.let { toApiStepTarget(it) },
        )
        is MultiStep -> WorkoutStep(
            type = WorkoutStep.Type.multi,
            repetitions = step.repetitions,
            steps = step.steps.map { toApiSingleStep(it) },
        )
        else -> throw IllegalArgumentException("Unknown step type: ${step::class.simpleName}")
    }

    private fun toApiSingleStep(step: DomainSingleStep): SingleStep =
        SingleStep(
            name = step.name,
            length = toApiStepLength(step.length),
            target = toApiStepTarget(step.target),
            cadence = step.cadence?.let { toApiStepTarget(it) },
        )

    private fun toApiStepLength(length: DomainStepLength): StepLength =
        StepLength(
            value = length.value.toInt(),
            unit = StepLength.Unit.entries.find { it.value == length.unit.name }!!,
        )

    private fun toApiStepTarget(target: org.freekode.tp2intervals.domain.workout.structure.StepTarget): StepTarget =
        StepTarget(start = target.start, end = target.end)

    private fun toApiExternalData(data: DomainExternalData): ExternalData =
        ExternalData(
            trainingPeaksId = data.trainingPeaksId,
            intervalsId = data.intervalsId,
            trainerRoadId = data.trainerRoadId,
        )
}
