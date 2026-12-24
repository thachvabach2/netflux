package com.netflux.catalogmetadata.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.netflux.catalogmetadata.entity.Title;
import com.netflux.catalogmetadata.service.TitleService;
import com.netflux.commonlibrary.contains.ApiPaths;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = ApiPaths.CATALOG_TITLES)
public class TitleController {

    private static final Logger log = LoggerFactory.getLogger(TitleController.class);

    private final TitleService titleService;

    @GetMapping
    public List<Title> getAllTitles() {
        return this.titleService.findAllTitles();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Title> findById(
            @PathVariable("id") @NotNull @Valid final UUID id) {
        return ResponseEntity.ok(this.titleService.findById(id));
    }

}
