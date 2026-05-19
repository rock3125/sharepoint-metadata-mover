package transformer

import org.slf4j.LoggerFactory

data class MappingRule(
    val propertyName: String,
    val expectedText: String,
    val destinationFolder: String
)

class MetadataMapper(private val rules: List<MappingRule>) {
    private val log = LoggerFactory.getLogger(MetadataMapper::class.java)

    /**
     * Evaluates the gathered metadata against the mapping rules.
     * Returns the destination folder if a match is found, otherwise null.
     */
    fun evaluate(metadata: Map<String, String>): String? {
        for (rule in rules) {
            val value = metadata[rule.propertyName]
            if (value != null && value.contains(rule.expectedText, ignoreCase = true)) {
                log.debug("Match found: Property '${rule.propertyName}' contains '${rule.expectedText}'. Destination: ${rule.destinationFolder}")
                return rule.destinationFolder
            }
        }
        return null
    }
}
