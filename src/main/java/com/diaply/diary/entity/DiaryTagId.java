package com.diaply.diary.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DiaryTagId implements Serializable {

  @Column(name = "diary_id", length = 20)
  private String diaryId;

  @Column(name = "tag_id", length = 20)
  private String tagId;
}
