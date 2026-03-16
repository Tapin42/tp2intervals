package org.freekode.tp2intervals.infrastructure.platform.trainingpeaks.workout

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.freekode.tp2intervals.infrastructure.platform.trainingpeaks.workout.structure.TPWorkoutStructureDTO
import java.time.LocalDateTime

@JsonIgnoreProperties(ignoreUnknown = true)
class TPWorkoutCalendarResponseDTO(
    val workoutDay: LocalDateTime,
    workoutId: String,
    workoutTypeValueId: Int?,
    title: String?,
    totalTimePlanned: Double?,
    tssPlanned: Int?,
    description: String?,
    coachComments: String?,
    structure: TPWorkoutStructureDTO?,
    /** ID of completed workout when paired (null if not completed) */
    val completed: String? = null,
    /** Post-activity comments from athlete/coach */
    val workoutComments: List<TPWorkoutCommentDTO>? = null,
    /** New/unread comment */
    val newComment: String? = null,
    /** Compliance: duration achieved vs planned (0-100+). Green ~80-120%, Yellow 50-79% or 121-150%, etc. */
    val complianceDurationPercent: Double? = null,
    val complianceDistancePercent: Double? = null,
    val complianceTssPercent: Double? = null,
) : TPBaseWorkoutResponseDTO(
    workoutId,
    workoutTypeValueId,
    title,
    totalTimePlanned,
    tssPlanned,
    description,
    coachComments,
    structure
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class TPWorkoutCommentDTO(
    val text: String? = null,
    val comment: String? = null,
    val authorName: String? = null,
    val createdDate: String? = null,
)
