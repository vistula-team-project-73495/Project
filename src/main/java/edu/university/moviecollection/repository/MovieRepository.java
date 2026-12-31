package edu.university.moviecollection.repository;

import edu.university.moviecollection.entity.Movie;
import edu.university.moviecollection.entity.WatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByTitleContainingIgnoreCaseOrderByDateAddedDesc(String title);

    List<Movie> findByGenreIgnoreCaseOrderByDateAddedDesc(String genre);

    List<Movie> findByStatusOrderByDateAddedDesc(WatchStatus status);

    @Query("select count(m) from Movie m where m.status = edu.university.moviecollection.entity.WatchStatus.WATCHED")
    long countWatched();

    @Query("select count(m) from Movie m where m.status = edu.university.moviecollection.entity.WatchStatus.UNWATCHED")
    long countUnwatched();

    @Query("select coalesce(avg(m.personalRating), 0.0) from Movie m")
    double averageRating();
}
