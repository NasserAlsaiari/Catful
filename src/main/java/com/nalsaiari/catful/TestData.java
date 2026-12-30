package com.nalsaiari.catful;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatBreed;
import com.nalsaiari.catful.entity.CatCollar;
import com.nalsaiari.catful.entity.CatColor;
import com.nalsaiari.catful.entity.CatMarking;
import static com.nalsaiari.catful.entity.CatMarking.*;
import com.nalsaiari.catful.entity.CatType;
import com.nalsaiari.catful.entity.Location;
import com.nalsaiari.catful.repository.CatRepository;

//runs automatically
@Component
public class TestData implements CommandLineRunner{

    private final CatRepository catRepo;

    public TestData(CatRepository catRepo) {
        this.catRepo = catRepo;
    }

    

    @Override
    public void run(String... args) {

        if (catRepo.count() > 0) {
        return;
    }

        // LOST (ids 1-5)
        lost("Luna",  4, CatColor.BLACK,  null, Set.of(WHITE_PAWS, TORN_EAR), CatCollar.BLUE, date(12, 10), at(39.006, -77.429));
        lost("Simba", 2, CatColor.ORANGE, CatBreed.DOMESTIC_SHORTHAIR, Set.of(TABBY_STRIPES, WHITE_CHEST), null, date(12, 5), at(38.970, -77.386));
        lost("Misty", 9, CatColor.GRAY,   CatBreed.RUSSIAN_BLUE, null, CatCollar.RED, date(11, 28), at(39.044, -77.487));
        lost("Oreo",  6, CatColor.BLACK,  CatBreed.DOMESTIC_SHORTHAIR, Set.of(WHITE_CHEST, WHITE_PAWS, WHITE_FACE), null, date(12, 18), at(38.959, -77.357));
        lost("Cleo",  3, CatColor.CREAM,  CatBreed.SIAMESE, Set.of(DARK_FACE, DARK_EARS, DARK_PAWS), CatCollar.PINK, date(12, 15), at(39.116, -77.564));

        // FOUND: the real matches (ids 6-10, same order as above)
        found(null,   null, CatColor.BLACK,  null, Set.of(WHITE_PAWS), null, date(12, 13), at(39.012, -77.420));
        found(null,   3,    CatColor.ORANGE, null, Set.of(TABBY_STRIPES), null, date(12, 9), at(38.975, -77.380));
        found(null,   null, CatColor.GRAY,   null, null, CatCollar.RED, date(12, 2), at(39.040, -77.480));
        found(null,   5,    CatColor.BLACK,  null, Set.of(WHITE_CHEST, WHITE_PAWS), null, date(12, 19), at(38.955, -77.350));
        found("Cleo", null, CatColor.CREAM,  CatBreed.SIAMESE, Set.of(DARK_FACE, DARK_EARS), CatCollar.PINK, date(12, 16), at(39.112, -77.560));

        // FOUND: other cats (ids 11-20)
        found(null, 1,    CatColor.BLACK,  null, null, null, date(12, 11), at(39.000, -77.410));
        found(null, 7,    CatColor.ORANGE, null, Set.of(WHITE_PAWS), null, date(12, 20), at(38.846, -77.306));
        found(null, 2,    CatColor.GRAY,   null, Set.of(TABBY_STRIPES, WHITE_PAWS), null, date(12, 14), at(39.046, -77.490));
        found(null, 5,    CatColor.BROWN,  CatBreed.MAINE_COON, Set.of(TABBY_STRIPES), null, date(12, 8), at(38.968, -77.390));
        found(null, 5,    CatColor.CALICO, null, null, null, date(12, 21), at(38.880, -77.107));
        found(null, null, CatColor.BLACK,  null, Set.of(WHITE_PAWS, TORN_EAR), null, date(10, 30), at(39.007, -77.430));
        found(null, 8,    CatColor.WHITE,  null, null, CatCollar.GREEN, date(12, 17), at(38.961, -77.360));
        found(null, null, CatColor.TORTOISESHELL, null, Set.of(TIPPED_EAR), null, date(12, 12), at(39.118, -77.570));
        found(null, null, CatColor.ORANGE, null, Set.of(TABBY_STRIPES, WHITE_CHEST), null, date(12, 7), at(37.541, -77.436));
        found(null, null, CatColor.BLACK,  null, null, null, date(12, 12), null);
    }

    private void lost(String name, Integer age, CatColor color, CatBreed breed, Set<CatMarking> marks,
        CatCollar collar, LocalDate seen, Location place) {
        catRepo.save(new Cat(CatType.LOST, name, age, color, breed, marks, collar, seen, place));
    }

    private void found(String name, Integer age, CatColor color, CatBreed breed, Set<CatMarking> marks,
        CatCollar collar, LocalDate seen, Location place) {
        catRepo.save(new Cat(CatType.FOUND, name, age, color, breed, marks, collar, seen, place));
    }

    private LocalDate date(int month, int day) {
        return LocalDate.of(2026, month, day);
    }

    private Location at(double latitude, double longitude) {
        return new Location(latitude, longitude);
    }


}


