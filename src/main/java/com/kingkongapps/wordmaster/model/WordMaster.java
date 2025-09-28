package com.kingkongapps.wordmaster.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_word_master")
@Getter
@Setter
@NoArgsConstructor
public class WordMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String hangul;
    private String eng;

    @Column(name = "eng_short")
    private String engShort;

    @Column(name = "del_yn", length = 1)
    private String delYn = "N";

    /** ✅ 최초 등록 시각 */
    @Column(name = "first_update", updatable = false)
    private LocalDateTime firstUpdate;

    /** ✅ 마지막 수정 시각 */
    @Column(name = "last_update")
    private LocalDateTime lastUpdate;

//    @OneToMany(mappedBy = "master", cascade = CascadeType.ALL, orphanRemoval = true)
//    @JsonManagedReference
//    @OrderBy("engShort ASC")
//    private List<WordDetail> details = new ArrayList<>();

//    public void addDetail(WordDetail detail) {
//        details.add(detail);
//        detail.setMaster(this);
//    }

    /** ✅ 생성될 때 자동으로 최초 시각을 기록 */
    @PrePersist
    public void onCreate() {
        this.firstUpdate = LocalDateTime.now();
        this.lastUpdate = LocalDateTime.now();
    }

    /** ✅ 수정될 때마다 마지막 수정 시각 업데이트 */
    @PreUpdate
    public void onUpdate() {
        this.lastUpdate = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WordMaster)) return false;
        return id != null && id.equals(((WordMaster) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "id=" + id + ", hangul=" + hangul + ", eng=" + eng + ", engShort=" + engShort;
    }
}
