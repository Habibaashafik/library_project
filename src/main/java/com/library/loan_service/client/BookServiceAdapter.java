package com.library.loan_service.client;

import com.library.loan_service.exception.BusinessRuleException;
import com.library.loan_service.exception.DownstreamServiceException;
import com.library.loan_service.exception.NotFoundException;
import feign.FeignException;
import org.springframework.stereotype.Component;


@Component
public class BookServiceAdapter {

    private final BookClient client;

    public BookServiceAdapter(BookClient client) {
        this.client = client;
    }

    public BookCopyResponse getCopy(Long copyId) {
        try {
            return client.getCopy(copyId);
        } catch (FeignException e) {
            throw translate(e, copyId);
        }
    }

    
    public void borrowCopy(Long copyId) {
        try {
            client.markBorrowed(copyId);
        } catch (FeignException e) {
            if (e.status() == 409) {
                throw new BusinessRuleException("Book copy " + copyId + " is no longer available");
            }
            throw translate(e, copyId);
        }
    }

    public void releaseCopy(Long copyId) {
        try {
            client.markAvailable(copyId);
        } catch (FeignException e) {
            throw translate(e, copyId);
        }
    }

    private RuntimeException translate(FeignException e, Long copyId) {
        if (e.status() == 404) {
            return new NotFoundException("Book copy " + copyId + " not found");
        }
        return new DownstreamServiceException("book-service unavailable or failed (status " + e.status() + ")");
    }
}
