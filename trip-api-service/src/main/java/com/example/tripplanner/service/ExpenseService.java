package com.example.tripplanner.service;

import com.example.common.exception.ResourceNotFoundException;
import com.example.tripplanner.dto.ExpenseRequest;
import com.example.tripplanner.dto.ExpenseResponse;
import com.example.tripplanner.model.Expense;
import com.example.tripplanner.model.Trip;
import com.example.tripplanner.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final TripService tripService;
    private final ExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(UUID tripId) {
        tripService.findTripWithOwnershipCheck(tripId);

        return expenseRepository.findByTripIdOrderByExpenseDateDesc(tripId).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional
    public ExpenseResponse createExpense(UUID tripId, ExpenseRequest request) {
        Trip trip = tripService.findTripWithOwnershipCheck(tripId);

        Expense expense = Expense.builder()
                .trip(trip)
                .category(request.getCategory())
                .amount(request.getAmount())
                .expenseDate(request.getExpenseDate())
                .build();

        Expense saved = expenseRepository.save(expense);
        log.info("Created expense of amount {} for trip {}", saved.getAmount(), tripId);
        return ExpenseResponse.from(saved);
    }

    @Transactional
    public void deleteExpense(UUID tripId, UUID expenseId) {
        tripService.findTripWithOwnershipCheck(tripId);

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + expenseId));

        if (!expense.getTrip().getId().equals(tripId)) {
            throw new IllegalArgumentException("Expense does not belong to trip " + tripId);
        }

        expenseRepository.delete(expense);
        log.info("Deleted expense {} from trip {}", expenseId, tripId);
    }
}
