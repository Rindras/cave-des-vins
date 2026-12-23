package com.cavedesvins.finance.service.impl;

import com.cavedesvins.common.exception.ResourceNotFoundException;
import com.cavedesvins.common.pagination.PageParams;
import com.cavedesvins.common.response.PageResponse;
import com.cavedesvins.common.util.NumberGenerator;
import com.cavedesvins.common.util.SecurityUtils;
import com.cavedesvins.finance.dto.CreateRecurringExpenseRequest;
import com.cavedesvins.finance.dto.RecurringExpenseResponse;
import com.cavedesvins.finance.dto.UpdateRecurringExpenseRequest;
import com.cavedesvins.finance.entity.Expense;
import com.cavedesvins.finance.entity.RecurringExpense;
import com.cavedesvins.finance.enums.RecurrenceFrequency;
import com.cavedesvins.finance.repository.ExpenseRepository;
import com.cavedesvins.finance.repository.RecurringExpenseRepository;
import com.cavedesvins.finance.service.RecurringExpenseService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecurringExpenseServiceImpl implements RecurringExpenseService {

    private static final Logger log = LoggerFactory.getLogger(RecurringExpenseServiceImpl.class);

    private final RecurringExpenseRepository recurringExpenseRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    public PageResponse<RecurringExpenseResponse> findAll(int page, int size) {
        return PageResponse.from(
                recurringExpenseRepository.findAll(new PageParams(page, size, "id", "asc").toPageable())
                        .map(this::toResponse)
        );
    }

    @Override
    public RecurringExpenseResponse findById(Long id) {
        return toResponse(findById0(id));
    }

    @Override
    @Transactional
    public RecurringExpenseResponse create(CreateRecurringExpenseRequest request) {
        RecurringExpense re = RecurringExpense.builder()
                .categoryId(request.categoryId())
                .description(request.description())
                .amount(request.amount())
                .frequency(request.frequency())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .nextDueDate(request.startDate())
                .attachmentUrl(request.attachmentUrl())
                .createdBy(SecurityUtils.getCurrentUserId())
                .build();
        return toResponse(recurringExpenseRepository.save(re));
    }

    @Override
    @Transactional
    public RecurringExpenseResponse update(Long id, UpdateRecurringExpenseRequest request) {
        RecurringExpense re = findById0(id);
        if (request.description() != null) re.setDescription(request.description());
        if (request.amount() != null) re.setAmount(request.amount());
        if (request.endDate() != null) re.setEndDate(request.endDate());
        if (request.attachmentUrl() != null) re.setAttachmentUrl(request.attachmentUrl());
        return toResponse(recurringExpenseRepository.save(re));
    }

    @Override
    @Transactional
    public RecurringExpenseResponse toggleStatus(Long id) {
        RecurringExpense re = findById0(id);
        re.setActive(!re.isActive());
        return toResponse(recurringExpenseRepository.save(re));
    }

    @Override
    @Scheduled(cron = "0 0 6 * * *")
    @Transactional
    public void generateDueExpenses() {
        List<RecurringExpense> due = recurringExpenseRepository
                .findByActiveTrueAndNextDueDateLessThanEqual(LocalDate.now());
        for (RecurringExpense re : due) {
            // dueDate = nextDueDate + grace period (days between startDate and endDate)
            LocalDate dueDate = re.getEndDate() != null
                    ? re.getNextDueDate().plusDays(ChronoUnit.DAYS.between(re.getStartDate(), re.getEndDate()))
                    : null;
            Expense expense = Expense.builder()
                    .expenseNumber(NumberGenerator.generateExpenseNumber())
                    .categoryId(re.getCategoryId())
                    .description(re.getDescription())
                    .amount(re.getAmount())
                    .expenseDate(re.getNextDueDate())
                    .dueDate(dueDate)
                    .recurringExpenseId(re.getId())
                    .build();
            expenseRepository.save(expense);
            re.setNextDueDate(computeNextDue(re.getNextDueDate(), re.getFrequency()));
            recurringExpenseRepository.save(re);
            log.info("Generated recurring expense for id={}", re.getId());
        }
    }

    @Scheduled(cron = "0 5 6 * * *")
    @Transactional
    public void markOverdueExpenses() {
        int count = expenseRepository.markOverdue(LocalDate.now());
        if (count > 0) {
            log.info("Marked {} expense(s) as OVERDUE", count);
        }
    }

    private LocalDate computeNextDue(LocalDate current, RecurrenceFrequency freq) {
        return switch (freq) {
            case MONTHLY -> current.plusMonths(1);
            case QUARTERLY -> current.plusMonths(3);
            case YEARLY -> current.plusYears(1);
        };
    }

    private RecurringExpense findById0(Long id) {
        return recurringExpenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RecurringExpense", id));
    }

    private RecurringExpenseResponse toResponse(RecurringExpense re) {
        return new RecurringExpenseResponse(re.getId(), re.getCategoryId(), re.getDescription(),
                re.getAmount(), re.getFrequency(), re.getStartDate(), re.getEndDate(),
                re.getNextDueDate(), re.isActive(), re.getAttachmentUrl());
    }
}
