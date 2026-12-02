package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    public static final int MAX_LOANS = 5;

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Copy> copies = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);
        if (book == null)
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        copies.put(inventoryNumber, new Copy(inventoryNumber, book));
    }

    public void registerMember(Member member) {
        members.put(member.getNumber(), member);
    }

    public Copy findCopy(String inventoryNumber) {
        return copies.get(inventoryNumber);
    }

    public Member findMember(String number) {
        return members.get(number);
    }

    public int openLoansOf(String memberNumber) {
        int n = 0;
        for (Loan l : loans)
            if (l.isOpen() && l.getMember().getNumber().equals(memberNumber)) n++;
        return n;
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = members.get(memberNumber);
        if (member == null)
            throw new IllegalArgumentException("Unknown member: " + memberNumber);
        Copy copy = copies.get(inventoryNumber);
        if (copy == null)
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        if (!copy.isAvailable())
            throw new IllegalStateException("Copy not available: " + inventoryNumber);
        if (openLoansOf(memberNumber) >= MAX_LOANS)
            throw new IllegalStateException("Too many loans for " + memberNumber);

        Loan loan = new Loan(member, copy, today);
        copy.setAvailable(false);
        loans.add(loan);
        return loan;
    }

    public Loan returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null)
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        for (Loan l : loans) {
            if (l.isOpen() && l.getCopy().equals(copy)) {
                l.close(today);
                copy.setAvailable(true);
                return l;
            }
        }
        throw new IllegalStateException("Copy is not on loan: " + inventoryNumber);
    }
}