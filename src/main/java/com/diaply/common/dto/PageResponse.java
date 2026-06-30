package com.diaply.common.dto;

import lombok.Getter;

import java.util.List;

@Getter
public class PageResponse<T> {

  private final List<T> content;
  private final boolean hasNext;
  private final int page;
  private final int size;

  private PageResponse(List<T> content, boolean hasNext, int page, int size) {
    this.content = content;
    this.hasNext = hasNext;
    this.page = page;
    this.size = size;
  }

  public static <T> PageResponse<T> of(List<T> content, int page, int size) {
    boolean hasNext = content.size() == size;
    return new PageResponse<>(content, hasNext, page, size);
  }
}
