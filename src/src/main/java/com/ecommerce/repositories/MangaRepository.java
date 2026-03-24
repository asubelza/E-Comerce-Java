package com.ecommerce.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.models.Manga;

public interface MangaRepository extends JpaRepository<Manga, Long> {

}
