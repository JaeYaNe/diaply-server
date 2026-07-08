package com.diaply.reaction.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DiaryReactionId implements Serializable {
  private String diaryId;
  private String userId;
}
