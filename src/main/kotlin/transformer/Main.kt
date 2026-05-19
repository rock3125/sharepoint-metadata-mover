package transformer

import org.slf4j.LoggerFactory
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val log = LoggerFactory.getLogger("Main")
    log.info("Starting Transformer Application")

    // In a real application, these would come from config files, environment variables, or arguments
    val tenantId = System.getenv("AZURE_TENANT_ID") ?: "dummy-tenant-id"
    val clientId = System.getenv("AZURE_CLIENT_ID") ?: "dummy-client-id"
    val certPath = System.getenv("AZURE_CERT_PATH") ?: "dummy-cert.pem"
    
    val sourceSiteId = System.getenv("SOURCE_SITE_ID") ?: "source-site-id"
    val targetSiteId = System.getenv("TARGET_SITE_ID") ?: "target-site-id"

    // If we're missing crucial credentials, we might want to warn or exit in a real app,
    // but for the sake of demonstration/compilation we proceed or use dummy values.
    if (tenantId == "dummy-tenant-id") {
        log.warn("Using dummy credentials. The application might fail to authenticate against Sharepoint.")
    }

    try {
        val sourceClient = SharepointClient(tenantId, clientId, certPath)
        val targetClient = SharepointClient(tenantId, clientId, certPath) // Could be a different client/tenant
        
        val extractor = MetadataExtractor()
        
        val rules = listOf(
            MappingRule("document.dc:creator", "Alice", "ProjectA"),
            MappingRule("sharepoint.name", "financial", "FinanceDocs"),
            MappingRule("document.Content-Type", "image/jpeg", "Images")
        )
        val mapper = MetadataMapper(rules)
        
        val job = TransformerJob(
            sourceClient = sourceClient,
            targetClient = targetClient,
            extractor = extractor,
            mapper = mapper,
            sourceSiteId = sourceSiteId,
            targetSiteId = targetSiteId
        )
        
        job.run()
        
        log.info("Application finished successfully.")
    } catch (e: Exception) {
        log.error("Fatal error during application execution: ${e.message}", e)
        exitProcess(1)
    }
}
