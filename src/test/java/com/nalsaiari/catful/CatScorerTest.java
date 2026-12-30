package com.nalsaiari.catful;

import com.nalsaiari.catful.entity.*;
import com.nalsaiari.catful.service.CatScorer;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CatScorerTest {

    private final CatScorer scorer = new CatScorer();

    private static final LocalDate DEC_10 = LocalDate.of(2026, 12, 10);
    private static final Location STERLING = new Location(39.00, -77.41);

    // Each helper fills in only one detail, so a test checks one rule at a time
    private Cat withColor(CatColor color) {
        return new Cat(null, null, null, color, null, null, null, null, null);
    }

    private Cat withBreed(CatBreed breed) {
        return new Cat(null, null, null, null, breed, null, null, null, null);
    }

    private Cat withMarkings(CatMarking... markings) {
        return new Cat(null, null, null, null, null, Set.of(markings), null, null, null);
    }

    private Cat seenOn(LocalDate date) {
        return new Cat(null, null, null, null, null, null, null, date, null);
    }

    private Cat seenAt(Location place) {
        return new Cat(null, null, null, null, null, null, null, null, place);
    }

    @Test
    void unknownColorScoresBetweenMatchAndMismatch() {
        Cat lost = withColor(CatColor.BLACK);

        double match    = scorer.score(lost, withColor(CatColor.BLACK));
        double unknown  = scorer.score(lost, withColor(null));
        double mismatch = scorer.score(lost, withColor(CatColor.ORANGE));

        assertTrue(match > unknown);
        assertTrue(unknown > mismatch);
    }

    @Test
    void sameBreedBeatsDifferentBreed() {
        Cat lost = withBreed(CatBreed.SIAMESE);

        double same      = scorer.score(lost, withBreed(CatBreed.SIAMESE));
        double different = scorer.score(lost, withBreed(CatBreed.MAINE_COON));

        assertTrue(same > different);
    }

    @Test
    void sharingSomeMarkingsGetsPartialCredit() {
        Cat lost = withMarkings(CatMarking.WHITE_PAWS, CatMarking.TORN_EAR);

        double both = scorer.score(lost, withMarkings(CatMarking.WHITE_PAWS, CatMarking.TORN_EAR));
        double one  = scorer.score(lost, withMarkings(CatMarking.WHITE_PAWS));
        double none = scorer.score(lost, withMarkings(CatMarking.TABBY_STRIPES));

        assertTrue(both > one);
        assertTrue(one > none);
    }

    @Test
    void foundLongBeforeLostScoresZero() {
        double score = scorer.score(seenOn(DEC_10), seenOn(DEC_10.minusWeeks(3)));

        assertEquals(0, score);
    }

    @Test
    void foundOneDayEarlyScoresSameAsSameDay() {
        Cat lost = seenOn(DEC_10);

        double sameDay  = scorer.score(lost, seenOn(DEC_10));
        double dayEarly = scorer.score(lost, seenOn(DEC_10.minusDays(1)));

        assertEquals(sameDay, dayEarly);
    }

    @Test
    void closerCatScoresHigher() {
        Cat lost = seenAt(STERLING);

        double near = scorer.score(lost, seenAt(new Location(39.01, -77.41)));   // under 1 mile
        double far  = scorer.score(lost, seenAt(new Location(39.14, -77.41)));   // about 10 miles

        assertTrue(near > far);
    }

    @Test
    void nothingKnownScoresFifty() {
        assertEquals(50, scorer.score(withColor(null), withColor(null)));
    }
}