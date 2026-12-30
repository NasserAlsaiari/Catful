package com.nalsaiari.catful.repository;

import com.nalsaiari.catful.entity.Cat;

import org.springframework.stereotype.Repository;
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
     */

    

    

    

}
