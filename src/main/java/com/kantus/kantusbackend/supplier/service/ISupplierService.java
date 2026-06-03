package com.kantus.kantusbackend.supplier.service;

import com.kantus.kantusbackend.supplier.dto.SupplierRequest;
import com.kantus.kantusbackend.supplier.dto.SupplierResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ISupplierService {
    SupplierResponse getSupplierById(Integer id);
    List<SupplierResponse> getAllSuppliers();
    Page<SupplierResponse> searchSuppliers(String name, Boolean status, int page, int size);
    SupplierResponse createSupplier(SupplierRequest request);
    SupplierResponse updateSupplier(Integer id, SupplierRequest request);
    void activateSupplier(Integer id);
    void deactivateSupplier(Integer id);
    void deleteSupplier(Integer id);
}
