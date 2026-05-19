# Metadata dependent transformer

This is a kotlin programming project, written like a pro developer would.  This program connects to a Sharepoint site,
reads all the files from this site, process their metadata, and given a metadata mapper, makes decisions based on the
metadata to move files to a new Sharepoint site.

## Requirements

### Sharepoint reading
- Read from a Sharepoint site given credentials and Azure certificates (already present/known).
- Read all files from this site, and gather all their metadata.  
- This includes metadata from Sharepoint, and metadata from inside the document (requiring the document to be read / processed).
- Files in this Sharepoint site are office files and images.
- Log errors, and skip files that can't be processed.
- Log success.

### Metadata mapping
- Create a metadata mapper.  The mapper consists of three fields.  The metadata property to look at, the text to look for in that metadata, and a new folder / Sharepoint reference to move the data to at a later stage.
- Documents are processed one by one.
- Make sure the metadata for each document is stored in a name/value dictionary.

### Sharepoint moving
- Each file that could be mapped and was marked for copy/move is now logged
- These files are stored locally in a unique job folder, before being moved.

### The move process
- All files that have been put in the appropriate job folder are now moved.
- Go through each file
- Connect to the remote Sharepoint site.
- Copy the file from our local job folder to the remote Sharepoint site.

