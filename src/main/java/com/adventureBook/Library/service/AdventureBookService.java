package com.adventureBook.Library.service;

import com.adventureBook.Library.dto.*;
import com.adventureBook.Library.exception.AdventureBookException;
import com.adventureBook.Library.request.AdventureBookAddRequest;
import com.adventureBook.Library.request.AdventureBookCategoryUpdateRequest;
import com.adventureBook.Library.repository.AdventureBookRepository;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AdventureBookService {

    private final Set<AdventureBook> adventureBooks;
    private final AdventureBookRepository adventureBookRepository;

    @Autowired
    public AdventureBookService(AdventureBookRepository adventureBookRepository) {
        this.adventureBookRepository = adventureBookRepository;
        adventureBooks = adventureBookRepository.getAllAdventureBooks();
    }


    @PostConstruct
    private void validateAdventureBook() {
        Set<AdventureBook> copyAdventureBooks = ConcurrentHashMap.newKeySet();
        copyAdventureBooks.addAll(adventureBooks);

        copyAdventureBooks.forEach(adventureBook -> {
            long countAdventureBookBegin = 0;
            if (adventureBook.sections() != null)
                countAdventureBookBegin = adventureBook.sections().stream().filter(section -> "BEGIN".equals(section.type())).count();
            if (countAdventureBookBegin == 0) {
                adventureBooks.remove(adventureBook);
            } else if (countAdventureBookBegin > 1) {
                adventureBooks.remove(adventureBook);
            }
        });

        copyAdventureBooks.forEach(adventureBook -> {
            long countAdventureBookEnd = 0;
            if (adventureBook.sections() != null)
                countAdventureBookEnd = adventureBook.sections().stream().filter(adventureBookSection -> "END".equals(adventureBookSection.type())).count();

            if (countAdventureBookEnd == 0) {
                adventureBooks.remove(adventureBook);
            }
        });

        Set<Integer> adventureBookSectionIds = new HashSet<>();
        for (AdventureBook adventureBook : copyAdventureBooks) {
            if (adventureBook.sections() != null) {
                for (AdventureBookSection section : adventureBook.sections()) {
                    adventureBookSectionIds.add(section.id());
                }
            }

        }

        for (AdventureBook adventureBook : copyAdventureBooks) {
            if (adventureBook.sections() != null) {
                for (AdventureBookSection section : adventureBook.sections()) {
                    if (section.options() != null) {
                        for (AdventureBookOption option : section.options()) {
                            if (!adventureBookSectionIds.contains(option.gotoId())) {
                                adventureBooks.remove(adventureBook);
                            }
                        }
                    }
                }
            }

        }

    }

    public Set<AdventureBook> getAllAdventureBookWithoutCriteria() {
        return adventureBooks;
    }

    public AdventureBook getAdventureBookWithCriteria(AdventureBookCriteria criteria) {
        long expectedMatches = countNumberOfAdventureBookCriteria(criteria);
        AtomicReference<Boolean> adventureBookTitleMatched = new AtomicReference<>(false);
        AtomicReference<Boolean> adventureBookAuthorMatched = new AtomicReference<>(false);
        AtomicReference<Boolean> adventureBookCategoryMatched = new AtomicReference<>(false);
        AtomicReference<Boolean> adventureBookDifficultyMatched = new AtomicReference<>(false);
        return adventureBooks.stream().filter(book -> {

            int matchedAdventureBookCriteriaCount = 0;
            if (!StringUtils.isBlank(criteria.adventureBookTitle()) && criteria.adventureBookTitle().equalsIgnoreCase(book.title())) {
                matchedAdventureBookCriteriaCount++;
                adventureBookTitleMatched.set(true);
            }
            if (!StringUtils.isBlank(criteria.adventureBookAuthor()) && criteria.adventureBookAuthor().equalsIgnoreCase(book.author())) {
                matchedAdventureBookCriteriaCount++;
                adventureBookAuthorMatched.set(true);
            }
            if (!StringUtils.isBlank(criteria.adventureBookCategory()) && criteria.adventureBookCategory().equalsIgnoreCase(book.category())) {
                matchedAdventureBookCriteriaCount++;
                adventureBookCategoryMatched.set(true);
            }
            if (!StringUtils.isBlank(criteria.adventureBookDifficulty()) && criteria.adventureBookDifficulty().equalsIgnoreCase(book.difficulty())) {
                matchedAdventureBookCriteriaCount++;
                adventureBookDifficultyMatched.set(true);
            }

            return matchedAdventureBookCriteriaCount == expectedMatches;
        }).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not Found", buildAdventureBookCriteriaExceptionMessageLog(criteria, adventureBookTitleMatched.get(), adventureBookAuthorMatched.get(), adventureBookCategoryMatched.get(), adventureBookDifficultyMatched.get()), "/adventureBook/getAll"));
    }

    private String buildAdventureBookCriteriaExceptionMessageLog(AdventureBookCriteria criteria, boolean adventureBookTitleMatched, boolean adventureBookAuthorMatched, boolean adventureBookCategoryMatched, boolean adventureBookDifficultyMatched) {

        StringBuilder buildAdventureBookMessageLog = new StringBuilder("Criteria result: ");

        if (!StringUtils.isBlank(criteria.adventureBookTitle())) {
            buildAdventureBookMessageLog.append("title -> ").append(adventureBookTitleMatched ? "matched" : "not matched").append(", ");
        }
        if (!StringUtils.isBlank(criteria.adventureBookAuthor())) {
            buildAdventureBookMessageLog.append("author -> ").append(adventureBookAuthorMatched ? "matched" : "not matched").append(", ");
        }
        if (!StringUtils.isBlank(criteria.adventureBookCategory())) {
            buildAdventureBookMessageLog.append("category -> ").append(adventureBookCategoryMatched ? "matched" : "not matched").append(", ");
        }
        if (!StringUtils.isBlank(criteria.adventureBookDifficulty())) {
            buildAdventureBookMessageLog.append("difficulty -> ").append(adventureBookDifficultyMatched ? "matched" : "not matched");
        }
        return buildAdventureBookMessageLog.toString();
    }

    public Long countNumberOfAdventureBookCriteria(AdventureBookCriteria adventureBookCriteria) {
        return Stream.of(adventureBookCriteria.adventureBookTitle(), adventureBookCriteria.adventureBookAuthor(), adventureBookCriteria.adventureBookCategory(), adventureBookCriteria.adventureBookDifficulty()).filter(adventureBookCriteriaStr -> !StringUtils.isBlank(adventureBookCriteriaStr)).count();
    }


    public AdventureBook getAdventureBookByCriteria(String adventureBookTitle) {
        return adventureBooks.stream().filter(book -> book.title().equalsIgnoreCase(adventureBookTitle)).map(adventureBook -> new AdventureBook(adventureBook.title(), adventureBook.author(), adventureBook.difficulty(), adventureBook.category(), null, null)).findFirst().orElseThrow(() -> new AdventureBookException(404, "", "The searched adventure book with the following title " + adventureBookTitle + "could not be matched to an existing library book title", "adventureBook/"));
    }


    public AdventureBook updatePartialAdventureBookCriteria(String adventureBookTitle, AdventureBookCategoryUpdateRequest request) {

        AdventureBook adventureBook = adventureBooks.stream().filter(book -> Objects.equals(book.title(), adventureBookTitle)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The Adventure Book with the title" + adventureBookTitle + "was not found" + "When trying to add the following category " + request.addCategory() + "Or to delete the following category " + request.deleteCategory(), "/adventureBook"));
        Set<String> adventureBookCategories;
        if (StringUtils.isBlank(adventureBook.category())) {
            adventureBookCategories = new HashSet<>();
        } else {
            adventureBookCategories = new HashSet<>();
            adventureBookCategories.add(adventureBook.category());
        }

        if (request.addCategory() != null)
            adventureBookCategories.addAll(request.addCategory().stream().filter(cat -> !StringUtils.isBlank(cat)).collect(Collectors.toSet()));

        if (request.deleteCategory() != null)
            request.deleteCategory().stream().map(String::trim).forEach(adventureBookCategories::remove);

        AdventureBook updatedAdventureBook = new AdventureBook(adventureBook.title(), adventureBook.author(), adventureBook.difficulty(), null, adventureBookCategories, adventureBook.sections());

        adventureBooks.removeIf(oldAdventureBook -> oldAdventureBook.title().equals(adventureBookTitle));
        adventureBooks.add(updatedAdventureBook);

        return updatedAdventureBook;


    }

    public AdventureBook readAdventureBook(String title, AdventureBookPlayer adventureBookPlayer) {
        AdventureBook adventureBook = adventureBooks.stream().filter(adventureBook1 -> adventureBook1.title().equalsIgnoreCase(title)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the title" + title + "Was not found", "/adventureBook/read"));

        AdventureBookSection adventureBookFirstSection = adventureBook.sections().stream().filter(s -> "BEGIN".equals(s.type())).findFirst().orElseThrow(() -> new AdventureBookException(500, "Invalid adventure book", "Invalid adventure book because no BEGIN was found in the section" + title, "/adventureBook/read"));

        AdventureBookPlayerSession session = AdventureBookPlayerSession.getAdventureBookPlayerSession(adventureBookPlayer);
        if (session == null) {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookFirstSection, null);
        } else {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookFirstSection, null);
        }
        session.saveAdventureBookPlayerSession();

        return adventureBook;
    }

    public AdventureBookSection jumpToAdventureBookSection(String adventureBookTitle, Integer adventureBookSection, AdventureBookPlayer adventureBookPlayer) {
        AdventureBook adventureBook = adventureBooks.stream().filter(adventureBook1 -> adventureBook1.title().equalsIgnoreCase(adventureBookTitle)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the title" + adventureBookTitle + "Was not found", "/adventureBook/read"));

        AdventureBookSection adventureBookCurrentSection = adventureBook.sections().stream().filter(adventureBookSection1 -> adventureBookSection1.id().equals(adventureBookSection)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the section" + adventureBookSection + "Was not found", "/adventureBook/read"));

        AdventureBookPlayerSession session = AdventureBookPlayerSession.getAdventureBookPlayerSession(adventureBookPlayer);
        if (session == null) {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookCurrentSection, null);
        } else {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookCurrentSection, null);
        }
        session.saveAdventureBookPlayerSession();

        return adventureBookCurrentSection;

    }

    public AdventureBookOption jumpToAdventureBookOption(String adventureBookTitle, Integer adventureBookSection, AdventureBookPlayer adventureBookPlayer, Integer adventureBookOption) {
        AdventureBook adventureBook = adventureBooks.stream().filter(book -> book.title().equalsIgnoreCase(adventureBookTitle)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the title" + adventureBookTitle + "Was not found", "/adventureBook/read"));

        AdventureBookSection adventureBookSectionFound = adventureBook.sections().stream().filter(adventureBookSection1 -> adventureBookSection1.id().equals(adventureBookSection)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the section" + adventureBookSection + "Was not found", "/adventureBook/read"));

        handleAdventureBookConsequences(adventureBookOption, adventureBookPlayer);

        AdventureBookOption adventureBookOptionFound = adventureBookSectionFound.options().stream().filter(option -> option.gotoId().equals(adventureBookOption)).findFirst().orElseThrow(() -> new AdventureBookException(404, "Not found", "The adventure book with the option" + adventureBookOption + "Was not found", "/adventureBook/read"));
        AdventureBookPlayerSession session = AdventureBookPlayerSession.getAdventureBookPlayerSession(adventureBookPlayer);
        if (session == null) {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookSectionFound, adventureBookOptionFound);
        } else {
            session = new AdventureBookPlayerSession(adventureBookPlayer, adventureBook, adventureBookSectionFound, adventureBookOptionFound);
        }
        session.saveAdventureBookPlayerSession();

        return adventureBookOptionFound;

    }

    public void handleAdventureBookConsequences(Integer adventureBookOptionReceived, AdventureBookPlayer adventureBookPlayer) {
        AdventureBookOption adventureBookOption = null;

        boolean adventurebookOptionFound = false;

        for (AdventureBook adventureBook : adventureBooks) {
            for (AdventureBookSection section : adventureBook.sections()) {
                if (section.options() != null) {
                    for (AdventureBookOption option : section.options()) {
                        if (Objects.equals(option.gotoId(), adventureBookOptionReceived)) {
                            adventureBookOption = option;
                            adventurebookOptionFound = true;
                            break;
                        }
                    }
                }
                if (adventurebookOptionFound) break;
            }
            if (adventurebookOptionFound) break;
        }

        if (adventureBookOption != null && adventureBookOption.consequence() != null) {
            String type = adventureBookOption.consequence().type();
            int value = adventureBookOption.consequence().value();
            if ("LOSE_HEALTH".equals(type)) {
                adventureBookPlayer.applyHealthChange("lose", String.valueOf(value));
            } else if ("GAIN_HEALTH".equals(type)) {
                adventureBookPlayer.applyHealthChange("gain", String.valueOf(value));
            }
        }
    }

    public AdventureBook addAdventureBookToLibrary(AdventureBookAddRequest adventureBookAddRequest) {
        AdventureBook newAdventureBook = adventureBookAddRequest.getAdventuroBook();
        adventureBooks.add(newAdventureBook);
        return newAdventureBook;
    }
}

