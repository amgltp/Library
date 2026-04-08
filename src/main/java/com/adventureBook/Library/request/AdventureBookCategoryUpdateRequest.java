package com.adventureBook.Library.request;

import java.util.Set;

public record AdventureBookCategoryUpdateRequest(
        Set<String> addCategory,
        Set<String> deleteCategory)
{}
