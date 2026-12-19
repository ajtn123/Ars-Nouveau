package com.hollingsworth.arsnouveau.api.documentation.search;

import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import com.hollingsworth.arsnouveau.api.registry.DocumentationRegistry;
import com.hollingsworth.arsnouveau.common.util.Log;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cjk.CJKAnalyzer;
import org.apache.lucene.analysis.en.EnglishAnalyzer;
import org.apache.lucene.analysis.miscellaneous.PerFieldAnalyzerWrapper;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StoredField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.StoredFields;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.apache.lucene.util.IOUtils;
import org.apache.lucene.util.QueryBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Search {
    public static IndexSearcher searcher;
    public static PerFieldAnalyzerWrapper analyzer = new PerFieldAnalyzerWrapper(new StandardAnalyzer());
    // Just Enough Characters replaces this before each indexing to search by pinyin.
    public static Analyzer cjkAnalyzer = new CJKAnalyzer();
    public static List<ConnectedSearch> connectedSearches = new ArrayList<>();

    public static void addConnectedSearch(ConnectedSearch connectedSearch){
        connectedSearches.add(connectedSearch);
    }

    // Documentation is rebuilt from localized entries on each login and data reload.
    // Keep one in-memory index, with no shared configuration-directory lock or stale readers.
    public static synchronized void initSearchIndex() {
        try {
            if (searcher != null) {
                var reader = (DirectoryReader) searcher.getIndexReader();
                searcher = null;
                IOUtils.close(reader, reader.directory());
            }
            analyzer = new PerFieldAnalyzerWrapper(new StandardAnalyzer(), Map.of("title", new EnglishAnalyzer(),
                    "titleGrams", new NGramAnalyzer(2, 3), "tags", new EnglishAnalyzer(),
                    "titleCjk", cjkAnalyzer, "tagsCjk", cjkAnalyzer));
            Directory directory = new ByteBuffersDirectory();
            try {
                try (var writer = new IndexWriter(directory, new IndexWriterConfig(analyzer))) {
                    indexEntries(writer);
                }
                var reader = DirectoryReader.open(directory);
                searcher = new IndexSearcher(reader);
                Log.getLogger().info("Indexed {} guidebook documents", reader.numDocs());
            } finally {
                if (searcher == null) directory.close();
            }
        } catch (Exception e) {
            Log.getLogger().error("Failed to build the guidebook search index", e);
        }
    }

    private static void indexEntries(IndexWriter writer) throws java.io.IOException {
        for (DocEntry docEntry : DocumentationRegistry.getEntries()) {
            Document document = new Document();
            document.add(new StoredField("ID", docEntry.id().toString()));
            document.add(new TextField("title", docEntry.entryTitle().getString(), Field.Store.YES));
            document.add(new TextField("titleGrams", docEntry.entryTitle().getString(), Field.Store.YES));
            document.add(new TextField("titleCjk", docEntry.entryTitle().getString(), Field.Store.NO));
            for (Component tag : docEntry.searchTags()) {
                document.add(new TextField("tags", tag.getString(), Field.Store.YES));
                document.add(new TextField("tagsCjk", tag.getString(), Field.Store.NO));
            }
            writer.addDocument(document);
        }
        for (int i = 0; i < connectedSearches.size(); i++) {
            ConnectedSearch connectedSearch = connectedSearches.get(i);
            Document document = new Document();
            document.add(new StoredField("ID", connectedSearch.entryId().toString()));
            document.add(new StoredField("connectedIndex", i));
            document.add(new TextField("title", connectedSearch.title().getString(), Field.Store.YES));
            document.add(new TextField("titleGrams", connectedSearch.title().getString(), Field.Store.YES));
            document.add(new TextField("titleCjk", connectedSearch.title().getString(), Field.Store.NO));
            writer.addDocument(document);
        }
    }

    public static synchronized List<Result> search(String query) {
        if (searcher == null || query == null || query.isBlank()) {
            return List.of();
        }
        query = query.trim().toLowerCase(Locale.ROOT);
        List<Result> results = new ArrayList<>();
        try{
            MultiFieldQueryParser parser = new MultiFieldQueryParser(new String[]{"title", "titleGrams", "tags"}, analyzer, Map.of("tags", 2.0f, "title", 4.0f, "titleGrams",  0.5f));
            parser.setDefaultOperator(QueryParser.Operator.OR);
            Query nGramQuery = parser.parse(query);
            if(nGramQuery == null){
                return results;
            }
            BooleanQuery.Builder booleanClauses = new BooleanQuery.Builder().add(nGramQuery, BooleanClause.Occur.SHOULD);
            if (query.codePoints().anyMatch(Search::isCjk)) {
                QueryBuilder queryBuilder = new QueryBuilder(cjkAnalyzer);
                BooleanQuery.Builder cjkClauses = new BooleanQuery.Builder().setMinimumNumberShouldMatch(1);
                Query titleQuery = queryBuilder.createPhraseQuery("titleCjk", query);
                Query tagsQuery = queryBuilder.createPhraseQuery("tagsCjk", query);
                if (titleQuery != null) cjkClauses.add(titleQuery, BooleanClause.Occur.SHOULD);
                if (tagsQuery != null) cjkClauses.add(tagsQuery, BooleanClause.Occur.SHOULD);
                booleanClauses.add(cjkClauses.build(), BooleanClause.Occur.MUST);
            } else {
                booleanClauses.setMinimumNumberShouldMatch(1);
            }

            TopDocs topDocs = searcher.search(booleanClauses.build(), 100);
            StoredFields storedFields = searcher.storedFields();
            for(ScoreDoc doc : topDocs.scoreDocs){
                if(doc.score < 0.5f)
                    continue;
                Document document = storedFields.document(doc.doc);
                Identifier entryId = Identifier.tryParse(document.get("ID"));
                String connectedIndex = document.get("connectedIndex");
                DocEntry entry = DocumentationRegistry.getEntry(entryId);
                if(connectedIndex != null){
                    ConnectedSearch connectedSearch = connectedSearches.get(Integer.parseInt(connectedIndex));
                    results.add(new Result(entry, connectedSearch.title(), connectedSearch.icon()));
                }else {
                    results.add(new Result(entry, entry.entryTitle(), entry.renderStack()));
                }
            }
            String finalQuery = query;
            results.sort((a, b) -> {
                int aScore = a.entry.entryTitle().getString().toLowerCase(Locale.ROOT).startsWith(finalQuery) ? 1 : 0;
                int bScore = b.entry.entryTitle().getString().toLowerCase(Locale.ROOT).startsWith(finalQuery) ? 1 : 0;
                return bScore - aScore;
            });
        }catch (Exception e) {
            if(e instanceof ParseException){
                return results;
            }
            e.printStackTrace();
        }
        return results;
    }

    private static boolean isCjk(int codePoint) {
        return switch (Character.UnicodeScript.of(codePoint)) {
            case HAN, HIRAGANA, KATAKANA, HANGUL -> true;
            default -> false;
        };
    }

    public record Result(DocEntry entry, Component displayTitle, ItemStack icon) {
    }
}
