package com.adventureBook.Library.dto;

import java.util.List;

public record AdventureBookSection(Integer id, String text, String type, List<AdventureBookOption> options) {
}
