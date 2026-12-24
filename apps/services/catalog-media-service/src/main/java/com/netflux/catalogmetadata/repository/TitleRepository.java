package com.netflux.catalogmetadata.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.netflux.catalogmetadata.entity.Title;

public interface TitleRepository extends JpaRepository<Title, UUID> {

}
