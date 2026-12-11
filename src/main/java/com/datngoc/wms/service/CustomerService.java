package com.datngoc.wms.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datngoc.wms.dto.request.CustomerRequestDTO;
import com.datngoc.wms.dto.response.CustomerResponseDTO;
import com.datngoc.wms.dto.response.OrderResponseDTO;
import com.datngoc.wms.entity.Customer;
import com.datngoc.wms.entity.Order;
import com.datngoc.wms.exception.BusinessException;
import com.datngoc.wms.exception.ErrorCode;
import com.datngoc.wms.mapper.CustomerMapper;
import com.datngoc.wms.mapper.OrderMapper;
import com.datngoc.wms.repository.CustomerRepository;
import com.datngoc.wms.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CustomerMapper customerMapper;
    private final OrderMapper orderMapper;

    public String generateCustomerCode() {
        String prefix = "KH-";
        List<String> codes = customerRepository.findCodesByPrefix(prefix);
        int maxSeq = 0;
        for (String code : codes) {
            if (code != null && code.startsWith(prefix)) {
                try {
                    int seq = Integer.parseInt(code.substring(prefix.length()));
                    if (seq > maxSeq) {
                        maxSeq = seq;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%05d", maxSeq + 1);
    }

    private CustomerResponseDTO enrichStats(Customer customer) {
        CustomerResponseDTO dto = customerMapper.toDto(customer);
        dto.setTotalOrders(orderRepository.countValidOrdersForCustomer(customer.getId(), customer.getPhone()));
        dto.setTotalSpent(orderRepository.sumValidSpentForCustomer(customer.getId(), customer.getPhone()));
        return dto;
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "createdAt"));
        String cleanKeyword = keyword != null ? keyword.trim() : "";
        return customerRepository.searchCustomers(cleanKeyword, pageable).map(this::enrichStats);
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        return enrichStats(customer);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getCustomerOrders(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        return orderRepository.findOrdersForCustomer(customer.getId(), customer.getPhone())
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Transactional
    public CustomerResponseDTO createCustomer(CustomerRequestDTO request) {
        String code = (request.getCode() == null || request.getCode().isBlank())
                ? generateCustomerCode()
                : request.getCode().trim().toUpperCase();

        if (customerRepository.findByCode(code).isPresent()) {
            throw new BusinessException(ErrorCode.CUSTOMER_ALREADY_EXISTS, code);
        }

        String phone = (request.getPhone() == null || request.getPhone().isBlank())
                ? null
                : request.getPhone().trim();
        if (phone != null && customerRepository.findByPhone(phone).isPresent()) {
            throw new BusinessException(ErrorCode.CUSTOMER_ALREADY_EXISTS, phone);
        }

        Customer customer = customerMapper.toEntity(request);
        customer.setCode(code);
        customer.setPhone(phone);
        if (customer.getActive() == null) {
            customer.setActive(true);
        }

        Customer saved = customerRepository.save(customer);

        // Liên kết các đơn hàng cũ có cùng SĐT với khách hàng mới tạo
        if (phone != null) {
            List<Order> matchingOrders = orderRepository.findOrdersForCustomer(saved.getId(), phone);
            for (Order o : matchingOrders) {
                if (o.getCustomer() == null) {
                    o.setCustomer(saved);
                }
            }
            if (!matchingOrders.isEmpty()) {
                orderRepository.saveAll(matchingOrders);
            }
        }

        return enrichStats(saved);
    }

    @Transactional
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim().toUpperCase();
            if (!newCode.equals(customer.getCode()) && customerRepository.findByCode(newCode).isPresent()) {
                throw new BusinessException(ErrorCode.CUSTOMER_ALREADY_EXISTS, newCode);
            }
            customer.setCode(newCode);
        }

        String newPhone = (request.getPhone() == null || request.getPhone().isBlank())
                ? null
                : request.getPhone().trim();
        if (newPhone != null && !newPhone.equals(customer.getPhone())
                && customerRepository.findByPhone(newPhone).isPresent()) {
            throw new BusinessException(ErrorCode.CUSTOMER_ALREADY_EXISTS, newPhone);
        }

        customer.setName(request.getName().trim());
        customer.setPhone(newPhone);
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setNote(request.getNote());
        if (request.getActive() != null) {
            customer.setActive(request.getActive());
        }

        return enrichStats(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));

        // Gỡ khoá ngoại trên đơn hàng để bảo toàn lịch sử bán hàng
        List<Order> linkedOrders = orderRepository.findOrdersForCustomer(customer.getId(), null);
        for (Order o : linkedOrders) {
            o.setCustomer(null);
        }
        if (!linkedOrders.isEmpty()) {
            orderRepository.saveAll(linkedOrders);
        }

        customerRepository.delete(customer);
    }
}
