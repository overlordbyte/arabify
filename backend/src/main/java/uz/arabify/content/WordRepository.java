package uz.arabify.content;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WordRepository extends JpaRepository<Word, Long> {

    /** q - arabcha, lotincha yoki o'zbekcha qism; category - bo'sh bo'lsa hammasi. */
    @Query("""
            select w from Word w
            where (:category = '' or w.category = :category)
              and (:q = ''
                   or w.arabic like concat('%', :q, '%')
                   or lower(w.transliteration) like lower(concat('%', :q, '%'))
                   or lower(w.meaning) like lower(concat('%', :q, '%')))
            order by w.id
            """)
    Page<Word> search(String q, String category, Pageable pageable);

    @Query("select distinct w.category from Word w order by w.category")
    List<String> findCategories();
}
