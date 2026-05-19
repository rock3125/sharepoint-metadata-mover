package transformer

import org.apache.tika.metadata.Metadata
import org.apache.tika.parser.AutoDetectParser
import org.apache.tika.parser.ParseContext
import org.apache.tika.sax.BodyContentHandler
import org.slf4j.LoggerFactory
import java.io.InputStream
import com.microsoft.graph.models.DriveItem

class MetadataExtractor {
    private val log = LoggerFactory.getLogger(MetadataExtractor::class.java)

    fun extract(sharepointItem: DriveItem, fileStream: InputStream?): Map<String, String> {
        val metadataMap = mutableMapOf<String, String>()
        
        // 1. Gather metadata from Sharepoint DriveItem
        sharepointItem.name?.let { metadataMap["sharepoint.name"] = it }
        sharepointItem.createdBy?.user?.displayName?.let { metadataMap["sharepoint.createdBy"] = it }
        sharepointItem.lastModifiedBy?.user?.displayName?.let { metadataMap["sharepoint.lastModifiedBy"] = it }
        sharepointItem.createdDateTime?.let { metadataMap["sharepoint.createdDateTime"] = it.toString() }
        sharepointItem.lastModifiedDateTime?.let { metadataMap["sharepoint.lastModifiedDateTime"] = it.toString() }
        sharepointItem.file?.mimeType?.let { metadataMap["sharepoint.mimeType"] = it }
        sharepointItem.size?.let { metadataMap["sharepoint.size"] = it.toString() }

        // 2. Gather metadata from inside the document using Tika
        if (fileStream != null) {
            try {
                val parser = AutoDetectParser()
                val handler = BodyContentHandler(-1) // -1 disables character limit
                val tikaMetadata = Metadata()
                val context = ParseContext()

                parser.parse(fileStream, handler, tikaMetadata, context)

                for (name in tikaMetadata.names()) {
                    val value = tikaMetadata.get(name)
                    if (value != null) {
                        metadataMap["document.$name"] = value
                    }
                }
                log.debug("Successfully extracted inner metadata for ${sharepointItem.name}")
            } catch (e: Exception) {
                log.error("Failed to extract inner document metadata for ${sharepointItem.name}: ${e.message}")
            } finally {
                fileStream.close()
            }
        } else {
            log.warn("File stream is null for ${sharepointItem.name}, skipping inner metadata extraction.")
        }

        return metadataMap
    }
}
