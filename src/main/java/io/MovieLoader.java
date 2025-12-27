package io;

import model.Movie;

import java.util.stream.Stream;

public interface MovieLoader {

    Stream<Movie> loadAll();
}
