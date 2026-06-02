package com.kantus.kantusbackend.supplier.service;

import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import com.kantus.kantusbackend.supplier.dto.SupplierRequest;
import com.kantus.kantusbackend.supplier.dto.SupplierResponse;
import com.kantus.kantusbackend.supplier.entity.Supplier;
import com.kantus.kantusbackend.supplier.mapper.SupplierMapper;
import com.kantus.kantusbackend.supplier.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierServiceImpl implements ISupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final ProductInventoryRepository productInventoryRepository;

    @Autowired
    public SupplierServiceImpl(SupplierRepository supplierRepository,
                               SupplierMapper supplierMapper,
                               ProductInventoryRepository productInventoryRepository) {
        this.supplierRepository = supplierRepository;
        this.supplierMapper = supplierMapper;
        this.productInventoryRepository = productInventoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponse getSupplierById(Integer id) {
        return supplierRepository.findSupplierResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponse> getAllSuppliers() {
        return supplierRepository.findAllSupplierResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierResponse> searchSuppliers(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return supplierRepository.findSuppliersWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        if (supplierRepository.existsByRuc(request.getRuc())) {
            throw new DuplicateResourceException("El RUC ya está registrado");
        }

        Supplier supplier = supplierMapper.toEntity(request);
        supplier.setStatus(true);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Override
    @Transactional
    public SupplierResponse updateSupplier(Integer id, SupplierRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));

        if (!supplier.getRuc().equals(request.getRuc()) && supplierRepository.existsByRuc(request.getRuc())) {
            throw new DuplicateResourceException("El RUC ya está registrado");
        }

        supplier.setName(request.getName());
        supplier.setRuc(request.getRuc());
        supplier.setContact(request.getContact());
        supplier.setEmail(request.getEmail());
        supplier.setPhone(request.getPhone());

        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Override
    @Transactional
    public void activateSupplier(Integer id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));
        supplier.setStatus(true);
        supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public void deactivateSupplier(Integer id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));
        supplier.setStatus(false);
        supplierRepository.save(supplier);
    }

    @Override
    @Transactional
    public void deleteSupplier(Integer id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));
        if (productInventoryRepository.existsBySupplier_Id(id)) {
            throw new BusinessLogicException(
                "No se puede eliminar el proveedor '" + supplier.getName() + "' porque tiene insumos asignados. Reasignarlos primero.");
        }
        supplierRepository.delete(supplier);
    }
}
