package com.myapp.indexer;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.store.FSDirectory;
import org.apache.tika.Tika;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

public class IndexerApp {
    private static final String INDEX_DIR = "index";
    private static final Tika tika = new Tika();

    public static void main(String[] args){
        if (args.length != 1){
            System.out.println("Usage: java IndexerApp <directory_to_index>");
            System.exit(1);
        }

        // Get the directory to index from command line arguments
        String docsPath = args[0];
        File docsDir = new File(docsPath);

        if(!docsDir.exists() || !docsDir.isDirectory()){
            System.out.println("Provided path is not a valid directory.");
            System.exit(1);
        }

        try {
            // Directory where the index will be stored
            FSDirectory dir = FSDirectory.open(Paths.get(INDEX_DIR));
            // Configure the IndexWriter with a StandardAnalyzer
            IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
            try(IndexWriter writer = new IndexWriter(dir, config)) {
                indexDocs(writer, docsDir);
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    private static void indexDocs(IndexWriter writer, File file) throws IOException{
        if (file.isDirectory()){
            // Recursively index files in the directory
            for (File f : file.listFiles()){
                indexDocs(writer, f);
            }
        } else {
            try {
                // Use Tika to extract text content from the file
                String content = tika.parseToString(file);
                Document doc = new Document();
                doc.add(new StringField("path", file.getAbsolutePath(), Field.Store.YES));
                doc.add(new TextField("contents", content, Field.Store.YES));
                // Add the document to the index
                writer.addDocument(doc);
                System.out.println("Indexed: " + file.getAbsolutePath());
            } catch (Exception e){
                System.err.println("Failed to index file: " + file.getAbsolutePath());
                e.printStackTrace();
            }
        }
    }
}
