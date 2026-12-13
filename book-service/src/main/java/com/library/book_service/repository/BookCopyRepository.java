package com.library.book_service.repository;

import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByBookId(Long bookId);
    Optional<BookCopy> findByBarcode(String barcode);
    boolean existsByBookIdAndCopyStatus(Long bookId, CopyStatus copyStatus);
    long countByBookId(Long bookId);
    long countByBookIdAndCopyStatus(Long bookId, CopyStatus copyStatus);
    void deleteByBookId(Long bookId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update BookCopy c set c.copyStatus = :to where c.id = :id and c.copyStatus = :from")
    int changeStatus(@Param("id") Long id,
                     @Param("from") CopyStatus from,
                     @Param("to") CopyStatus to);
}
