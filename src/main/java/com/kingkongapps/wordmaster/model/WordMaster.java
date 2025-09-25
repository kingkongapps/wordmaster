package com.kingkongapps.wordmaster.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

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

    @Column(name = "del_yn", length = 1)
    private String delYn = "N";

    @OneToMany(mappedBy = "master", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OrderBy("engShort ASC")
    private List<WordDetail> details = new ArrayList<>();


    public void addDetail(WordDetail detail) {
        details.add(detail);
        detail.setMaster(this);
    }

    // equals, hashCode는 ID만 기준으로 (Lombok @EqualsAndHashCode(onlyExplicitlyIncluded = true) 추천)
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
        return "id=" + id + ", hangul=" + hangul + ", eng=" + eng;
    }
}

