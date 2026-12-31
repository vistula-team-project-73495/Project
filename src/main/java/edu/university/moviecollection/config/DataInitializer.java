package edu.university.moviecollection.config;

import edu.university.moviecollection.entity.Movie;
import edu.university.moviecollection.entity.WatchStatus;
import edu.university.moviecollection.repository.MovieRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {
    private final MovieRepository movieRepository;

    public DataInitializer(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (movieRepository.count() > 0) {
            return;
        }

        Movie inception = movie("Inception", "A thief who steals secrets through dream-sharing technology is given a chance to erase his criminal history.", "Science Fiction", 2010, "Christopher Nolan", 148, 9, WatchStatus.WATCHED);
        Movie grandBudapest = movie("The Grand Budapest Hotel", "A legendary concierge and his trusted lobby boy become wrapped up in a family fortune and murder mystery.", "Comedy", 2014, "Wes Anderson", 99, 8, WatchStatus.WATCHED);
        Movie arrival = movie("Arrival", "A linguist works with the military to communicate with mysterious alien spacecraft hovering across the globe.", "Science Fiction", 2016, "Denis Villeneuve", 116, 9, WatchStatus.UNWATCHED);
        Movie parasite = movie("Parasite", "A poor family schemes to become employed by a wealthy household and builds a plan with unexpected consequences.", "Thriller", 2019, "Bong Joon-ho", 132, 10, WatchStatus.WATCHED);
        Movie spiritedAway = movie("Spirited Away", "A young girl enters a world ruled by gods and spirits and must find courage to save her parents.", "Animation", 2001, "Hayao Miyazaki", 125, 9, WatchStatus.UNWATCHED);

        movieRepository.saveAll(List.of(inception, grandBudapest, arrival, parasite, spiritedAway));
    }

    private Movie movie(String title, String description, String genre, int year, String director,
                        int duration, int rating, WatchStatus status) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDescription(description);
        movie.setGenre(genre);
        movie.setReleaseYear(year);
        movie.setDirector(director);
        movie.setDurationMinutes(duration);
        movie.setPersonalRating(rating);
        movie.setStatus(status);
        return movie;
    }

}
