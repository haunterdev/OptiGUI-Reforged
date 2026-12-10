package com.xy.optigui_reforged.internal.interaction;

/**
 * Mutable page state of the book being read or written, supplied to the book selectors.
 */
public final class BookExtraProperties {
    public int currentPage;
    public int pageCount;

    public BookExtraProperties(int currentPage, int pageCount) {
        this.currentPage = currentPage;
        this.pageCount = pageCount;
    }
}
