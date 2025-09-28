//package com.kingkongapps.wordmaster.model;
//
//import com.fasterxml.jackson.annotation.JsonBackReference;
//import jakarta.persistence.*;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "tb_word_detail")
//@Getter
//@Setter
//@NoArgsConstructor
//public class WordDetail {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String hangul;
//
//    @Column(name = "eng_short")
//    private String engShort;
//
//    @Column(name = "good_cnt")
//    private Integer goodCnt = 0;
//
//    @Column(name = "del_yn", length = 1)
//    private String delYn = "N";
//
//    /** ✅ 최초 등록 시각 */
//    @Column(name = "first_update", updatable = false)
//    private LocalDateTime firstUpdate;
//
//    /** ✅ 마지막 수정 시각 */
//    @Column(name = "last_update")
//    private LocalDateTime lastUpdate;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "master_id")
//    @JsonBackReference
//    private WordMaster master;
//
//    /** ✅ 생성될 때 자동 설정 */
//    @PrePersist
//    public void onCreate() {
//        this.firstUpdate = LocalDateTime.now();
//        this.lastUpdate = LocalDateTime.now();
//    }
//
//    /** ✅ 수정될 때 자동 업데이트 */
//    @PreUpdate
//    public void onUpdate() {
//        this.lastUpdate = LocalDateTime.now();
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof WordDetail)) return false;
//        return id != null && id.equals(((WordDetail) o).getId());
//    }
//
//    @Override
//    public int hashCode() {
//        return getClass().hashCode();
//    }
//
//    @Override
//    public String toString() {
//        return "detail.id=" + id +
//                ", hangul=" + hangul +
//                ", engShort=" + engShort +
//                ", del_yn=" + delYn;
//    }
//}
