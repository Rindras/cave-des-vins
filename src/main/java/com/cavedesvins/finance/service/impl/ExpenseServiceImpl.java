package com.cavedesvins.finance.service.impl;

import com.cavedesvins.audit.enums.AuditAction;
import com.cavedesvins.audit.service.AuditService;
import com.cavedesvins.cash.enums.TransactionType;
import com.cavedesvins.cash.service.CashService;
import com.cavedesvins.common.exception.BusinessException;
import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.NumberGenerator;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.finance.dto.*;
import com.cavedesvins.finance.entity.Expense;
import com.cavedesvins.finance.entity.ExpenseCategory;
import com.cavedesvins.finance.enums.ExpenseStatus;
import com.cavedesvins.finance.repository.ExpenseCategoryRepository;
import com.cavedesvins.finance.repository.ExpenseRepository;
import com.cavedesvins.finance.service.ExpenseService;
import com.cavedesvins.payment.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final CashService cashService;
    private final AuditService auditService;

    @Override
    public PageResponse<ExpenseResponse> findAll(int page, int size) {
        return PageResponse.from(
                expenseRepository.findAll(new PageParams(page, size, "expenseDate", "desc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public ExpenseResponse findById(Long id) {
        return toResponse(findExpenseById(id));
    }

    @Override
    @Transactional
    public ExpenseResponse create(CreateExpenseRequest request) {
        if (!categoryRepository.existsById(request.categoryId())) {
            throw new ResourceNotFoundException("ExpenseCategory", request.categoryId());
        }
        Expense expense = Expense.builder()
                .expenseNumber(NumberGenerator.generateExpenseNumber())
                .categoryId(request.categoryId())
                .description(request.description())
                .amount(request.amount())
                .expenseDate(request.expenseDate())
                .dueDate(request.dueDate())
                .recurringExpenseId(request.recurringExpenseId())
                .notes(request.notes())
                .attachmentUrl(request.attachmentUrl())
                .build();
        Expense saved = expenseRepository.save(expense);
        auditService.log(AuditAction.EXPENSE_CREATED, "Expense", saved.getId(),
                "Expense created: " + saved.getExpenseNumber(), SecurityUtils.getCurrentUserId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse update(Long id, UpdateExpenseRequest request) {
        Expense expense = findExpenseById(id);
        if (expense.getStatus() != ExpenseStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS",
                    "Only PENDING expenses can be edited", HttpStatus.CONFLICT);
        }
        if (request.categoryId() != null) expense.setCategoryId(request.categoryId());
        if (request.description() != null) expense.setDescription(request.description());
        if (request.amount() != null) expense.setAmount(request.amount());
        if (request.expenseDate() != null) expense.setExpenseDate(request.expenseDate());
        if (request.dueDate() != null) expense.setDueDate(request.dueDate());
        if (request.notes() != null) expense.setNotes(request.notes());
        if (request.attachmentUrl() != null) expense.setAttachmentUrl(request.attachmentUrl());
        Expense saved = expenseRepository.save(expense);
        auditService.log(AuditAction.EXPENSE_UPDATED, "Expense", saved.getId(),
                "Expense updated: " + saved.getExpenseNumber(), SecurityUtils.getCurrentUserId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse pay(Long id, PayExpenseRequest request) {
        Expense expense = findExpenseById(id);
        if (expense.getStatus() == ExpenseStatus.PAID || expense.getStatus() == ExpenseStatus.CANCELLED) {
            throw new BusinessException("INVALID_STATUS", "Cannot pay expense in status: " + expense.getStatus(), HttpStatus.CONFLICT);
        }
        BigDecimal remaining = expense.getAmount().subtract(expense.getPaidAmount());
        BigDecimal paying = request.amount() != null
                ? request.amount().min(remaining)
                : remaining;
        BigDecimal newPaid = expense.getPaidAmount().add(paying);
        expense.setPaidAmount(newPaid);
        expense.setPaymentMethod(request.paymentMethod());
        expense.setPaymentDate(request.paymentDate() != null ? request.paymentDate() : LocalDateTime.now());
        expense.setStatus(newPaid.compareTo(expense.getAmount()) >= 0
                ? ExpenseStatus.PAID : ExpenseStatus.PARTIALLY_PAID);
        Expense saved = expenseRepository.save(expense);
        if (request.paymentMethod() == PaymentMethod.CASH) {
            cashService.recordTransaction(TransactionType.EXPENSE_PAYMENT,
                    paying.negate(), "EXPENSE", saved.getId(),
                    "Expense payment: " + saved.getExpenseNumber(), SecurityUtils.getCurrentUserId());
        }
        auditService.log(AuditAction.EXPENSE_PAID, "Expense", saved.getId(),
                "Paid " + paying + " of " + saved.getExpenseNumber()
                        + " (" + saved.getStatus() + ")", SecurityUtils.getCurrentUserId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse cancel(Long id) {
        Expense expense = findExpenseById(id);
        if (expense.getStatus() == ExpenseStatus.PAID) {
            throw new BusinessException("INVALID_STATUS", "Cannot cancel a paid expense", HttpStatus.CONFLICT);
        }
        expense.setStatus(ExpenseStatus.CANCELLED);
        Expense saved = expenseRepository.save(expense);
        auditService.log(AuditAction.EXPENSE_CANCELLED, "Expense", saved.getId(),
                "Expense cancelled: " + saved.getExpenseNumber(), SecurityUtils.getCurrentUserId());
        return toResponse(saved);
    }

    @Override
    public List<ExpenseCategoryResponse> findAllCategories() {
        return categoryRepository.findAll().stream().map(this::toCategoryResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ExpenseCategoryResponse createCategory(CreateExpenseCategoryRequest request) {
        ExpenseCategory cat = ExpenseCategory.builder()
                .name(request.name())
                .description(request.description())
                .expenseType(request.expenseType())
                .build();
        return toCategoryResponse(categoryRepository.save(cat));
    }

    private Expense findExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
    }

    private ExpenseResponse toResponse(Expense e) {
        BigDecimal remaining = e.getAmount().subtract(e.getPaidAmount()).max(BigDecimal.ZERO);
        return new ExpenseResponse(e.getId(), e.getExpenseNumber(), e.getCategoryId(),
                e.getDescription(), e.getAmount(), e.getPaidAmount(), remaining,
                e.getExpenseDate(), e.getDueDate(), e.getStatus(), e.getPaymentMethod(),
                e.getPaymentDate(), e.getNotes(), e.getAttachmentUrl(), e.getCreatedAt());
    }

    private ExpenseCategoryResponse toCategoryResponse(ExpenseCategory c) {
        return new ExpenseCategoryResponse(c.getId(), c.getName(), c.getDescription(),
                c.getExpenseType(), c.isActive());
    }
}
