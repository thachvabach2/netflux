package com.netflux.catalogmetadata.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.netflux.catalogmetadata.entity.Title;
import com.netflux.catalogmetadata.exception.CatalogMediaError;
import com.netflux.catalogmetadata.repository.TitleRepository;
import com.netflux.commonlibrary.exception.BusinessException;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class TitleService {

    private final TitleRepository titleRepository;

    public List<Title> findAllTitles() {
        return this.titleRepository.findAll();
    }

    public Title findById(UUID id) {
        return this.titleRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(CatalogMediaError.CATALOG_TITLE_NOT_FOUND, id));
    }
}
