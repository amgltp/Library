package com.adventureBook.Library.controller;

import com.adventureBook.Library.dto.*;
import com.adventureBook.Library.request.AdventureBookAddRequest;
import com.adventureBook.Library.request.AdventureBookCategoryUpdateRequest;
import com.adventureBook.Library.service.AdventureBookJwtService;
import com.adventureBook.Library.service.AdventureBookService;
import io.micrometer.common.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/adventureBook")
public class AdventureBookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdventureBookController.class);
    private final AdventureBookService adventureBookService;
    Map<String, AdventureBookPlayer> adventureBookPlayers = new HashMap<>();
    private AdventureBookJwtService adventureBookJwtService;

    @Autowired
    public AdventureBookController(AdventureBookService service) {
        this.adventureBookService = service;
    }

    @GetMapping(path = "/getAll")
    public ResponseEntity<?> getAllAdventureBooks(@RequestParam(required = false) String adventureBookTitle, @RequestParam(required = false) String adventureBookAuthor,
                                                  @RequestParam(required = false) String adventureBookCategory, @RequestParam(required = false) String adventureBookDifficulty) {
        boolean emptyAdventureBookCriteria =
                StringUtils.isBlank(adventureBookTitle) &&
                        StringUtils.isBlank(adventureBookAuthor) &&
                        StringUtils.isBlank(adventureBookCategory) &&
                        StringUtils.isBlank(adventureBookDifficulty);

        if (emptyAdventureBookCriteria) {
            Set<AdventureBook> adventureBook = adventureBookService.getAllAdventureBookWithoutCriteria();
            return ResponseEntity.ok().body(adventureBook);
        }
        AdventureBookCriteria adventureBookCriteria =
                new AdventureBookCriteria(adventureBookTitle, adventureBookAuthor, adventureBookCategory, adventureBookDifficulty, null, null);

        return ResponseEntity.ok().body(adventureBookService.getAdventureBookWithCriteria(adventureBookCriteria));


    }

    @PatchMapping(path = "/title")
    public ResponseEntity<?> getAdventureBookCriteria(
            @RequestParam String adventureBookTitle, @RequestBody(required = false) AdventureBookCategoryUpdateRequest categoryUpdateRequest) {
        if (categoryUpdateRequest != null) {
            return ResponseEntity.ok().body(adventureBookService.updatePartialAdventureBookCriteria(adventureBookTitle, categoryUpdateRequest));
        }
        return ResponseEntity.ok().body(adventureBookService.getAdventureBookByCriteria(adventureBookTitle));
    }

    @GetMapping("/read")
    public ResponseEntity<?> readAdventureBook(@RequestHeader("Authorization") String adventureBookAuthHeader, @RequestParam String adventureBookTitle, @RequestParam(required = false) Integer adventureBookSectionId,
                                               @RequestParam(required = false) Integer adventureBookOption) {

        String token = adventureBookAuthHeader.replace("Bearer ", "");
        String adventureBookPlayerId = adventureBookJwtService.getAdventureBookPlayerId(token);

        AdventureBookPlayer adventureBookPlayer = adventureBookPlayers.computeIfAbsent(adventureBookPlayerId, k -> new AdventureBookPlayer(100, adventureBookPlayerId));
        if (adventureBookSectionId != null && adventureBookOption != null) {
            return ResponseEntity.ok(adventureBookService.jumpToAdventureBookOption(adventureBookTitle, adventureBookSectionId, adventureBookPlayer, adventureBookOption));
        } else if (adventureBookSectionId != null) {
            return ResponseEntity.ok(adventureBookService.jumpToAdventureBookSection(adventureBookTitle, adventureBookSectionId, adventureBookPlayer));
        }
        return ResponseEntity.ok(adventureBookService.readAdventureBook(adventureBookTitle, adventureBookPlayer));

    }

    @Autowired(required = false)
    public void setAdventureBookJwtService(AdventureBookJwtService adventureBookJwtService) {
        this.adventureBookJwtService = adventureBookJwtService;
    }

    @PostMapping("/add")
    public ResponseEntity<AdventureBook> addAdventureBook(@RequestBody AdventureBookAddRequest request) {
        AdventureBook addedBook = adventureBookService.addAdventureBookToLibrary(request);
        if (addedBook != null) {
            return ResponseEntity.ok(addedBook);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
