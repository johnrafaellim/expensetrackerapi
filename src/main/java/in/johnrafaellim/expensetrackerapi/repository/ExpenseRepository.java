package in.johnrafaellim.expensetrackerapi.repository;

import in.johnrafaellim.expensetrackerapi.entity.Expense;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // SELECT * FROM tbl_expenses WHERE user_id=? AND category=?
    Page<Expense> findByUserIdAndCategory(Long userId, String category, Pageable pageable);
    // SELECT * FROM tbl_expenses WHERE user_id? AND LIKE `%keyword%`
    Page<Expense> findByUserIdAndNameContaining(Long userId, String keyword, Pageable pageable);
    // SELECT * FROM tbl_expenses WHERE user_id=? AND date BETWEEN 'startDate' AND 'endDate'
    Page<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    // SELECT * FROM tbl_expense WHERE user_id=?
    Page<Expense> findByUserId(Long userId, Pageable page);
    // SLECT * FROM tlb_expense WHERE user_id=? AND id=?
    Optional<Expense> findByUserIdAndId(Long userId, Long expenseId);

}
