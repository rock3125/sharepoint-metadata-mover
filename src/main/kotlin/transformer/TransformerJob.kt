package transformer

import com.microsoft.graph.models.DriveItem
import org.slf4j.LoggerFactory
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

class TransformerJob(
    private val sourceClient: SharepointClient,
    private val targetClient: SharepointClient,
    private val extractor: MetadataExtractor,
    private val mapper: MetadataMapper,
    private val sourceSiteId: String,
    private val targetSiteId: String
) {
    private val log = LoggerFactory.getLogger(TransformerJob::class.java)
    private val jobId = UUID.randomUUID().toString()
    private val jobFolder = File("jobs/$jobId")

    init {
        jobFolder.mkdirs()
        log.info("Initialized TransformerJob with ID: $jobId. Local folder: ${jobFolder.absolutePath}")
    }

    fun run() {
        log.info("Starting transformation job $jobId")
        
        // 1. Read files from source Sharepoint
        val filesToProcess = sourceClient.listFilesInSite(sourceSiteId)
        log.info("Found ${filesToProcess.size} files to process.")

        val filesToMove = mutableListOf<MappedFile>()

        // 2. Process documents one by one
        for (item in filesToProcess) {
            val itemName = item.name ?: "Unknown"
            try {
                log.info("Processing file: $itemName")
                
                // Download to get inner metadata
                val inputStream = sourceClient.downloadFile(sourceSiteId, item.id!!)
                
                // Extract metadata (Sharepoint + Document)
                val metadata = extractor.extract(item, inputStream)
                
                // 3. Map metadata
                val destination = mapper.evaluate(metadata)
                
                if (destination != null) {
                    log.info("File '$itemName' marked for move to '$destination'")
                    
                    // 4. Store locally in unique job folder
                    // We need to re-download since the stream was consumed by Tika
                    val fileToSave = File(jobFolder, "${item.id}_$itemName")
                    val newStream = sourceClient.downloadFile(sourceSiteId, item.id!!)
                    if (newStream != null) {
                        Files.copy(newStream, fileToSave.toPath(), StandardCopyOption.REPLACE_EXISTING)
                        newStream.close()
                        
                        filesToMove.add(MappedFile(fileToSave, destination))
                        log.info("Successfully stored '$itemName' locally at ${fileToSave.absolutePath}")
                    } else {
                        log.error("Failed to re-download file '$itemName' for local storage.")
                    }
                } else {
                    log.info("File '$itemName' did not match any mapping rules. Skipping.")
                }
            } catch (e: Exception) {
                log.error("Error processing file '$itemName': ${e.message}", e)
                // Log error and skip
            }
        }

        // 5. The move process
        log.info("Starting move process for ${filesToMove.size} files.")
        for (mappedFile in filesToMove) {
            try {
                val success = targetClient.uploadFile(targetSiteId, mappedFile.destinationFolder, mappedFile.file)
                if (success) {
                    log.info("Successfully moved ${mappedFile.file.name} to target Sharepoint.")
                } else {
                    log.error("Failed to move ${mappedFile.file.name} to target Sharepoint.")
                }
            } catch (e: Exception) {
                log.error("Exception during move of ${mappedFile.file.name}: ${e.message}", e)
            }
        }
        
        log.info("Transformation job $jobId completed.")
        
        // Optional: Clean up local job folder
        // jobFolder.deleteRecursively()
    }
}

data class MappedFile(val file: File, val destinationFolder: String)
