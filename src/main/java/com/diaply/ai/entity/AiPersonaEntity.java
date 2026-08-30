package com.diaply.ai.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_ai_persona")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class AiPersonaEntity {

  @Id
  @Column(name = "persona_id", length = 20)
  private String personaId;

  @Column(name = "persona_nm", nullable = false, length = 50)
  private String personaNm;

  @Column(name = "emoji", length = 10)
  private String emoji;

  @Column(name = "persona_desc", nullable = false, columnDefinition = "TEXT")
  private String personaDesc;

  @Column(name = "display_order", nullable = false)
  private int displayOrder;

  @Column(name = "use_yn", nullable = false, length = 1)
  private String useYn;

  public void update(String personaNm, String emoji, String personaDesc, int displayOrder, String useYn) {
    this.personaNm    = personaNm;
    this.emoji        = emoji;
    this.personaDesc  = personaDesc;
    this.displayOrder = displayOrder;
    this.useYn        = useYn;
  }
}
