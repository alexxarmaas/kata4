package app;

import io.MovieLoader;
import model.Movie;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
public class RemoteMovieLoader implements MovieLoader {

    private final Function<String, Movie> deserialize;
    private static final String url =  "https://datasets.imdbws.com/title.basics.tsv.gz";

    public RemoteMovieLoader(Function<String, Movie> deserialize){
        this.deserialize = deserialize;
    }

    private Stream<Movie> loadFrom(URL url) throws IOException {
        return loadFrom(url.openConnection());
    }

    private Stream<Movie> loadFrom(URLConnection connection) throws IOException {
        return loadFrom(unzip(connection.getInputStream()));
    }

    private Stream<Movie> loadFrom(InputStream input) {
        return loadFrom(toReader(input));
    }

    private Stream<Movie> loadFrom(BufferedReader reader) {
        return reader.lines().skip(1).map(deserialize);
    }

    private BufferedReader toReader(InputStream input) {
        return new BufferedReader(new InputStreamReader(input));
    }

    private InputStream unzip(InputStream inputStream) throws IOException {
        return new GZIPInputStream(new BufferedInputStream(inputStream));
    }

    @Override
    public Stream<Movie> loadAll() {
        try{
            return loadFrom(new URL(url));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
