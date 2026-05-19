# Sharepoint metadata mover

A robust Kotlin application that connects to a SharePoint site, processes document metadata (both SharePoint properties and internal document metadata), and moves files to a target SharePoint location based on configurable mapping rules.

## Features

- **SharePoint Integration**: Authenticates via Azure Active Directory using Client Certificates (Azure Identity).
- **Metadata Extraction**: Gathers SharePoint properties (author, creation date, etc.) and deep internal document metadata using Apache Tika (supports Office files, PDFs, Images, etc.).
- **Rule-based Mapping**: Configurable rules to inspect specific metadata fields and route files to different destination folders.
- **Local Staging**: Safely downloads mapped files to a unique local job folder before initiating the final move to the target SharePoint.
- **Resilient**: Processes files individually, logs errors securely, and skips failed documents without halting the entire job.
- **Pro Logging**: Uses SLF4J and Logback for detailed, configurable logging.

## Requirements

- Java 17 or higher
- Gradle
- Azure AD App Registration with Graph API permissions (e.g., `Sites.Read.All`, `Sites.ReadWrite.All`) and a valid Client Certificate.

## Configuration

Set the following environment variables before running:

- `AZURE_TENANT_ID`: Your Azure AD Tenant ID.
- `AZURE_CLIENT_ID`: Your Azure AD Application Client ID.
- `AZURE_CERT_PATH`: Path to the `.pem` or `.pfx` certificate file.
- `SOURCE_SITE_ID`: The Graph API Site ID of the source SharePoint site.
- `TARGET_SITE_ID`: The Graph API Site ID of the target SharePoint site.

## Building

```bash
gradle build
```

## Running

```bash
gradle run
```

## Mapping Rules

Currently configured in `Main.kt`. The `MetadataMapper` takes a list of `MappingRule`s:

1. `propertyName`: The key of the metadata (e.g., `document.dc:creator` for author, `sharepoint.mimeType` for type).
2. `expectedText`: The string to match against the property value (case-insensitive contains).
3. `destinationFolder`: The folder in the target SharePoint where the file should be moved.
