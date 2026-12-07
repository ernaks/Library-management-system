package com.library.service;

import com.library.config.AppConfig;
import com.library.exception.BookNotAvailableException;
import com.library.exception.LibraryException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Category;
import com.library.model.Member;
import com.library.model.MemberStatus;
import com.library.model.Transaction;
import com.library.model.TransactionStatus;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Structural (white-box) tests for LibraryService.
 * The repositories are replaced with Mockito mocks, so each branch of
 * issueBook() and returnBook() can be reached. Coverage is measured with JaCoCo.
 */
@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private LibraryService libraryService;

    @BeforeEach
    void setUp() {
        // 14-day loan period, fine of 5 per day
        AppConfig config = new AppConfig(14, 5, "data");
        libraryService = new LibraryService(bookRepository, memberRepository, transactionRepository, config);
    }

    private Member activeMember() {
        return new Member("M1", "Test Member", "test@example.com", "5551234567",
                LocalDate.of(2026, 1, 1), MemberStatus.ACTIVE);
    }

    private Book book(int availableCopies) {
        return new Book("B1", "9780306406157", "Test Book", "Test Author",
                Category.TECHNOLOGY, 2, availableCopies);
    }

    @Test
    @DisplayName("TC-L01: active member borrows an available book -> transaction is created")
    void issueBookSuccess() {
        Book book = book(2);
        when(memberRepository.findById("M1")).thenReturn(Optional.of(activeMember()));
        when(bookRepository.findById("B1")).thenReturn(Optional.of(book));

        Transaction result = libraryService.issueBook("M1", "B1");

        assertEquals(TransactionStatus.ISSUED, result.getStatus());
        assertEquals(1, book.getAvailableCopies());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("TC-L02: member does not exist -> MemberNotFoundException")
    void issueBookMemberNotFound() {
        when(memberRepository.findById("M99")).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class, () -> libraryService.issueBook("M99", "B1"));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC-L03: book has no available copies -> BookNotAvailableException")
    void issueBookNotAvailable() {
        when(memberRepository.findById("M1")).thenReturn(Optional.of(activeMember()));
        when(bookRepository.findById("B1")).thenReturn(Optional.of(book(0)));

        assertThrows(BookNotAvailableException.class, () -> libraryService.issueBook("M1", "B1"));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC-L04: book returned before the due date -> status RETURNED, fine 0, copy restored")
    void returnBookSuccess() {
        Book book = book(1);
        // due date is in the future, so the return is on time
        Transaction transaction = Transaction.issueNew("T1", "B1", "M1",
                LocalDate.now(), LocalDate.now().plusDays(14));
        when(transactionRepository.findById("T1")).thenReturn(Optional.of(transaction));
        when(bookRepository.findById("B1")).thenReturn(Optional.of(book));

        Transaction result = libraryService.returnBook("T1");

        assertEquals(TransactionStatus.RETURNED, result.getStatus());
        assertEquals(0, result.getFineAmount());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    @DisplayName("TC-L05: transaction already returned -> LibraryException")
    void returnBookAlreadyReturned() {
        Transaction returned = new Transaction("T2", "B1", "M1",
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 11, 10), 0, TransactionStatus.RETURNED);
        when(transactionRepository.findById("T2")).thenReturn(Optional.of(returned));

        assertThrows(LibraryException.class, () -> libraryService.returnBook("T2"));
    }
}
