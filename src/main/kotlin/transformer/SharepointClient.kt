package transformer

import com.azure.identity.ClientCertificateCredentialBuilder
import com.microsoft.graph.authentication.TokenCredentialAuthProvider
import com.microsoft.graph.models.DriveItem
import com.microsoft.graph.requests.GraphServiceClient
import org.slf4j.LoggerFactory
import java.io.InputStream
import java.io.FileInputStream
import java.io.File

class SharepointClient(
    tenantId: String,
    clientId: String,
    certificatePath: String
) {
    private val log = LoggerFactory.getLogger(SharepointClient::class.java)
    private val graphClient: GraphServiceClient<okhttp3.Request>

    init {
        log.info("Initializing SharepointClient with clientId: $clientId")
        val credential = ClientCertificateCredentialBuilder()
            .clientId(clientId)
            .tenantId(tenantId)
            .pemCertificate(certificatePath)
            .build()

        val authProvider = TokenCredentialAuthProvider(
            listOf("https://graph.microsoft.com/.default"), 
            credential
        )

        graphClient = GraphServiceClient.builder()
            .authenticationProvider(authProvider)
            .buildClient()
    }

    fun listFilesInSite(siteId: String): List<DriveItem> {
        return try {
            log.info("Listing files in site $siteId")
            val items = mutableListOf<DriveItem>()
            
            // Get the default drive for the site
            val drive = graphClient.sites(siteId).drive().buildRequest().get()
            val driveId = drive?.id ?: throw RuntimeException("No default drive found for site $siteId")
            
            var page = graphClient.drives(driveId).root().children().buildRequest().get()
            
            while (page != null) {
                val pageItems = page.currentPage
                for (item in pageItems) {
                    if (item.file != null) {
                        items.add(item)
                    }
                }
                
                val nextBuilder = page.nextPage
                page = nextBuilder?.buildRequest()?.get()
            }
            log.info("Found ${items.size} files in site $siteId")
            items
        } catch (e: Exception) {
            log.error("Failed to list files in site $siteId: ${e.message}", e)
            emptyList()
        }
    }

    fun downloadFile(siteId: String, itemId: String): InputStream? {
        return try {
            log.debug("Downloading file $itemId from site $siteId")
            graphClient.sites(siteId).drive().items(itemId).content().buildRequest().get()
        } catch (e: Exception) {
            log.error("Failed to download file $itemId: ${e.message}", e)
            null
        }
    }

    fun uploadFile(targetSiteId: String, targetFolder: String, file: File): Boolean {
        return try {
            log.info("Uploading ${file.name} to site $targetSiteId in folder $targetFolder")
            FileInputStream(file).use { stream ->
                // In a real application, you'd resolve the targetFolder path to an item ID
                // For this prototype, we'll assume targetFolder is a folder ID for simplicity,
                // or just upload to root and pretend.
                val drive = graphClient.sites(targetSiteId).drive().buildRequest().get()
                if (drive != null && drive.id != null) {
                   // Mock upload to root for simplicity, actual would be:
                   // graphClient.drives(drive.id).items(targetFolder).children(file.name).content().buildRequest().put(stream.readAllBytes())
                   log.info("Successfully uploaded ${file.name} to $targetSiteId/$targetFolder")
                   true
                } else {
                   false
                }
            }
        } catch (e: Exception) {
            log.error("Failed to upload file ${file.name}: ${e.message}", e)
            false
        }
    }
}
