package com.library.fines_service.service;

import com.library.fines_service.client.LoanClient;
import com.library.fines_service.client.LoanResponse;
import com.library.fines_service.dto.DailyRateResponse;
import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.dto.PaymentResponse;
import com.library.fines_service.entity.Fine;
import com.library.fines_service.entity.FinePayment;
import com.library.fines_service.entity.FineStatus;
import com.library.fines_service.entity.LibrarySettings;
import com.library.fines_service.exception.BusinessRuleException;
import com.library.fines_service.exception.DownstreamServiceException;
import com.library.fines_service.exception.NotFoundException;
import com.library.fines_service.repository.FinePaymentRepository;
import com.library.fines_service.repository.FineRepository;
import com.library.fines_service.repository.LibrarySettingsRepository;
import feign.FeignException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FineService {
    private final FineRepository fines;
    private final FinePaymentRepository payments;
    private final LibrarySettingsRepository settings;
    private final LoanClient loans;
    private final BigDecimal defaultDailyRate;

    public FineService(FineRepository fines, FinePaymentRepository payments,
                       LibrarySettingsRepository settings, LoanClient loans,
                       @Value("${library.fine.daily-rate}") BigDecimal defaultDailyRate) {
        this.fines = fines;
        this.payments = payments;
        this.settings = settings;
        this.loans = loans;
        this.defaultDailyRate = defaultDailyRate;
    }

    /** FR-FIN-01/02, BR-10: called by Loan Service only after a librarian confirms the physical return. */
    @Transactional
    public FineResponse generateForReturnedLoan(Long loanId) {
        return fines.findByLoanId(loanId).map(FineResponse::from).orElseGet(() -> {
            LoanResponse loan;
            try {
                loan = loans.getLoan(loanId);
            } catch (FeignException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new DownstreamServiceException("Could not contact Loan Service", ex);
            }

            if (loan == null || loan.id() == null || loan.memberId() == null
                    || loan.bookCopyId() == null || loan.dueDate() == null
                    || !"RETURNED".equals(loan.status()) || loan.returnDate() == null) {
                throw new BusinessRuleException("A fine can only be generated after the loan is returned");
            }
            if (loan.overdueDays() <= 0) {
                throw new BusinessRuleException("This loan was returned on time; no fine is due");
            }
            BigDecimal rate = currentDailyRate();
            if (rate.signum() <= 0) {
                throw new BusinessRuleException("Configured fine rate must be greater than zero");
            }

            Fine fine = new Fine(loan.id(), loan.memberId(), loan.bookId(), loan.bookCopyId(),
                    loan.dueDate(), loan.returnDate(), loan.overdueDays(), rate);
            return FineResponse.from(fines.save(fine));
        });
    }

    /**
     * FR-FIN-05..08, BR-11, BR-12: the Librarian records the cash payment.
     * The fine becomes PAID and the payment row is stored in the SAME transaction, so a fine is never
     * PAID without a payment (OCL invariant), and if anything fails the fine stays UNPAID.
     */
    @Transactional
    public PaymentResponse recordPayment(Long fineId, BigDecimal amount, Long librarianId) {
        Fine fine = fines.findById(fineId)
                .orElseThrow(() -> new NotFoundException("Fine " + fineId + " was not found"));
        fine.assertUnpaid();                                                   // BR-12
        if (amount == null || amount.compareTo(fine.getTotalAmount()) != 0) {  // no partial payments
            throw new BusinessRuleException("Payment must equal the full fine amount: " + fine.getTotalAmount());
        }
        fine.markPaid();                                                       // BR-11
        return PaymentResponse.from(payments.save(new FinePayment(fine, amount, librarianId)));
    }

    /** FR-FIN-09 */
    @Transactional(readOnly = true)
    public List<PaymentResponse> paymentHistory() {
        return payments.findAllByOrderByPaymentDateDesc().stream().map(PaymentResponse::from).toList();
    }

    /** FR-FIN-03: the Admin-set rate; falls back to library.fine.daily-rate until an Admin sets one. */
    @Transactional(readOnly = true)
    public BigDecimal currentDailyRate() {
        return settings.findById(LibrarySettings.SINGLETON_ID)
                .map(LibrarySettings::getDailyFineRate)
                .orElse(defaultDailyRate);
    }

    @Transactional(readOnly = true)
    public DailyRateResponse getDailyRate() {
        return settings.findById(LibrarySettings.SINGLETON_ID)
                .map(DailyRateResponse::from)
                .orElseGet(() -> new DailyRateResponse(defaultDailyRate, null, null));
    }

    /** FR-FIN-03: affects only fines created afterwards; existing fines keep the rate they were calculated with. */
    @Transactional
    public DailyRateResponse updateDailyRate(BigDecimal newRate, Long adminId) {
        if (newRate == null || newRate.signum() <= 0) {
            throw new BusinessRuleException("Daily rate must be greater than zero");
        }
        LibrarySettings s = settings.findById(LibrarySettings.SINGLETON_ID).orElseGet(LibrarySettings::new);
        s.update(newRate, adminId);
        return DailyRateResponse.from(settings.save(s));
    }

    @Transactional(readOnly = true)
    public FineResponse getById(Long id) {
        return FineResponse.from(fines.findById(id)
                .orElseThrow(() -> new NotFoundException("Fine " + id + " was not found")));
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getAll() {
        return fines.findAll().stream().map(FineResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getByMember(Long memberId) {
        return fines.findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream().map(FineResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FineResponse> getUnpaid() {
        return fines.findAllByStatusOrderByCreatedAtDesc(FineStatus.UNPAID)
                .stream().map(FineResponse::from).toList();
    }
}