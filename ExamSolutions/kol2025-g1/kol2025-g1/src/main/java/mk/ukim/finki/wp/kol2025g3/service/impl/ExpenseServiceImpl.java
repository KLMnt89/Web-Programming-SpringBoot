package mk.ukim.finki.wp.kol2025g3.service.impl;

import mk.ukim.finki.wp.kol2025g3.model.Expense;
import mk.ukim.finki.wp.kol2025g3.model.ExpenseCategory;
import mk.ukim.finki.wp.kol2025g3.model.Vendor;
import mk.ukim.finki.wp.kol2025g3.model.exceptions.InvalidExpenseIdException;
import mk.ukim.finki.wp.kol2025g3.repository.ExpenseRepository;
import mk.ukim.finki.wp.kol2025g3.service.ExpenseService;
import mk.ukim.finki.wp.kol2025g3.service.VendorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import static mk.ukim.finki.wp.kol2025g3.service.impl.FieldFilterSpecification.*;

@Service
public class ExpenseServiceImpl implements ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final VendorService vendorService;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, VendorService vendorService) {
        this.expenseRepository = expenseRepository;
        this.vendorService = vendorService;
    }

    @Override
    public List<Expense> listAll() {
        return expenseRepository.findAll();
    }

    @Override
    public Expense findById(Long id) {
        return expenseRepository.findById(id).orElseThrow(InvalidExpenseIdException::new);
    }

    @Override
    public Expense create(String title,
                          LocalDate dateCreated,
                          Double amount,
                          Integer daysToExpire,
                          ExpenseCategory expenseCategory,
                          Long vendorId) {
        if (title == null || title.isEmpty() ||
                dateCreated == null ||
                amount == null || amount < 0 ||
                daysToExpire == null || daysToExpire < 0 ||
                expenseCategory == null ||
                vendorId == null) {
            throw new IllegalArgumentException();
        }

        Vendor vendor = vendorService.findById(vendorId);

        Expense expense = new Expense(title,dateCreated,amount,daysToExpire,expenseCategory,vendor);
        return expenseRepository.save(expense);
    }

    @Override
    public Expense update(Long id, String title, LocalDate dateCreated, Double amount, Integer daysToExpire, ExpenseCategory expenseCategory, Long vendorId) {
        if (title == null || title.isEmpty() ||
                dateCreated == null ||
                amount == null || amount < 0 ||
                daysToExpire == null || daysToExpire < 0 ||
                expenseCategory == null ||
                vendorId == null) {
            throw new IllegalArgumentException();
        }
        Vendor vendor = vendorService.findById(vendorId);
        Expense expense = findById(id);
        expense.setTitle(title);
        expense.setDateCreated(dateCreated);
        expense.setAmount(amount);
        expense.setDaysToExpire(daysToExpire);
        expense.setExpenseCategory(expenseCategory);
        expense.setVendor(vendor);

        return expenseRepository.save(expense);
    }

    @Override
    public Expense delete(Long id) {
        Expense expense = findById(id);
        expenseRepository.deleteById(id);
        return expense;
    }

    /**
     * This method should implement the logic for extending the expiration of an expense,
     * by adding one day to the daysToExpire.
     *
     * @param id The id of the expense that we want to extend the expiration
     * @return The expense, which expiration is extended.
     * @throws InvalidExpenseIdException when there is no expense with the given id
     */
    @Override
    public Expense extendExpiration(Long id) {
        Expense expense = findById(id);
        expense.setDaysToExpire(expense.getDaysToExpire()+1);
        expenseRepository.save(expense);
        return expense;
    }

    /**
     * Returns a page of expenses that match the given criteria.
     *
     * @param title           The title which the expenses should contain.DONE
     * @param expenseCategory The category of the expenses.
     * @param vendor          The id of the vendor that the expenses are related to.
     * @param pageNum         The number of the page.
     * @param pageSize        The size of the page.
     * @return The page of expenses that match the given criteria.
     */
    @Override
    public Page<Expense> findPage(String title, ExpenseCategory expenseCategory, Long vendor, int pageNum, int pageSize) {
        Specification<Expense> specification = Specification.allOf(
                filterContainsText(Expense.class, "title", title),
                filterEqualsV(Expense.class, "expenseCategory", expenseCategory),
                filterEquals(Expense.class, "vendor.id", vendor)
        );

        return this.expenseRepository.findAll(
                specification,
                PageRequest.of(pageNum, pageSize));//, Sort.by(Sort.Direction.DESC, "name")
    }
}
