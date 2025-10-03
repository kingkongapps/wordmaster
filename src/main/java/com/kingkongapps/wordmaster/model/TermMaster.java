package com.kingkongapps.wordmaster.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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

    @Column(nullable = false, length = 200)
    private String termDataType; // 용어 데이터 타입+길이

    @Column(length = 1)
    private String delYn = "N"; // 삭제 여부 (기본값: N)

    /** ✅ 최초 등록 시각 */
    @Column(name = "first_update", updatable = false)
    private LocalDateTime firstUpdate;

    /** ✅ 마지막 수정 시각 */
    @Column(name = "last_update")
    private LocalDateTime lastUpdate;

    /** ✅ insert 시 자동 설정 */
    @PrePersist
    public void onCreate() {
        this.firstUpdate = LocalDateTime.now();
        this.lastUpdate = LocalDateTime.now();
    }

    /** ✅ update 시 자동 갱신 */
    @PreUpdate
    public void onUpdate() {
        this.lastUpdate = LocalDateTime.now();
    }
}
