# CopyExtractor
[![Java CI tests with Maven](https://github.com/brajjan79/CopyExtractor/actions/workflows/maven.yml/badge.svg?branch=main)](https://github.com/brajjan79/CopyExtractor/actions/workflows/maven.yml)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/074f22e39d4c4bbaa99c7fc660ef2e8c)](https://app.codacy.com/gh/brajjan79/CopyExtractor/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
[![Codacy Badge](https://app.codacy.com/project/badge/Coverage/074f22e39d4c4bbaa99c7fc660ef2e8c)](https://app.codacy.com/gh/brajjan79/CopyExtractor/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_coverage)

CopyExtractor scans a given folder for files to unrar or copy depending on the
given configuration.

Junrar is the default archive extractor. Explicitly selecting `auto` tries UnRAR,
then 7-Zip, then Junrar.

Existing extracted files are preserved and are not overwritten. On Linux,
automatic UnRAR detection requires the official RARLAB UnRAR; the legacy
`unrar-free` 0.0.2 implementation is not considered compatible.

**CopyExtractor can**:

-   extract RAR and RAR5 files

-   copy any files based on the configured file types

-   ignore folders and files user does not want copied or extracted

-   include files or folders that user want to have copied or extracted to the
    same place

**CopyExtractor currently does not support**:

-   copying only

-   zip or anything that is not rar

## Install

Installation process is done via Apache Maven.
You may also download the already built artifact.

### Clone repository

```git
git clone https://github.com/brajjan79/CopyExtractor.git
```

### Maven package

```mvn
cd CopyExtractor # Enter repository root directory
mvn package -DskipTests
```

maven will package the source files into a .jar file located in ./target
with the name CopyExtractor-\<version>.jar where \<version> is the current
version on main branch.

## JAVA compatabilities

Requires JDK 17 or newer and Maven 3.9 or newer to build.
The generated application targets Java 17.
CI builds and tests with Java 17 and the latest stable Temurin release.

## Usage

```java
# Display help text.
java -jar \<some path\> CopyExtractor-\<version\>.jar --help

# List archive extractors available on this machine.
java -jar \<some path\> CopyExtractor-\<version\>.jar --list-extractors

# Automatically use UnRAR, then 7-Zip, then Junrar.
java -jar \<some path\> CopyExtractor-\<version\>.jar -f path/to/config_file.json --archive-extractor auto

# Force a specific available extractor.
java -jar \<some path\> CopyExtractor-\<version\>.jar -f path/to/config_file.json --archive-extractor unrar

# Execute configuration
java -jar \<some path\> CopyExtractor-\<version\>.jar -f path/to/config_file.json
```

### CLI

```java
usage: java -jar CopyExtractor-<version>.jar [options]

Options:
 -f,--config-file-path <path>   Local path to configuration file.
 -s,--source-folder <path>      Folder to extract from.
 -t,--target-folder <path>      Folder to extract to.
 -i,--ignore <list>             Files and or folders to ignore Example: 'sample, proof'.
 -ft,--file-types <list>        File types to copy. Example: 'jpg, bmp'
 -if,--include-folders <list>   Exact folder names, case-insensitive, to read with their parent.
 -rx,--group-by-regex <regex>   Regex to group files or folders.
 -R,--recursive                 Extract recursively.
 -kf,--keep-folder              Source folder will be kept.
 -cf,--create-folder            Group root-level copied files; with --keep-folder, use the filename
                                without extension as folder name.
 -le,--list-extractors          List available archive extractors.
 -kfs,--keep-folder-structure   Target dirs will keep the same folder structure as source.
 -d,--dry-run                   This means that no files are impacted or changed.
 -ae,--archive-extractor <auto|unrar|7z|junrar>
                                Archive extractor to use. Defaults to junrar.
 -v,--version                   Print CopyExtractor version.
 -h,--help                      Prints this Help Text
```

### Configuration file

Maybe the easiest way to use the CopyExtractor is to provide a configuration file.
The configuration file is written in JSON format.

Use `--config-file-path <path>` or both `--source-folder <path>` and `--target-folder <path>`.
CLI flags such as `--recursive` take no value: include the flag for true, omit it for false.
With a configuration file, only `--dry-run` and `--archive-extractor` override its settings;
other CLI configuration options are ignored.
JSON uses camelCase names, for example `keepFolder` corresponds to `--keep-folder`.
The JSON `folders` array provides the input/output pairs instead of CLI source/target options.

**Key description:**

-   **fileTypes** List of Strings, Example: `["jpg", "png"]`. File types to scan for and copy.

-   **ignore** List of Strings, Example: `["sample"]`. Folders or files that will be ignored.

-   **includeFolders** List of Strings, Example: `["sub", "subs"]`. Exact folder names, matched without regard to case, whose contents are processed with their parent instead of as separate releases. `subs` matches `Subs`, but does not match `Movie.MULTISUBS.1080p`.

-   **folders** List of Objects, Example `[{"inputFolder":"C:/input", "outputFolder":"C:/output"}]`. List of objects containing keys inputFolder and outputFolder.

-   **groupByRegex** String, Example: `"(?<=[0-9]{4}).*"`. GroupByRegex is a regex that when detected will put multiple found items in the same directory. The example `"(?<=[0-9]{4}).*"` would group all items based on the year and name before year.

-   **keepFolder** boolean, Example: `true`. If **true** files extracted or copied from a folder will be copied or extracted to a folder with the same name. If **false** files will be copied or extracted directly to **outputFolder**.

-   **createFolder** boolean, Example: `true`. If **true** files copied from a root folder will be copied to a folder with the same name as the file without the file ending. If **false** files will be copied to a folder in **outputFolder**.

-   **keepFolderStructure** boolean, Example: `false`. only affected if recursive is **true**. If **true** files will be extracted and copied to the same structure as the inputFolder has, if **false** files will be copied to outputFolder unless groupByRegex groups the files.

-   **recursive** boolean, Example: `true`. If **false** only files and folders directly in inputFolder will be scanned and folders inside folders will be ignored, unless in includedFolders list. If **true** each folder with multiple folders inside them that contains files that can be copied or unrared is considered an inputFolder.

-   **dryRun** boolean, Example: `true`. If **true** will only log action but none will be taken.

-   **archiveExtractor** String, one of `auto`, `unrar`, `7z` or `junrar`. Defaults to `junrar`. Explicit `auto` tries UnRAR, then 7-Zip, then Junrar.

```JSON
# Note: Only folders are mandatory.
{
    "fileTypes": [
        "jpg",
        "png",
        "PNG",
        "gif",
        "mp4",
        "mkv"
    ],
    "ignore": [
        "sample"
    ],
    "includeFolders": [
        "notes"
    ],
    "folders": [
        {
            "inputFolder": "C:/test",
            "outputFolder": "C:/test/out"
        }
    ],
    "groupByRegex":"([.2018.])",
    "keepFolder": false,
    "createFolder": true, 
    "keepFolderStructure": false,
    "recursive": true,
    "dryRun": false,
    "archiveExtractor": "junrar"
}
```
