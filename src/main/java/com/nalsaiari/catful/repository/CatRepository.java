package com.nalsaiari.catful.repository;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


public interface CatRepository extends JpaRepository<Cat, Integer>{

    /**
     * Methods provided by PostgreSQL DB:
     * save(Cat cat)
     * findById(Integer id)
     * findAll()
     * deleteById(Integer id)
     * existsById(Integer id)
     * count()
     * 
     * NOTE: DATABASE CANNOT TELL NULL VS EMPTY FOR COLLECTIONS 
     */ 
    List<Cat> findByCatType(CatType catType);



    

    

}
