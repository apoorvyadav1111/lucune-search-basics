# Document Indexer & Searcher

## Overview
This project provides two Java applications using Apache Lucene and Tika:
- **IndexerApp**: Indexes documents from a directory.
- **SearcherApp**: Searches indexed documents.

## Project Structure
- `indexer-app/` - Indexer application source code
- `searcher-app/` - Searcher application source code
- `pom.xml` - Maven build configuration

## Prerequisites
- Java 17 or higher
- Maven 3.8+ installed

## Setup

1. **Clone the repository**

2. **Build the project**
```
mvn clean install
```

## Running the Applications

### IndexerApp

Indexes all files in a directory.

```
mvn exec:java -pl indexer-app -Dexec.mainClass="com.myapp.indexer.IndexerApp" -Dexec.args="/path/to/documents"
```

Replace `/path/to/documents` with the directory you want to index.

### SearcherApp

Searches the index for a query.

```
mvn exec:java -pl searcher-app -Dexec.mainClass="com.myapp.searcher.SearcherApp" -Dexec.args="your search query"
```

Replace `your search query` with your search terms.

## Running Tests

```
mvn test
```

## Additional Notes
```
- The index is stored in the `index/` directory.
- Configuration files can be found in `src/main/resources/`.
```