package org.freekode.tp2intervals.domain.workout

/**
 * Information about a completed workout (TrainingPeaks-specific).
 * Populated when the workout has been done and data is available from the source platform.
 */
data class CompletedWorkoutInfo(
    /** ID of the completed workout/activity when paired (TrainingPeaks) */
    val completedId: String?,
    /** Post-activity comments from athlete or coach */
    val postActivityComments: List<String>,
    /** Attached file names (e.g. FIT, GPX) - filenames only, not file content */
    val attachmentFileNames: List<String>,
    /** Compliance: duration achieved vs planned (0-100+). null if not applicable */
    val complianceDurationPercent: Double?,
    /** Compliance: distance achieved vs planned (0-100+). null if not applicable */
    val complianceDistancePercent: Double?,
    /** Compliance: TSS achieved vs planned (0-100+). null if not applicable */
    val complianceTssPercent: Double?,
) {
    fun hasAnyData(): Boolean =
        completedId != null ||
            postActivityComments.isNotEmpty() ||
            attachmentFileNames.isNotEmpty() ||
            complianceDurationPercent != null ||
            complianceDistancePercent != null ||
            complianceTssPercent != null

    companion object {
        fun empty() = CompletedWorkoutInfo(
            completedId = null,
            postActivityComments = emptyList(),
            attachmentFileNames = emptyList(),
            complianceDurationPercent = null,
            complianceDistancePercent = null,
            complianceTssPercent = null,
        )
    }
}
