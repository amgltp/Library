package com.adventureBook.Library.controller;

import com.adventureBook.Library.service.AdventureBookJwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/adventureBook/auth")
public class AdventureBookAuthController {

    private final AdventureBookJwtService adventureBookJwtService;

    public AdventureBookAuthController(AdventureBookJwtService adventureBookJwtService){
        this.adventureBookJwtService=adventureBookJwtService;
    }

    @GetMapping()
    public ResponseEntity<?> authAdventureBookPlayer(@RequestParam String adventureBookPlayerId, @RequestParam String adventureBookPlayerPw) {
        if (!adventureBookPlayerId.equals("adventureBookPlayer") && !adventureBookPlayerPw.equals("adventureBook")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().body(adventureBookJwtService.generateAdventureBookJwtToken(adventureBookPlayerId));

    }
}
