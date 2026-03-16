package org.freekode.tp2intervals.infrastructure.platform.trainingpeaks.workout

import org.freekode.tp2intervals.domain.workout.Attachment
import org.freekode.tp2intervals.infrastructure.platform.trainingpeaks.TrainingPeaksApiClient
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class TPAttachmentService(
    private val trainingPeaksApiClient: TrainingPeaksApiClient,
    @Value("\${app.attachments.enabled}") private val attachmentsEnabled: Boolean,
) {
    private val log = LoggerFactory.getLogger(this.javaClass)

    fun getAttachments(userId: String, workoutId: String): List<Attachment> {
        if (!attachmentsEnabled) {
            log.info("Attachments not enabled")
            return emptyList()
        }

        val workoutDetails = trainingPeaksApiClient.getWorkoutDetails(userId, workoutId)
        return workoutDetails.attachmentFileInfos
            .map {
                val attachment = trainingPeaksApiClient.downloadWorkoutAttachment(userId, workoutId, it.fileId)
                Attachment(it.fileName, attachment)
            }
    }

    /** Returns attachment filenames only (no download). Used for completed-workout metadata. */
    fun getAttachmentFileNames(userId: String, workoutId: String): List<String> {
        return try {
            val workoutDetails = trainingPeaksApiClient.getWorkoutDetails(userId, workoutId)
            workoutDetails.attachmentFileInfos.map { it.fileName }
        } catch (e: Exception) {
            log.warn("Could not fetch workout details for $workoutId: ${e.message}")
            emptyList()
        }
    }
}