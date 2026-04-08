package com.ewallet.payment.service;

import com.ewallet.payment.dto.request.CustomerCreateRequest;
import com.ewallet.payment.dto.response.CustomerResponse;

/**
 * Contract (interface) for all customer-related business operations.
 *
 * Separating interface from implementation (CustomerServiceImpl) lets us:
 *   1. Swap implementations (e.g. mock in tests) without changing callers.
 *   2. Keep controllers ignorant of how things are done — only what.
 */
public interface CustomerService {

    CustomerResponse createCustomer(CustomerCreateRequest request);

    CustomerResponse getCustomerById(Long customerId);
}
