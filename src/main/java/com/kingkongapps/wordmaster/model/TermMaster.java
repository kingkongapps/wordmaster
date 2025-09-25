package com.kingkongapps.wordmaster.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_term_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TermMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // PK

    @Column(nullable = false, length = 200)
    private String termEng; // 영문 용어

    @Column(nullable = false, length = 200)
    private String termHangul; // 한글 용어

    @Column(length = 1000)
    private String termDesc; // 용어 설명

    @Column(length = 1)
    private String delYn = "N"; // 삭제 여부 (기본값: N)
}
