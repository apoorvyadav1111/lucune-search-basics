package com.myapp.searcher;

import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.FSDirectory;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.search.highlight.TokenSources;

import java.nio.file.Paths;

public class SearcherApp {
    private static final String INDEX_DIR = "index";

    public static void main(String[] args){
        if (args.length != 1){
            System.out.println("Usage: java SearcherApp <search_query>");
            System.exit(1);
        }

        String queryString = args[0];
        // Open the index directory and create a DirectoryReader
        try(DirectoryReader reader = DirectoryReader.open(FSDirectory.open(Paths.get(INDEX_DIR)))){
            // Create an IndexSearcher which is used to search the index
            IndexSearcher searcher = new IndexSearcher(reader);

            // We create the query parser on the "contents" field using a StandardAnalyzer
            QueryParser parser = new QueryParser("contents", new StandardAnalyzer());

            // parse the query string into a Query object
            Query query = parser.parse(queryString);

            // Search the index for the top 10 results
            TopDocs results = searcher.search(query, 10);

            System.out.println("Found " + results.totalHits.value + " hits.");

            // Queryscorer lets us know which terms in the document matched the query
            QueryScorer scorer = new QueryScorer(query, "contents");

            // SimpleHTMLFormatter allows us to specify the pre and post tags used to highlight the terms
            // Can add CSS styling here if desired
            SimpleHTMLFormatter formatter = new SimpleHTMLFormatter("<b>", "</b>");

            // Highlighter uses the formatter and scorer to highlight the terms in the text
            Highlighter highlighter = new Highlighter(formatter, scorer);

            // scoreDocs contains the matched documents ids and their scores
            for (ScoreDoc hit : results.scoreDocs){
                // Retrieve the matched document
                Document doc = searcher.doc(hit.doc);

                // Get the content of the document
                String content = doc.get("contents");

                // Create a TokenStream to analyze the content
                TokenStream tokenStream = TokenSources.getAnyTokenStream(
                        searcher.getIndexReader(),
                        hit.doc,
                        "contents",
                        new StandardAnalyzer()
                );

                // Get the best fragment containing matched terms
                String snippet = highlighter.getBestFragment(tokenStream, content);

                // Print the path, BM25 score, and highlighted snippet
                System.out.println("Path: " + doc.get("path") + "\n Score: " + hit.score);
                System.out.println("Fragment: " + (snippet != null ? snippet : "No snippet available"));
                System.out.println("----------------------------------------------------");
            }
        }
        catch (Exception e){
            e.printStackTrace();
            System.exit(1);
        }
    }
}
